# FlipClock

[中文](./README-zh.md) | English

[![Web Demo](https://img.shields.io/badge/Web-Live%20Demo-f38020?logo=cloudflarepages&logoColor=white)](https://flipclock-wpz.pages.dev/)
[![Android](https://img.shields.io/badge/Android-Jetpack%20Compose-3ddc84?logo=android&logoColor=white)](https://github.com/absswds/FlipClock/releases)
[![Release](https://img.shields.io/github/v/release/absswds/FlipClock?display_name=tag)](https://github.com/absswds/FlipClock/releases)
[![Tests](https://img.shields.io/badge/Tests-Vitest%20%2B%20JUnit-4b5563)](https://github.com/absswds/FlipClock/actions)

A calm flip-clock for desk, bedside, and focus. Ships as a React web app and a native Kotlin/Compose Android app — same modes, same themes, local-first persistence.

- [Live Demo](https://flipclock-wpz.pages.dev/)
- [GitHub Releases](https://github.com/absswds/FlipClock/releases)

![FlipClock classic black clock](./docs/assets/flipclock-classic-black.png)

![FlipClock paper desk demo](./docs/assets/flipclock-paper-desk-demo.gif)


## Prerequisites

- **Web**: [Node.js](https://nodejs.org/) ≥ 18
- **Android**: [Android Studio](https://developer.android.com/studio) (or JDK 17 + Gradle)
- **Desktop launcher**: [Go](https://go.dev/) ≥ 1.23

### Android Compatibility

| Requirement | Value |
|---|---|
| minSdk | 26 (Android 8.0 Oreo) |
| Target SDK | 34 (Android 14) |
| Language | Kotlin + Jetpack Compose |

## Quick Start

**Web** — open in your browser in 30 seconds:

```bash
cd web
npm install
npm run dev
```

Then open `http://localhost:5173` — the flip clock is ready.

**Android** — build and install the debug APK:

```bash
gradle :app:assembleDebug
# APK at app/build/outputs/apk/debug/app-debug.apk
```

Or open the project in Android Studio, sync Gradle, and click **Run**.

**Desktop** — single-file Windows launcher:

```bash
cd desktop
build.bat
# flipclock-desktop.exe → copy anywhere
```

## Features

- Full-screen flip clock with realistic mechanical animation (3D rotation, shadows, overshoot)
- 12/24-hour display, optional seconds, AM/PM indicator
- Timer, stopwatch, countdown, and Pomodoro focus modes
- Editable timer — drag the ruler, or tap or swipe the cards to adjust hours, minutes, seconds
- Countdown with preset targets (New Year, Christmas, etc.) and custom entries
- Delete any countdown target (presets or custom) with confirmation
- Three theme presets: Classic Black (default), Paper Desk, Pure Black
- 10 interface languages: 中文, English, 日本語, 한국어, Français, Deutsch, Español, Português, Русский, العربية
- Manual time-zone override for the main clock
- Language-aware default signature
- Completion chime for timer, countdown, and Pomodoro
- On Android, native Material 3 with system features:
  - Timer, focus and stopwatch keep going in the background, with notification controls and an alert when time is up
  - Do Not Disturb while a focus session runs, if you want it (Android 10+)
  - Home screen widgets, a screen saver, a Quick Settings tile, app shortcuts, and themed icons
  - Wallpaper colors as a fourth theme (Android 12+)
  - "Set a timer for five minutes" from the assistant or other apps
- Local persistence: browser localStorage (Web) / DataStore Preferences (Android)

## Development

**Web**

```bash
cd web
npm install
npm run dev        # start dev server
npm run test       # Vitest
npm run build      # production build → web/dist
```

Built with React 19, TypeScript, Vite, and Vitest. Deploys to Cloudflare Pages on every push to the main branch.

**Android**

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

Built with Kotlin and Jetpack Compose (minSdk 26). Open in Android Studio or run Gradle directly. The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

**Desktop Launcher**

```bash
cd desktop
build.bat
```

The Windows desktop launcher embeds the built web app into a single `.exe`. It starts a local `127.0.0.1` server and opens FlipClock in an Edge/Chrome app-style window when available, falling back to the default browser. The generated `.exe` can be copied and run by itself.

## Releases

Push a `v*` tag to trigger the release workflow. Each release publishes:

- `flipclock-web-<tag>.zip`
- `flipclock-android-<tag>.apk`
- `flipclock-desktop-<tag>.exe` — single-file offline desktop launcher for Windows

## Project Structure

```text
.
|-- app/                    Android app source
|-- web/                    React/Vite web app
|-- desktop/                Go launcher — embeds web into a single .exe
|-- docs/assets/            Public README preview assets
|-- licenses/               Licenses of bundled fonts
|-- gradle/                 Gradle version catalog and wrapper metadata
|-- .github/workflows/      Release and deployment automation
|-- README.md               English public overview
`-- README-zh.md            Chinese public overview
```

The digits are set in [Barlow Condensed](https://github.com/jpt/barlow), under the SIL Open Font License ([licenses/barlow-condensed-OFL.txt](./licenses/barlow-condensed-OFL.txt)).
