# FlipClock

中文 | [English](./README.md)

[![在线体验](https://img.shields.io/badge/Web-在线体验-f38020?logo=cloudflarepages&logoColor=white)](https://flipclock-wpz.pages.dev/)
[![Android](https://img.shields.io/badge/Android-Jetpack%20Compose-3ddc84?logo=android&logoColor=white)](https://github.com/absswds/FlipClock/releases)
[![版本](https://img.shields.io/github/v/release/absswds/FlipClock?display_name=tag)](https://github.com/absswds/FlipClock/releases)
[![测试](https://img.shields.io/badge/Tests-Vitest%20%2B%20JUnit-4b5563)](https://github.com/absswds/FlipClock/actions)

一个安静的翻页时钟，适合桌面、床头和专注场景。同时提供 React 网页版和 Kotlin/Compose 原生 Android 版——相同模式、相同主题、本地优先保存。

- [在线演示](https://flipclock-wpz.pages.dev/)
- [GitHub Releases](https://github.com/absswds/FlipClock/releases)

![FlipClock 经典黑主题](./docs/assets/flipclock-classic-black.png)

![FlipClock 纸面主题动效](./docs/assets/flipclock-paper-desk-demo.gif)


## 前置要求

- **Web**: [Node.js](https://nodejs.org/) ≥ 18
- **Android**: [Android Studio](https://developer.android.com/studio)（或 JDK 17 + Gradle）
- **桌面启动器**: [Go](https://go.dev/) ≥ 1.23

### Android 兼容性

| 项目 | 版本 |
|---|---|
| minSdk | 26（Android 8.0 Oreo） |
| Target SDK | 34（Android 14） |
| 语言 | Kotlin + Jetpack Compose |

## 快速开始

**Web** — 30 秒内在浏览器中运行：

```bash
cd web
npm install
npm run dev
```

打开 `http://localhost:5173` 即可看到翻页时钟。

**Android** — 构建并安装调试版 APK：

```bash
gradle :app:assembleDebug
# APK 位于 app/build/outputs/apk/debug/app-debug.apk
```

或在 Android Studio 中打开项目，同步 Gradle 后点击**运行**。

**桌面启动器** — Windows 单文件启动器：

```bash
cd desktop
build.bat
# flipclock-desktop.exe → 可随意复制运行
```

## 功能

- 全屏翻页时钟，含真实机械翻页动画（3D 旋转、阴影、回弹）
- 12/24 小时制、秒显开关、AM/PM 标识
- 计时器、秒表、倒数日、番茄钟专注模式
- 计时器可拖动刻度尺，也可点击或滑动卡片调整时分秒
- 倒数日内置预设（元旦、圣诞等）并支持自定义添加
- 所有倒数目标均可删除（预设和自定义），带确认弹窗
- 三套主题：经典黑（默认）、Paper Desk、纯黑夜间
- 10 种界面语言：中文、English、日本語、한국어、Français、Deutsch、Español、Português、Русский、العربية
- 支持手动时区切换
- 签名随语言自动切换
- 计时器、倒数日、番茄钟完成时播放提示音
- Android 端采用原生 Material 3，并接入系统功能：
  - 计时器、番茄钟、秒表可在后台继续，通知栏可直接操作，到点提醒
  - 可选：专注时自动开启勿扰（Android 10 及以上）
  - 桌面小组件、屏保、快捷设置开关、长按图标快捷方式、主题图标
  - 第四套主题“跟随壁纸”（Android 12 及以上）
  - 可由语音助手或其他应用设置计时器
- 本地持久化：Web 用 localStorage，Android 用 DataStore

## 开发

**Web**

```bash
cd web
npm install
npm run dev        # 启动开发服务器
npm run test       # Vitest 测试
npm run build      # 生产构建 → web/dist
```

技术栈：React 19 + TypeScript + Vite + Vitest。推送到主分支时自动部署到 Cloudflare Pages。

**Android**

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

技术栈：Kotlin + Jetpack Compose（minSdk 26）。用 Android Studio 打开或直接跑 Gradle 即可。APK 输出路径：`app/build/outputs/apk/debug/app-debug.apk`。

**桌面启动器**

```bash
cd desktop
build.bat
```

Windows 桌面启动器会把构建后的 Web 版嵌进单个 `.exe`。运行后会启动本机 `127.0.0.1` 服务，并优先用 Edge/Chrome 的 app 窗口打开 FlipClock；如果不可用，则回退到默认浏览器。生成后的 `.exe` 可以单独拷贝运行。

## 发布

推送 `v*` 标签触发 Release 工作流，生成：

- `flipclock-web-<tag>.zip`
- `flipclock-android-<tag>.apk`
- `flipclock-desktop-<tag>.exe` — Windows 单文件离线桌面启动器

## 目录结构

```text
.
|-- app/                    Android 应用源码
|-- web/                    React/Vite 网页版
|-- desktop/                Go 启动器 — 把网页打包成单个 exe
|-- docs/assets/            README 预览图等公开素材
|-- licenses/               内置字体的许可
|-- gradle/                 Gradle 版本目录与 wrapper 元数据
|-- .github/workflows/      发布与部署自动化
|-- README.md               英文版公开说明
`-- README-zh.md            中文版公开说明
```

时钟数字使用 [Barlow Condensed](https://github.com/jpt/barlow) 字体，遵循 SIL Open Font License（[licenses/barlow-condensed-OFL.txt](./licenses/barlow-condensed-OFL.txt)）。
