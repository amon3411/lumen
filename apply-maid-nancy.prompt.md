# Session prompt: apply the "maid nancy" theming to the other apps

You are taking over a task in the repo at `C:\Users\Rohan\Projects\vesta` (GitHub: `amon3411/MiCasa`).

## Context

- The "maid nancy" theme is already fully implemented in `web/lumen.html` (uncommitted; the last commit is `7d994ec`, which is release v1.42.12). Treat `web/lumen.html` as the reference implementation.
- The app's user-facing name is now **MiCasa** (renamed from Vesta / Dwellings). Use "MiCasa" for any visible strings you add; keep the technical identifiers listed under Compatibility constraints unchanged.
- Scope (user confirmed "all of the above"): apply the same theming to
  - `C:\Users\Rohan\Projects\ha-kingleo` (HA custom integration; frontend JS under `custom_components\kingleo\frontend\`)
  - `C:\Users\Rohan\Projects\connect-hub` (add-on repository metadata, `repository.yaml`)
  - `C:\Users\Rohan\Projects\lan-drop` (`server.py`, `static\index.html`)
  - the Android app in this repo (`app\`; it has no `assets` dir, so no embedded web assets to port)
  - the HA-served copies at `\\192.168.1.104\config\www` (`vesta.html`, `lumen.html`, `lumen.webmanifest`, icons) — verify reachability; they mirror `web\`.
- The uncommitted work in `web/lumen.html` also includes QR/camera scan fixes (BarcodeDetector guard, jsQR fallback, secure-context camera gating). Do not revert it.

## The maid nancy spec (source of truth: `web/lumen.html`)

### 1. Nancy sprite (canvas `#butlerCanvas` in `#butlerBar`)
- The bar is a fixed element, horizontally centered (`position:fixed;left:50%;transform:translateX(-50%);bottom:calc(var(--navh,100px) + 18px)`), `aria-hidden="true"`, initially `opacity:0` (with `transition:opacity .5s ease,transform .5s ease`); it contains a `canvas#butlerCanvas` (220x84) and a small label div (initial text "Nancy is tidying up.").
- States: `idle`, `wave`, `sweep`, `water`, `carry`, `celebrate` (`calm` is a line kind only).
- Behaviors:
  - `idle`: gentle bob (y offset −1 on alternating animation steps); chore counter cycles props (every 180 frames: chore%3 → 0=sweep/broom, 1=water/watering, 2=carry/cempasúchil bundle).
  - `wave`: waving arm; bob.
  - `sweep`/`water`/`carry`: side-to-side walking (x advances by dir*1.2 within bounds 24..170; mirrored via canvas scale(−1,1) only for these three states, not idle), with the matching prop (broom / watering / carrying cempasúchil bundle).
  - `celebrate`: both arms up, jump (y offset −4 on alternating steps), sparkles; label `fiesta!`.
- Label under the sprite per state: sweeping / watering marigolds / carrying cempasúchil (idle cycles these three by chore%3) / hola! / ¡fiesta!; `tidying up` is the fallback.
- `window.__butler` API: `show(ms,msg,state)`, `hide()`, `petals(n)`, `bloom(x,y)`, `pickLine(kind)`, and `setState:(s,m,ms)=>{state=s;show(ms||3000,m||pickLine(s),s)}`. Keep `show`/`hide` working.
- On load: `show(4500, pickLine('greet'), 'wave')`.

### 2. Line bank
- `nancyLines` with kinds: `greet, idle, wave, sweep, water, carry, celebrate, calm`.
- Lines are Spanglish/punny (e.g. greet: "¡Hola! I'm Nancy—let's make this casa shine.", "Casa mode: activado.", "Welcome home—mi casa es su casa."; celebrate includes "¡Luz got this!", "¡Qué glow-up!", etc.).
- `pickLine(kind)`: random from the kind's array (falls back to `celebrate`); never returns the same line twice in a row.

### 3. Papel picado micro-decor
- Static inline SVG: `<div class="papel-picado" aria-hidden="true"><svg viewBox="0 0 720 44" preserveAspectRatio="none" role="presentation">…paths and <g> garlands (Casa Noche palette: #f2a022, #1ba3a3, #e07a5f, #e8a0bf)…</svg></div>`
- CSS: `.papel-picado{margin:2px 0 0;overflow:hidden}`; `.papel-picado svg{display:block;width:100%;height:44px;color:var(--muted)}`; `.papel-picado g>g{transform-origin:9px 0;animation:papelSway 4.8s ease-in-out infinite}`; `g>g:nth-child(2n){animation-duration:5.4s;animation-delay:.2s}`; `g>g:nth-child(3n){animation-duration:4.2s;animation-delay:.4s}`; `@keyframes papelSway{0%,100%{transform:rotate(-2.2deg)}50%{transform:rotate(2.2deg)}}`.

### 4. Transitions
- `@keyframes casaFadeUp{from{opacity:0;transform:translateY(10px) scale(.98)}to{opacity:1;transform:translateY(0) scale(1)}}`, plus `casaPop` and `casaGlow` (also `nancyBob`, `petalFall`, `papelSway`, `marigoldBloom` exist).
- `.light` uses casaFadeUp .35s with staggered nth-child delays (.03s... .15s; nth-child(n+13){animation:none}); `.stat` .3s; `.scene` .28s; `.scene.active` .28s + casaGlow 2.4s infinite; `.bnav button.active i` casaPop .22s.
- Button press: `.tab,.master,.gear,.primary,.item,.roomRow button{transition:transform .12s ease, background-color .18s ease, border-color .18s ease, box-shadow .2s ease, color .18s ease}` and `.primary:active,.master:active,.gear:active,.tab:active{transform:scale(.98)}`.
- `.sheet{transition:transform .24s cubic-bezier(.2,.9,.2,1), opacity .2s ease}`; `.backdrop{transition:opacity .2s ease}`.

### 5. Marigold (cempasúchil) moments
- `petals(n=14)`: spawns `div.casa-petal` (fixed, top:-20px; width = 6+rand*8 px, height = width*0.7; random left 0..100vw; colors from the marigold palette [#f2a022,#f5b149,#ffd36a,#e07a5f,#ffbf69]; animationDuration 2.8+rand*2.2s, delay rand*0.6s, opacity .9), falling via `petalFall` keyframes, removed after 5500ms; early-returns under reduced motion.
- `bloom(x,y)`: spawns `div.casa-bloom` with textContent "✿" at (x,y) (defaults: center = window.innerWidth/2, top = window.innerHeight-140); removed after 1400ms; `marigoldBloom` keyframes scale .4→1.05→1 with opacity 0→1→1; early-returns under reduced motion.
- `window.__casaCelebrate(msg,kind)`: rate-limited to 7000ms (lastCeleb); spawns petals(14) + bloom(center, top-160), sets state `celebrate`, shows it for 2600ms with msg or pickLine(kind||'celebrate').

### 6. prefers-reduced-motion
- Kill animations/transitions for the new rules: `html[data-theme=clay]`-scoped `.light`/`.stat`/`.scene`/`.scene.active`/`.bnav button.active i`, plus `#butlerBar`, `.papel-picado g>g`, `.casa-bloom`; `.casa-petal{display:none}`. `petals`/`bloom` also early-return under reduced motion.

## Compatibility constraints (do not touch)

- `localStorage` key `lumen`; `window.lumenBack`; `window.lumenResync`; `window.vestaShared`; `window.vestaPair`; the `VestaNative` bridge (`window.VestaNative.getSecret/setSecret`); the `vesta://connect` scheme (AndroidManifest `android:scheme="vesta"` host `connect`; MainActivity matches scheme `vesta` host `connect`); icon filenames `lumen-icon-180.png`, `lumen-icon-512.png`; `lumen.webmanifest`.
- Version identifiers: `VESTA_V` in `web/lumen.html`, `versionCode`/`versionName` in `app/build.gradle.kts`, `.github/release-notes.md`, git tags per release.
- Keep `window.__butler.show/hide` working; `window.__butler.setState` was added in the reference — keep it.
- Also preserve the other localStorage keys: `vestaLog`, `vestaWhite`, `vestaCache`, `vestaCamThumbs`, `vestaCamInfo`, `vestaNoise`, `vestaCrySens`, `vestaCamFlip`, `vestaRouter`.
- `joinHome` (manual paste + both scan filters for live and photo decode) must keep accepting `vesta://connect?url=...&token=...` deep links (Connect Hub QR template), alongside the existing `#join=`, `http(s)://`, and `homeassistant://` forms.

## Task

For each target app, port the maid nancy elements above (sprite, line bank, papel picado, transition polish, marigold moments) into that app's code style. Where a target contains the same QR-scan code, also port the scan fixes: guard `BarcodeDetector`, fall back to jsQR per frame (`jsqrLoad`), and in `startScan` block live camera on insecure contexts with a photo-capture fallback toast.

## Rules

- Do not commit, push, tag, or release anything.
- Keep changes minimal and consistent with each app's existing style.

## Verification

- Syntax-check inline scripts (e.g., `node --check`).
- Browser console smoke: no JS errors; Nancy bar shows and cycles states; triggering a scene/master button fires `__casaCelebrate` (petals + bloom, rate-limited 7s); `prefers-reduced-motion` emulation disables animations/petals.
- Compatibility greps: `localStorage.lumen`, `window.lumenBack`, `window.lumenResync`, `window.vestaShared`, `window.vestaPair`, `VestaNative`, `vesta://connect`, icon filenames, `lumen.webmanifest`, `VESTA_V`, versionCode/versionName.
