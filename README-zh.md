<div align="center">

# 翻页时钟 FlipClock

一个安静的翻页时钟，放在桌面、床头，或者陪你专注。

[打开网页版](https://flipclock-wpz.pages.dev/) &nbsp;|&nbsp; [下载 Android 和 Windows 版](https://github.com/absswds/FlipClock/releases/latest) &nbsp;|&nbsp; [English](./README.md)

<img src="./docs/assets/hero-zh.webp" width="100%" alt="翻页时钟逐秒翻动，黑色卡片配白色数字">

[![版本](https://img.shields.io/github/v/release/absswds/FlipClock?display_name=tag&label=%E7%89%88%E6%9C%AC&color=1b1b1b)](https://github.com/absswds/FlipClock/releases)
![Android 8.0 及以上](https://img.shields.io/badge/Android-8.0%2B-1b1b1b?logo=android&logoColor=white)
![10 种语言](https://img.shields.io/badge/%E8%AF%AD%E8%A8%80-10%20%E7%A7%8D-1b1b1b)
[![许可证](https://img.shields.io/github/license/absswds/FlipClock?label=%E8%AE%B8%E5%8F%AF%E8%AF%81&color=1b1b1b)](./LICENSE)

</div>

## 不只是时钟

每个页面用的都是同一套翻页卡片。

<table>
  <tr>
    <td width="25%"><img src="./docs/assets/timer-zh.webp" alt="设为 25 分钟的计时器"></td>
    <td width="25%"><img src="./docs/assets/stopwatch-zh.webp" alt="记了三圈的秒表"></td>
    <td width="25%"><img src="./docs/assets/countdown-zh.webp" alt="距离圣诞节还有两天"></td>
    <td width="25%"><img src="./docs/assets/focus-zh.webp" alt="25 分钟的专注"></td>
  </tr>
  <tr>
    <td valign="top"><b>计时</b><br>拖动刻度尺，或者点击、滑动卡片。</td>
    <td valign="top"><b>秒表</b><br>每次计圈都会标在刻度尺上。</td>
    <td valign="top"><b>倒数</b><br>常用节日已备好，也能加自己的日子。</td>
    <td valign="top"><b>专注</b><br>番茄钟，带短休息和长休息。</td>
  </tr>
</table>

还可以：

- 切换 12 / 24 小时制、隐藏秒数、改用其他时区
- 在时钟下面写一句自己的话
- 使用中文、English、日本語、한국어、Français、Deutsch、Español、Português、Русский 或 العربية

所有设置都只保存在你的设备上。

## 小巧省电

- **安卓版只有 1.5 MB**：整个应用比一张照片还小
- **网页版不到 100 KB**：第一次打开要下载的全部内容，连字体都算上
- **省内存**：比 1.1 版少用 44%（在 Android 8 上实测）
- **看不见就休息**：时钟离开屏幕就停止刷新，计时只靠系统闹钟，到点才唤醒手机
- **安卓版不联网**：连联网权限都没有申请，想传数据也传不出去

## 主题

<table>
  <tr>
    <td width="33%"><img src="./docs/assets/theme-classic-black.webp" alt="深灰卡片配白色数字"></td>
    <td width="33%"><img src="./docs/assets/theme-paper-desk.webp" alt="米白卡片配深色数字"></td>
    <td width="33%"><img src="./docs/assets/theme-pure-black.webp" alt="近黑卡片配浅灰数字"></td>
  </tr>
  <tr>
    <td align="center"><b>经典黑</b></td>
    <td align="center"><b>Paper Desk</b></td>
    <td align="center"><b>纯黑夜间</b></td>
  </tr>
</table>

Android 12 及以上还有第四套主题，颜色跟随壁纸。

## 为 Android 而做

Android 版采用原生 Material 3，和手机系统配合得更紧：

- **后台运行**：计时、专注、秒表在后台继续，通知栏可直接操作，到点提醒
- **勿扰模式**：可选：专注时自动开启，暂停或休息时自动退出（Android 10 及以上）
- **桌面**：时钟和倒数小组件、长按图标快捷方式、主题图标
- **系统各处**：屏保和快捷设置开关
- **语音助手**：可由语音助手或其他应用直接设置计时

## 获取

- **网页**：打开 [flipclock-wpz.pages.dev](https://flipclock-wpz.pages.dev/)
- **Android**：在 [Releases](https://github.com/absswds/FlipClock/releases/latest) 下载 `.apk`
- **Windows**：在 [Releases](https://github.com/absswds/FlipClock/releases/latest) 下载 `.exe`，单个文件，离线可用

## 自己构建

**网页**：React 19、TypeScript、Vite，需要 [Node.js](https://nodejs.org/) 20.19 或更高版本。

```bash
cd web
npm install
npm run dev      # http://localhost:5173
npm run test
npm run build    # web/dist
```

**Android**：Kotlin 和 Jetpack Compose，需要 JDK 17 与 Android SDK，或直接用 [Android Studio](https://developer.android.com/studio)。

```bash
sh gradlew :app:testDebugUnitTest
sh gradlew :app:assembleRelease  # app/build/outputs/apk/release/app-release.apk
```

**Windows**：用 [Go](https://go.dev/) 1.23 写的小启动器，网页版打包在里面，优先用 Edge 或 Chrome 的应用窗口打开，否则用默认浏览器。

```bash
cd desktop
build.bat        # flipclock-desktop.exe
```

<details>
<summary>目录结构与发布</summary>

```text
app/                  Android 应用
web/                  网页版
desktop/              Windows 启动器
docs/assets/          本说明里的图片
licenses/             内置字体的许可证
.github/workflows/    发布流程
```

推送到主分支会把网页版部署到 Cloudflare Pages。推送 `v*` 标签会发布新版本，包含网页版（`.zip`）、Android 版（`.apk`）和 Windows 启动器（`.exe`）。

</details>

## 许可证

[MIT](./LICENSE)。时钟数字使用 [Barlow Condensed](https://github.com/jpt/barlow) 字体，遵循 [SIL Open Font License](./licenses/barlow-condensed-OFL.txt)。
