# AboutDevice Cards

Xposed / LSPosed module that replaces the stock Android `About phone` screen (`com.android.settings`) with a modern card-based layout inspired by realme UI.

Created by **suspect2xx**.

## Screenshots

<p align="center">
  <img src="screenshots/about-phone.png" width="320" alt="About phone" />
  &nbsp;&nbsp;
  <img src="screenshots/config-themes.png" width="320" alt="Theme settings" />
</p>

## Features

- Modern card layout: hero banner, device name tile, segmented storage bar, grouped specs card
- Automatic **Dark / Light** theme following system mode
- Custom banner **background image** picker (stored via `XSharedPreferences`)
- Built-in gradient banner presets (`Emerald`, `Ocean`, `Sunset`, `Amethyst`, `Graphite`)
- Accurate storage calculation via `StorageStatsManager`
- Override any spec field (OS title, version, status, CPU, battery, RAM + swap pill, cameras, screen) or leave blank for real values
- Minimalist 7-tap dial easter egg
- Quick switch back to stock `About phone` screen

## Requirements

- Android 11+ (`minSdk 30`)
- Zygisk + LSPosed / Vector
- Scope: `com.android.settings`

## Installation

1. Install the APK from [Releases](https://github.com/suspect2xx/AboutDeviceCards/releases).
2. Enable **AboutDevice Cards** in LSPosed / Vector and confirm `com.android.settings` is checked.
3. Open **AboutDevice Cards** to customize fields or pick a banner image, then tap **Применить**.

## Build

```bash
gradle assembleRelease
```

Output APK: `app/build/outputs/apk/release/app-release.apk`.

## License

[MIT](LICENSE) — © 2026 suspect2xx
