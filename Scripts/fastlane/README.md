# Android Java · [**Fastlane**](https://fastlane.tools/) 本地任务

![Jobs出品，必属精品](../../icon.png)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#%E5%89%8D%E8%A8%80)
- [一、任务和产物](#jobs-toc-heading-2)
- [二、依赖和限制](#jobs-toc-heading-3)

</details>
<!-- jobs-toc:end -->

---

## 🔥 <span id="前言">前言</span>

> 当前总行数：26（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

双击 [macOS 菜单](<./【MacOS】🚀Fastlane.command/【MacOS】🚀Fastlane.command>)或 [Windows 菜单](<./【WindowsOS】🚀Fastlane.ps1/【WindowsOS】🚀Fastlane.cmd>)，按空回车继续，用方向键选择任务，回车执行。按 Esc 或 Ctrl+C 取消。先选 `version` 查看应用版本，再选 `check` 检查环境。

在 macOS 上从本目录运行以下示例。

```shell
./【MacOS】🚀Fastlane.command/【MacOS】🚀Fastlane.command --list
./【MacOS】🚀Fastlane.command/【MacOS】🚀Fastlane.command --run version
./【MacOS】🚀Fastlane.command/【MacOS】🚀Fastlane.command --run check
```

从本目录打开 PowerShell，执行以下命令。

```powershell
$menu = ".\【WindowsOS】🚀Fastlane.ps1\【WindowsOS】🚀Fastlane.cmd"
& $menu --list
& $menu --run version
& $menu --run check
```

通过 [macOS 启动器说明](<./【MacOS】🚀Fastlane.command/README.md>)或 [Windows 启动器说明](<./【WindowsOS】🚀Fastlane.ps1/README.md>)核对工具版本、命令和日志。[任务清单](./tasks.tsv)对应 [Fastfile](./Fastfile) 中的任务。在本目录直接执行 `fastlane test` 也可运行测试。每项独立运行，失败返回非零，详细日志位置由启动器打印。全程在本地操作，不上传应用。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、任务和产物 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

| 任务 | 行为和输出 |
| --- | --- |
| `version` | 读取 [app/build.gradle](../../app/build.gradle) 的 `versionName` 和 `versionCode` |
| `check` | 核验 Wrapper、JDK 和 [SDK 包清单](../../gradle/android-sdk-packages.txt)，不启动 Gradle |
| `test` | 运行全工程 `testDebugUnitTest`，各模块测试报告位于模块的 `build/reports/tests/` |
| `build` | 运行 `:app:assembleDebug`，检查 `../../app/build/outputs/apk/debug/app-debug.apk` |
| `lint` | 运行 `:app:lintDebug`，报告位于 `../../app/build/reports/` |
| `verify` | 执行 `:app:verifyDemoInputs` 和 [verifyJobsByGradle](../../JobsByGradle/verify.gradle)，覆盖输入、组件、主包和测试包的构建检查 |

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、依赖和限制 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

推荐 JDK 25。优先使用 `JAVA_HOME`，未设置时依次尝试 Android Studio 内置 JBR、PATH 中的 Java。SDK 优先使用工程的 `local.properties` 中的 `sdk.dir`，再查 `ANDROID_HOME`、`ANDROID_SDK_ROOT` 和平台默认位置。Windows 默认尝试 `%ProgramFiles%\Android\Android Studio\jbr` 与 `%LOCALAPPDATA%\Android\Sdk`，自定义安装位置可设置以上环境变量。缺包时按[工程说明](../../README.md#build)准备。

测试和构建复用项目自带的 [gradlew](../../gradlew) 或 [gradlew.bat](../../gradlew.bat)，可能联网下载 Gradle 及依赖、更新本机缓存和模块输出。菜单不会安装 APK，也不运行设备测试。

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
