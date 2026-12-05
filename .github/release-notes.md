**Vesta 1.33.1 — Network devices fallback**

- The Network tab now falls back to the router's LuCI lease list, host hints and hostapd client list when the plain DHCP lease file or Wi-Fi list is empty, so devices show up on more OpenWrt setups, including wired devices and ones on other Velop units.
