# Changelog

## 1.0.0

First packaged release for Android TV and Google TV.

### Features

- Launcher app and native Android screensaver service.
- Six online clock styles: Classic, Focused, Analog, Metropolis, Galaxy, and Pixel.
- Remote-friendly Options, 12/24-hour time, five accent colours, and pitch black backgrounds.
- Default screensaver selection, restore previous selection, and full-screen preview.
- Automatic local digital/analog fallback when the website cannot load.
- Gentle periodic movement and a visual-only WebView with restricted network requests.

### Fixes and refinements

- Removed the manual Use offline clock menu option.
- Corrected reserved-picker offsets in Analog, Metropolis, Galaxy, and Pixel and normalised the TV clock viewport.
- Added setup instructions, actual TV screenshots, build documentation, and release downloads.

### Compatibility

- Android 8.0/API 26 or newer; compile/target SDK 35.
- Version name 1.0.0, version code 2.
- On-device checks use a VISION 4K Google TV with Android 14.
- In-app default/restore buttons require an optional one-time ADB permission grant on TVs that hide their screensaver picker.
