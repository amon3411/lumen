**Vesta 1.42.4 - Light/Dark mode + theme pruning**

- Added `color-scheme: light dark` to all themes for system-wide light/dark mode support.
- Pruned 5 low-rated themes: classic, hub, echo, ocean, forest (contrast/design quality).
- Clay Berry (clay) remains the default main look with `color-scheme: light dark`.
- All 13 remaining themes (system, dark, light, black, glass, aurora, paper, ember, bloom, slate, paperh, bloomh) support light/dark mode.
- Web app theme color and manifest theme colors follow each theme's palette.

**Upgrading from 1.42.3**: On first launch, existing users receive Clay Berry as their default look (`clayMig` migration guard). Other looks remain selectable in Settings.

**Upgrading from older versions**: `clayMig` ensures a one-time migration to Clay Berry; other looks stay available.
