**Vesta 1.28.0 — Fewer failed light commands**

- When a bulb's local (LocalTuya) copy doesn't respond, Vesta now sends the same command through its Tuya cloud copy right away, and uses the cloud copy for that bulb for the next 15 minutes. Usage logs showed about 215 of 251 recent commands to the TV Fans failing locally.
- Background polling (lights, Blu-ray status, energy) pauses while the app is in the background, which saves battery and network.

Includes 1.27.x, 1.26.x, 1.25.x, 1.24.x, 1.23.x and 1.22.0.
