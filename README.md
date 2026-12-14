# <span id="前言">原生 Android Java Demo</span>

![Jobs出品，必属精品](https://picsum.photos/1500/400)

[toc]

---

[**Java**](https://dev.java/) 和 [**Android Views**](https://developer.android.com/develop/ui/views) 实现的 [**Android**](https://developer.android.com/) 功能实验室。目录依据 <u>[**Swift**](https://www.swift.org/)</u> UIKit 盘点，保留 18 个分组、144 个一级项及 25 个二级项。工程可整体复制并单独构建。

首页 Demo 按 Section 整理，每组的实际入口、路由及源文件见[Demo 分组导航](<demos/src/main/java/com/jobs/androidjava/demos/Sections/README.md>)。

## 一、构建和运行 <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

使用 Android SDK Platform 37.2、Build Tools 37.0.0、AGP 9.5.3 和 Gradle Wrapper 9.8.2。构建和导入可使用 [**Android Studio**](https://developer.android.com/studio) Rabbit 2 内置的 JDK 25，CI 同样使用 JDK 25。应用目标为 API 37，最低运行版本为 Android 8.0（API 26），源码编译目标为 JVM 17。 [Android SDK 配置](https://developer.android.com/build)

[SDK 包清单](./gradle/android-sdk-packages.txt)为本工程固定平台和 Build Tools。SDK Manager、Gradle 和 CI 使用同一份清单。

```bash
sdkmanager --channel=0 --install --package_file=gradle/android-sdk-packages.txt
./gradlew :app:assembleDebug :app:lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.jobs.androidjava/.MainActivity
```

Windows 使用 `gradlew.bat`。Wrapper 校验固定的 Gradle 发行包摘要，App 的 `preBuild` 自动运行 `:app:verifyDemoInputs`，检查本地目录、翻译和开屏资源。独立执行 `:app:verifyDemoInputs` 可以仅校验工程输入。

## 二、工程结构与状态 <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

| 目录 | 用途 |
| --- | --- |
| [app](./app/) | 原生 Activity、应用标识及启动资源 |
| [shell](./shell/) | 工程内部库。目录、主题、语言及导航相关状态 |
| [demos](./demos/) | 工程内部库。功能实验页面、存储与网络实现 |
| [jobsui](./jobsui/) | 本地 Android library。`JobsAvatarHistoryView` 和 `JobsAuthCard` 对 Java、Kotlin 宿主开放，头像组件使用 Media3 播放视频 |
| [jobsphotosource](./jobsphotosource/) | 独立本地 Android library。提供相册、照相和取消的底部面板 |
| [jobsmessages](./jobsmessages/) | 独立本地 Android library。提供进阶消息模态、选择、左滑动作和列表／网格 |
| [jobsmediagrid](./jobsmediagrid/) | 独立原生媒体九宫格，支持选择、换位、拖删和只读浏览 |
| [工程脚本](./Scripts/README.md) | 项目级 Skills 与开发工具 |

六个 library 由本工程 Gradle 项目引用。Swift 目录快照和资源随工程提供，使用 Android 工具链和 Gradle 声明的依赖构建。现状、功能差异与核验范围见 [App 骨架资产盘点](<./项目相关报告/Android App 骨架资产盘点.md>)及 [Demo 逐路由对照](<./项目相关报告/Android 路由对照表.md>)。

在目录搜索「下拉头像为轮播图」或「JobsAppDoor」打开示例。点头像打开照片来源面板，下拉切换到图片和视频轮播。宿主通过 `setMedia` 提供能参与轮播的资源，通过 `setPhotoSourceActions` 接入相册和照相回调。认证宿主通过 `JobsAuthCard.Host` 供给账户建议并提交认证，使用 `Feedback` 回传字段错误或成功结果。 [示例宿主](demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java)

「基础功能与导航容器」提供「九宫格」与「朋友圈」。样例复用随包图片、GIF 和开屏片 `welcome_video.mp4`。 [九宫格模块](./jobsmediagrid/) · [示例入口](demos/src/main/java/com/jobs/androidjava/demos/Sections/media-and-navigation/MediaGridLab.java)

在目录打开「消息」后选择普通站内信或进阶系统消息。进阶模态接收 `JobsMessageItem` 和 `JobsMessageAction`，宿主可配置行视图、点击、选择控件和左滑动作。

本仓 [**GitHub Actions**](https://docs.github.com/actions) 在 Ubuntu 24.04 上验证 Wrapper、构建、Lint、APK 标识及可启动 Activity，并归档 APK 和构建证据。 [本仓 Workflow](./.github/workflows/native-android-build.yml)

## 三、<span id="websocket-chat">WebSocket 局域网联调</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

在 Mac 打开 [WebSocket 终端工具](https://github.com/JobsKits/JobsOCBaseConfigDemo/tree/main/tools/%E3%80%90MacOS%E3%80%91websocket_chat.command)，找到本轮显示的 `ws://IPv4:端口`。在 App 中搜索「WebSocket」，打开「WebSocket 双向通信」。地址初始为 `ws://192.168.1.15:8765`，实际地址不同时直接修改。点击「连接」后即可与电脑终端双向发送文本，点击「断开」结束本轮。

Android 17 上首次连接局域网时，按系统提示授予应用局域网权限，再点一次「连接」。Android 官方模拟器连接本机终端可填 `ws://10.0.2.2:8765`。 [局域网权限](https://developer.android.com/privacy-and-security/local-network-permission) [App 实现](demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/LanChatLab.java)

## 四、<span id="automated-inspection">自动巡检</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

在 Android Studio 启动模拟器，或连接已授权 USB 调试的真机。先按上文构建并安装 Debug APK，再确认 `adb devices -l` 显示目标已连接。

在工程根运行下面的命令。只有一个在线目标时可直接选择，多个目标通过 `--device` 指定。运行时确认后启动本工程 App，检查可见界面并保存步骤、截图与结果 JSON。 [巡检脚本与参数](./Scripts/【MacOS】🧪设备巡检.command/README.md)

```bash
./Scripts/【MacOS】🧪设备巡检.command/【MacOS】🧪设备巡检.command
```

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
