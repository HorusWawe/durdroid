# Троянский конь

A deliberately theatrical Android screen-glitch demonstration.

## What it does
- Opens a fullscreen simulated system-error screen.
- Each tap changes the visual glitch pattern and increments a counter.
- Uses only a local custom Android View and Canvas drawing.
- Does not request permissions, persist in the background, modify files, or change system settings.

## Safety and exit
This is a visual simulation, not malware. Android system navigation remains available; use Back or Home to leave the app. The screen may hide navigation bars temporarily in immersive mode, but Android can reveal them with a system gesture.

## Build
- Android Studio with JDK 17
- Android SDK 35
- Gradle / Android Gradle Plugin 8.7.3

Open the project in Android Studio and run the `:app` configuration.
