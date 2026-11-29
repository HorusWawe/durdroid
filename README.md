# Троянский конь

**Durdroid** is a theatrical Android display-fault simulator.

## Demo features
- Three visual modes: animated scanlines, color shift, and terminal-style diagnostics.
- Touch-reactive visual glitches and an event counter.
- On-screen MODE, RESET, and EXIT controls.
- No permissions, network access, background service, persistence, or device configuration changes.

## Safety
This is a local visual demo, not a trojan. The EXIT control closes the Activity, and Android system navigation remains available. It does not intercept system-wide input or prevent recovery.

## Build locally
- JDK 17
- Android SDK 35
- Gradle 8.9

Run `gradle --no-daemon :app:assembleDebug`.

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions
Every push to `main` and manual workflow dispatch builds the debug APK. Download the `trojan-horse-debug` artifact from the completed workflow run.
