**Vesta 1.41.1 — White light works on Smart Life lamps**

- Fixed: choosing white on lamps like the TV Lamp did nothing. Those lamps appear in Home Assistant twice (LocalTuya and Smart Life cloud), and Vesta used the local one, which has no white mode. White is now sent through the Smart Life connection, which supports it; colour still goes through the local one.
- Because these lamps don't report white mode back, Vesta remembers on your phone that you chose white, so the card doesn't flip back to colour.
