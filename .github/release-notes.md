**MiCasa 1.42.26 - Mic permission prompt**

- **Nancy mic (Android)**: explicitly request microphone permission before recording; fallback mic constraints for devices that reject advanced audio settings.

**MiCasa 1.42.25 - Mic fallback**

- **Nancy mic**: retry microphone capture with plain audio constraints when advanced constraints fail (fixes “Could not start audio source” on some devices).

**MiCasa 1.42.24 - Mic error clarity**

- **Nancy mic**: clearer microphone error when permission is denied (prompts to allow mic / install latest Android app).

**MiCasa 1.42.23 - QR photo upload**

- **Scan/connect QR**: replaced flaky camera scan button with a reliable “Upload QR photo” / QR image picker (works on Android).

**MiCasa 1.42.22 - Scan photo fallback button**

- **Scan a code**: adds a visible “Choose photo” button on the scan screen and keeps photo fallback when live camera is unavailable.

**MiCasa 1.42.21 - Scan button fix**

- **Scan a code**: make scan button resilient (catch camera errors and fall back to photo picker) so it always pops something up.
- **MiCasa links**: accept/emit micasa://connect (legacy esta://connect still accepted).

**MiCasa 1.42.20 - Uniform MiCasa links**

- **Deep link**: MiCasa now uses micasa://connect (Connect Hub QR/deep link) and still accepts legacy esta://connect.
- **Scan fallback**: camera scan falls back to photo picker when live scan is unavailable.
- **Local links**: share links use /local/micasa.html (lumen/vesta copies kept).

**MiCasa 1.42.19 - Scan fallback fix**

- **QR scan**: if live camera scan fails/unavailable in Android WebView, fall back to photo/file picker instead of getting stuck.
- **Join links**: continue to accept micasa/lumen/vesta local links with #join= payload.

**MiCasa 1.42.18 - APK name fix**

- **Release asset**: APK is now published as micasa-<version>.apk (instead of lumen-*.apk).

**MiCasa 1.42.17 - Repo/install links updated**

- **Install/update links**: switched Obtainium and in-app update links from mon3411/lumen to mon3411/MiCasa.

**MiCasa 1.42.16 - MiCasa local URL**

- **Local iPhone/server URL**: share/setup links now use /local/micasa.html (keeps /local/vesta.html and /local/lumen.html working for compatibility).

**MiCasa 1.42.15 - Android camera/link fix**

- **Android QR/camera fix**: added WebView file-chooser handling so QR photo capture/scan fallback works on Android; hardened camera/mic permission grants (including combined requests) and cancel handling.
- **Debug rebuild**: verified with ssembleDebug.

**MiCasa 1.42.14 - Nancy voice + update fix**

- **Talk to Nancy**: mic button in the header lets you talk to Nancy through Home Assistant's local Assist pipeline (Whisper/STT -> conversation -> Piper/TTS), with mic permission support in the Android app.
- **UI polish**: papel picado sway/origin fix and Nancy mic button styling.
- **Release fix**: republish with the full update contents (v1.42.13 build failed).

**MiCasa 1.42.13 - Better color wheel + theme cleanup**

- **Better accent picker**: replaced the tiny color input with a proper hue-ring + saturation/value color wheel (drag to pick), live preview, hex field, and Save-to-slot.
- **Theme cleanup**: removed the 3 weakest theme families from the picker: Clay (paperh, confusing/duplicate), Harbor (slate, bland), and Bridge (odd list/gradient preset). Existing saved settings still apply.
- **MiCasa branding**: user-facing Dwellings/Vesta text renamed to MiCasa; Connect Hub deep-link pairing (esta://connect) accepted.

**Dwellings 1.42.12 - Nancy sprites, papel picado, smoother connect**  - **Nancy sprite states**: casa maid now has idle/wave/sweep/water/carry/celebrate states with Spanglish, punny lines (rate-limited, reduced-motion friendly). - **Papel picado + motion polish**: festive papel picado micro-decor, smoother transitions, and marigold (cempas├║chil) celebration moments. - **Connect fixes**: fixed top link/connect button handler; Join/Scan now accepts plain Home Assistant URLs/QR codes (including HA QR code addon links) in addition to Vesta share links. - **App icon**: Android launcher mipmaps updated to the Casa Noche icon. - Version bump to `1.42.12` (`versionCode=90`). **Dwellings 1.42.11 - Casa Noche theme, Nancy maid, accent picker**  - New **Casa Noche** default theme: warm night-plum palette with marigold/terracotta/teal Latina-inspired accents (light/dark variants), updated app icon to match. - **Nancy** (Latina casa maid) replaces the butler loading animation; themed chores (sweeping, watering marigolds, carrying cempas├║chil) with gentle celebrations. - **Accent color picker**: 6 savable color slots, native color wheel, and hex input (live apply + persisted). - UI polish: subtle Casa Noche animations (respect `prefers-reduced-motion`), warmed surfaces/nav/tabs, manifest/theme-color aligned. - Includes the 1.42.10 boot-crash fix (broken onboarding block removed) so fresh launches work. - Version bump to `1.42.11` (`versionCode=89`).  **Upgrading**: existing users keep saved settings; Casa Noche marigold accent is applied when the old default coral accent was still in use. **Vesta 1.42.4 - Light/Dark mode + theme pruning**  - Added `color-scheme: light dark` to all themes for system-wide light/dark mode support. - Pruned 5 low-rated themes: classic, hub, echo, ocean, forest (contrast/design quality). - Clay Berry (clay) remains the default main look with `color-scheme: light dark`. - All 13 remaining themes (system, dark, light, black, glass, aurora, paper, ember, bloom, slate, paperh, bloomh) support light/dark mode. - Web app theme color and manifest theme colors follow each theme's palette.  **Upgrading from 1.42.3**: On first launch, existing users receive Clay Berry as their default look (`clayMig` migration guard). Other looks remain selectable in Settings.  **Upgrading from older versions**: `clayMig` ensures a one-time migration to Clay Berry; other looks stay available.  **Vesta 1.42.5 - Theme variants (dark/light) + variant toggle**  - Every base theme now has a `Light` and `Dark` variant (27 total themes). - Theme preset buttons show Γû╝ (dark) or Γû▓ (light) indicators; clicking toggles variant. - `S.look.variant` persisted; `clayMig` defaults new users to `clayLight`. - All variants inherit `color-scheme: light dark` from their parent theme.  **Upgrading from 1.42.4**: On first launch, existing users keep their current theme/variant. The variant toggle is available in the preset grid.  **Vesta 1.42.6 - Enhanced bulb adding: manual host + rescan**  - Add light dialog now shows "Found on your network" with brand-discovered devices. - New "Add manually" field: enter a light's IP or hostname (e.g. `192.168.1.50` or `light.local`) to provision it via Home Assistant config flow. - "Scan again" link appears when no devices are found; clicking reveals the manual entry field. - Demo mode add flow unchanged: simulated lights still add via name/room/brand/type form. - Home Assistant config flow integration preserved for real bulb provisioning.  **Dwellings 1.42.9 - Fix touch/click blocking + safe 8-bit Butler**  - Fixed a bug where a full-screen boot overlay could block all touch/click input on mobile/WebView. - Replaced it with a safe, non-blocking 8-bit Butler loading indicator (pointer-events none, auto-dismiss) that runs back and forth doing chores (sweeping, packing boxes, carrying paint). - Version bump to `1.42.9` (`versionCode=87`).  **Upgrading from 1.42.8**: Fixes unresponsive UI caused by the boot splash overlay.  **Dwellings 1.42.8 - Rebranding & 8-bit Butler Splash**  - Renamed app user-facing branding to **Dwellings** (internal compatibility and bridges remain intact). - Added a delightful **8-bit Butler** boot splash and loading animation featuring an animated pixel butler running back and forth performing chores (sweeping, packing boxes, carrying paint). - Version bump to `1.42.8` (`versionCode=86`).  **Upgrading from 1.42.7**: Seamless update with new Dwellings title and boot butler animation.  **Vesta 1.42.7 - App icon cache-busting**  - Added `?v=VESTA_V` query string to `lumen-icon-180.png` links (apple-touch-icon and icon). - Forces browsers to re-download the app icon on each version update. - Icon filenames `lumen-icon-180.png` and `lumen-icon-512.png` remain unchanged (compatibility preserved). - Manifest `lumen.webmanifest` references fixed icon filenames; no edit needed. - To force an icon refresh without waiting for a new release: delete `lumen-icon-180.png` from cache or append `?v=<new_version>` manually.  













