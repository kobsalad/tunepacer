# TunePacer
Android app that dynamically changes Spotify playback speed based on running pace.

## Download The APK
Download the [latest release](https://github.com/kobsalad/tunepacer/releases) as a signed APK.

## Build From Source
1. Clone this repository and open with Android Studio
```bash
git clone https://github.com/kobsalad/tunepacer.git
```
2. Run the default app configuration

## Architecture
#### Main App
- **Language:** Kotlin
- **Framework:** Jetpack Compose
- **Embedded Browser:** GeckoView
#### SpotSpeeder WebExtension
- **Package Manager:** npm
- **Build System:** Vite
- **Notable Library:** realtime-bpm-analyzer

## Modes
#### Free Run
- **Constant Pace:** Scale playback rate by a fixed multiplier
- **Adaptive Pace:** Scale playback rate proportionally with pace
- **Constant Cadence:** Normalize BPM to a fixed value
- **Adaptive Cadence:** BPM follows your cadence

#### Workout
- **Pace:** Each segment corresponds to its own fixed multiplier
- **Cadence:** Each segment corresponds to its own fixed BPM value

## Developer Mode
Tap the Run tab seven times to activate developer mode. Settings will be added to the Free Run and Workout stats screens, enabling simulation of sensor inputs.
