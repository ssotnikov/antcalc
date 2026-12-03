"""Update AntCalc's static landing pages on the web server."""

import argparse
import os
from pathlib import Path
import re
from tempfile import NamedTemporaryFile


SITE_ROOT = Path("/var/www/antcalc.ssotnikov.pro/current")
SWITCH_HANDLER = b"""

// Keep crawlable links canonical and pass the explicit choice to the locale script.
document.addEventListener('click', (event) => {
    if (event.defaultPrevented || event.button !== 0 || event.altKey ||
        event.ctrlKey || event.metaKey || event.shiftKey) return;

    const link = event.target.closest('a[data-antcalc-language]');
    if (!link) return;

    const locale = link.dataset.antcalcLanguage;
    const path = {en: '/', ru: '/ru/'}[locale];
    if (!path || link.getAttribute('href') !== path) return;

    event.preventDefault();
    window.location.assign(path + '?lang=' + locale);
});
"""


def update_page(source, name):
    for locale, path in ((b"en", b"/"), (b"ru", b"/ru/")):
        old = b'href="' + path + b'?lang=' + locale + b'" hreflang="' + locale + b'"'
        new = (b'href="' + path + b'" hreflang="' + locale +
               b'" data-antcalc-language="' + locale + b'"')
        if source.count(old) == 1 and new not in source:
            source = source.replace(old, new)
        elif source.count(new) != 1 or old in source:
            raise ValueError(f"Unexpected {locale.decode()} link in {name}")

    source, count = re.subn(
        rb'(src="(?:\.\./)?assets/)language\.js(?:\?v=\d+)?(?=")',
        rb'\g<1>language-canonical-links.js', source,
    )
    if count != 1 and (count or source.count(b'assets/language-canonical-links.js"') != 1):
        raise ValueError(f"Unexpected language script reference in {name}")
    return source


def replace(path, data, metadata):
    with NamedTemporaryFile(dir=path.parent, prefix=".language-links-", delete=False) as output:
        temp = Path(output.name)
        try:
            output.write(data)
            output.close()
            temp.chmod(metadata.st_mode & 0o777)
            if hasattr(os, "chown"):
                os.chown(temp, metadata.st_uid, metadata.st_gid)
            temp.replace(path)
        finally:
            temp.unlink(missing_ok=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=SITE_ROOT)
    parser.add_argument("--apply", action="store_true", help="Write changes after validation")
    args = parser.parse_args()
    root = args.root.resolve(strict=True)

    original_script = root / "assets/language.js"
    new_script = root / "assets/language-canonical-links.js"
    script = original_script.read_bytes() + SWITCH_HANDLER
    paths = (new_script, root / "index.html", root / "ru/index.html")
    originals = {}
    for path in paths:
        if path.is_symlink() or (not path.exists() and path != new_script):
            raise ValueError(f"Unexpected target: {path}")
        originals[path] = path.read_bytes() if path.exists() else None

    updates = {new_script: script}
    for page in paths[1:]:
        updates[page] = update_page(originals[page], page.relative_to(root))

    if originals[new_script] not in (None, script):
        raise ValueError(f"Existing script has different content: {new_script}")

    changed = []
    try:
        for path, data in updates.items():
            current = path.read_bytes() if path.exists() else None
            if current != originals[path]:
                raise RuntimeError(f"File changed during preparation: {path}")
            if current == data:
                continue
            if args.apply:
                metadata = (original_script if path == new_script else path).stat()
                replace(path, data, metadata)
                changed.append((path, metadata))
            print(f"{'Updated' if args.apply else 'Would update'} {path.relative_to(root)}")
    except Exception:
        for path, metadata in reversed(changed):
            if originals[path] is None:
                path.unlink()
            else:
                replace(path, originals[path], metadata)
        raise


if __name__ == "__main__":
    main()
