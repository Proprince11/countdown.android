# Countdown Android

A minimal, battery-friendly Android countdown timer built with **Kotlin** and **Jetpack Compose (Material 3)**.

## Features
- **4 Timer Faces** (swipe left/right or tap top pills):
  - **Flip** — Split-flap animated number cards
  - **Ring** — Precision circular progress arc with percentage remaining
  - **Analog** — Sweeping watch dial with digital readout
  - **Night Sky** — Royal-indigo night sky with gently twinkling stars
- **4-Button Minimal Dock**:
  - **Start / Pause / Stop Bell** (long press to **Reset**)
  - **Set Timer** (quick presets `1m–45m` + `+/-` steppers; long press to switch face)
  - **Keep Screen On** toggle
  - **Day / Night Mode** toggle (Dark Mode by default)
- **Battery-Safe Background Alarm**:
  - Uses timestamp math (`SystemClock.elapsedRealtime()`) + Android `AlarmManager`
  - Plays a resonant built-in bell sound and shows a lock-screen **Stop Bell** notification when complete

## How to Get the Compiled APK (GitHub Actions)
1. Open the **Actions** tab in this GitHub repository.
2. Click the latest **Build Android APK** workflow run.
3. Download **Countdown-Android-APK** under **Artifacts** and install `app-debug.apk` on your Android phone.

## Project Map (For Guided Learning)
- `model/TimerModels.kt` — App state, presets, and time formatting
- `theme/Theme.kt` — Dark & Day Material 3 color palettes and typography
- `engine/TimerViewModel.kt` — Battery-safe countdown engine
- `engine/AlarmAudioPlayer.kt` & `AlarmReceiver.kt` — Bell audio & lock-screen notification
- `ui/faces/` — The 4 visual timer faces
- `ui/ControlDock.kt` & `ui/TimePickerSheet.kt` — 4-button dock & time picker
