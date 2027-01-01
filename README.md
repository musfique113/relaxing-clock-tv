# Relaxing Clock TV

An independent Android/Google TV app and screensaver for https://relaxingclock-com.netlify.app/ (website created by mijorus). No website source code or music is bundled. Online clock visuals are loaded from that website; availability and future changes depend on its operator. The local offline clock and Android integration are included as source.

## Controls

- Launch **Relaxing Clock TV** from Apps.
- **OK / Enter / Menu** opens Options.
- **Left / Right** changes clock style. Options also provides the six website styles, 12/24-hour format, accent colours, preview, and reload.
- **Pitch black background** removes the decorative backdrop and uses pure `#000000` in both the website and offline clock. The selection also applies to screensaver mode.
- **Use offline clock** switches immediately to the built-in digital/analog clock. **Reload website** returns to the website.
- **Make default screensaver** selects this app; it preserves the previous selection.
- **Restore previous screensaver** restores the saved selection.
- In the actual screensaver, any normal remote interaction exits. The preview also exits on any key.

The app does not change the TV's idle timeout. The current TV uses 10 minutes.

## Installation

Use Android SDK Platform Tools, pair the TV normally, then:

```sh
adb -s TV_ADDRESS install -r relaxing-clock-tv.apk
adb -s TV_ADDRESS shell pm grant app.relaxingclock.tv android.permission.WRITE_SECURE_SETTINGS
```

The one-time permission enables the in-app default/restore buttons on Google TV devices whose settings hide third-party screensavers. This app uses it only for `screensaver_components` and `screensaver_enabled`. Android restricts this grant to ADB/system installers; an ordinary APK install cannot grant it itself. Without the grant, the app offers system screensaver settings and setup instructions. A reinstall may require granting it again.

To revoke this permission later:

```sh
adb -s TV_ADDRESS shell pm revoke app.relaxingclock.tv android.permission.WRITE_SECURE_SETTINGS
```

To select using ADB directly:

```sh
adb -s TV_ADDRESS shell settings put secure screensaver_components app.relaxingclock.tv/.ClockDreamService
adb -s TV_ADDRESS shell settings put secure screensaver_enabled 1
```

To restore Aerial Views:

```sh
adb -s TV_ADDRESS shell settings put secure screensaver_components com.neilturner.aerialviews/.ui.screensaver.DreamActivity
```

## Design and privacy

Android 8.0+; tested on VISION 4K Google TV with Android 14. Native `DreamService` integration, full-screen WebView, remote-friendly native options, and small periodic screen movement. Movement reduces static image exposure; it cannot guarantee prevention of display wear.

The WebView loads only the supplied HTTPS website and its visual assets. A restrictive content security policy and request filtering block audio/video, Spotify, ad scripts, frames, external navigation and connections. There is no JavaScript-to-native bridge, no login flow, no microphone/location/storage permissions, and no analytics added by this app. Like any website visit, the website and visual asset hosts receive routine network requests. TLS certificate validation is unchanged.

The app uses a local digital/analog fallback if the site cannot load. Online style selections other than Analog use the digital fallback offline. The first online load requires internet; the APK does not redistribute the website's code or assets. The fallback uses the TV's time and timezone.

## Build

Open this project in Android Studio (JDK 17, Android SDK 35), or run `gradle :app:assembleDebug` with Gradle 8.13+ compatible with Android Gradle Plugin 8.11.1.

`build-local.sh` is an alternative dependency-free SDK build using Java 17, aapt2, D8, zipalign and apksigner. Set `ANDROID_SDK_ROOT` and `JAVA_HOME`; it creates a local development signing key outside the distributable source directory, or uses `CLOCK_KEYSTORE` if provided. Preserve that key to sign updates. The delivered APK is signed for personal sideloading, not Play Store publishing.

Website attribution: https://github.com/mijorus/RelaxingClock
