# iTama compatibility and release checks

## Build configuration

- Minimum SDK: 29 (Android 10)
- Compile SDK: 34
- Target SDK: 34
- Java source/target: 17
- Application ID: `com.tama.itama`

## Changes in 1.2.0

- Replaced broad file-list access with Android Storage Access Framework document selection.
- Added Android 14+ partial-photo access handling.
- Added URI read/write grants and pending-media finalization for external camera capture.
- Changed music playback to asynchronous preparation and added safer player cleanup.
- Removed broad `QUERY_ALL_PACKAGES`; launcher app discovery is declared through `<queries>`.
- Added runtime camera permission handling for the flashlight and selects a camera that actually has a flash.
- Avoided building the launcher view twice during the initial Activity lifecycle.
- Corrected the in-app update check version to `v1.2.0`.

## Required device test matrix

These checks must be run on real devices or emulators before calling the release stable:

- [ ] Android 10 (API 29): set iTama as default Home; open apps; choose wallpaper; browse a document; open photos and music.
- [ ] Android 11–12 (API 30–32): repeat launcher and storage checks; verify permission denial/re-grant behavior.
- [ ] Android 13 (API 33): grant/revoke photo and audio permissions; verify media lists.
- [ ] Android 14 (API 34): test full photo access and selected-photo access separately.
- [ ] Android 15–16: verify launcher startup, edge layout, app discovery, notifications, and system settings shortcuts.
- [ ] Test flashlight on a device with flash and on a device without flash.
- [ ] Test camera capture with at least two different camera applications.
- [ ] Test music playback, pause/resume, next/previous, and completion.
- [ ] Test reboot, default-launcher selection, returning from Settings, and low-memory recovery.
- [ ] Check logcat for crashes, permission exceptions, and leaked Activity/MediaPlayer instances.

## Known platform boundaries

- iTama is an Android launcher, not iOS. It cannot replace Android firmware, the vendor System UI, or privileged lock-screen/system components on ordinary non-rooted devices.
- Wi-Fi, Bluetooth, airplane mode, mobile data, rotation, and some other protected settings open Android's own settings screens where Android does not permit a third-party launcher to toggle them directly.
- SMS inbox access is subject to Android restricted-permission behavior and Google Play policy. A full SMS replacement requires the platform's default-SMS role and its required components.
- Device-specific behavior still depends on the manufacturer, Android build, and available hardware.

## Verification status

The manifest XML and source-level structural checks were run during preparation. A complete Android Gradle build and physical-device test have **not** been run in this environment because the Android SDK and Gradle executable are unavailable here. GitHub Actions must complete successfully, followed by the device test matrix above, before this version is considered verified.
