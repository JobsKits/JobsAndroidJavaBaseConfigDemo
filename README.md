# **Android**@[**Java**](https://dev.java/)<font color=red>靶场项目</font>蓝皮书📘

[![Bazel 支持](https://img.shields.io/badge/Bazel-%E6%94%AF%E6%8C%81-39843C?logo=bazel&logoColor=white)](#bazel) [![Android · Java](https://img.shields.io/badge/Android-Java-14765d?logo=android&logoColor=white)](./app/build.gradle) [![minSdk](https://img.shields.io/badge/dynamic/regex?url=https://raw.githubusercontent.com/JobsKits/JobsAndroidJavaBaseConfigDemo/main/app/build.gradle&search=minSdk%5Cs*%3D%5Cs*%28%5B0-9%5D%2B%29&replace=%241&label=minSdk&color=0369a1)](./app/build.gradle) [![compileSdk](https://img.shields.io/badge/dynamic/regex?url=https://raw.githubusercontent.com/JobsKits/JobsAndroidJavaBaseConfigDemo/main/gradle/android-sdk-packages.txt&search=platforms%3Bandroid-%28%5B0-9.%5D%2B%29&replace=%241&label=compileSdk&color=0f766e)](./gradle/android-sdk-packages.txt) [![Gradle](https://img.shields.io/badge/dynamic/regex?url=https://raw.githubusercontent.com/JobsKits/JobsAndroidJavaBaseConfigDemo/main/gradle/wrapper/gradle-wrapper.properties&search=gradle-%28%5B0-9.%5D%2B%29-&replace=%241&label=Gradle&color=19586b&logo=gradle&logoColor=white)](./gradle/wrapper/gradle-wrapper.properties) [![Android Gradle Plugin](https://img.shields.io/badge/dynamic/regex?url=https://raw.githubusercontent.com/JobsKits/JobsAndroidJavaBaseConfigDemo/main/build.gradle&search=com%5B.%5Dandroid%5B.%5Dapplication%27%20version%20%27%28%5B0-9.%5D%2B%29%27&replace=%241&label=AGP&color=6554b9)](./build.gradle) [![APK · main](https://img.shields.io/github/actions/workflow/status/JobsKits/JobsAndroidJavaBaseConfigDemo/native-android-build.yml?branch=main&label=APK&logo=githubactions&logoColor=white)](https://github.com/JobsKits/JobsAndroidJavaBaseConfigDemo/actions/workflows/native-android-build.yml?query=branch%3Amain) [![GitHub Stars](https://img.shields.io/github/stars/JobsKits/JobsAndroidJavaBaseConfigDemo?style=flat&logo=github&logoColor=white&color=a66c00)](https://github.com/JobsKits/JobsAndroidJavaBaseConfigDemo) [![GitHub Forks](https://img.shields.io/github/forks/JobsKits/JobsAndroidJavaBaseConfigDemo?style=flat&color=2563a9)](https://github.com/JobsKits/JobsAndroidJavaBaseConfigDemo/forks) [![未关闭的 Issue](https://img.shields.io/github/issues/JobsKits/JobsAndroidJavaBaseConfigDemo?color=c05621)](https://github.com/JobsKits/JobsAndroidJavaBaseConfigDemo/issues) [![开放的 PR](https://img.shields.io/github/issues-pr/JobsKits/JobsAndroidJavaBaseConfigDemo?label=PRs&color=6554b9)](https://github.com/JobsKits/JobsAndroidJavaBaseConfigDemo/pulls) [![最近提交](https://img.shields.io/github/last-commit/JobsKits/JobsAndroidJavaBaseConfigDemo?color=b43671)](https://github.com/JobsKits/JobsAndroidJavaBaseConfigDemo/commits/main/) [![GitHub 按代码字节统计的主要语言占比](https://img.shields.io/github/languages/top/JobsKits/JobsAndroidJavaBaseConfigDemo?color=0f766e)](https://github.com/JobsKits/JobsAndroidJavaBaseConfigDemo) [![GitHub 统计的代码大小](https://img.shields.io/github/languages/code-size/JobsKits/JobsAndroidJavaBaseConfigDemo?color=0369a1)](https://github.com/JobsKits/JobsAndroidJavaBaseConfigDemo/tree/main)

![Jobs出品，必属精品](./.github/assets/JobsAndroidJavaBaseConfigDemo.gif)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#%E5%89%8D%E8%A8%80)
- [一、构建和运行](#build)
  - [1.1、用 Bazel 构建 APK 和 AAR](#bazel)
- [二、模块依赖与页面分发](#architecture)
  - [2.1、应用与本地库](#modules)
  - [2.2、从搜索到页面](#routing)
- [三、功能实验室](#guide)
  - [3.1、首页、搜索与偏好](#home)
  - [3.2、按功能找示例](#examples)
  - [3.3、九宫格与朋友圈](#media-grid)
  - [3.4、头像、认证与消息](#profile-interactions)
  - [3.5、数据库与离线消息](#database)
- [四、WebSocket 局域网联调](#websocket-chat)
- [五、自动巡检与工程脚本](#automated-inspection)
  - [【MacOS】🧪设备巡检.command](#jobs-toc-heading-15)
  - [ScriptsByAI.command](#jobs-toc-heading-16)
- [六、持续集成 GitHub Actions](#github-actions)
- [七、依赖与项目统计](#scale)
  - [7.1、工具链与直接依赖](#dependencies)
  - [7.2、代码规模](#code-size)
- [八、独立仓库与父仓引用](#repository)

</details>
<!-- jobs-toc:end -->

---

## 🔥 <span id="前言">前言</span>

> 当前总行数：172（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

[项目官网](./.官网/index.html) · [交互体验](./.官网/index.html#lab) · [依赖数据](./.官网/Dependencies/graph.json) · [更新及校验](./.官网/README.md) · [项目规约](./AGENTS.md) · [Pages 目标地址](https://jobskits.github.io/JobsAndroidJavaBaseConfigDemo/) · [Fastlane 本地任务](./Scripts/fastlane/README.md) · [Windows 任务菜单](./Scripts/fastlane/【WindowsOS】🚀Fastlane.ps1/README.md)

**JobsAndroidJavaBaseConfigDemo** 是 Jobs 维护的原生 [**Android**](https://developer.android.com/) 示例工程。通过首页的路由 ID 可以追踪页面分发、控件封装和离页清理。应用和自建组件采用 [**Java**](https://dev.java/) 独立实现，常规示例直接调用仓内同语言 API。数据库通过 JNI 访问原生引擎。

[组件目录](./JobsByGradle/README.md) · [本地组件官网](./JobsByGradle/.官网/index.html) · [组件官网预留地址，尚未发布](https://jobskits.github.io/JobsAndroidJavaBaseConfigDemo/JobsByGradle/) · [项目 AI 规约](./AGENTS.md) · [资产盘点](<./.项目相关报告/Android App 骨架资产盘点.md>)

## 一、<span id="build">构建和运行</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

本工程用 [**Java**](https://dev.java/) 和 [**Android Views**](https://developer.android.com/develop/ui/views) 实现 [**Android**](https://developer.android.com/) 功能实验室。工程可整体复制并单独构建。

- **构建环境**　使用 [**Android Studio**](https://developer.android.com/studio) Rabbit 2 内置的 JDK 25，CI 同样使用 JDK 25。
- **构建工具**　AGP 9.5.3 和 Gradle Wrapper 9.8.2，源码编译目标为 JVM 17。
- **运行条件**　最低为 Android 8.0（API 26），目标 API 37。
- [**Android SDK**](https://developer.android.com/build)　[SDK 包清单](./gradle/android-sdk-packages.txt)为 SDK Manager、Gradle 和 CI 固定 Platform 37.2 和 Build Tools 37.0.0。

在子仓根目录执行。安装前先用 `adb devices -l` 确认设备已授权。多台设备同时在线时，在 `adb` 后加 `-s <设备序列号>`。

```bash
sdkmanager \
  --channel=0 \
  --install \
  --package_file=gradle/android-sdk-packages.txt
./gradlew \
  :app:assembleDebug \
  :app:lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.jobs.androidjava/.MainActivity
```

Windows 使用 `gradlew.bat`。Wrapper 校验固定的 Gradle 发行包摘要，App 的 `preBuild` 自动运行 `:app:verifyDemoInputs`，检查本地目录、11 种语言的分组名称、含中文的标题与副标题、导航与区段文案、界面词典键集、格式参数和开屏资源。独立执行 `:app:verifyDemoInputs` 可以仅校验工程输入。

如果 Gradle 提示找不到 SDK，先核对 `ANDROID_HOME` 或本机 `local.properties` 的 `sdk.dir`。若输入校验失败，按[校验任务](./app/build.gradle)检查重复 ID、空标题、翻译字典和开屏文件，再核对 [JNI 库](./JobsByGradle/JobsJavaMobileDB/src/main/jniLibs/)是否包含 `arm64-v8a`、`armeabi-v7a` 和 `x86_64`。

日常练习使用 Debug 构建。网络示例既有随包数据，也有实际 HTTPS 请求。离线时可以先打开「JobsNetworking 本地模拟数据」，切换到上传示例时只选择测试文件。

### 1.1、<span id="bazel">用 Bazel 构建 APK 和 AAR</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

在本仓根目录执行。MacOS 和 Linux 使用 [bazelw](./bazelw)，需有 [**Ruby**](https://www.ruby-lang.org/) 和 curl。首次运行会下载并校验[锁定版本](./.bazelversion)的 [**Bazel**](https://bazel.build/)。先按上文准备 JDK 25、Android SDK 和 unzip。

```bash
./bazelw run //:prepare
./bazelw build //:assemble
./bazelw test //:tests
ls "$(./bazelw info bazel-bin)/assemble.products/"
```

[构建目标](./BUILD.bazel)调用本仓 [Gradle Wrapper](./gradlew)。`prepare` 校验启动资源与库源码，`assemble` 导出 `app-debug.apk` 和 13 个调试 AAR。`./bazelw build //:JobsJavaUI` 只导出对应组件，`./bazelw build //:example` 单独构建示例的 `consumer-debug.apk`。

`./bazelw run //:verify` 与 `//:tests` 执行同一组 Gradle 检查，覆盖 JVM 测试、Lint、主包和设备测试包编译。需要同时导出产物时，使用 `./bazelw build //:checked`。设备上运行测试仍用 `./gradlew --no-parallel verifyJobsOnDevice`。

```mermaid
flowchart LR
    A["bazelw"] --> B["//:assemble"]
    B --> C["Gradle Wrapper"]
    C --> D["app-debug.apk 和 13 个 AAR"]
    A --> E["//:tests"]
    E --> F["输入检查、JVM 单测和 Lint"]
```

[本地规则](./Bazel/build.bzl)在当前工作区调用[项目工具链](./Bazel/project.rb)，保留工具自身的增量构建能力。依赖和 SDK 来自本机，构建和测试不复用 Bazel 的执行结果。查看[官网入口](./.官网/index.html#bazel)或用 `./bazelw query //:all` 列出目标。

## 二、<span id="architecture">模块依赖与页面分发</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

### 2.1、<span id="modules">应用与本地库</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

截至 2026-12-26，[工程设置](./settings.gradle)和[组件清单](./JobsByGradle/modules.gradle)登记 16 个 [**Gradle**](https://gradle.org/) 模块。[app](./app/) 负责应用入口，[shell](./shell/) 管理导航资源、主题和语言，[demos](./demos/build.gradle) 按路由组织示例并接入 [JobsByGradle](./JobsByGradle/) 下的 13 个本地库。

```mermaid
flowchart TD
    A["app · MainActivity.java"] --> B["shell · Catalog.java"]
    A --> C["demos · DemoRegistry.java"]
    C --> B
    C --> UI["JobsJavaUI · JobsUiStyle.java"]
    C --> Auth["JobsJavaAuth · JobsAuthCard.java"]
    C --> Avatar["JobsJavaAvatar · JobsAvatarHistoryView.java"]
    C --> Refresh["JobsJavaRefresh · JobsRefreshDemoView.java"]
    C --> Photos["JobsJavaPhotoSource · JobsPhotoSourceSheet.java"]
    C --> Messages["JobsJavaMessages · JobsMessagesDialog.java"]
    C --> Grid["JobsJavaMediaGrid · JobsMediaGrid.java"]
    C --> DB["JobsJavaMobileDB · JobsMobileDB.java"]
    C --> Code["JobsJavaBarcode · JobsBarcode.java"]
    C --> Time["JobsJavaTimer · JobsTimer.java"]
    C --> Network["JobsJavaNetworking · JobsNetworking.java / JobsWebSocket.java"]
    C --> Copy["JobsJavaClipboard · JobsClipboard.java"]
    C --> PDF["JobsJavaPDF · JobsPDF.java"]
    Auth --> UI
    Avatar --> UI
    Refresh --> UI
    Avatar --> Photos
    Avatar --> Media3["Media3"]
    DB --> SQLite[("JNI / SQLite")]
    Code --> ZXing["ZXing Core"]
    Network --> OkHttp["OkHttp · WebSocket"]
```

组件目录、Gradle 项目名、AAR 基名和官网使用同一名称。例如 `JobsJavaUI` 对应 `:JobsJavaUI` 和 `JobsJavaUI-debug.aar`。调用代码沿用 `JobsUiStyle` 等公开类名。

以图码为例，在调用模块的 `build.gradle` 中声明 `implementation project(':JobsJavaBarcode')`，按[图码示例](./demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java)调用 `JobsBarcode.render(value, JobsBarcode.Format.QR)`。条码算法和位图绘制由 [JobsJavaBarcode](./JobsByGradle/JobsJavaBarcode/) 处理，页面负责显示，点击后通过 [JobsJavaClipboard](./JobsByGradle/JobsJavaClipboard/) 复制原文。

从子仓根运行。第一行单独测试图码库，随后验证 [13 个组件与主工程](./JobsByGradle/verify.gradle)及[独立示例](./JobsByGradle/Example/README.md)。设备任务会安装并移除测试应用。请使用专用模拟器或测试机，多设备连接时用 `ANDROID_SERIAL` 指定目标。`verifyJobsOnDevice` 包括 10 个组件的设备测试、[首页语言测试](./app/src/androidTest/java/com/jobs/androidjava/HomeLanguageTest.java)、[逐路由语言测试](./app/src/androidTest/java/com/jobs/androidjava/RouteLanguageTest.java)及[主题测试](./app/src/androidTest/java/com/jobs/androidjava/RouteThemeTest.java)。默认遍历英文路由并抽查浅色、深色。全量主题复验须在专用模拟器上[单独运行](<./.项目相关报告/Android App 骨架资产盘点.md#route-themes>)，完整语言矩阵见[复验方法](<./.项目相关报告/Android App 骨架资产盘点.md#route-locales>)。最后检查官网与验证记录。

```bash
./gradlew :JobsJavaBarcode:assembleDebug :JobsJavaBarcode:testDebugUnitTest
./gradlew verifyJobsByGradle
./gradlew -p JobsByGradle/Example :consumer:assembleDebug
./gradlew --no-parallel verifyJobsOnDevice
node Scripts/组件官网.mjs/组件官网.mjs --check
```

[MainActivity.java](./app/src/main/java/com/jobs/androidjava/MainActivity.java) 负责首页、搜索、侧栏和当前示例的切换。[Catalog.java](./shell/src/main/java/com/jobs/androidjava/shell/Catalog.java) 读取目录，[DemoRegistry.java](./demos/src/main/java/com/jobs/androidjava/demos/DemoRegistry.java) 按稳定 ID 注册各组的渲染函数，重复注册会抛出异常。[DemoPanel.java](./demos/src/main/java/com/jobs/androidjava/demos/DemoPanel.java) 统一创建操作按钮、处理外部选择结果和离页清理。

### 2.2、<span id="routing">从搜索到页面</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

```mermaid
flowchart TD
    A["catalog.json · 首页分组"] --> B["MainActivity.java · 列表和搜索"]
    B --> C{"包含二级入口？"}
    C -->|有| D["显示子目录"]
    D -->|选择条目| E["DemoRegistry.java · 按 ID 分发"]
    C -->|无| E
    E -->|已接入| F["DemoPanel.java · 示例操作"]
    E -->|尚无实现| G["显示移植状态"]
    F --> H["本地组件或系统服务"]
    F --> I["网络示例 · 外部 HTTP 或 WebSocket 服务"]
```

例如搜索 `JobsMobileDBDemo`，可以从[数据库分组](./demos/src/main/java/com/jobs/androidjava/demos/Sections/database/README.md)找到 [MobileDatabaseLab.java](./demos/src/main/java/com/jobs/androidjava/demos/Sections/database/MobileDatabaseLab.java)，再追到 [JobsMobileDB.java](./JobsByGradle/JobsJavaMobileDB/src/main/java/com/jobs/mobiledb/JobsMobileDB.java)。要改显示文案，先看[标题翻译](./shell/src/main/assets/titles.json)和[界面词典](./shell/src/main/assets/ui-strings.json)，保持路由 ID 稳定。

## 三、<span id="guide">功能实验室</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

初次运行，先打开「九宫格」试拖动换位，再到「数据库」观察离线消息怎样跨启动保存。想复用其中一项，可以从[模块依赖](#architecture)定位代码。

从「直播项目相关」打开 [JobsRemoteKits](./demos/src/main/java/com/jobs/androidjava/demos/Sections/live-media/README.md)，在同一台设备上轮流扮演共享者和观看者。先拒绝，再授权 30 秒。点击练习画布后收回控制，再次点击可核对拦截。仅操作内置画布，不会控制系统或连接远端。Debug APK 已在 API 36 模拟器验证搜索、拒绝、再申请、授权、点击、收回、拦截和停止清屏。真机待验。

首页 Demo 按 Section 整理，每组的实际入口、路由及源文件见[Demo 分组导航](<./demos/src/main/java/com/jobs/androidjava/demos/Sections/README.md>)。

### 3.1、<span id="home">首页、搜索与偏好</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

首次打开可以跳过开屏，首页默认展开首组。右上菜单可以搜索、全部展开或收缩、进入设置。按标题、翻译、组名或控制器 ID 搜索，取消后回到原来的滚动位置。长按条目可以置顶，左上抽屉可查看最近使用。

<span id="tablet-window">**Android 平板**</span>　手机和平板共用入口。旋转、分屏或改变浮窗宽度时，首页、搜索和设置按窗口安全区重新测量。内容列居中，最宽 840 dp。侧栏占可用宽度的一半，最宽 360 dp，窗口较矮时可滚动。[窗口声明](./app/src/main/AndroidManifest.xml) · [页面实现](./app/src/main/java/com/jobs/androidjava/MainActivity.java) · [平板验收](<./.项目相关报告/Android App 骨架资产盘点.md#tablet-window>)

Pixel Tablet 模拟器已验横竖屏、窄窗与两个应用并排运行。[官网手机预览](./.官网/README.md#tablet-preview)用于浏览示例。平板上的窗口变化可按[巡检说明](./Scripts/【MacOS】🧪设备巡检.command/README.md#tablet-check)复核。

搜索历史最多保留 20 条，最近使用最多保留 30 条。两者和置顶记录都会在重启后恢复。主题和语言默认跟随系统。设置支持白天、黑夜和 11 种语言。首页分组、示例标题与副标题、按钮、输入提示、动态反馈和内置网页使用应用语言。英文下搜索 `Media Grid` 或 `GIFs` 均可进入九宫格，原文和路由 ID 也可搜索。文件路径、品牌名、接口标识、外部响应和用户输入保留原文。点击悬浮时间打开世界时钟，长按原地松手关闭，可从设置重新开启。

[逐页对照明暗主题](./.项目相关报告/主题验收/index.html)　设置 → 主题切换，按跟随系统、白天、黑夜循环，重启保留选择。2026-12-27 在 API 36 模拟器上检查 173 条路由，记录 692 个窗口。每页可对比手动与跟随系统的浅色、深色，53 条待移植路由只显示说明。详见[范围与复验步骤](<./.项目相关报告/Android App 骨架资产盘点.md#route-themes>)。

[逐页查看 11 种语言](./.项目相关报告/多语言验收/index.html)　2026-12-26 在 API 36 模拟器上逐一打开 173 条路由，留存 1,903 个窗口首屏。53 条待移植路由只检查占位说明。页面内其他操作的覆盖范围见[验收记录](<./.项目相关报告/Android App 骨架资产盘点.md#route-locales>)。

### 3.2、<span id="examples">按功能找示例</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

| 分组 | 建议操作 | 对应实现或限制 |
| --- | --- | --- |
| [Unity WebGL · Web · Flutter Web](./demos/src/main/java/com/jobs/androidjava/demos/Sections/device-integrations/README.md) | 搜索 Unity 或 Flutter。点「演练 +1」看宿主回包，切到 Web 可直接发送。接入真实引擎时填写支持示例协议的构建地址 | [宿主](./demos/src/main/java/com/jobs/androidjava/demos/Sections/device-integrations/EngineBridgeLab.java) · [官网试用](./.官网/index.html#lab/UnityDemoVC)。离线练习仅验证消息通道 |
| [微应用与容器](./demos/src/main/java/com/jobs/androidjava/demos/Sections/micro-apps/README.md) | 在 A 账号增加计数，切到 B 再读。换回 A，检查两个会话的数据 | [ContainerLabs.java](./demos/src/main/java/com/jobs/androidjava/demos/Sections/micro-apps/ContainerLabs.java) 管理 WebView 桥接、双会话与沙箱。mPaaS 和 PWA 只覆盖部分行为 |
| [计时器与动画](./demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/README.md) | 开始验证码倒计时，再切到多计时器页面 | [TimerLabs.java](./demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) 调用 [JobsJavaTimer](./JobsByGradle/JobsJavaTimer/) 管理秒表、倒计时和防抖，离页清理。可配合[数字标签](./demos/src/main/java/com/jobs/androidjava/demos/Sections/labels/README.md)观察文字变化 |
| [系统控件](./demos/src/main/java/com/jobs/androidjava/demos/Sections/system-ui/README.md) | 拖动联系人右侧字母条，观察列表定位和当前字母 | [ContactIndexLab.java](./demos/src/main/java/com/jobs/androidjava/demos/Sections/system-ui/ContactIndexLab.java) 按字母分段，缺图头像按姓名取色 |
| [网络请求](./demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/README.md) | 比较离线分页、并发请求与局域网聊天 | [NetworkLabs.java](./demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) 通过 [JobsJavaNetworking](./JobsByGradle/JobsJavaNetworking/) 发起网络请求。真实端点受网络环境影响，聊天另见[联调](#websocket-chat) |
| [实用工具](./demos/src/main/java/com/jobs/androidjava/demos/Sections/utilities/README.md) | 在 JobsSwiftRefresher 切换动画，分别触发横向和竖向刷新 | [JobsRefreshDemoView.java](./JobsByGradle/JobsJavaRefresh/src/main/java/com/jobs/ui/JobsRefreshDemoView.java) 也可模拟加载失败 |
| [文本处理](./demos/src/main/java/com/jobs/androidjava/demos/Sections/text/README.md)、[页面导航](./demos/src/main/java/com/jobs/androidjava/demos/Sections/navigation/README.md) | 试字符串压缩与解压，再观察抽屉的方向和跟随模式 | 这些示例复用[跨组实现](./demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/README.md)。[直播](./demos/src/main/java/com/jobs/androidjava/demos/Sections/live-media/README.md)和[设备集成](./demos/src/main/java/com/jobs/androidjava/demos/Sections/device-integrations/README.md)仍保留待移植入口 |

### 3.3、<span id="media-grid">九宫格与朋友圈</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

「基础功能与导航容器」提供「九宫格」与「朋友圈」。样例复用随包图片、GIF 和开屏片 `welcome_video.mp4`。 [九宫格模块](./JobsByGradle/JobsJavaMediaGrid/) · [示例入口](./demos/src/main/java/com/jobs/androidjava/demos/Sections/media-and-navigation/MediaGridLab.java)

只读模式点按或长按可预览媒体。开启编辑后，点末尾的加号选择媒体，长按拖动可换位或拖入删除区，删除后自动补位，最多九项。朋友圈可以展开正文、点赞和评论。编辑和评论仅保留在当前页面。

### 3.4、<span id="profile-interactions">头像、认证与消息</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

在目录搜索「下拉头像为轮播图」或「JobsAppDoor」打开示例。点头像打开[照片来源面板](./JobsByGradle/JobsJavaPhotoSource/)，下拉切换到图片和视频轮播。[JobsJavaAvatar](./JobsByGradle/JobsJavaAvatar/) 负责头像轮播，[JobsJavaAuth](./JobsByGradle/JobsJavaAuth/) 负责认证。它们与 [JobsJavaRefresh](./JobsByGradle/JobsJavaRefresh/) 共用 [JobsJavaUI](./JobsByGradle/JobsJavaUI/) 中的样式与反馈接口。宿主通过 `setMedia` 提供能参与轮播的资源，通过 `setPhotoSourceActions` 接入相册和照相回调。认证宿主通过 `JobsAuthCard.Host` 供给账户建议并提交认证，使用 `Feedback` 回传字段错误或成功结果。 [示例宿主](./demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java)

在目录打开「消息」后选择普通站内信或进阶系统消息。[进阶消息组件](./JobsByGradle/JobsJavaMessages/)接收 `JobsMessageItem` 和 `JobsMessageAction`，宿主可配置行视图、点击、选择控件和左滑动作。进阶示例关闭弹窗后释放选择、置顶和删除状态。认证页使用样例账号，账号建议与真实服务登录分开处理。

### 3.5、<span id="database">数据库与离线消息</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

「Core Data」「FMDB」「Realm」「WCDB」「ObjectBox」沿用原目录名称。[DatabaseLabs.java](./demos/src/main/java/com/jobs/androidjava/demos/Sections/database/DatabaseLabs.java) 通过 Android 的 `SQLiteOpenHelper` 管理各自独立的 SQLite 文件，适合练习增删改查。要研究各框架专属 API，请查对应平台的实现。

从首页 → 数据库 → [**JobsMobileDB**](./demos/src/main/java/com/jobs/androidjava/demos/Sections/database/README.md) 进入离线消息演示。[本地模块](./JobsByGradle/JobsJavaMobileDB/README.md)提供读写和回执接口。先写入 1,000 条，再离线发送一条。重新打开应用核对待发送为 1，点击「重复确认」后应为已发送 1、待发送 0。2026-12-15 的验证记录覆盖当时的本地构建和模拟器流程，真机待验。[验证记录](./.项目相关报告/JobsMobileDB/verification.json)

默认账号为 A，每页 50 条。切换到 B 可以检查账号隔离，确认清空只影响当前模拟账号。测速单独落库。演示使用 `JobsMobileDB 0.1.0-dev` 和 `SQLite 3.53.0`，请用样例数据。

## 四、<span id="websocket-chat">WebSocket 局域网联调</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

在 Mac 打开 [WebSocket 终端工具](https://github.com/JobsKits/JobsOCBaseConfigDemo/blob/main/Scripts/tools/【MacOS】websocket_chat.command/README.md)，找到本轮显示的 `ws://IPv4:端口`。在 App 中搜索「WebSocket」，打开「WebSocket 双向通信」。地址初始为 `ws://192.168.1.15:8765`，实际地址不同时直接修改。点击「连接」后即可与电脑终端双向发送文本，点击「断开」结束本轮。

Android 17 上首次连接局域网时，按系统提示授予应用局域网权限，再点一次「连接」。Android 官方模拟器连接本机终端可填 `ws://10.0.2.2:8765`。 [局域网权限](https://developer.android.com/privacy-and-security/local-network-permission) [App 实现](./demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/LanChatLab.java)

用一条短消息验证两个方向。先看终端能否收到手机发出的文本，再从终端回复，并在页面查看接收记录。连接失败时先核对端口、局域网可达性和系统权限。地址和聊天记录仅在本页有效，离开后释放连接。

## 五、<span id="automated-inspection">自动巡检与工程脚本</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

[工程脚本](./Scripts/README.md)提供设备巡检和开发工具的使用说明。

### <span id="jobs-toc-heading-15" data-jobs-toc="v2">[【MacOS】🧪设备巡检.command](./Scripts/【MacOS】🧪设备巡检.command/【MacOS】🧪设备巡检.command)</span><!-- jobs-toc:heading-end -->

> **目的**　确认已安装的应用能启动并绘制界面。

- 在 Android Studio 启动模拟器，或连接已授权 USB 调试的真机。先按上文构建并安装 Debug APK，再确认 `adb devices -l` 显示目标已连接。
- 在工程根运行下面的命令。只有一个在线目标时自动选择，多个目标通过 `--device` 指定。
- 运行时确认后启动本工程 App，检查可见界面并保存步骤、截图与结果 JSON。 [巡检脚本与参数](./Scripts/【MacOS】🧪设备巡检.command/README.md)
- 默认把截图、界面树、启动输出和 `result.json` 放到独立的系统临时目录。可用 `--output-dir` 指定已有父目录，应用数据会保留。各 Demo 的交互和网络请求需单独验证。

```bash
./Scripts/【MacOS】🧪设备巡检.command/【MacOS】🧪设备巡检.command
```

### <span id="jobs-toc-heading-16" data-jobs-toc="v2">[ScriptsByAI.command](./Scripts/ScriptsByAI.command/ScriptsByAI.command)</span><!-- jobs-toc:heading-end -->

> **目的**　为当前工程同步开发规则。构建应用可以跳过这一步。

- 查看[安装清单](./Scripts/ScriptsByAI.command/README.md)，回车继续，`Ctrl+C` 取消。自动化运行可传 `--yes`。
- 检查 Node.js 22.20 及以上、npx、Skills CLI 和 Git，再通过 npm 与 GitHub 联网取包。
- 结果写入本工程的 `.agents/skills/` 和 `skills-lock.json`，失败时按终端提示查看临时日志。

## 六、<span id="github-actions">持续集成 [**GitHub Actions**](https://docs.github.com/actions)</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

[工作流定义](./.github/workflows/native-android-build.yml) · [运行记录与制品](https://github.com/JobsKits/JobsAndroidJavaBaseConfigDemo/actions/workflows/native-android-build.yml)

向 `main` 推送、提交目标为 `main` 的拉取请求或在 Actions 页手动运行时触发。同一引用上有新运行时取消未完成的旧运行。

在 Ubuntu 24.04 上使用 Temurin JDK 25。成功时从对应运行的 Artifacts 下载调试包。失败时先查看出错步骤的日志。

| 阶段 | 做什么 |
| --- | --- |
| 工具链 | 校验 Wrapper JAR 的 SHA-256，按 [SDK 清单](./gradle/android-sdk-packages.txt)安装平台和 Build Tools |
| 编译和静态检查 | `//:checked` 调用 `:app:verifyDemoInputs` 和 `verifyJobsByGradle` 校验输入、模块边界、13 个 AAR、JVM 单测、设备测试包编译、Lint 和主 APK。`//:example` 构建独立示例。逐个比对 Gradle 和 Bazel 的导出文件 |
| 检查调试包 | 校验 ZIP，逐字节比对 `assets/catalog.json`，再用 `aapt` 核对包名 `com.jobs.androidjava`、启动页 `MainActivity`、最低和目标 API |
| 下载 | `jobs-native-android-Java-debug` 提供 APK，`jobs-native-android-Java-logs` 汇总工具链、构建、包清单及可用的 Lint 报告 |

[组件官网工作流](./.github/workflows/website-pages.yml) 在 main 上检查生成结果，按[导出说明](./Scripts/组件官网.mjs/README.md)部署目录及子站。站点是否上线应查对应部署结果。

制品保留 7 天。构建任务失败时也会尝试上传已有日志。工作流检查启动声明，未在设备上实际启动应用。设备检查见[自动巡检](#automated-inspection)。

## 七、<span id="scale">依赖与项目统计</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

截至 2026-12-31，[逐路由对照](<./.项目相关报告/Android 路由对照表.md>)与[随包目录](./shell/src/main/assets/catalog.json)含 19 组、173 个路由 ID（148 个一级入口、25 个二级入口），包括 6 个子目录。108 项已接入，8 项提供部分功能，51 项待移植。

### 7.1、<span id="dependencies">工具链与直接依赖</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

[Gradle Wrapper](./gradle/wrapper/gradle-wrapper.properties) 固定发行版本和摘要，[根构建配置](./build.gradle)指定 AGP，未提交 Gradle 依赖锁文件。截至 2026-12-26，按模块 `build.gradle` 的直接依赖坐标去重，运行时第三方依赖 4 个，测试依赖 3 个。版本均显式指定，统计不含本地模块、构建插件、平台 API 和传递依赖。

| 直接依赖 | 版本 | 来源与上游许可 | 使用位置 |
| --- | --- | --- | --- |
| [**ZXing Core**](https://github.com/zxing/zxing) | 3.5.4 | Maven Central · Apache-2.0 | [JobsJavaBarcode](./JobsByGradle/JobsJavaBarcode/build.gradle) 编码二维码和条形码 |
| [**OkHttp**](https://github.com/square/okhttp) | 4.12.0 | Maven Central · Apache-2.0 | [JobsJavaNetworking](./JobsByGradle/JobsJavaNetworking/build.gradle) 的 WebSocket 客户端 |
| [**Media3**](https://github.com/androidx/media) ExoPlayer、Media3 UI | 1.9.1 | Google Maven · Apache-2.0 | [JobsJavaAvatar](./JobsByGradle/JobsJavaAvatar/build.gradle) 的头像视频播放和展示 |
| [**JUnit**](https://github.com/junit-team/junit4) | 4.13.2 | Maven Central · EPL-1.0 | JobsJavaBarcode、JobsJavaTimer 和 JobsJavaNetworking 的本机单元测试 |
| [**AndroidX Test**](https://github.com/android/android-test) 的 `ext:junit`、`runner` | 1.3.0、1.7.0 | Google Maven · Apache-2.0 | 首页、路由语言、主题和 10 个组件的设备测试 |

原生数据库随附[许可文件](./JobsByGradle/JobsJavaMobileDB/LICENSE)与[第三方声明](./JobsByGradle/JobsJavaMobileDB/ThirdPartyNotices.txt)。本仓交付客户端和演示数据，未包含可部署后端。

### 7.2、<span id="code-size">代码规模</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

> 截至 2026-12-27，按本地工作树的非空源码行统计，含注释。各项按行数计算，百分比独立四舍五入。

| 分类 | 文件数 | 行数 | 行数占比 |
| --- | ---: | ---: | ---: |
| 业务和组件 | 50 | 9307 | 79.91% |
| 独立测试 | 16 | 1041 | 8.94% |
| 配置与脚本 | 43 | 1299 | 11.15% |

```mermaid
pie showData
    title 代码行数分布
    "业务和组件" : 9307
    "独立测试" : 1041
    "配置与脚本" : 1299
```

- 业务和组件统计 `app`、`shell`、`demos` 与 13 个组件的 `src/main/java` 内 `.java` 文件，以及 [JNI.cpp](./JobsByGradle/JobsJavaMobileDB/Native/JNI.cpp)。测试单列 `src/test/java` 与 `src/androidTest/java` 的源文件。
- 配置与脚本统计根和模块的 `*.gradle`、`gradle.properties`、SDK 清单、Wrapper 属性、各模块主清单、数据库的 CMake 和混淆配置及 `Scripts/` 内的 `.command` 入口。
- 排除官网、随包网页、资源、生成文件、依赖和压缩包、二进制产物、缓存、文档、锁文件与 CI 配置。

## 八、<span id="repository">独立仓库与父仓引用</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

截至 2026-12-26，按 `git log` 的 `HEAD` 可达历史统计，最早提交为 `2026-11-29 ef6be20`，最近提交为 `2026-12-22 d7d6f92`，共 9 次提交。`git shortlog -sn --all` 记录 1 位贡献者。远端建库日期未核实。

可以独立克隆本仓，也可以从 [JobsBaseConfig](https://github.com/JobsKits/JobsBaseConfig) 检出父仓锁定的版本。[父仓登记](https://github.com/JobsKits/JobsBaseConfig/blob/main/.gitmodules)使用 `path` 指定本地目录，`url` 指定实际仓库。父仓记录的提交决定默认检出版本，`branch` 指明跟踪分支。

```ini
[submodule "JobsBaseConfig@JobsAndroidJavaBaseConfigDemo"]
	path = JobsBaseConfig@JobsAndroidJavaBaseConfigDemo
	url = https://github.com/JobsKits/JobsAndroidJavaBaseConfigDemo
	branch = main
```

| 父仓 | 按登记解析的子仓 |
| --- | --- |
| [GitHub · JobsKits](https://github.com/JobsKits/JobsBaseConfig) | [JobsAndroidJavaBaseConfigDemo](https://github.com/JobsKits/JobsAndroidJavaBaseConfigDemo) |
| [Gitee · JobsGo](https://gitee.com/JobsGo/JobsBaseConfig) | 同一 [GitHub 地址](https://github.com/JobsKits/JobsAndroidJavaBaseConfigDemo)。另配的 [Gitee 子仓](https://gitee.com/JobsGo/jobs-android-java-base-config-demo) 使用不同仓名 |

从父仓取得固定版本时，需要能访问指定地址，且对应提交仍可获取。

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
