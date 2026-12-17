# Vesta (ex-Lumen) — notes for Claude Code

Smart-home app for Home Assistant (lights, Sonos, TVs, cameras, Share-home QR).
- **The whole UI is one file: `web/lumen.html`** (HTML + CSS + JS, QR libs inlined). Theme = CSS variables at the top.
- Android: WebView shell in `app/` (`MainActivity.java`, JS bridge `VestaNative`: openApp, openCast, getSecret/setSecret, notify, keepAwake, immersive, buzz). It bundles `web/lumen.html` as an asset.
- iPhone: the same file is served by Home Assistant at `http://192.168.1.104/local/vesta.html` (copy lives in HA `/homeassistant/www/`). It self-checks `const VESTA_V` and reloads when newer.
- Releases: bump `VESTA_V` in `web/lumen.html`, `versionCode`/`versionName` in `app/build.gradle.kts`, and `.github/release-notes.md`; push to GitHub and Actions builds the APK (Obtainium installs it). Current: 1.29.0.
- Local check: open `web/lumen.html` in a browser (Demo mode works without HA). Playwright is handy for screenshots at 360x780.

## Reskin checklist
1. Change variables/themes at the top of `web/lumen.html` first; avoid hard-coded colors.
2. Shared components: `.sheet`, `.seg`, `.mbtn`, `.ghost`, `.primary`, `.spk` (speaker card), `.light` tiles, `.bnav`.
3. TV remote uses `#tvSh` with `.pad`, `.rcRow`, `.rcAct`; camera page uses `.sheet.camPage`.
4. Keep the toast above the nav (`--navh`) and the sheet scroll lock (`html.sheetOpen`).
