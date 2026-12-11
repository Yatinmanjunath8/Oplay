# OPlay

**Wireless Apple CarPlay for Ola electric scooters.**  
Developed by [**Yatinmanjunath8**](https://github.com/Yatinmanjunath8) · Forked from [shihabal3amri/DiPlay](https://github.com/shihabal3amri/DiPlay).

[Website](https://yatinmanjunath8.github.io/Oplay/) · [Releases (APK)](https://github.com/Yatinmanjunath8/Oplay/releases) · [Changelog](CHANGELOG.md) · [Report an issue](https://github.com/Yatinmanjunath8/Oplay/issues)

![OPlay Parked mode with Liquid Glass telemetry bar](site/assets/carplay.png)

## v0.1.0

Install on the **Ola head unit** (`com.yatinmanjunath.display`, Android 10, 1280×768), not on the iPhone. Download the ready-to-install APK from [Releases](https://github.com/Yatinmanjunath8/Oplay/releases).

### Features

- **Liquid Glass Top Bar & SafeArea:** Transparent 54 dp floating bar over the extended CarPlay wallpaper with Speed, Range, Mode (`Normal`, `Sport`, `Hyper`, `Eco`, `Easy Park`), Battery SOC fill, and Park-only Lock & Trunk pills. CarPlay `SafeArea` keeps Maps and Phone controls unobstructed below.
- **Center-Pinned Layout:** Speed, Range, Mode, and Battery pills stay anchored at the exact horizontal center so they never shift on throttle as riding telltales appear or disappear.
- **Live Vehicle Data (`VehicleParserService`):** Real-time speed, range, drive mode, battery SOC + charging status, and iAP2 EV battery/range (`Iap2VehicleStatus`) for Apple Maps EV routing — without hijacking the dashboard's single HHMIS callback slot.
- **Park-Mode Controls:** **Lock** and **Trunk** buttons appear only when parked and stationary (`ICommanderService`); **Trunk** turns red when open and triggers a moving `TRUNK` warning if ridden open.
- **Riding Safety & Telltales:** CarPlay touch locks automatically while moving (`speed > 0` or `motorRpm > 80`); `Back` and `Close` hide while riding to reveal `◀`/`▶` turn indicators, `HI`/`LO` beam lamps, and `STAND` / `CRUISE` / `REGEN` / `HOLD` badges.
- **Wireless-Only & Auto Bluetooth Disconnect:** Wired USB prompts removed; closing (`✕`) or locking immediately returns to HOME, tears down Wi-Fi Direct, and disconnects Bluetooth automatically.
- **7" Display & Audio Tuning:** `115%` default CarPlay UI scaling (`130%` preset available), `CarBluetoothAudio` enabled by default, auto-reconnect on open, and a generic scooter **Homescreen** icon inside CarPlay.

### Screenshots

| Drive Mode (Center-Locked Telemetry) | Wireless Launcher |
| :---: | :---: |
| ![OPlay Drive mode](site/assets/carplay-drive.png) | ![OPlay launcher](site/assets/home.png) |

## Install & Setup (Wi-Fi Direct Recommended)

1. While parked, download the latest signed APK from [Releases](https://github.com/Yatinmanjunath8/Oplay/releases) and install it on the scooter head unit.
2. Open **OPlay** and grant the requested **Bluetooth**, **Wi-Fi / Location**, and **Microphone** permissions.
3. In **Settings → Connection**, select **Wi-Fi Direct (Recommended)** — no hotspot password or USB cable needed.
4. Keep the scooter's Wi-Fi switch and Bluetooth on, pair your iPhone with the scooter, and tap **Connect phone** (or enable **Auto-reconnect**).
5. Approve the CarPlay prompt on your iPhone. Keep **115% UI Scale** and **CarBluetoothAudio** enabled for the best 7" experience.

## Build from source

See [docs/BUILD.md](docs/BUILD.md) for SDK/NDK requirements. Source builds exclude runtime MFi credentials (`offline-mfi/identity.pk8` and `offline-mfi/certificate.p7b`); pass `DIPLAY_AUTH_ASSETS_DIR` to `:mobile:assembleStandaloneDebug` for a standalone car-test APK.

## Tested On & Credits

- **Tested on:** Ola S1 Pro Gen 1.
- Forked from [shihabal3amri/DiPlay](https://github.com/shihabal3amri/DiPlay) (GPL-3.0) and [xcertplay](https://github.com/shilapi/xcertplay) (GPL-3.0).
- Home/settings UI follows [DiAuto](https://github.com/shihabal3amri/DiAuto) (AGPL-3.0).
- Top bar and telltale icons credited to [OpenDash](https://github.com/abhijithvijayan/opendash).
- Clean-room `vehicleparser` AIDL interfaces from [ola-dash-sdk](https://github.com/abhi245y/ola-dash-sdk) (GPL-3.0-or-later).
- CarPlay and the CarPlay icon belong to Apple Inc.; no Apple or Ola Electric affiliation is implied.
