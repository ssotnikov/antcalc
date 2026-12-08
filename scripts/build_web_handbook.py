#!/usr/bin/env python3
"""Build the pilot of the public, static antenna handbook."""

import argparse
import hashlib
import json
import re
import shutil
import subprocess
from dataclasses import dataclass
from html import escape
from pathlib import Path
from urllib.parse import quote, urlsplit
from xml.etree import ElementTree as ET


ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app/src/main/res"
WEB = ROOT / "web/handbook"
SITE = "https://antcalc.ssotnikov.pro"
APP_HOME = {"ru": f"{SITE}/ru/?lang=ru", "en": f"{SITE}/?lang=en"}
DRAWABLE_NS = "{http://schemas.android.com/apk/res/android}"
COPY = {
    "ru": {
        "catalog": "Иллюстрированный справочник антенн", "back": "Назад",
        "brand": "Приложение для Android", "language": "Язык страницы",
        "contacts": "Контакты", "author": "Сергей Сотников", "contact": "Обратная связь",
        "credit": "При разработке справочника использовались материалы из разных доступных источников, "
                  "в том числе материалы 11-го издания книги «Антенны» Карла Ротхаммеля в переработке Алоиза Кришке.",
        "filters": "Фильтры", "contents": "К разделам", "enlarge_scheme": "Увеличить схему",
        "frequencies": "Основные рабочие частоты", "sources": "Материалы и источники",
        "feedback": "Отправить отзыв", "subject": "Отзыв: ", "app": "Расчет доступен в приложении",
        "theme": "Сменить тему", "bookmark": "Добавить в закладки", "saved": "Удалить из закладок",
        "close": "Закрыть", "zoom_in": "Увеличить", "zoom_out": "Уменьшить",
        "reset": "Сбросить поиск и фильтры", "found": "Найдено", "placeholder": "Название или синоним",
    },
    "en": {
        "catalog": "Illustrated antenna handbook", "back": "Back",
        "brand": "Android app", "language": "Page language",
        "contacts": "Contacts", "author": "Sergey Sotnikov", "contact": "Feedback",
        "credit": "This handbook draws on a range of sources, including the 11th edition "
                  "of Karl Rothammel’s Antennas, revised by Alois Krischke.",
        "filters": "Filters", "contents": "On this page", "enlarge_scheme": "Enlarge diagram",
        "frequencies": "Operating frequencies", "sources": "Materials and sources",
        "feedback": "Send feedback", "subject": "Feedback: ", "app": "Calculator available in the app",
        "theme": "Switch theme", "bookmark": "Add bookmark", "saved": "Remove bookmark",
        "close": "Close", "zoom_in": "Zoom in", "zoom_out": "Zoom out",
        "reset": "Clear search and filters", "found": "Found", "placeholder": "Name or alias",
    },
}
FEEDBACK_EMAIL = "ssotnikov@gmail.com"
ICONS = json.loads((WEB / "icons.json").read_text(encoding="utf-8"))
ASSETS = ("handbook.css", "handbook.js", "app-icon.png")
ASSET_VERSIONS = {name: hashlib.sha256((WEB / name).read_bytes()).hexdigest()[:12] for name in ASSETS}


@dataclass(frozen=True)
class Card:
    id: str
    title: str
    family: str
    strings: str
    sections: str
    artwork: str
    sources: dict[str, str]
    search: str
    bands: tuple[str, ...]
    uses: tuple[str, ...] = ("receive", "transmit")
    secondary_families: tuple[str, ...] = ()
    calculator: bool = False


CARDS = (
    Card("dipole", "antenna_handbook_dipole_title", "handbook_wire", "handbook_dipole",
         "handbook_dipole_sections", "handbook_dipole_illustration.webp", {
             "handbook_dipole_wikipedia": "https://en.wikipedia.org/wiki/Dipole_antenna#Impedance_of_dipoles_of_various_lengths",
         }, "handbook_dipole_search", ("hf", "vhf", "uhf"), calculator=True),
    Card("trap", "handbook_trap_title", "handbook_wire", "handbook_trap",
         "handbook_trap_sections", "handbook_trap_illustration.webp", {
             "handbook_trap_wikipedia": "https://de.wikipedia.org/wiki/W3DZZ-Antenne",
             "handbook_trap_original": "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1955-03.pdf",
         }, "handbook_trap_search", ("hf",), calculator=True),
    Card("windom", "handbook_windom_title", "handbook_wire", "handbook_windom",
         "handbook_windom_sections", "handbook_windom_illustration.webp", {
             "handbook_windom_wikipedia": "https://en.wikipedia.org/wiki/Shortwave_broadband_antenna#Examples",
             "handbook_windom_qst": "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1929-09.pdf",
         }, "handbook_windom_search", ("hf",)),
    Card("end-fed-zepp", "handbook_end_fed_zepp_title", "handbook_wire", "handbook_end_fed_zepp",
         "handbook_end_fed_zepp_sections", "handbook_end_fed_zepp_illustration.webp", {
             "handbook_end_fed_zepp_wikipedia": "https://en.wikipedia.org/wiki/Dipole_antenna#Half-wave_dipole",
             "handbook_end_fed_zepp_arrl": "https://www.worldradiohistory.com/BOOKSHELF-ARH/Technology/ARRL/ARRL-Antenna-Handbook-1949.pdf#page=91",
         }, "handbook_end_fed_zepp_search", ("hf",)),
    Card("ground-plane", "handbook_ground_plane_title", "handbook_vertical", "handbook_gp",
         "handbook_ground_plane_sections", "handbook_ground_plane_illustration.webp", {
             "handbook_gp_wikipedia": "https://en.wikipedia.org/wiki/Monopole_antenna#Ground_plane",
             "handbook_gp_nij": "https://www.ojp.gov/pdffiles1/nij/185030.pdf",
         }, "handbook_ground_plane_search", ("hf", "vhf", "uhf"), calculator=True),
)
FILTER_OPTIONS = {
    "family": ("wire", "vertical", "loop", "directional", "broadband", "special"),
    "band": ("hf", "vhf", "uhf", "lf_mf", "shf", "vlf"),
    "use": ("receive", "transmit", "mobile"),
}
FILTER_DEFAULTS = {"family": "all_families", "band": "all_bands", "use": "all_uses"}


def read_strings(language):
    directory = RES / ("values" if language == "en" else "values-ru")
    strings = {}
    for path in sorted(directory.glob("*.xml")):
        for node in ET.parse(path).getroot().findall("string"):
            key = node.attrib["name"]
            if key in strings:
                raise ValueError(f"{path}: duplicate string {key}")
            strings[key] = "".join(node.itertext()).strip()
    return strings


def read_sections(section_key):
    root = ET.parse(RES / "values/handbook_shared.xml").getroot()
    arrays = {}
    for node in root.findall("array"):
        key = node.attrib["name"]
        refs = [(item.text or "").strip() for item in node.findall("item")]
        if key in arrays or not refs:
            raise ValueError(f"Invalid resource array: {key}")
        arrays[key] = refs

    def resource(reference, expected):
        match = re.fullmatch(r"@(array|string|drawable|id)/([a-z0-9_]+)", reference)
        if not match or match[1] not in expected:
            raise ValueError(f"Invalid handbook resource: {reference}")
        return match.groups()

    sections = []
    for reference in arrays[section_key]:
        _, name = resource(reference, {"array"})
        heading, *content = arrays[name]
        _, heading = resource(heading, {"string"})
        if not content:
            raise ValueError(f"Empty handbook section: {name}")
        blocks = []
        for item in content:
            kind, key = resource(item, {"string", "drawable", "array", "id"})
            if kind == "array":
                blocks.append(("steps", [resource(step, {"string"})[1] for step in arrays[key]]))
            else:
                blocks.append((kind, key))
        sections.append((heading, blocks))
    if len({heading for heading, _ in sections}) != len(sections):
        raise ValueError("Duplicate handbook section")
    return sections


def render_svg(name):
    files = [path for folder in ("drawable", "drawable-nodpi") if (path := RES / folder / f"{name}.xml").is_file()]
    if len(files) != 1:
        raise ValueError(f"Expected a single vector resource: {name}")
    vector = ET.parse(files[0]).getroot()
    if vector.tag != "vector" or any(child.tag != "path" for child in vector):
        raise ValueError(f"Unsupported vector drawable: {name}")
    width = float(vector.attrib[DRAWABLE_NS + "viewportWidth"])
    height = float(vector.attrib[DRAWABLE_NS + "viewportHeight"])
    if not (0 < width <= 4096 and 0 < height <= 4096):
        raise ValueError(f"Invalid vector viewport: {name}")
    paths = []
    for child in vector:
        path = child.attrib
        allowed = {"pathData", "fillColor", "strokeColor", "strokeAlpha", "strokeWidth", "strokeLineCap", "strokeLineJoin"}
        if any(key.removeprefix(DRAWABLE_NS) not in allowed for key in path):
            raise ValueError(f"Unsupported path attribute: {name}")
        filled = DRAWABLE_NS + "fillColor" in path
        stroked = DRAWABLE_NS + "strokeColor" in path
        if any(path.get(DRAWABLE_NS + key) not in {None, "#FF000000", "#FFFFFFFF"} for key in ("fillColor", "strokeColor")):
            raise ValueError(f"Expected theme-tinted vector: {name}")
        stroke_width = float(path.get(DRAWABLE_NS + "strokeWidth", "1"))
        stroke_alpha = float(path.get(DRAWABLE_NS + "strokeAlpha", "1"))
        if not (0 < stroke_width <= 64 and 0 <= stroke_alpha <= 1):
            raise ValueError(f"Invalid path style: {name}")
        cap = path.get(DRAWABLE_NS + "strokeLineCap", "butt")
        join = path.get(DRAWABLE_NS + "strokeLineJoin", "miter")
        if cap not in {"butt", "round", "square"} or join not in {"miter", "round", "bevel"}:
            raise ValueError(f"Invalid path cap or join: {name}")
        paths.append(f'<path d="{escape(path[DRAWABLE_NS + "pathData"])}" '
                     f'fill="{"currentColor" if filled else "none"}" '
                     f'stroke="{"currentColor" if stroked else "none"}" '
                     f'stroke-width="{stroke_width:g}" stroke-opacity="{stroke_alpha:g}" '
                     f'stroke-linecap="{cap}" stroke-linejoin="{join}"/>')
    return f'<svg viewBox="0 0 {width:g} {height:g}" aria-hidden="true">{"".join(paths)}</svg>'


def page(language, prefix, path, title, body):
    other = "en" if language == "ru" else "ru"
    other_path = f"/en{path.rstrip('/')}/" if other == "en" else path.removeprefix("/en")
    if other_path == "/handbook/":
        other_path = "/handbook"
    canonical = SITE + path
    alternate = SITE + other_path
    copy = COPY[language]
    languages = []
    for code, name in (("en", "English"), ("ru", "Русский")):
        target = (path if code == language else other_path).strip("/") + "/"
        selected = ' aria-current="page"' if code == language else ""
        languages.append(f'<a href="{prefix}{target}" hreflang="{code}" lang="{code}" '
                         f'aria-label="{name}"{selected} data-catalog-link>{code.upper()}</a>')
    theme_label = copy["theme"]
    return f"""<!doctype html>
<html lang="{language}" translate="no" class="notranslate">
<head>
<meta charset="utf-8">
<meta name="google" content="notranslate">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta name="robots" content="noindex">
<title>{escape(title)}</title>
<link rel="canonical" href="{canonical}">
<link rel="alternate" hreflang="{other}" href="{alternate}">
<link rel="stylesheet" href="{prefix}handbook-assets/handbook.css?v={ASSET_VERSIONS["handbook.css"]}">
<script src="{prefix}handbook-assets/handbook.js?v={ASSET_VERSIONS["handbook.js"]}" defer></script>
</head>
<body>
<header><div class="wrap bar"><a class="brand" href="{APP_HOME[language]}"><img src="{prefix}handbook-assets/app-icon.png" alt="" width="34" height="34"><span>{copy["brand"]}</span></a>
<div class="header-controls"><nav class="language-switch" aria-label="{copy["language"]}">{"".join(languages)}</nav>
<button id="theme" type="button" aria-label="{theme_label}" title="{theme_label}" hidden>◐</button></div></div></header>
<main class="wrap">{body}</main>
<footer class="handbook-footer"><div class="wrap footer-inner">
<span>© 2026 {copy["author"]}</span><nav aria-label="{copy["contacts"]}">
<a href="mailto:{FEEDBACK_EMAIL}">{ICONS["footer_mail"]}{copy["contact"]}</a>
<a href="https://t.me/ssotnikov">{ICONS["telegram"]}Telegram</a>
</nav></div></footer>
</body>
</html>
"""


def diagram_figure(key, strings):
    if key == "handbook_diagram_dipole_geometry":
        return """<svg viewBox="0 0 320 112" aria-hidden="true">
<path d="M25.6 26H152 M168 26H294.4 M25.6 22v8 M152 22v8 M168 22v8 M294.4 22v8 M160 62v29"
fill="none" stroke="currentColor" opacity=".55"/>
<path d="M25.6 56H152 M168 56H294.4" fill="none" stroke="currentColor" stroke-width="4" stroke-linecap="round"/>
<g fill="currentColor" text-anchor="middle" font-size="12">
<text x="88.8" y="13">Lₐ</text><text x="231.2" y="13">Lₐ</text><text x="160" y="107">Lᵈ = 2Lₐ</text></g>
</svg>"""
    if key == "handbook_trap_diagram_geometry":
        labels = []
        for x, label in ((54, "outer"), (121, "inner"), (199, "inner"), (266, "outer")):
            text = escape(strings[f"handbook_trap_{label}_mark"])
            labels.append(f'<text x="{x}" y="16" text-anchor="middle" fill="currentColor" font-size="10">{text}</text>')
        content = """
<path d="M25 26h270M25 20v12M83 20v12M160 20v12M237 20v12M295 20v12M156 58l-14 30m22-30-14 30" stroke-width="1.5" opacity=".55"/>
<path d="M25 54h51m14 0h64m12 0h64m14 0h51M76 48h14v12h-14zM230 48h14v12h-14z" stroke-width="3"/>
<circle cx="160" cy="54" r="4" fill="currentColor"/>"""
        return f'<svg viewBox="0 0 320 110" aria-hidden="true"><g fill="none" stroke="currentColor">{content}</g>{"".join(labels)}</svg>'
    if key == "handbook_trap_diagram_circuit":
        caption = escape(strings["trap_lc_wiring"])
        return f"""<svg viewBox="0 0 320 72" aria-hidden="true">
<path d="M26 22H74 a21.5 11 0 0 1 43 0 a21.5 11 0 0 1 43 0 a21.5 11 0 0 1 43 0 a21.5 11 0 0 1 43 0 H294
M74 22V58H155 M165 58H246V22 M155 50V66 M165 50V66" fill="none" stroke="currentColor" stroke-width="2"/>
</svg><figcaption>{caption}</figcaption>"""
    if key == "handbook_diagram_bidirectional_pattern":
        return """<svg viewBox="0 0 320 128" aria-hidden="true" fill="none" stroke="currentColor">
<path d="M105 64H215 M160 9V119" opacity=".55"/>
<path d="M160 64C120.4 9 199.6 9 160 64C120.4 119 199.6 119 160 64" stroke-width="2"/>
</svg>"""
    raise ValueError(f"No web drawing for {key}")


def bookmark_button(card, label, compact=False):
    marker = " data-compact-bookmark" if compact else ""
    icon_class = ' class="action-icon"' if not compact else ""
    text = label["bookmark"]
    if not compact:
        text = f'{ICONS["bookmark_outline"]}{ICONS["bookmark_filled"]}<span data-action-label>{text}</span>'
    return (f'<button type="button"{icon_class} data-bookmark="{card.id}" data-add="{label["bookmark"]}" '
            f'data-remove="{label["saved"]}"{marker} hidden>{text}</button>')


def catalog_filter(name, strings):
    label = escape(strings[f"handbook_{name}"])
    reset = escape(strings[f"handbook_reset_{name}"])
    default = escape(strings[f"handbook_{FILTER_DEFAULTS[name]}"])
    options = "".join(f'<option value="{value}">{escape(strings[f"handbook_{value}"])}</option>'
                      for value in FILTER_OPTIONS[name])
    return (f'<div class="filter"><label for="filter-{name}">{label}</label><div class="filter-control">'
            f'<select id="filter-{name}" name="{name}"><option value="">{default}</option>{options}</select>'
            f'<button type="button" data-clear="{name}" aria-label="{reset}" title="{reset}" hidden>×</button></div></div>')


def catalog_page(language, strings, base, prefix, summaries):
    copy = COPY[language]
    families = {}
    for card in CARDS:
        title = escape(strings[card.title])
        description = escape(summaries[card.id][language])
        search = escape(f"{strings[card.title]} {strings[card.search]}")
        membership = " ".join(key.removeprefix("handbook_") for key in (card.family, *card.secondary_families))
        tile = f"""<div class="entry" data-entry="{card.id}" data-search="{search}" data-family="{membership}" data-band="{' '.join(card.bands)}" data-use="{' '.join(card.uses)}">
<a class="tile" href="{card.id}/" data-catalog-link>
<img src="{prefix}handbook-assets/{card.id}.webp" alt="" loading="lazy" decoding="async">
<div><h3>{title}</h3><p>{description}</p></div><span aria-hidden="true">→</span></a>
{bookmark_button(card, copy, compact=True)}</div>"""
        families.setdefault(card.family, []).append(tile)
    groups = []
    for family, tiles in families.items():
        groups.append(f'<section id="{family}" class="group" data-catalog-group><h2>{escape(strings[family])} (<span data-family-count>{len(tiles)}</span>)</h2>{"".join(tiles)}</section>')
    title = copy["catalog"]
    bookmarks = escape(strings["handbook_bookmarks"])
    search = escape(strings["handbook_search"])
    empty = escape(strings["handbook_no_results"])
    empty_bookmarks = escape(strings["handbook_bookmarks_empty_hint"])
    nav = "".join(f'<li><a href="#{family}">{escape(strings[family])}</a></li>' for family in families)
    filters = "".join(catalog_filter(name, strings) for name in FILTER_OPTIONS)
    body = f"""<div id="catalog" class="catalog-layout" data-found="{copy["found"]}">
<aside class="catalog-sidebar"><nav aria-label="{escape(strings["handbook_family"])}">
<strong>{escape(strings["handbook_family"])}</strong><ul>{nav}</ul></nav></aside>
<div class="catalog-main">
<h1 id="catalog-title" data-catalog-label="{title}" data-bookmarks-label="{bookmarks}">{title}</h1>
<p class="catalog-credit">{ICONS["book"]}<span>{escape(copy["credit"])}</span></p>
<form id="catalog-controls" role="search" hidden>
<button id="open-bookmarks" class="action-icon" type="button" data-label="{bookmarks}" data-back="{copy["back"]}">{ICONS["back_to_catalog"]}{ICONS["bookmark_stack"]}<span data-action-label>{bookmarks}</span></button>
<label for="catalog-query">{search}</label>
<div class="catalog-search">{ICONS["search"]}<input type="search" id="catalog-query" name="q" maxlength="64" placeholder="{copy["placeholder"]}"></div>
<button type="button" class="filter-toggle" aria-expanded="false" aria-controls="catalog-filters"><span data-filter-label="{copy["filters"]}">{copy["filters"]}</span>{ICONS["chevron"]}</button>
<div class="filters" id="catalog-filters">{filters}</div>
</form>
<p id="catalog-count" class="catalog-count" role="status" hidden></p>
<div id="catalog-empty" hidden><p data-no-results="{empty}" data-no-bookmarks="{empty_bookmarks}">{empty}</p>
<button id="reset-catalog" type="button">{copy["reset"]}</button></div>
{"".join(groups)}
</div></div>"""
    url = "/handbook" if language == "ru" else f"/{base}"
    return page(language, prefix, url, title, body)


def scheme_figure(svg, label):
    return (f'<figure class="scheme"><button type="button" class="scheme-view" data-view-scheme '
            f'aria-label="{label}" title="{label}">{svg}'
            f'<span class="scheme-zoom-icon">{ICONS["magnifier"]}</span></button></figure>')


def image_viewer_toolbar(language):
    copy = COPY[language]
    magnifier = ICONS["magnifier"]
    minus = magnifier.replace("M8 5.5v5", "")
    back = ICONS["back_to_catalog"].replace(" data-bookmarks-back", "")
    return f"""<div class="viewer-toolbar">
<button type="button" class="viewer-icon" data-zoom="-0.5" aria-label="{copy["zoom_out"]}" title="{copy["zoom_out"]}" disabled>{minus}</button>
<button type="button" class="viewer-icon" data-zoom="0.5" aria-label="{copy["zoom_in"]}" title="{copy["zoom_in"]}">{magnifier}</button>
<form method="dialog" class="viewer-dismiss"><button type="submit" class="viewer-icon" aria-label="{copy["close"]}" title="{copy["close"]}" autofocus>{back}</button></form>
</div>"""


def render_card(language, strings, card, base, sections, vectors):
    keys = ("illustration_description", "intro", "scenarios", "frequencies", "advantages", "drawbacks", "pages")
    text = {key: strings[f"{card.strings}_{key}"] for key in keys}
    copy = COPY[language]
    card_path = f"{base}{card.id}/"
    card_prefix = "../" * card_path.count("/")
    artwork = f"handbook-assets/{card.id}.webp"
    title = escape(strings[card.title])
    family = escape(strings[card.family])
    alt = escape(text["illustration_description"])
    image = f'<img src="{card_prefix}{artwork}" alt="{alt}" decoding="async">'
    subject = quote(copy["subject"] + strings[card.title], safe="")
    headings = [copy["frequencies"], *(escape(strings[heading]) for heading, _ in sections), copy["sources"]]
    contents = ""
    heading_id = {}
    if len(headings) >= 5:
        heading_id = {index: f' id="section-{index}"' for index in range(1, len(headings) + 1)}
        links = "".join(f'<li><a href="#section-{index}">{name}</a></li>'
                        for index, name in enumerate(headings, 1))
        label = copy["contents"]
        contents = (f'<details class="card-contents"><summary>{label}{ICONS["chevron"]}</summary>'
                    f'<nav aria-label="{label}"><ul>{links}</ul></nav></details>')
    sections_html = []
    for index, (_, items) in enumerate(sections, 2):
        content = []
        for kind, key in items:
            if kind == "string":
                content.append(f"<p>{escape(strings[key])}</p>")
            elif kind == "drawable":
                content.append(scheme_figure(vectors[key], copy["enlarge_scheme"]))
            elif kind == "id":
                content.append(scheme_figure(diagram_figure(key, strings), copy["enlarge_scheme"]))
            else:
                steps = "".join(f"<li>{escape(strings[step])}</li>" for step in key)
                content.append(f"<ol>{steps}</ol>")
        sections_html.append(f'<section><h2{heading_id.get(index, "")}>{headings[index - 1]}</h2>'
                             f'{"".join(content)}</section>')
    source_links = []
    for key, url in card.sources.items():
        parsed = urlsplit(url)
        if parsed.scheme != "https" or not parsed.hostname or parsed.username or parsed.password:
            raise ValueError(f"Invalid handbook source: {url}")
        source_links.append(f'<li><a href="{escape(url)}">{escape(strings[key])}</a></li>')
    app_link = f'<p><a href="{APP_HOME[language]}">{copy["app"]}</a></p>' if card.calculator else ""
    detail = f"""<article>
<a class="back" href="../" data-catalog-link data-catalog-back>← {copy["back"]}</a>
<h1>{title}</h1><p class="family">{family}</p>
<div class="actions">
{bookmark_button(card, copy)}
<a class="button action-icon" href="mailto:{FEEDBACK_EMAIL}?subject={subject}">{ICONS["feedback"]}<span>{copy["feedback"]}</span></a>
</div>
<figure class="artwork"><a href="{card_prefix}{artwork}" data-view-image>{image}</a></figure>
<p class="intro">{escape(text["intro"])}</p>
{contents}
<section><p>{escape(text["scenarios"])}</p><h2{heading_id.get(1, "")}>{copy["frequencies"]}</h2>
<p>{escape(text["frequencies"])}</p><p>{escape(text["advantages"])}</p><p>{escape(text["drawbacks"])}</p></section>
{"".join(sections_html)}
{app_link}
<section><h2{heading_id.get(len(headings), "")}>{copy["sources"]}</h2><p>{escape(strings["handbook_rothammel"] + " " + text["pages"])}</p>
<ul class="source-links" role="list">{"".join(source_links)}</ul></section>
<dialog id="image-viewer" aria-label="{alt}">{image_viewer_toolbar(language)}
<div class="zoom" tabindex="0">{image.replace('decoding="async"', 'loading="lazy" decoding="async"')}</div></dialog>
</article>"""
    return f"{card_path}index.html", page(language, card_prefix, f"/{card_path}", f'{strings[card.title]} · {copy["catalog"]}', detail)


def build(output):
    if output.exists() and (not output.is_dir() or any(output.iterdir())):
        raise ValueError("Use a new or empty output directory")
    summaries = json.loads((WEB / "catalog-summaries.json").read_text(encoding="utf-8"))
    if not isinstance(summaries, dict) or set(summaries) != {card.id for card in CARDS} or any(
        not isinstance(translations, dict) or set(translations) != set(COPY)
        or any(not isinstance(text, str) or not text.strip() for text in translations.values())
        for translations in summaries.values()
    ):
        raise ValueError("Expected a localized catalog summary for every card")
    sections = {card.id: read_sections(card.sections) for card in CARDS}
    vectors = {key: render_svg(key) for body in sections.values() for _, items in body for kind, key in items if kind == "drawable"}
    files = {}
    for language in COPY:
        strings = read_strings(language)
        base = "handbook/" if language == "ru" else "en/handbook/"
        files[f"{base}index.html"] = catalog_page(language, strings, base, "../" * base.count("/"), summaries)
        for card in CARDS:
            name, content = render_card(language, strings, card, base, sections[card.id], vectors)
            files[name] = content
    digest = hashlib.sha256()
    for filename, content in sorted(files.items()):
        digest.update(filename.encode())
        digest.update(content.encode())
    artworks = {card.id: RES / "drawable-nodpi" / card.artwork for card in CARDS}
    for artwork in artworks.values():
        digest.update(artwork.read_bytes())
    for filename in ASSETS:
        digest.update((WEB / filename).read_bytes())
    checkout = subprocess.run(["git", "rev-parse", "HEAD"], cwd=ROOT, capture_output=True, text=True, check=True).stdout.strip()
    status = subprocess.run(["git", "status", "--porcelain"], cwd=ROOT, capture_output=True, text=True, check=True).stdout
    files["handbook-assets/catalog.json"] = json.dumps({
        "schemaVersion": 1, "sourceCommit": checkout, "sourceDirty": bool(status.strip()), "contentSha256": digest.hexdigest(),
        "cardCount": len(CARDS), "ids": list(artworks), "languages": list(COPY),
    }, indent=2) + "\n"
    for filename, content in files.items():
        destination = output / filename
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_text(content, encoding="utf-8", newline="\n")
    for filename in ASSETS:
        shutil.copyfile(WEB / filename, output / "handbook-assets" / filename)
    for antenna, artwork in artworks.items():
        shutil.copyfile(artwork, output / "handbook-assets" / f"{antenna}.webp")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", required=True, type=Path)
    args = parser.parse_args()
    try:
        build(args.output)
    except (OSError, KeyError, ValueError, ET.ParseError) as error:
        parser.exit(1, f"{error}\n")
