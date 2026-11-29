**Vesta 1.14.0 — faster, safer cameras**

- **Instant live view:** cameras now play over WebRTC through Home Assistant, about half a second behind real time instead of the old laggy picture. Falls back to the old view automatically if needed.
- **Camera sound:** turn the camera's microphone audio on or off in live view.
- **Lighter tiles:** the Security grid uses the camera's small 360p stream for its pictures, and the Yi Dome's two streams show as one camera.
- **Faster syncing:** opening the app syncs in one round trip instead of three, and camera details are remembered between launches.
- **Token locked down:** your Home Assistant token is now encrypted with Android's hardware key store instead of being saved as plain text.

Includes 1.13.0: the Security tab.
