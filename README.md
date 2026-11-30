# OLApple

**Wireless Apple CarPlay for the Ola S1 Pro Gen 1 head unit.**  
Developed by [**Yatinmanjunath8**](https://github.com/Yatinmanjunath8) · Forked from [shihabal3amri/DiPlay](https://github.com/shihabal3amri/DiPlay).

[Releases (APK)](https://github.com/Yatinmanjunath8/OLApple/releases) · [Changelog](CHANGELOG.md) · [Report an issue](https://github.com/Yatinmanjunath8/OLApple/issues)

![OLApple running CarPlay on Ola S1 Pro Gen 1](docs/screenshots/olapple-carplay.jpg)

## v0.1.0 — Ola S1 Pro Gen 1

Install on the **Ola head unit** (Android 10, 1280×768), not on the iPhone. Download the ready-to-install APK from [Releases](https://github.com/Yatinmanjunath8/OLApple/releases).

### Features

- **Dedicated Top Telemetry Bar (Above CarPlay Viewport):** CarPlay renders strictly below the 52 dp bar so the Phone dialer, Maps, and top controls remain completely unobstructed.
- **Live Vehicle Data (`vehicleparser` AIDL):** Speed, range, drive mode (with **Reverse** / **Easy Park** highlights), and battery SOC + charging status — plus iAP2 EV status (`Iap2VehicleStatus`) for Apple Maps EV routing.
- **Park-Mode Controls:** **Lock** and **Trunk** buttons appear only when parked and stationary; **Trunk** turns red when open and triggers a moving **TRUNK** warning if ridden open.
- **Riding Safety & Telltales:** CarPlay touch locks automatically while moving (`speed > 0` or `motorRpm > 80`); `Back` and `Close` hide while riding and reveal `◀`/`▶` indicators, `HI`/`LO` beam telltales, and `STAND` / `CRUISE` / `REGEN` / `HOLD` badges.
- **Wireless-Only & Clean Teardown:** Wired USB prompts removed; closing (`✕`) or locking the scooter tears down the Wi-Fi Direct group and disconnects the scooter's audio Bluetooth (leaving Vehicle BLE untouched).
- **Audio & Handlebar Controls:** `CarBluetoothAudio` enabled by default to avoid A2DP/CarPlay 1-second pause conflicts; handlebar Play/Pause, Next, Previous, Siri, and Volume routed via `IHandleBarCallbacks` → CarPlay HID.
- **Auto-Reconnect & 7" Scaling:** Auto-connect on open and Bluetooth connect enabled by default; CarPlay UI scaling tuned to `115%` (`130%` preset available in Display settings).

## Build from source

See [docs/BUILD.md](docs/BUILD.md) for SDK/NDK requirements. Source builds exclude runtime MFi credentials (`offline-mfi/identity.pk8` and `offline-mfi/certificate.p7b`); pass `DIPLAY_AUTH_ASSETS_DIR` to `:mobile:assembleStandaloneDebug` for a standalone car-test APK.

## Credits & Licenses

- Forked from [shihabal3amri/DiPlay](https://github.com/shihabal3amri/DiPlay) (GPL-3.0) and [xcertplay](https://github.com/shilapi/xcertplay) (GPL-3.0).
- Home/settings UI follows [DiAuto](https://github.com/shihabal3amri/DiAuto) (AGPL-3.0).
- Ola clean-room `vehicleparser` AIDL interfaces from [ola-dash-sdk](https://github.com/abhi245y/ola-dash-sdk) (GPL-3.0-or-later).
- CarPlay and the CarPlay icon belong to Apple Inc.; no Apple or Ola Electric affiliation is implied.
