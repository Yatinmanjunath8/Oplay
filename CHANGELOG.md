# Changelog

## v0.1.0-olapple

- Forked from `shihabal3amri/DiPlay` and rebranded to **OLApple** by [Yatinmanjunath8](https://github.com/Yatinmanjunath8).
- Added clean-room `com.olaelectric.vehicleinterface` AIDL integration (`OlaVehicleSource`, `OlaVehicleState`) binding directly to `VehicleParserService` without root.
- Added persistent 52 dp `OlaOverlayBar` above the CarPlay viewport (Speed, Range, Mode, Battery, `←` Back without quitting, `✕` Close with full Wi-Fi Direct teardown).
- Added Park-only **Lock** and **Trunk** buttons (`ICommanderService`), red/blue Trunk open state, and moving `TRUNK` warning badge.
- Added motion-based riding safety: CarPlay touch-lock while moving, `◀`/`▶` indicator telltales, `HI`/`LO` beam telltales, and `STAND`, `CRUISE`, `REGEN`, `HOLD`, `Reverse`, and `Easy Park` badges.
- Replaced CarPlay home button icon with the Ola logo (`ic_car_home.png`) and `"Ola"` label.
- Removed wired USB triggers and UI; added `OlaBluetoothCleanup` to disconnect scooter audio Bluetooth (without touching Vehicle BLE) when locked.
- Enabled `CarBluetoothAudio` by default to prevent 1-second media pause conflicts, and wired handlebar buttons (`IHandleBarCallbacks`) to CarPlay HID media controls.
- Enabled auto-reconnect on app open / Bluetooth connect and tuned default CarPlay UI scale to `115%` (`130%` preset added).
