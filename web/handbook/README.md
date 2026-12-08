# AntCalc web handbook pilot

The pilot contains the half-wave dipole, Ground Plane, W3DZZ, Windom and
end-fed Zepp cards in Russian and English. Their ordered sections live in the Android resource file
[`handbook_shared.xml`](../../app/src/main/res/values/handbook_shared.xml).
The Android screen and the web generator read that same structure. Its text
stays in the standard Android localization resources, and both platforms use
the same artwork. Ground Plane, Windom and end-fed Zepp use shared vector
paths. For the half-wave dipole and W3DZZ, the section arrays identify where
to display the drawings. Android renders its existing Compose diagrams, and
the web renderer supplies matching SVGs. Assembly steps added as a list in the
shared resource render as numbered steps on both platforms.

From the repository root, build and serve a fresh local directory:

```sh
python scripts/build_web_handbook.py --output output/handbook-web
python -m http.server 8765 --bind 127.0.0.1 --directory output/handbook-web
```

Open `http://127.0.0.1:8765/handbook/` or
`http://127.0.0.1:8765/en/handbook/`. Search by name or alias and combine the
family, band and purpose filters. The catalog URL records the filters and
the current bookmark view. Bookmarks persist in the current browser profile
and apply to both languages on the same origin. The dependency-free build emits HTML,
shared assets and a manifest with the source checkout, content hash and card
count. It rejects a populated target so the resulting directory cannot contain
stale pages. Pilot pages carry `noindex`.

To check the shared source, edit a localized paragraph or reorder blocks in
the shared section array. Rebuild Android and the website. Both outputs use the
edited content and order. The Android handbook retains the `ground-plane` and
`trap` IDs for bookmarks and the existing calculator links.

The build emits the current bilingual interface. CSS and JavaScript live beside
this file, and their URLs carry a content-based version. Localized UI labels
and page templates live in the generator. Reference content remains in the
shared Android resources.

See the [web handbook specification](antcalc-web-handbook-spec.md) and the
[implementation and publication plan](antcalc-web-handbook-plan.md).
