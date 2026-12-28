#!/usr/bin/env python3
"""Build the bilingual web antenna handbook."""

import argparse
import hashlib
import io
import json
import math
import re
import shutil
import subprocess
from dataclasses import dataclass
from functools import lru_cache
from html import escape
from pathlib import Path
from urllib.parse import quote, urlsplit
from xml.etree import ElementTree as ET

from PIL import Image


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
        "not_found": "Страница справочника не найдена",
        "not_found_hint": "Возможно, адрес изменился. Откройте каталог и найдите антенну по названию.",
        "back_to_catalog": "К списку антенн",
        "variants": "Варианты конструкции", "top": "Вид сверху", "side": "Вид сбоку",
        "frequencies": "Основные рабочие частоты", "sources": "Материалы и источники",
        "feedback": "Отправить отзыв", "subject": "Отзыв: ", "app": "Расчет доступен в приложении",
        "theme": "Сменить тему", "bookmark": "Добавить в закладки", "saved": "Удалить из закладок",
        "close": "Закрыть", "zoom_in": "Увеличить", "zoom_out": "Уменьшить",
        "reset": "Сбросить поиск и фильтры", "clear_search": "Очистить поиск",
        "found": "Найдено", "placeholder": "Название или синоним",
    },
    "en": {
        "catalog": "Illustrated antenna handbook", "back": "Back",
        "brand": "Android app", "language": "Page language",
        "contacts": "Contacts", "author": "Sergey Sotnikov", "contact": "Feedback",
        "credit": "This handbook draws on a range of sources, including the 11th edition "
                  "of Karl Rothammel’s Antennas, revised by Alois Krischke.",
        "filters": "Filters", "contents": "On this page", "enlarge_scheme": "Enlarge diagram",
        "not_found": "Handbook page not found",
        "not_found_hint": "The address may have changed. Open the catalog to find the antenna by name.",
        "back_to_catalog": "Back to the antenna list",
        "variants": "Antenna variants", "top": "Top view", "side": "Side view",
        "frequencies": "Operating frequencies", "sources": "Materials and sources",
        "feedback": "Send feedback", "subject": "Feedback: ", "app": "Calculator available in the app",
        "theme": "Switch theme", "bookmark": "Add bookmark", "saved": "Remove bookmark",
        "close": "Close", "zoom_in": "Zoom in", "zoom_out": "Zoom out",
        "reset": "Clear search and filters", "clear_search": "Clear search",
        "found": "Found", "placeholder": "Name or alias",
    },
}
FEEDBACK_EMAIL = "ssotnikov@gmail.com"
ICONS = json.loads((WEB / "icons.json").read_text(encoding="utf-8"))
APPLE_TOUCH_ICON = "apple-touch-icon.png"
ASSETS = ("handbook.css", "handbook.js", "handbook-theme.js", "app-icon.png", APPLE_TOUCH_ICON)
FAVICON = "favicon.ico"
ASSET_VERSIONS = {name: hashlib.sha256((WEB / name).read_bytes()).hexdigest()[:12] for name in (*ASSETS, FAVICON)}


@dataclass(frozen=True)
class Card:
    id: str
    title: str
    family: str
    strings: str
    sections: str
    artwork: str
    sources: dict[str, str | None]
    search: str
    bands: tuple[str, ...]
    uses: tuple[str, ...] = ("receive", "transmit")
    secondary_families: tuple[str, ...] = ()
    calculator: bool = False
    summary: str | None = None
    artwork_caption: str | None = None
    side_artwork: str | None = None
    group: str | None = None
    group_title: str | None = None
    variant_label: str | None = None
    variant_search: str | None = None


PILOT_CARDS = (
    Card("dipole", "antenna_handbook_dipole_title", "handbook_wire", "handbook_dipole",
         "handbook_dipole_sections", "handbook_dipole_illustration.webp", {
             "handbook_dipole_wikipedia": "https://en.wikipedia.org/wiki/Dipole_antenna#Impedance_of_dipoles_of_various_lengths",
         }, "handbook_dipole_search", ("hf", "vhf", "uhf"), calculator=True),
    Card("inverted-v", "handbook_inverted_title", "handbook_wire", "handbook_inverted",
         "handbook_inverted_sections", "handbook_inverted_illustration.webp", {
             "handbook_inverted_wikipedia": "https://en.wikipedia.org/wiki/Inverted_vee_antenna#Use",
             "handbook_inverted_cebik_slope": "https://antenna2.github.io/cebik/content/gup/gup4.html",
             "handbook_inverted_cebik_patterns": "https://antenna2.github.io/cebik/content/gup/gup30.html",
         }, "handbook_inverted_search", ("hf",), calculator=True),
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
CATALOG_SOURCE = WEB / "migrated-catalog.json"
FILTER_OPTIONS = {
    "family": ("wire", "vertical", "loop", "directional", "broadband", "special"),
    "band": ("hf", "vhf", "uhf", "lf_mf", "shf", "vlf"),
    "use": ("receive", "transmit", "mobile"),
}
FILTER_DEFAULTS = {"family": "all_families", "band": "all_bands", "use": "all_uses"}


def read_cards():
    if not CATALOG_SOURCE.is_file():
        return PILOT_CARDS
    catalog = json.loads(CATALOG_SOURCE.read_text(encoding="utf-8"))
    pilot = {card.id: card for card in PILOT_CARDS}
    migrated = {entry["id"]: Card(**entry) for entry in catalog["cards"]}
    order = catalog["order"]
    identifiers = pilot.keys() | migrated.keys()
    if (pilot.keys() & migrated.keys() or len(migrated) != len(catalog["cards"])
            or len(order) != len(set(order)) or not identifiers <= set(order)):
        raise ValueError("Invalid handbook IDs or display order")
    all_cards = pilot | migrated
    for card in all_cards.values():
        if card.group and (card.group not in all_cards or all_cards[card.group].group != card.group):
            raise ValueError(f"Unknown handbook variant group: {card.id}")
    return tuple(all_cards[key] for key in order if key in all_cards)


def read_strings(language):
    directory = RES / ("values" if language == "en" else "values-ru")
    strings = {}
    for path in sorted(directory.glob("*.xml")):
        for node in ET.parse(path).getroot().findall("string"):
            key = node.attrib["name"]
            if key in strings:
                raise ValueError(f"{path}: duplicate string {key}")
            strings[key] = "".join(node.itertext()).strip()
    if language == "ru":
        for path in (RES / "values").glob("*.xml"):
            for node in ET.parse(path).getroot().findall("string"):
                if node.get("translatable") == "false":
                    strings.setdefault(node.attrib["name"], "".join(node.itertext()).strip())
    return strings


@lru_cache(maxsize=1)
def read_section_arrays():
    root = ET.parse(RES / "values/handbook_shared.xml").getroot()
    arrays = {}
    for node in root.findall("array"):
        key = node.attrib["name"]
        refs = [(item.text or "").strip() for item in node.findall("item")]
        if key in arrays or not refs:
            raise ValueError(f"Invalid resource array: {key}")
        arrays[key] = refs
    return arrays


def read_sections(section_key):
    arrays = read_section_arrays()
    def resource(reference, expected):
        match = re.fullmatch(r"@(array|string|drawable|id)/([a-z0-9_]+)", reference)
        if not match or match[1] not in expected:
            raise ValueError(f"Invalid handbook resource: {reference}")
        return match.groups()

    def read_blocks(content):
        blocks = []
        for item in content:
            kind, key = resource(item, {"string", "drawable", "array", "id"})
            if kind == "array":
                nested = arrays[key]
                if nested[0] == "@id/handbook_block_original_colors" and len(nested) in {2, 4}:
                    if len(nested) == 4 and any(not value.isdigit() or int(value) <= 0 for value in nested[2:]):
                        raise ValueError(f"Invalid diagram dimensions in {key}")
                    blocks.append(("color_drawable", resource(nested[1], {"drawable"})[1]))
                elif nested[0] == "@id/handbook_block_subheading" and len(nested) == 2:
                    blocks.append(("subheading", resource(nested[1], {"string"})[1]))
                elif nested[0] == "@id/handbook_block_caption" and len(nested) == 2:
                    blocks.append(("caption", resource(nested[1], {"string"})[1]))
                elif nested[0] == "@id/handbook_block_subsection" and len(nested) > 2:
                    blocks.append(("subsection", (resource(nested[1], {"string"})[1], read_blocks(nested[2:]))))
                elif nested[0] == "@id/handbook_block_measurement_table" and len(nested) >= 4:
                    blocks.append(("table", [resource(row, {"array"})[1] for row in nested[2:]]))
                elif nested[0] == "@id/handbook_block_section_artwork" and len(nested) == 4:
                    blocks.append(("section_artwork", (resource(nested[1], {"drawable"})[1],
                                                       resource(nested[2], {"string"})[1])))
                else:
                    blocks.append(("steps", [resource(step, {"string"})[1] for step in nested]))
            else:
                blocks.append((kind, key))
        return blocks

    sections = []
    for reference in arrays[section_key]:
        _, name = resource(reference, {"array"})
        heading, *content = arrays[name]
        _, heading = resource(heading, {"string"})
        if not content:
            raise ValueError(f"Empty handbook section: {name}")
        sections.append((heading, read_blocks(content)))
    if len({heading for heading, _ in sections}) != len(sections):
        raise ValueError("Duplicate handbook section")
    return sections


def walk_blocks(sections):
    for _, blocks in sections:
        for kind, key in blocks:
            if kind == "subsection":
                yield from walk_blocks([key])
            else:
                yield kind, key


def render_svg(name, *, theme_tint=True):
    files = [path for folder in ("drawable", "drawable-nodpi") if (path := RES / folder / f"{name}.xml").is_file()]
    if len(files) != 1:
        raise ValueError(f"Expected a single vector resource: {name}")
    vector = ET.parse(files[0]).getroot()
    if vector.tag != "vector":
        raise ValueError(f"Unsupported vector drawable: {name}")
    width = float(vector.attrib[DRAWABLE_NS + "viewportWidth"])
    height = float(vector.attrib[DRAWABLE_NS + "viewportHeight"])
    if not (0 < width <= 4096 and 0 < height <= 4096):
        raise ValueError(f"Invalid vector viewport: {name}")
    def render_child(child):
        if child.tag == "group":
            allowed = {"name", "translateX", "translateY", "rotation", "scaleX", "scaleY", "pivotX", "pivotY"}
            if any(key.removeprefix(DRAWABLE_NS) not in allowed for key in child.attrib):
                raise ValueError(f"Unsupported vector group: {name}")

            def number(key, default=0):
                value = float(child.get(DRAWABLE_NS + key, default))
                if not math.isfinite(value):
                    raise ValueError(f"Invalid group transform: {name}")
                return value

            px, py = number("pivotX"), number("pivotY")
            tx, ty = number("translateX") + px, number("translateY") + py
            transform = (f'translate({tx:g} {ty:g}) rotate({number("rotation"):g}) '
                         f'scale({number("scaleX", 1):g} {number("scaleY", 1):g}) translate({-px:g} {-py:g})')
            return f'<g transform="{transform}">{"".join(render_child(node) for node in child)}</g>'
        if child.tag != "path":
            raise ValueError(f"Unsupported vector element: {name}")
        path = child.attrib
        allowed = {"pathData", "fillColor", "fillAlpha", "strokeColor", "strokeAlpha", "strokeWidth",
                   "strokeLineCap", "strokeLineJoin", "fillType"}
        if any(key.removeprefix(DRAWABLE_NS) not in allowed for key in path):
            raise ValueError(f"Unsupported path attribute: {name}")
        def paint(color_key, alpha_key):
            color = path.get(DRAWABLE_NS + color_key)
            if color is None or color == "@android:color/transparent":
                return "none", 0
            if not re.fullmatch(r"#[0-9a-fA-F]{3}(?:[0-9a-fA-F]{1}|[0-9a-fA-F]{3}|[0-9a-fA-F]{5})?", color):
                raise ValueError(f"Unsupported color in theme-tinted vector: {name}")
            alpha = float(path.get(DRAWABLE_NS + alpha_key, "1"))
            if not 0 <= alpha <= 1:
                raise ValueError(f"Invalid vector alpha: {name}")
            if len(color) in (5, 9):
                size = 1 if len(color) == 5 else 2
                alpha *= int(color[1:1 + size], 16) / (16 ** size - 1)
                color = "#" + color[1 + size:]
            return ("currentColor" if theme_tint else color), alpha

        fill, fill_alpha = paint("fillColor", "fillAlpha")
        stroke, stroke_alpha = paint("strokeColor", "strokeAlpha")
        stroke_width = float(path.get(DRAWABLE_NS + "strokeWidth", "1"))
        if not 0 <= stroke_width <= 64:
            raise ValueError(f"Invalid path style: {name}")
        cap = path.get(DRAWABLE_NS + "strokeLineCap", "butt")
        join = path.get(DRAWABLE_NS + "strokeLineJoin", "miter")
        if cap not in {"butt", "round", "square"} or join not in {"miter", "round", "bevel"}:
            raise ValueError(f"Invalid path cap or join: {name}")
        fill_type = path.get(DRAWABLE_NS + "fillType", "nonZero")
        if fill_type not in {"nonZero", "evenOdd"}:
            raise ValueError(f"Invalid fill rule: {name}")
        return (f'<path d="{escape(path[DRAWABLE_NS + "pathData"])}" '
                f'fill="{fill}" fill-opacity="{fill_alpha:g}" fill-rule="{fill_type.lower()}" '
                f'stroke="{stroke}" stroke-width="{stroke_width:g}" stroke-opacity="{stroke_alpha:g}" '
                f'stroke-linecap="{cap}" stroke-linejoin="{join}"/>')
    paths = "".join(render_child(child) for child in vector)
    return f'<svg viewBox="0 0 {width:g} {height:g}" aria-hidden="true">{paths}</svg>'


def page(language, prefix, path, title, body, *, canonical_page=True, public=False):
    other = "en" if language == "ru" else "ru"
    other_path = f"/en{path.rstrip('/')}/" if other == "en" else path.removeprefix("/en")
    metadata = (
        f'<link rel="canonical" href="{SITE}{path}">\n'
        f'<link rel="alternate" hreflang="{other}" href="{SITE}{other_path}">\n'
        if canonical_page else ""
    )
    copy = COPY[language]
    languages = []
    for code, name in (("en", "English"), ("ru", "Русский")):
        target = (path if code == language else other_path).strip("/") + "/"
        selected = ' aria-current="page"' if code == language else ""
        languages.append(f'<a href="{prefix}{target}" hreflang="{code}" lang="{code}" '
                         f'aria-label="{name}"{selected} data-catalog-link>{code.upper()}</a>')
    theme_label = copy["theme"]
    robots = "" if public and canonical_page else '<meta name="robots" content="noindex">\n'
    visit = ' data-count-handbook-visit' if public and canonical_page else ""
    return f"""<!doctype html>
<html lang="{language}" translate="no" class="notranslate" data-handbook-build="{ASSET_VERSIONS["handbook.js"]}-{ASSET_VERSIONS["handbook.css"]}"{visit}>
<head>
<meta charset="utf-8">
<meta name="google" content="notranslate">
<meta name="viewport" content="width=device-width, initial-scale=1">
{robots}<title>{escape(title)}</title>
<link rel="icon" href="/{FAVICON}?v={ASSET_VERSIONS[FAVICON]}" sizes="16x16 32x32 48x48" type="image/x-icon">
<link rel="apple-touch-icon" href="/handbook-assets/{APPLE_TOUCH_ICON}?v={ASSET_VERSIONS[APPLE_TOUCH_ICON]}" sizes="180x180">
<script src="{prefix}handbook-assets/handbook-theme.js?v={ASSET_VERSIONS["handbook-theme.js"]}"></script>
{metadata}<link rel="stylesheet" href="{prefix}handbook-assets/handbook.css?v={ASSET_VERSIONS["handbook.css"]}">
<script src="{prefix}handbook-assets/handbook.js?v={ASSET_VERSIONS["handbook.js"]}" defer></script>
</head>
<body>
<header><div class="wrap bar"><a class="brand" href="{APP_HOME[language]}"><img src="{prefix}handbook-assets/app-icon.png" alt="" width="34" height="34"><span>{copy["brand"]}</span></a>
<div class="header-controls"><nav class="language-switch" aria-label="{copy["language"]}">{"".join(languages)}</nav>
<button id="theme" type="button" aria-label="{theme_label}" title="{theme_label}" inert>◐</button></div></div></header>
<main class="wrap">{body}</main>
<footer class="handbook-footer"><div class="wrap footer-inner">
<span>© 2026 {copy["author"]}</span><nav aria-label="{copy["contacts"]}">
<a href="mailto:{FEEDBACK_EMAIL}">{ICONS["footer_mail"]}{copy["contact"]}</a>
<a href="https://t.me/ssotnikov">{ICONS["telegram"]}Telegram</a>
</nav></div></footer>
</body>
</html>
"""


COMPOSE_DIAGRAMS = {
    "handbook_halo_diagram_geometry": (110, """<path d="M67 23a33 33 0 1 0 12 0M237 22h-28v66h66V22h-28" stroke-width="3"/>
<path d="M67 17H79 M237 17H247" opacity=".55"/>
<circle cx="73" cy="88" r="4" fill="currentColor"/><circle cx="242" cy="88" r="4" fill="currentColor"/>
<g stroke="none" fill="currentColor" font-size="11" text-anchor="middle" dominant-baseline="central"><text x="73" y="12">g</text><text x="242" y="12">g</text></g>"""),
    "handbook_halo_diagram_pattern": (110, """<path d="M90.8 55H229.2 M160 5.8V104.2" opacity=".55"/>
<ellipse cx="160" cy="55" rx="54.95" ry="40.7" stroke-width="2"/>"""),
    "handbook_moxon_diagram_geometry": (110, """<path d="M156 29H72v18m92-18h84v18M72 58v33h176V58M160 17V4m-5 5 5-5 5 5" stroke-width="3"/>
<path d="M72 17h176M72 14v6M248 14v6M61 29v62M57 29h8M57 47h8M57 58h8M57 91h8M262 29v62M258 29h8M258 91h8" opacity=".55"/>
<circle cx="160" cy="29" r="4" fill="currentColor"/><g stroke="none" fill="currentColor" font-size="11"><text x="128" y="11">A</text>
<text x="36" y="33">B</text><text x="36" y="54">C</text><text x="36" y="76">D</text><text x="271" y="60">E</text></g>"""),
    "handbook_folded_diagram_geometry": (110, """<path d="M151 73H64a18 18 0 0 1 0-36h192a18 18 0 0 1 0 36h-87" stroke-width="2.5"/>
<path d="M46 25h228M46 21v8m228-8v8M282 37v36m-4-36h8m-8 36h8M151 78l-12 23m30-23 12 23" opacity=".55"/>
<circle cx="151" cy="73" r="3.5" fill="currentColor"/><circle cx="169" cy="73" r="3.5" fill="currentColor"/>
<g stroke="none" fill="currentColor" font-size="10" text-anchor="middle" dominant-baseline="central"><text x="160" y="15">L</text><text x="293" y="55">s</text></g>"""),
    "handbook_discone_diagram_geometry": (120, """<path d="M100 24h120m-60 13-53 49m53-49 53 49m-53-49v48" stroke-width="2.5"/>
<path d="M100 14h120m-120-4v8m120-8v8M107 98h106m-106-4v8m106-8v8M174 24v13m-3-13h6m-6 13h6M146 51a21 21 0 0 0 28 0" opacity=".55"/>
<circle cx="160" cy="31" r="3" fill="currentColor"/>
<g stroke="none" fill="currentColor" font-size="10" text-anchor="middle" dominant-baseline="central"><text x="160" y="8">d</text>
<text x="160" y="108">D</text><text x="185" y="32">g</text><text x="202" y="58">L</text><text x="173" y="65">α</text></g>"""),
    "handbook_discone_diagram_pattern": (115, """<path d="M42 50h96M90 6v88M178 50h114m-57-44v88" opacity=".55"/>
<circle cx="90" cy="50" r="36" fill="currentColor" fill-opacity=".16" stroke-width="2"/>
<path d="M235 50C211 21 185 28 185 50s26 29 50 0c24-29 50-22 50 0s-26 29-50 0Z" fill="currentColor" fill-opacity=".16" stroke-width="2"/>
<g stroke="none" fill="currentColor" font-size="10" text-anchor="middle"><text x="90" y="106">H</text><text x="235" y="106">E</text></g>"""),
    "handbook_cantenna_diagram_geometry": (120, """<path d="M238 29H70v52h168M118 94V61M258 57h34m-7-5 7 5-7 5" stroke-width="2.5"/>
<path d="M70 94h48M70 90v8m48-8v8M70 20h168m-168-4v8m168-8v8M249 29v52m-4-52h8m-8 52h8" opacity=".55"/>
<circle cx="118" cy="81" r="4" fill="currentColor"/>
<g stroke="none" fill="currentColor" font-size="10" text-anchor="middle" dominant-baseline="central"><text x="154" y="7">L</text>
<text x="265" y="35">D</text><text x="94" y="99">s</text><text x="128" y="66">p</text></g>"""),
    "handbook_cantenna_diagram_pattern": (110, """<path d="M52 55h222M124 8v94" opacity=".55"/>
<path d="M90 43h32m-32 24h32m-32-24v24" stroke-width="2.5"/>
<path d="M123 55C158 19 220 11 255 55C220 99 158 91 123 55Z" fill="currentColor" fill-opacity=".16" stroke-width="2"/>"""),
    "handbook_g5rv_diagram_wire": (112, """<path d="M30 44h124m12 0h124m-136 0v47m12-47v47" stroke-width="2.5"/>
<path d="M30 25h124m12 0h124M30 20v10m124-10v10m12-10v10m124-10v10M148 58h24m-24 13h24m-24 13h24M150 91h20v13h-20z" opacity=".55"/>
<circle cx="154" cy="44" r="3" fill="currentColor"/><circle cx="166" cy="44" r="3" fill="currentColor"/>
<g stroke="none" fill="currentColor" font-size="10" text-anchor="middle" dominant-baseline="central"><text x="92" y="13">L/2</text><text x="228" y="13">L/2</text></g>"""),
    "handbook_g5rv_diagram_matching_line": (112, """<path d="M112 14v57m20-57v57m-10 24c0 9 20 9 47 9h55" stroke-width="2.5"/>
<path d="M105 25h34m-34 16h34m-34 16h34M155 14v57m-4-57h8m-8 57h8M106 71h32v24h-32z" opacity=".55"/>
<circle cx="112" cy="71" r="3" fill="currentColor"/><circle cx="132" cy="71" r="3" fill="currentColor"/>
<g stroke="none" fill="currentColor" font-size="10" text-anchor="middle" dominant-baseline="central"><text x="169" y="42">ℓ</text><text x="122" y="83">1:1</text></g>"""),
    "handbook_g5rv_diagram_current": (112, """<path d="M30 73c19-34 62-34 86 0 25 34 61 34 88 0 22-34 63-34 86 0" stroke-width="2.5"/>
<path d="M30 73h124m12 0h124m-136 0v23m12-23v23" opacity=".55"/>
<circle cx="154" cy="73" r="3" fill="currentColor"/><circle cx="166" cy="73" r="3" fill="currentColor"/>"""),
    "handbook_jpole_diagram_geometry": (110, """<path d="M145 11V99H175V69.7" stroke-width="3"/>
<circle cx="145" cy="85.8" r="4" fill="currentColor"/><circle cx="175" cy="85.8" r="4" fill="currentColor"/>"""),
    "handbook_slim_jim_diagram_geometry": (110, """<path d="M175 64.9V11H145V99H175V75.9" stroke-width="3"/>
<circle cx="145" cy="86.9" r="4" fill="currentColor"/><circle cx="175" cy="86.9" r="4" fill="currentColor"/>"""),
    "handbook_quad_diagram_geometry": (110, """<path d="M155 92.4H122.6V17.6H197.4V92.4H165" stroke-width="3"/>
<path d="M160 92.4V108" opacity=".55"/><circle cx="160" cy="92.4" r="3" fill="currentColor"/>"""),
    "handbook_delta_diagram_bottom": (110, """<path d="M155 93.1H116L160 16.9L204 93.1H165" stroke-width="3"/>
<path d="M160 93.1V108" opacity=".55"/><circle cx="160" cy="93.1" r="3" fill="currentColor"/>"""),
    "handbook_delta_diagram_side": (110, """<path d="M129.5 69.7L160 16.9 204 93.1H116L124.5 78.4" stroke-width="3"/>
<path d="M127 74.1L109 90.1" opacity=".55"/><circle cx="127" cy="74.1" r="3" fill="currentColor"/>"""),
    "handbook_hb9cv_diagram_geometry": (110, """<path d="M160 24.9V95" opacity=".55"/>
<path d="M62.1 31.9H257.9 M44.8 88H275.2" stroke-width="3"/>
<path d="M127.7 31.9V38.9H153L167 81H192.3V88 M160 19.8V6.6M156 10.6L160 6.6 164 10.6" stroke-width="2"/>
<circle cx="127.7" cy="31.9" r="3" fill="currentColor"/><circle cx="192.3" cy="88" r="3" fill="currentColor"/>"""),
    "handbook_yagi_diagram_geometry": (110, """<path d="M22.4 55H252.8" opacity=".55"/>
<path d="M57.6 12.1V97.9M220.8 22.396V87.604M160 17.248V50M160 60V92.752" stroke-width="3"/>
<path d="M252.8 55H300.8M294.8 49L300.8 55L294.8 61" stroke-width="2"/>
<circle cx="160" cy="55" r="3" fill="currentColor"/>"""),
    "handbook_diagram_loop_pattern": (128, """<path d="M105 64H215 M160 9V119" opacity=".55"/>
<path d="M120.4 64H199.6" stroke-width="3"/>
<path d="M160 64C120.4 9 199.6 9 160 64C120.4 119 199.6 119 160 64" stroke-width="2"/>"""),
    "handbook_diagram_vertical_pattern": (110, """<path d="M108.1 55H211.9 M160 3.1V106.9" opacity=".55"/>
<circle cx="160" cy="55" r="44" stroke-width="2"/>"""),
    "handbook_diagram_forward_pattern": (110, """<path d="M40 55H280 M160 7.7V102.3" opacity=".55"/>
<path d="M160 55C194.8 7.7 263.2 7.7 274 55C263.2 102.3 194.8 102.3 160 55
C137.2 73 113.2 71.1 103.6 55C113.2 38.9 137.2 37 160 55" stroke-width="2"/>"""),
}
for part, label, replacement in (("wire", ">L/2<", ">L₁/2<"), ("matching_line", ">ℓ<", ">L₂<")):
    height, diagram = COMPOSE_DIAGRAMS[f"handbook_g5rv_diagram_{part}"]
    COMPOSE_DIAGRAMS[f"handbook_zs6bkw_diagram_{part}"] = (height, diagram.replace(label, replacement))


def diagram_figure(key, strings):
    if key == "handbook_halo_diagram_gamma":
        labels = (("halo_strap", 243.2, 17), ("halo_shield", 57.6, 136), ("halo_center", 176, 156.4))
        annotations = "".join(f'<text x="{x}" y="{y}">{escape(strings[label])}</text>' for label, x, y in labels)
        return f"""<svg viewBox="0 0 320 170" aria-hidden="true" fill="none" stroke="currentColor">
<path d="M28.8 40.8H291.2" stroke-width="3" stroke-linecap="round"/>
<path d="M70.4 40.8V120.7 M118.4 137.7V90.1H153.6 M153.6 78.2V102 M166.4 78.2V102 M166.4 90.1H252.8V40.8"
stroke-width="2" stroke-linecap="round"/>
<g stroke="none" fill="currentColor" font-size="12" text-anchor="middle" dominant-baseline="central">
{annotations}<text x="160" y="68">C</text></g></svg>"""
    if key in COMPOSE_DIAGRAMS:
        height, drawing = COMPOSE_DIAGRAMS[key]
        return f'<svg viewBox="0 0 320 {height}" aria-hidden="true" fill="none" stroke="currentColor">{drawing}</svg>'
    if key == "handbook_inverted_diagram_geometry":
        return """<svg viewBox="0 0 320 110" aria-hidden="true" fill="none" stroke="currentColor">
<path d="M78 69V89H242V69 M160 22V98 M183.3 35.5A27 27 0 0 1 136.7 35.5" opacity=".55"/>
<path d="M78 69L160 22 242 69" stroke-width="3"/>
<circle cx="160" cy="22" r="3" fill="currentColor"/>
</svg>"""
    if key == "handbook_inverted_diagram_pattern":
        return """<svg viewBox="0 0 320 110" aria-hidden="true" fill="none" stroke="currentColor">
<path d="M83.2 55H236.8 M160 11V99" opacity=".55"/>
<path d="M121.6 55H198.4 M160 11C213 11 213 44 188.6 55C213 66 213 99 160 99
C107 99 107 66 131.4 55C107 44 107 11 160 11Z" stroke-width="2"/>
</svg>"""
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
    return (f'<button type="button"{icon_class} data-bookmark="{card.group or card.id}" data-add="{label["bookmark"]}" '
            f'data-remove="{label["saved"]}"{marker} inert>{text}</button>')


def catalog_filter(name, strings):
    label = escape(strings[f"handbook_{name}"])
    reset = escape(strings[f"handbook_reset_{name}"])
    default = escape(strings[f"handbook_{FILTER_DEFAULTS[name]}"])
    options = "".join(f'<option value="{value}">{escape(strings[f"handbook_{value}"])}</option>'
                      for value in FILTER_OPTIONS[name])
    return (f'<div class="filter"><label for="filter-{name}">{label}</label><div class="filter-control">'
            f'<select id="filter-{name}" name="{name}"><option value="">{default}</option>{options}</select>'
            f'<button type="button" data-clear="{name}" aria-label="{reset}" title="{reset}" hidden>×</button></div></div>')


def catalog_page(language, strings, base, prefix, summaries, cards, thumbnails, *, public=False):
    copy = COPY[language]
    families = {}
    for index, card in enumerate(cards):
        title = escape(strings[card.group_title or card.title])
        description = escape(strings[card.summary] if card.summary else summaries[card.id][language])
        search_terms = [card.title, card.search, card.group_title, card.variant_search]
        search = escape(" ".join(strings[key] for key in search_terms if key))
        membership = " ".join(key.removeprefix("handbook_") for key in (card.family, *card.secondary_families))
        group_attribute = f' data-variant-group="{card.group}"' if card.group else ""
        if card.group and card.group != card.id:
            group_attribute += " hidden"
        image, width, height = thumbnails[card.id]
        loading = 'fetchpriority="high"' if index == 0 else 'loading="lazy"' if index >= 3 else 'loading="eager"'
        tile = f"""<div class="entry" data-entry="{card.id}"{group_attribute} data-search="{search}" data-family="{membership}" data-band="{' '.join(card.bands)}" data-use="{' '.join(card.uses)}">
<a class="tile" href="{card.id}/" data-catalog-link>
<img src="{prefix}handbook-assets/{image}" width="{width}" height="{height}" alt="" {loading} decoding="async">
<div><h3>{title}</h3><p>{description}</p></div><span aria-hidden="true">→</span></a>
{bookmark_button(card, copy, compact=True)}</div>"""
        families.setdefault(card.family, []).append(tile)
    groups = []
    for family, tiles in families.items():
        count = sum(card.family == family and (card.group is None or card.group == card.id) for card in cards)
        hidden = " hidden" if not count else ""
        groups.append(f'<section id="{family}" class="group" data-catalog-group{hidden}><h2>{escape(strings[family])} (<span data-family-count>{count}</span>)</h2>{"".join(tiles)}</section>')
    title = copy["catalog"]
    bookmarks = escape(strings["handbook_bookmarks"])
    search = escape(strings["handbook_search"])
    empty = escape(strings["handbook_no_results"])
    empty_bookmarks = escape(strings["handbook_bookmarks_empty_hint"])
    nav = "".join(f'<li><a href="#{family}">{escape(strings[family])}</a></li>' for family in families)
    filters = "".join(catalog_filter(name, strings) for name in FILTER_OPTIONS)
    count = sum(card.group is None or card.group == card.id for card in cards)
    body = f"""<div id="catalog" class="catalog-layout" data-found="{copy["found"]}">
<aside class="catalog-sidebar"><nav aria-label="{escape(strings["handbook_family"])}">
<strong>{escape(strings["handbook_family"])}</strong><ul>{nav}</ul></nav></aside>
<div class="catalog-main">
<h1 id="catalog-title" data-catalog-label="{title}" data-bookmarks-label="{bookmarks}">{title}</h1>
<p class="catalog-credit">{ICONS["book"]}<span>{escape(copy["credit"])}</span></p>
<form id="catalog-controls" role="search" inert>
<button id="open-bookmarks" class="action-icon" type="button" data-label="{bookmarks}" data-back="{copy["back"]}">{ICONS["back_to_catalog"]}{ICONS["bookmark_stack"]}<span data-action-label>{bookmarks}</span></button>
<label for="catalog-query">{search}</label>
<div class="catalog-search">{ICONS["search"]}<input type="search" id="catalog-query" name="q" maxlength="64" placeholder="{copy["placeholder"]}">
<button id="clear-catalog-query" type="button" aria-label="{copy["clear_search"]}" hidden>×</button></div>
<button type="button" class="filter-toggle" aria-expanded="false" aria-controls="catalog-filters"><span data-filter-label="{copy["filters"]}">{copy["filters"]}</span>{ICONS["chevron"]}</button>
<div class="filters" id="catalog-filters">{filters}</div>
</form>
<p id="catalog-count" class="catalog-count" role="status">{copy["found"]} {count}</p>
<div id="catalog-empty" hidden><p data-no-results="{empty}" data-no-bookmarks="{empty_bookmarks}">{empty}</p>
<button id="reset-catalog" type="button">{copy["reset"]}</button></div>
{"".join(groups)}
</div></div>"""
    url = f"/{base}"
    return page(language, prefix, url, title, body, public=public)


def scheme_figure(svg, label):
    return (f'<figure class="scheme"><button type="button" class="scheme-view" data-view-scheme '
            f'aria-label="{label}" title="{label}">{svg}'
            f'<span class="scheme-zoom-icon">{ICONS["magnifier"]}</span></button></figure>')


def vee_star_selector(strings, copy):
    def direction(index):
        angle = math.tau * index / 5
        return math.sin(angle), -math.cos(angle)

    def point(ray, distance):
        return 112 + distance * ray[0], 109 + distance * ray[1]

    def line(start, end, width):
        x1, y1 = start
        x2, y2 = end
        return f'<path d="M{x1:.2f} {y1:.2f}L{x2:.2f} {y2:.2f}" stroke="currentColor" stroke-width="{width}"/>'

    def circle(center, radius, width):
        x, y = center
        return f'<circle cx="{x:.2f}" cy="{y:.2f}" r="{radius}" fill="none" stroke="currentColor" stroke-width="{width}"/>'

    def number(center, value):
        x, y = center
        return f'<text x="{x:.2f}" y="{y:.2f}" fill="currentColor">{value}</text>'

    def diagram(first, pair):
        axis = direction(first - 0.5)
        shapes = [line(point(axis, -86), point(axis, 86), 1.6)]
        for end in (axis, (-axis[0], -axis[1])):
            x, y = point(end, 81)
            for side in (-4, 4):
                shapes.append(line(point(end, 88), (x - side * end[1], y + side * end[0]), 1.6))
        groups = [f'<g opacity=".65">{"".join(shapes)}</g>']
        for n in range(1, 6):
            active = n in pair
            ray = direction(n - 1)
            x = 34 + 39 * (n - 1)
            shapes = [line(point(ray, 9), point(ray, 72), 2.4 if active else 1.5),
                      circle(point(ray, 9), 2.6, 1.3), circle(point(ray, 72), 3, 1.3),
                      number(point(ray, 96), n), number((x, 218), n), circle((x, 233), 4, 1.5)]
            if active:
                shapes.append(line((x, 238), (x, 256), 2))
            groups.append(f'<g opacity="{1 if active else 0.63}">{"".join(shapes)}</g>')
        return ('<svg viewBox="0 0 224 264" aria-hidden="true" font-size="12" '
                f'text-anchor="middle" dominant-baseline="central">{"".join(groups)}</svg>')

    buttons, panels, statuses = [], [], []
    for first in range(1, 6):
        second = first % 5 + 1
        pair = first, second
        others = ", ".join(str(n) for n in range(1, 6) if n not in pair)
        message = strings["handbook_horizontal_vee_star_state"]
        message = escape(message.replace("%1$d", str(first)).replace("%2$d", str(second)).replace("%3$s", others))
        visible = "" if first == 1 else " hidden"
        pressed = "true" if first == 1 else "false"
        buttons.append(f'<button type="button" class="button" data-vee-pair aria-pressed="{pressed}">{first}–{second}</button>')
        figure = scheme_figure(diagram(first, pair), copy["enlarge_scheme"])
        panels.append(f'<div data-vee-diagram{visible}>{figure}</div>')
        statuses.append(f'<span data-vee-status{visible}>{message}</span>')
    description = escape(strings["handbook_horizontal_vee_star_geometry"])
    return (f'<div class="vee-star" data-vee-star>{"".join(panels)}<p>{description}</p>'
            f'<div class="actions" data-vee-controls hidden>{"".join(buttons)}</div>'
            f'<p aria-live="polite">{"".join(statuses)}</p></div>')


def illustration(path, alt, caption=""):
    return (f'<figure class="artwork"><a href="{path}" data-view-image>'
            f'<img src="{path}" alt="{alt}" decoding="async"></a>{caption}</figure>')


def artwork_pair(path, alt, side_path, side_alt, caption, copy):
    buttons = "".join(
        f'<button type="button" data-photo="{key}"><img width="60" height="40" alt="" src="{url}">{copy[key]}</button>'
        for key, url in (("top", path), ("side", side_path))
    )
    return (f'<figure class="artwork gallery"><a href="{path}" data-view-image><img src="{path}" alt="{alt}"></a>'
            f'<a href="{side_path}" data-view-image><img src="{side_path}" alt="{side_alt}"></a>'
            f'<div class="view-options" hidden>{buttons}</div>{caption}</figure>')


def hexbeam_diagrams(language, copy):
    # Schematic coordinates for the five nested arrays, not construction dimensions.
    bands = [(20, 1, 154, 24, 21), (17, .78, 131, 93, 92), (15, .66, 115, 121, 113),
             (12, .56, 101, 139, 131), (10, .49, 90, 150, 152)]
    if language == "ru":
        heading, front, unit = "Схема по диапазонам", "Вперед", "м"
        labels = ("Вибратор", "Рефлектор", "Зазор")
        plan_hint = "Стрелка показывает направление вперед. Пунктиром отмечены два промежутка с изолирующим шнуром."
        side_hint = "Точки на стойке отмечают клеммы вибраторов. Высоты показаны условно."
    else:
        heading, front, unit = "Band diagram", "Front", "m"
        labels = ("Driver", "Reflector", "Gap")
        plan_hint = "The arrow points forward. Dashed lines mark the two gaps bridged by insulating cord."
        side_hint = "Dots on the center post mark driver terminals. Heights are not to scale."

    controls = "".join(f'<button type="button" data-band-choice="{band}">{band} {unit}</button>'
                       for band, *_ in bands)
    angles = "".join(f'<button type="button" data-angle="{key}">{copy[key]}</button>' for key in ("top", "side"))
    frame = "".join(f'<path d="M0 0H107" transform="rotate({turn})"/>' for turn in range(0, 360, 60))
    plan, profile = [], []
    for band, scale, x, y, terminal in bands:
        active = ' class="selected"' if band == 20 else ""
        plan.append(f"""<g data-wire="{band}"{active} transform="scale({scale})">
<path class="driver" d="M-87 -22.5L-50 -86.6 0 0 50 -86.6 87 -22.5"/>
<path class="gap" d="M-87 -22.5L-94 -10.4M87 -22.5L94 -10.4" stroke-dasharray="3 3"/>
<path class="reflector" d="M-94 -10.4L-100 0 -50 86.6 50 86.6 100 0 94 -10.4"/>
</g>""")
        profile.append(f"""<g data-wire="{band}"{active}>
<path d="M{170-x} {y}L170 {terminal} {170+x} {y}"/>
<circle cx="170" cy="{terminal}" r="3" fill="currentColor" stroke="none"/>
<text x="179" y="{terminal-4}" fill="currentColor" stroke="none">{band} {unit}</text>
</g>""")
    svg = ('<svg class="hexbeam" aria-hidden="true" viewBox="0 0 340 210" font-size="16" fill="none" '
           'stroke-width="3" stroke-linecap="round" stroke-linejoin="round" stroke="var(--steel)">')
    top = f"""{svg}<g transform="translate(170 111)">{frame}{"".join(plan)}
<circle r="5" stroke="var(--text)" fill="var(--surface)"/></g>
<path d="M170 58V8m-6 7 6-7 6 7" stroke="var(--accent)" stroke-width="2"/>
<text x="195" y="16" stroke="none" fill="var(--accent)">{front}</text></svg>"""
    side = f"""{svg}<path d="M16 24Q52 182 170 182Q288 182 324 24M170 9V198"/>
<path d="M16 24L170 9 324 24" stroke-dasharray="4 4" stroke-width="1"/>
{"".join(profile)}</svg>"""
    legend = "".join(f'<span class="{key}">{label}</span>'
                     for key, label in zip(("driver", "reflector", "gap"), labels))
    return f"""<section data-hexbeam><h2>{heading}</h2>
<div class="view-options" hidden>{controls}</div><div class="view-options" hidden>{angles}</div>
<div data-diagram="top">{scheme_figure(top, copy["enlarge_scheme"])}
<div class="wire-legend">{legend}</div><p>{plan_hint}</p></div>
<div data-diagram="side">{scheme_figure(side, copy["enlarge_scheme"])}<p>{side_hint}</p></div>
</section>"""


def localized_tables(language):
    directory = RES / ("values" if language == "en" else "values-ru")
    return {element.attrib["name"]: ["".join(item.itertext()).strip() for item in element.findall("item")]
            for path in directory.glob("*.xml") for element in ET.parse(path).getroot().findall("string-array")}


def render_table(keys, tables, label):
    rows = [tables[key] for key in keys]
    if not rows[0] or any(len(row) != len(rows[0]) for row in rows):
        raise ValueError(f"Inconsistent handbook table: {keys[0]}")
    head = "".join(f'<th scope="col">{escape(cell)}</th>' for cell in rows[0])
    body = "".join(f'<tr><th scope="row">{escape(row[0])}</th>'
                   + "".join(f"<td>{escape(cell)}</td>" for cell in row[1:]) + "</tr>" for row in rows[1:])
    return (f'<div class="handbook-table" role="region" aria-label="{label}" tabindex="0">'
            f'<table><thead><tr>{head}</tr></thead><tbody>{body}</tbody></table></div>')


def image_viewer_toolbar(language, gallery=False):
    copy = COPY[language]
    magnifier = ICONS["magnifier"]
    minus = magnifier.replace("M8 5.5v5", "")
    back = ICONS["back_to_catalog"].replace(" data-bookmarks-back", "")
    photo_controls = ""
    if gallery:
        labels = ("Предыдущая иллюстрация", "Следующая иллюстрация") if language == "ru" else (
            "Previous illustration", "Next illustration")
        photo_controls = "".join(
            f'<button type="button" class="viewer-icon" hidden data-switch-photo="{index}" aria-label="{label}" '
            f'title="{label}">{back}</button>' for index, label in enumerate(labels)
        )
    return f"""<div class="viewer-toolbar">{photo_controls}
<button type="button" class="viewer-icon" data-zoom="-0.5" aria-label="{copy["zoom_out"]}" title="{copy["zoom_out"]}" disabled>{minus}</button>
<button type="button" class="viewer-icon" data-zoom="0.5" aria-label="{copy["zoom_in"]}" title="{copy["zoom_in"]}">{magnifier}</button>
<form method="dialog" class="viewer-dismiss"><button type="submit" class="viewer-icon" aria-label="{copy["close"]}" title="{copy["close"]}" autofocus>{back}</button></form>
</div>"""


def render_card(language, strings, card, base, sections, vectors, cards, tables, *, public=False):
    keys = ("illustration_description", "intro", "scenarios", "frequencies", "advantages", "drawbacks", "pages")
    text = {key: strings[f"{card.strings}_{key}"] for key in keys}
    copy = COPY[language]
    card_path = f"{base}{card.id}/"
    card_prefix = "../" * card_path.count("/")
    artwork = f"handbook-assets/{card.id}.webp"
    title = escape(strings[card.title])
    family = escape(strings[card.family])
    alt = escape(text["illustration_description"])
    artwork_caption = f'<figcaption>{escape(strings[card.artwork_caption])}</figcaption>' if card.artwork_caption else ""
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
    def render_blocks(items, heading):
        content = []
        for kind, key in items:
            if kind == "string":
                content.append(f"<p>{escape(strings[key])}</p>")
            elif kind == "subheading":
                content.append(f"<h3>{escape(strings[key])}</h3>")
            elif kind == "caption":
                content.append(f'<p class="family">{escape(strings[key])}</p>')
            elif kind == "subsection":
                title, children = key
                label = escape(strings[title])
                content.append(f"<section><h3>{label}</h3>{render_blocks(children, label)}</section>")
            elif kind in {"drawable", "color_drawable"}:
                content.append(scheme_figure(vectors[kind, key], copy["enlarge_scheme"]))
            elif kind == "section_artwork":
                resource, description = key
                content.append(illustration(f"{card_prefix}handbook-assets/section-{resource}.webp",
                                            escape(strings[description])))
            elif kind == "table":
                content.append(render_table(key, tables, heading))
            elif kind == "id" and key == "handbook_block_vee_star_selector":
                content.append(vee_star_selector(strings, copy))
            elif kind == "id":
                content.append(scheme_figure(diagram_figure(key, strings), copy["enlarge_scheme"]))
            else:
                steps = "".join(f"<li>{escape(strings[step])}</li>" for step in key)
                content.append(f"<ol>{steps}</ol>")
        return "".join(content)

    sections_html = [
        f'<section><h2{heading_id.get(index, "")}>{headings[index - 1]}</h2>'
        f'{render_blocks(items, headings[index - 1])}</section>'
        for index, (_, items) in enumerate(sections, 2)
    ]
    source_links = []
    for key, url in card.sources.items():
        if url is None:
            source_links.append(f'<li>{escape(strings[key])}</li>')
            continue
        parsed = urlsplit(url)
        if parsed.scheme != "https" or not parsed.hostname or parsed.username or parsed.password:
            raise ValueError(f"Invalid handbook source: {url}")
        source_links.append(f'<li><a href="{escape(url)}">{escape(strings[key])}</a></li>')
    app_link = f'<p><a href="{APP_HOME[language]}">{copy["app"]}</a></p>' if card.calculator else ""
    variants = ""
    if card.group:
        links = []
        for variant in cards:
            if variant.group != card.group:
                continue
            current = ' aria-current="page"' if variant == card else ""
            label = escape(strings[variant.variant_label or variant.title])
            links.append(f'<a class="button" href="../{variant.id}/" data-catalog-link{current}>{label}</a>')
        variants = f'<nav class="actions card-variants" aria-label="{copy["variants"]}">{"".join(links)}</nav>'
    reference = text["pages"] if card.id == "hexbeam" else strings["handbook_rothammel"] + " " + text["pages"]
    artwork_html = illustration(card_prefix + artwork, alt, artwork_caption)
    if card.side_artwork:
        side_alt = escape(strings[f"{card.strings}_side_illustration_description"])
        side_path = f"{card_prefix}handbook-assets/{card.id}-side.webp"
        artwork_html = artwork_pair(card_prefix + artwork, alt, side_path, side_alt, artwork_caption, copy)
    detail = f"""<article>
<a class="back" href="../" data-catalog-link data-catalog-back>← {copy["back"]}</a>
<h1>{title}</h1><p class="family">{family}</p>
<div class="actions">
{bookmark_button(card, copy)}
<a class="button action-icon" href="mailto:{FEEDBACK_EMAIL}?subject={subject}">{ICONS["feedback"]}<span>{copy["feedback"]}</span></a>
</div>
{variants}
{artwork_html}
<p class="intro">{escape(text["intro"])}</p>
{hexbeam_diagrams(language, copy) if card.id == "hexbeam" else ""}
{contents}
<section><p>{escape(text["scenarios"])}</p><h2{heading_id.get(1, "")}>{copy["frequencies"]}</h2>
<p>{escape(text["frequencies"])}</p><p>{escape(text["advantages"])}</p><p>{escape(text["drawbacks"])}</p></section>
{"".join(sections_html)}
{app_link}
<section><h2{heading_id.get(len(headings), "")}>{copy["sources"]}</h2><p>{escape(reference)}</p>
<ul class="source-links" role="list">{"".join(source_links)}</ul></section>
<dialog id="image-viewer" aria-label="{alt}">{image_viewer_toolbar(language, bool(card.side_artwork))}
<div class="zoom" tabindex="0"></div></dialog>
</article>"""
    return f"{card_path}index.html", page(
        language, card_prefix, f"/{card_path}", f'{strings[card.title]} · {copy["catalog"]}', detail, public=public
    )


def not_found_page(language, catalog):
    copy = COPY[language]
    title = copy["not_found"]
    body = f"""<article>
<h1>{title}</h1>
<p class="intro artwork">{copy["not_found_hint"]}</p>
<a class="button" href="{catalog}" data-catalog-link>{copy["back_to_catalog"]}</a>
</article>"""
    return page(language, "/", catalog + "not-found/", title, body, canonical_page=False)


def build_thumbnails(artworks):
    images = {}
    sizes = {}
    for antenna, artwork in artworks.items():
        with Image.open(artwork) as image:
            image.thumbnail((360, 240), Image.Resampling.LANCZOS)
            encoded = io.BytesIO()
            image.save(encoded, format="WEBP", quality=78)
            data = encoded.getvalue()
            version = hashlib.sha256(data).hexdigest()[:16]
            name = f"thumb-{antenna}.{version}.webp"
            images[name] = data
            sizes[antenna] = (name, image.width, image.height)
    return images, sizes


def sitemap(pages):
    root = ET.Element("urlset", xmlns="http://www.sitemaps.org/schemas/sitemap/0.9")
    for path in sorted(pages):
        ET.SubElement(ET.SubElement(root, "url"), "loc").text = SITE + path
    ET.indent(root)
    return '<?xml version="1.0" encoding="UTF-8"?>\n' + ET.tostring(root, encoding="unicode") + "\n"


def build(output, *, public=False):
    if output.exists() and (not output.is_dir() or any(output.iterdir())):
        raise ValueError("Use a new or empty output directory")
    cards = read_cards()
    summaries = json.loads((WEB / "catalog-summaries.json").read_text(encoding="utf-8"))
    if not isinstance(summaries, dict) or set(summaries) != {card.id for card in cards if not card.summary} or any(
        not isinstance(translations, dict) or set(translations) != set(COPY)
        or any(not isinstance(text, str) or not text.strip() for text in translations.values())
        for translations in summaries.values()
    ):
        raise ValueError("Expected a localized catalog summary for every card")
    sections = {card.id: read_sections(card.sections) for card in cards}
    artworks = {card.id: RES / "drawable-nodpi" / card.artwork for card in cards}
    thumbnails, thumbnail_sizes = build_thumbnails(artworks)
    vector_resources = {(kind, key) for body in sections.values() for kind, key in walk_blocks(body)
                        if kind in {"drawable", "color_drawable"}}
    vectors = {(kind, key): render_svg(key, theme_tint=kind == "drawable") for kind, key in vector_resources}
    files = {}
    for language in COPY:
        strings = read_strings(language)
        tables = localized_tables(language)
        base = "handbook/" if language == "ru" else "en/handbook/"
        files[f"{base}index.html"] = catalog_page(
            language, strings, base, "../" * base.count("/"), summaries, cards, thumbnail_sizes, public=public
        )
        files[f"{base}404.html"] = not_found_page(language, f"/{base}")
        for card in cards:
            name, content = render_card(
                language, strings, card, base, sections[card.id], vectors, cards, tables, public=public
            )
            files[name] = content
    if public:
        pages = ["/" + name.removesuffix("index.html") for name in files if name.endswith("/index.html")]
        files["sitemap.xml"] = sitemap(["/", "/ru/", "/privacy/", *pages])
    digest = hashlib.sha256()
    for filename, content in sorted(files.items()):
        digest.update(filename.encode())
        digest.update(content.encode())
    section_artworks = {f"section-{key[0]}": RES / "drawable-nodpi" / f"{key[0]}.webp"
                        for body in sections.values() for kind, key in walk_blocks(body)
                        if kind == "section_artwork"}
    section_artworks.update({f"{card.id}-side": RES / "drawable-nodpi" / card.side_artwork
                             for card in cards if card.side_artwork})
    for artwork in (artworks | section_artworks).values():
        digest.update(artwork.read_bytes())
    for filename in (*ASSETS, FAVICON):
        digest.update((WEB / filename).read_bytes())
    checkout = subprocess.run(["git", "rev-parse", "HEAD"], cwd=ROOT, capture_output=True, text=True, check=True).stdout.strip()
    status = subprocess.run(["git", "status", "--porcelain"], cwd=ROOT, capture_output=True, text=True, check=True).stdout
    files["handbook-assets/catalog.json"] = json.dumps({
        "schemaVersion": 1, "sourceCommit": checkout, "sourceDirty": bool(status.strip()), "contentSha256": digest.hexdigest(),
        "cardCount": len(cards), "ids": list(artworks), "languages": list(COPY),
    }, indent=2) + "\n"
    for filename, content in files.items():
        destination = output / filename
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_text(content, encoding="utf-8", newline="\n")
    for filename in ASSETS:
        shutil.copyfile(WEB / filename, output / "handbook-assets" / filename)
    for filename, image in thumbnails.items():
        (output / "handbook-assets" / filename).write_bytes(image)
    shutil.copyfile(WEB / FAVICON, output / FAVICON)
    for antenna, artwork in (artworks | section_artworks).items():
        shutil.copyfile(artwork, output / "handbook-assets" / f"{antenna}.webp")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", required=True, type=Path)
    parser.add_argument("--public", action="store_true", help="Allow indexing and include the production sitemap")
    args = parser.parse_args()
    try:
        build(args.output, public=args.public)
    except (OSError, KeyError, ValueError, ET.ParseError) as error:
        parser.exit(1, f"{error}\n")
