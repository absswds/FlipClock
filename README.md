<div align="center">

# FlipClock

A calm flip clock for your desk, your bedside, and your focus time.

[Open the web app](https://flipclock-wpz.pages.dev/) &nbsp;|&nbsp; [Download for Android and Windows](https://github.com/absswds/FlipClock/releases/latest) &nbsp;|&nbsp; [中文说明](./README-zh.md)

<img src="./docs/assets/hero.webp" width="100%" alt="The flip clock turning from one second to the next, white digits on black cards">

[![Release](https://img.shields.io/github/v/release/absswds/FlipClock?display_name=tag&color=1b1b1b)](https://github.com/absswds/FlipClock/releases)
![Android 8.0 or later](https://img.shields.io/badge/Android-8.0%2B-1b1b1b?logo=android&logoColor=white)
![10 languages](https://img.shields.io/badge/languages-10-1b1b1b)
[![License](https://img.shields.io/github/license/absswds/FlipClock?color=1b1b1b)](./LICENSE)

</div>

## More than a clock

Every page uses the same flip cards.

<table>
  <tr>
    <td width="25%"><img src="./docs/assets/timer.webp" alt="Timer set to 25 minutes"></td>
    <td width="25%"><img src="./docs/assets/stopwatch.webp" alt="Stopwatch with three laps"></td>
    <td width="25%"><img src="./docs/assets/countdown.webp" alt="Two days left until Christmas"></td>
    <td width="25%"><img src="./docs/assets/focus.webp" alt="A 25 minute focus session"></td>
  </tr>
  <tr>
    <td valign="top"><b>Timer</b><br>Drag the ruler, or tap and swipe the cards.</td>
    <td valign="top"><b>Stopwatch</b><br>Laps are marked on the ruler as you go.</td>
    <td valign="top"><b>Countdown</b><br>Holidays are ready. Add your own dates.</td>
    <td valign="top"><b>Focus</b><br>Pomodoro sessions with short and long breaks.</td>
  </tr>
</table>

You can also:

- switch between 12 and 24 hours, hide the seconds, and pick another time zone
- write your own line under the clock
- use it in 中文, English, 日本語, 한국어, Français, Deutsch, Español, Português, Русский, or العربية

Your settings stay on your device.

## Small and light

- **1.5 MB on Android**: the whole app is smaller than a single photo
- **Under 100 KB on the web**: that is everything the first visit downloads, font included
- **Easy on memory**: 44% less than version 1.1, measured on Android 8
- **Rests when you do**: the clock stops counting while it is off the screen, and alarms wake the phone only when a timer ends
- **No internet access on Android**: the app does not even ask for it, so it cannot send anything about you

## Themes

<table>
  <tr>
    <td width="33%"><img src="./docs/assets/theme-classic-black.webp" alt="White digits on dark grey cards"></td>
    <td width="33%"><img src="./docs/assets/theme-paper-desk.webp" alt="Dark digits on cream cards"></td>
    <td width="33%"><img src="./docs/assets/theme-pure-black.webp" alt="Soft grey digits on almost black cards"></td>
  </tr>
  <tr>
    <td align="center"><b>Classic Black</b></td>
    <td align="center"><b>Paper Desk</b></td>
    <td align="center"><b>Pure Black</b>, for the night</td>
  </tr>
</table>

On Android 12 and later, a fourth theme takes its colors from your wallpaper.

## Made for Android

The Android app is native Material 3, and it works with the rest of your phone:

- **In the background**: the timer, focus, and stopwatch keep going, with controls in the notification and an alert when time is up
- **Do Not Disturb**: turns on while you focus and off when you pause or take a break, if you want it (Android 10+)
- **Home screen**: clock and countdown widgets, app shortcuts, and a themed icon
- **Around the system**: a screen saver and a Quick Settings tile
- **Assistant**: "Set a timer for five minutes" from the assistant or another app

## Get it

- **Web**: open [flipclock-wpz.pages.dev](https://flipclock-wpz.pages.dev/)
- **Android**: download the `.apk` from [Releases](https://github.com/absswds/FlipClock/releases/latest)
- **Windows**: download the `.exe` from [Releases](https://github.com/absswds/FlipClock/releases/latest). It is a single file and works offline

## Build it yourself

**Web**: React 19, TypeScript, and Vite. Needs [Node.js](https://nodejs.org/) 20.19 or later.

```bash
cd web
npm install
npm run dev      # http://localhost:5173
npm run test
npm run build    # web/dist
```

**Android**: Kotlin and Jetpack Compose. Needs JDK 17 and the Android SDK, or [Android Studio](https://developer.android.com/studio).

```bash
sh gradlew :app:testDebugUnitTest
sh gradlew :app:assembleRelease  # app/build/outputs/apk/release/app-release.apk
```

**Windows**: a small [Go](https://go.dev/) 1.23 launcher with the web app inside. It opens in an Edge or Chrome app window, or in your default browser.

```bash
cd desktop
build.bat        # flipclock-desktop.exe
```

<details>
<summary>Project structure and releases</summary>

```text
app/                  Android app
web/                  Web app
desktop/              Windows launcher
docs/assets/          Pictures in this README
licenses/             Licenses of bundled fonts
.github/workflows/    Releases
```

Pushing to the main branch deploys the web app to Cloudflare Pages. Pushing a `v*` tag publishes a release with the web build (`.zip`), the Android app (`.apk`), and the Windows launcher (`.exe`).

</details>

## License

[MIT](./LICENSE). The digits are set in [Barlow Condensed](https://github.com/jpt/barlow), under the [SIL Open Font License](./licenses/barlow-condensed-OFL.txt).
