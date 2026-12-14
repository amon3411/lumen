**Vesta 1.41.3 — TV Fan lights switch to white again**

- Fixed: the TV Fan bulbs wouldn't switch from colour to white or change warmth. Their local connection (LocalTuya) ignores colour-temperature commands from current Home Assistant, so white and warmth now go through Smart Life, while colour stays local.
- The card now shows the right mode, using whichever connection updated most recently.
