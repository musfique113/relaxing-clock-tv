# Relaxing Clock TV

A full-screen clock and screensaver for Android TV and Google TV, built around the visuals from [Relaxing Clock](https://relaxingclock-com.netlify.app/).

Choose a clock face, set an accent colour, and let it fill your TV. A native menu lets you change styles, enable a pitch black background, and select your screensaver with the remote.

**[Download the APK](https://github.com/musfique113/relaxing-clock-tv/releases/latest)** · **[Release notes](CHANGELOG.md)** · **[Installation](#installation)** · **[Build from source](#build-from-source)**

![Classic clock on Google TV](docs/screenshots/classic.png)

## Features

- **Six clock styles:** Classic, Focused, Analog, Metropolis, Galaxy, and Pixel.
- **Launcher app and system screensaver:** open it from Apps or let Android start it when the TV is idle.
- **Centred TV layouts:** removes the website's unused space for its style picker and adjusts the stacked clock layout.
- **Pitch black mode:** pure `#000000` backgrounds without decorative patterns, in both app and screensaver modes.
- **Personalisation:** 12/24-hour time and five accent colours: Sky blue, Mint, Amber, Lavender, and White.
- **Remote-friendly Options:** no mouse required.
- **Default and restore buttons:** select this screensaver and restore the previous one. Some TVs require a one-time ADB permission grant.
- **Screensaver preview:** try the full-screen display before selecting it.
- **Automatic offline fallback:** an included digital/analog clock appears if the website cannot load. There is no manual offline option.
- **Gentle screen movement:** shifts the display by a few pixels periodically to reduce static image exposure.

## Screenshots

Actual captures from a VISION 4K Google TV running Android 14. The rendered surface on this TV is 1920 × 1080.

| Focused | Analog |
| --- | --- |
| ![Focused](docs/screenshots/focused.png) | ![Analog](docs/screenshots/analog.png) |

| Metropolis | Galaxy |
| --- | --- |
| ![Metropolis](docs/screenshots/metropolis.png) | ![Galaxy](docs/screenshots/galaxy.png) |

| Pixel | Pitch black background |
| --- | --- |
| ![Pixel](docs/screenshots/pixel.png) | ![Pitch black](docs/screenshots/pitch-black.png) |

![Remote-friendly Options menu](docs/screenshots/options.png)

## Requirements

- Android 8.0/API 26 or newer; designed for Android TV and Google TV.
- A working Android System WebView.
- Internet access for the website's clock styles. The automatic fallback uses the TV's local time and timezone.
- Android SDK Platform Tools/ADB on a computer for wireless installation and optional screensaver-selection setup.

The APK has no native libraries and is not restricted to one CPU architecture. It is intended for personal sideloading and is not published on Google Play.

## Installation

Download `relaxing-clock-tv.apk` from the [latest release](https://github.com/musfique113/relaxing-clock-tv/releases/latest).

### Connect your TV

1. Enable Developer options and Wireless debugging on the TV. Keep the computer and TV on the same network.
2. Open **Pair device with pairing code** on the TV. Run this command with that screen's address, then enter the pairing code:

```sh
adb pair TV_IP:PAIRING_PORT
```

3. Return to the main Wireless debugging screen. Connect using its **IP address & port**. The debugging port is usually different from the pairing port:

```sh
adb connect TV_IP:DEBUGGING_PORT
adb devices -l
```

### Install and launch

```sh
adb -s TV_IP:DEBUGGING_PORT install -r relaxing-clock-tv.apk
adb -s TV_IP:DEBUGGING_PORT shell am start -n app.relaxingclock.tv/.ClockActivity
```

You can also open **Relaxing Clock TV** from the TV's Apps list.

### Enable the default/restore buttons

Many Google TV devices hide third-party screensavers from Settings. Enable **Make default screensaver** and **Restore previous screensaver** with this optional, one-time grant:

```sh
adb -s TV_IP:DEBUGGING_PORT shell pm grant app.relaxingclock.tv android.permission.WRITE_SECURE_SETTINGS
```

`WRITE_SECURE_SETTINGS` is a broad Android permission. This app's implementation uses it only for `screensaver_components` and `screensaver_enabled`. An ordinary APK installation cannot grant it. Without the grant, the clock app and preview still work; the default button offers setup instructions and system settings where available. Reinstalling may require granting it again.

In the app, press **OK → Make default screensaver**. The previous selection is saved for **Restore previous screensaver**. The app preserves the TV's existing idle timeout.

To revoke the permission later:

```sh
adb -s TV_IP:DEBUGGING_PORT shell pm revoke app.relaxingclock.tv android.permission.WRITE_SECURE_SETTINGS
```

Revoking disables the selection buttons; it does not change the currently selected screensaver. Restore your previous selection first if desired.

### Select directly with ADB

You can select the screensaver from your computer without granting the app that permission. First record the old selection:

```sh
adb -s TV_IP:DEBUGGING_PORT shell settings get secure screensaver_components
```

Then select and enable the clock:

```sh
adb -s TV_IP:DEBUGGING_PORT shell settings put secure screensaver_components app.relaxingclock.tv/.ClockDreamService
adb -s TV_IP:DEBUGGING_PORT shell settings put secure screensaver_enabled 1
```

Direct ADB selection does not save the old selection in the app. To restore Aerial Views, if that was your previous screensaver:

```sh
adb -s TV_IP:DEBUGGING_PORT shell settings put secure screensaver_components com.neilturner.aerialviews/.ui.screensaver.DreamActivity
```

## Remote controls

| Control | Action |
| --- | --- |
| **OK / Enter / Menu** | Open Options in the launcher app. |
| **Left / Right** | Previous/next clock style. |
| **Back** | Close a dialog or leave the launcher app. |
| **Normal remote input during the screensaver** | Exit the screensaver. |
| **Any key during Preview** | Exit the preview. |

Options includes **Make default screensaver**, **Preview screensaver**, **Clock style**, **Time format**, **Accent colour**, **Pitch black background**, **Restore previous screensaver**, **Reload website**, and **About**.

## How it works

`ClockActivity` provides the launcher app and native controls. `ClockDreamService` implements Android's screensaver lifecycle. Both use `ClockSurface`, a full-screen WebView with request filtering and fallback handling.

The supplied website loads over HTTPS. A small adaptation hides browser-oriented controls, centres the clock faces, and applies the TV preferences. Website source code, fonts, and media are not bundled. Online availability and appearance depend on the independently operated website.

If the website cannot load, the local `offline.html` clock appears automatically. Analog uses the included analog face; other styles use the digital face. **Reload website** retries the online display.

Periodic movement reduces static image exposure but cannot guarantee prevention of screen wear or burn-in.

## Network and permissions

- `INTERNET` and `ACCESS_NETWORK_STATE` support website loading.
- Optional `WRITE_SECURE_SETTINGS` enables the default/restore controls after explicit setup.
- The screensaver service requires `BIND_DREAM_SERVICE`, allowing Android to control binding.
- No microphone, camera, location, or shared-storage access is requested. The app adds no analytics.
- Content security policy and request filtering block audio/video, Spotify, ad scripts, frames, external navigation, and external data connections.
- WebView file/content access is disabled. There is no JavaScript-to-native bridge, and TLS certificate checks are not bypassed.

As with a website visit, the clock website and allowed visual-asset hosts receive routine network requests, including your IP address. This is a visual clock app; music, Spotify login, alarms, and productivity tools are not exposed as TV features.

## Build from source

### SDK build — used for the release

Requires Java 17, Python 3, `zip`, Android SDK Platform 35, and Android SDK Build Tools 36.0.0.

```sh
git clone https://github.com/musfique113/relaxing-clock-tv.git
cd relaxing-clock-tv
export ANDROID_SDK_ROOT="/path/to/Android/sdk"
export JAVA_HOME="/path/to/jdk-17"
./build-local.sh
```

Default output: `../relaxing-clock-tv.apk`. The script compiles Java, builds DEX, packages resources, aligns the APK, and signs/verifies it without downloading Gradle or third-party app dependencies.

For repeatable updates, use a persistent build directory and signing key:

```sh
export CLOCK_BUILD_DIR="$PWD/../clock-build"
export CLOCK_KEYSTORE="$PWD/../clock-development.jks"
export CLOCK_APK_OUTPUT="$PWD/../relaxing-clock-tv.apk"
./build-local.sh
```

The development-key password is `android`; this is a personal/development signing flow. Keep the key private and out of Git. Preserve it to sign compatible updates. An APK signed with your own key cannot update the maintainer-signed download without uninstalling the existing app first.

### Android Studio / Gradle

Open the project in Android Studio, or use installed Gradle 8.13/8.14 with JDK 17:

```sh
gradle :app:assembleDebug
```

Android Gradle Plugin 8.11.1 and SDK 35 are configured. No Gradle wrapper is included. Debug output is under `app/build/outputs/apk/debug/`.

## Source layout

```text
app/src/main/
├── AndroidManifest.xml
├── java/app/relaxingclock/tv/
│   ├── ClockActivity.java       # Launcher, remote controls and settings
│   ├── ClockDreamService.java   # System screensaver
│   └── ClockSurface.java        # WebView, filtering and fallback
├── assets/
│   ├── tv.js                    # TV layout and pitch black adaptation
│   └── offline.html             # Automatic fallback
└── res/                         # Theme, icon, banner and dream metadata
docs/screenshots/                # Actual Google TV captures
build-local.sh                   # SDK-only build and signing
```

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| Default button shows instructions | Grant the optional permission above. |
| ADB cannot connect | Check the current debugging port, pairing state, and local network. |
| Local fallback appears | Check internet and website availability, then choose Reload website. |
| Screensaver does not start | Verify the selected screensaver and the TV's idle/power settings. |
| Website appearance changes | Upstream layout changes may require an app adaptation. |
| APK update reports a signature conflict | Use an update signed with the same key as the installed app. |

## Credits

The original website and online clock designs are by **mijorus**: [Relaxing Clock](https://relaxingclock-com.netlify.app/) · [upstream source](https://github.com/mijorus/RelaxingClock).

This is an independent TV integration, not an official Android release from the website's creator. Original names, designs, and website assets remain attributable to their respective owners.
