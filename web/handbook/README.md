# AntCalc web handbook

The bilingual web catalog combines the original pilot with the constructions
in `migrated-catalog.json`, in Android catalog order. The build manifest reports
the exact card count and IDs. Ordered sections live in the Android resource file
[`handbook_shared.xml`](../../app/src/main/res/values/handbook_shared.xml).
The Android screen and the web generator read that same structure. Its text
stays in the standard Android localization resources, and both platforms use
the same artwork. Section arrays can reference Android vector diagrams in theme
colors or original colors, supplementary artwork, tables, nested examples and
ordered instructions. A drawing ID maps to the native Compose diagram on
Android and its matching SVG on the web. Both platforms provide the five-pair
selector for the horizontal Vee star. The five-band Hexbeam card has two
zoomable illustrations and an independent top/side diagram selector. To check
the card, search for K4KIO, switch both views, and select each of the five
bands. Switching languages keeps those choices. With a photo open, the left
and right arrows switch views at the initial scale and pan when zoomed in.

From the repository root, build and serve a fresh local directory:

```sh
python -m pip install -r scripts/handbook-requirements.txt
python scripts/build_web_handbook.py --output output/handbook-web
python -m http.server 8765 --bind 127.0.0.1 --directory output/handbook-web
```

Open `http://127.0.0.1:8765/handbook/` or
`http://127.0.0.1:8765/en/handbook/`. Search by name or alias and combine the
family, band and purpose filters. The catalog URL records the filters and
the current bookmark view. Bookmarks persist in the current browser profile
and apply to both languages on the same origin. The build uses Pillow to emit
small WebP thumbnails with content hashes in their filenames. The same
thumbnails are used by both languages and the card pages keep the original
artwork. The build also emits HTML, shared assets and a manifest with the source checkout, content hash and card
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

For an indexable release use `--public`. The output includes a root
`sitemap.xml` with both site homepages and all canonical handbook pages.
Serve it as `/sitemap.xml` and advertise that URL in the site's `robots.txt`.
The generated 404 pages and default preview builds retain `noindex`.
Public builds send one aggregate visit event per visible document to the
[statistics collector](../visits/README.md).

For deployment with nginx, include `nginx-404.conf` in the AntCalc HTTPS
server block. It uses the two generated `404.html` files for missing
handbook routes and preserves the HTTP 404 status in each language. Add
`connect-src $antcalc_handbook_connect` to the server's existing
Content-Security-Policy header to allow same-origin language requests on handbook
pages. The snippet compresses handbook HTML and supplies a long cache lifetime
for the fingerprinted thumbnails. Language links also work as direct page links
when JavaScript is unavailable.
