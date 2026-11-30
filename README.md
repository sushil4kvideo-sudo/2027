# KRONOS // FLOW STUDIO v2.0

The Android launcher displays the original KRONOS Flow Studio `index.html` supplied in the project reference ZIP.

## UI source

- Original page: `index.html` from `kronos-flow-studio-main.zip`
- Android asset: `app/src/main/assets/www/index.html.gz`
- The original HTML is stored as `index.html.gz` in the APK (44,380 bytes) and is decompressed in memory before the WebView loads it. Its gzip SHA-256 was checked against the source ZIP payload.
- WebView DOM storage is enabled so the page can retain its local study data.
- JSON vault import uses Android's document picker. Blob-based exports are routed to `Downloads/KRONOS/`.

The reference HTML loads Tailwind CSS, Google Fonts, and Font Awesome from their HTTPS CDNs. An internet connection is therefore needed for the exact original utility styling, typefaces, and icon glyphs to load on a fresh install. The page's own inline CSS and JavaScript remain bundled locally.

The previous Jetpack Compose JEE Tracker screens remain in the source tree but are not the launcher screen. The Robolectric test now checks the exact embedded source page and its local-storage key.
