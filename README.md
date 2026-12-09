# Mimo

Mimo is an offline Android desktop pet. It uses a user-started foreground service and an Android `WindowManager` overlay, so the pet can stay above other apps after overlay access is granted.

## Project status

This repository starts the native implementation with a Compose control screen, a foreground overlay, a default square renderer, persisted customization, a behavior state model, starter unit tests, and GitHub Actions build/release workflows. It has not yet been built on a runner or tested on a physical Android device. Treat the current APK workflow as the first integration gate, not as evidence of device compatibility.

## Architecture

- `model`: appearance-independent pet settings, states, transitions, theme interface, and position math.
- `render`: canvas drawing for `DEFAULT_SQUARE`.
- `storage`: DataStore-backed user settings.
- `service`: foreground service, notification action, and WindowManager lifecycle.
- `ui`: Jetpack Compose control center and permission entry point.

Add a theme by implementing `PetTheme`, providing its palette/assets and renderer, then registering it in the theme catalog. Keep character-specific drawing inside its renderer; the state model stays appearance independent.

## Build and download

No local Android Studio installation is required. Push the repository or open a pull request to run **Android build**. On GitHub, open Actions, select the successful run, and download `mimo-debug-apk`. A manual run is also available from the workflow page. The build installs JDK 17 and Android SDK platform 36 on the runner.

## Install and use

Install the downloaded debug APK on Android 8.0 or newer. Open Mimo, select **Allow overlay**, grant “Display over other apps” in system settings, then return and press **Start Mimo**. Android may also ask for notification permission. Use the persistent notification's Hide action or the control screen's Stop button to stop the service. Drag to move the pet and tap it for a happy expression.

Customization currently stores size, opacity, animation speed, ambient preference, touch preference, edge-snap preference, and behavior mode. Android settings and device behavior can affect overlays, battery restrictions, and notifications. The service starts only from the visible app; it does not auto-start after reboot.

## Release signing

Create a release keystore outside the repository. Add GitHub Actions secrets `ANDROID_KEYSTORE_BASE64` (base64-encoded keystore), `ANDROID_STORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD`. Then run **Android release** against an existing tag. The workflow attaches the APK to that GitHub Release when signing credentials are configured. Never commit the keystore or passwords. Without credentials, the workflow produces an unsigned release APK for testing only; it is not a production-ready signed release.

## Manual Android checklist

- Grant and revoke overlay access, then reopen Mimo.
- Start and stop the service; check the persistent notification action.
- Drag, tap, switch apps, lock/unlock, and rotate the screen.
- Change size and opacity, stop/restart the service, and confirm saved settings.
- Test on Android 8, Android 12+, and Android 14+ devices where available.

## Current limitations

Ambient motion, animation speed, movement intensity, touch/ambient toggles, edge snapping, service status reporting, screen rotation adjustment, and some settings are currently persisted but are not yet fully connected to runtime behavior. No integration tests or real-device tests have been run. These are remaining phases before the prompt's acceptance criteria are met.
