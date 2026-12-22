# <span id="前言">Android Java App 骨架资产盘点</span>

![Jobs出品，必属精品](https://picsum.photos/1500/400)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#jobs-toc-heading-1)
- [一、入口及状态](#jobs-toc-heading-2)
- [二、Demo 移植边界](#jobs-toc-heading-3)
- [三、验证记录](#jobs-toc-heading-4)

</details>
<!-- jobs-toc:end -->

---

## <span id="jobs-toc-heading-1" data-jobs-toc="v2">🔥 前言</span><!-- jobs-toc:heading-end -->

> 当前总行数：59（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

2026-11-29 依据 [Swift UIKit App 骨架资产盘点](<../../JobsBaseConfig@JobsSwiftBaseConfigDemo/项目相关报告.md/App骨架功能盘点.md>) 核对。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、入口及状态 <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a></span><!-- jobs-toc:heading-end -->

18 组、144 个一级入口与当前 Swift 目录按 ID 逐条核对，另有 25 个子入口，当时共 169 条。2026-12-20 目录为 19 组、148 个一级入口及 25 个子入口，共 173 条。 [逐路由对照](<./Android 路由对照表.md>)

| 资产 | 行为、默认值及持久化 | 源码及差异 |
| --- | --- | --- |
| 首页 → 直播项目相关 → [JobsRemoteKits](../demos/src/main/java/com/jobs/androidjava/demos/Sections/live-media/README.md) | 默认未共享。拒绝后继续观看，允许 30 秒内可点击练习画布，收回或过期后拒绝输入，停止时清屏。离页释放页面，授权与画面不持久化。仅在本地演示，未接入跨网会话、系统录屏或键鼠。 | [路由](../demos/src/main/java/com/jobs/androidjava/demos/DemoRegistry.java) · [JobsRemoteKitsLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/live-media/JobsRemoteKitsLab.java) · [内置资源](../demos/src/main/assets/jobsremote.html)。Debug APK 已在 API 36 模拟器验证搜索、拒绝、再申请、授权、点击、收回、拦截和停止清屏。真机待验。 [授权](./JobsRemoteKits/allowed.png) · [收回](./JobsRemoteKits/denied.png) |
| 首页 → 数据库 → [**JobsMobileDB**](../demos/src/main/java/com/jobs/androidjava/demos/Sections/database/README.md) | 2026-12-15。默认 A，每页 50 条。账号独立持久化，切换和页码仅在当前页生效。后台执行读写，离页丢弃回调。重开、重复确认和回滚均核对数据。确认清空仅影响当前模拟账号，万条测速单独落库。 | [MobileDatabaseLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/database/MobileDatabaseLab.java) · [**JNI**](https://docs.oracle.com/en/java/javase/25/docs/specs/jni/) · [本地模块](../jobsmobiledb/README.md) · [验证记录](./JobsMobileDB/verification.json) · [逐步结果](./JobsMobileDB/ui.jsonl) · [实屏](./JobsMobileDB/reopen.png)。已在模拟器强停后重启，确认待发 1 条。重复确认后再重开，待发 0 条、已发送 1 条。另测翻页、回滚、切号、万条测速、清空和返回。本地构建和模拟器流程通过，真机待验。 |
| 安装与启动 | Debug APK 的应用标识 `com.jobs.androidjava`。开屏默认启用，可跳过。标题栏避让系统栏及刘海 | [Activity](../app/src/main/java/com/jobs/androidjava/MainActivity.java)、[本地资源](../app/src/main/res/) |
| 首页与目录 | 默认展开首组。右上功能菜单包含搜索、全部展开或收缩、设置。分组卡内显示原始序号、数量、状态和带图标的条目。普通条目只显示业务标题，长按支持置顶。折叠、滚动连续性和分组排序沿用宿主状态，置顶保存在应用偏好。 | [目录壳](../app/src/main/java/com/jobs/androidjava/MainActivity.java) · [目录数据](../shell/src/main/assets/catalog.json) |
| 搜索和最近 | 菜单打开独立搜索并聚焦输入。支持原文、翻译、分组和控制器 ID，结果沿用原分组序号和行配置。搜索前的首页滚动和展开状态在取消后恢复。历史最多 20 条，支持图标单删及清空确认。最近从抽屉进入，记录最多 30 条，按最近打开时间排序。历史与最近均保存在应用偏好。 | [搜索和最近](../app/src/main/java/com/jobs/androidjava/MainActivity.java) |
| 主题和语言 | 主题和语言默认跟随系统，设置页保存变更，重启后恢复。主题支持系统、白天、黑夜；语言支持系统、简繁藏等 11 种具体语言。目录、搜索历史和空态使用本地词典。部分既有 Demo 仍使用固定中文。 | [语言数据](../shell/src/main/assets/ui-strings.json) |
| 设置和侧栏 | 首页左上打开半屏抽屉。抽屉显示应用图标、安装时间、最近及设置。设置页右上留空，主题整行循环，语言可展开。返回回顶部及收缩默认开启，应用偏好持久化。 | [目录壳](../app/src/main/java/com/jobs/androidjava/MainActivity.java) |
| 构建输入 | Gradle `preBuild` 自动检查目录唯一性、文案字典和启动资源。SDK Platform 37.2，目标 API 37，最低 API 26。包清单同时供 SDK Manager、Gradle 与 CI 使用。AGP 9.5.3 与 Wrapper 9.8.2 支持 Studio 的 JDK 25 | [SDK 包清单](../gradle/android-sdk-packages.txt)、[App 配置](../app/build.gradle)、[Wrapper](../gradle/wrapper/gradle-wrapper.properties) |
| 本地复用 | `shell`、`demos`、`jobsui`、`jobsphotosource` 和 `jobsmessages` 通过本地 Gradle project 引用。Java 和 Kotlin 宿主共用 `jobsui` 的组件接口，头像组件依赖 `jobsphotosource` 的相册／照相面板 | [本地设置](../settings.gradle)、[演示注册](../demos/src/main/java/com/jobs/androidjava/demos/DemoRegistry.java) |
| 九宫格与朋友圈 | 基础功能与导航容器下两个独立入口。三列最多九项，添加、换位、拖删后资源补位，添加格留在末尾。只读长按显示图片、动图或视频，视频默认静音并可横滑、上下拖退出。朋友圈支持行内显示／收起、点赞取消、外点／滚动收起菜单和键盘评论。随包样例含开屏片 `welcome_video.mp4`，编辑和评论只存于当前页面。APK 本地构建通过，真机触感和实际界面手势待验。 | [独立组件](../jobsmediagrid/) · [示例](../demos/src/main/java/com/jobs/androidjava/demos/Sections/media-and-navigation/MediaGridLab.java) |
| 下拉头像为轮播图 | 导航栏下默认折叠。点头像从屏底打开照片来源面板，两项带图标的相册和照相同组，取消独立红底白字。通过相册或相机选取的照片只留在本页。下拉展开、上拉收起，样例含本地图片和视频。Media3 播放当前视频，默认静音，右上角喇叭切换声音，缓冲时显示中央转圈。当前视频发生解码错误时软件优先重试一次，再失败则恢复封面。视频存在时停止自动翻页，移除后按开关恢复。离页、退后台和收起停止播放及翻页。 | [头像组件](../jobsui/src/main/java/com/jobs/ui/JobsAvatarHistoryView.java)、[照片来源面板](../jobsphotosource/src/main/java/com/jobs/photosource/JobsPhotoSourceSheet.java)、[示例宿主](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) |
| 消息 | 目录沿用 `MessageListDemoVC`，入口显示「消息」，页内为「一般站内信消息」和「进阶系统消息页面」两行。普通入口延续原列表及偏好持久化。进阶入口在独立模态中展示默认列表和双列网格，编辑用图标，勾选为绿色方框。删除先确认，左侧红底白字「删除」，右侧「取消」。左滑默认提供删除，单行可配置其它动作并横向滚动。长按默认提供置顶、取消置顶及删除，可由调用方关闭。进阶样例的选择、置顶和删除保留至当前模态关闭。 | [消息组件](../jobsmessages/src/main/java/com/jobs/messages/JobsMessagesDialog.java) · [示例宿主](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) |
| JobsSwiftRefresher | 目录保留一个入口。页面依次显示说明、默认折叠的动画插件、横向和竖向刷新。系统菊花与双球动画同时作用于横竖四端，方向分别更新卡片及列表。竖向保留重新加载、加载更多和失败模拟。数据与动画选择为当前页面状态，离页取消待完成任务。 | [刷新组件](../jobsui/src/main/java/com/jobs/ui/JobsRefreshDemoView.java) |
| 悬浮时间 | 首页默认开启。轻点进入标题居中的世界时钟，原地长按松手直接关闭，通过设置中的「悬浮时间」重新开启，显隐偏好重启恢复。拖动后吸附左右边缘，位置在当前进程内保留。拖回起点、取消或多指中断不会关闭。关闭、离开首页或退到后台暂停首页时钟更新。 | [时间浮控](../shell/src/main/java/com/jobs/androidjava/shell/CatalogFloatingClock.java) · [世界时钟和设置](../app/src/main/java/com/jobs/androidjava/MainActivity.java) |
| 联系人字母索引 | 实用 UI 组进入。原生列表紧靠导航栏，按 A–Z 和 # 分段。右侧索引可点按或拖动，滚动同步当前字母。缺图头像按姓名稳定取色，点按有反馈。样例和索引位置为页面状态。 | [联系人 Demo](../demos/src/main/java/com/jobs/androidjava/demos/Sections/system-ui/ContactIndexLab.java) |
| 微应用与容器 | 五条现有目的页统一为说明、状态、相关操作、预览和运行日志。保留各自原生宿主、账号存储和 WebView 实现。 | [容器 Demo](../demos/src/main/java/com/jobs/androidjava/demos/Sections/micro-apps/ContainerLabs.java) |
| JobsAppDoor | 登录、注册、找回密码和双风格入口。默认掩码，获得焦点且有文本时显示清除键。提交结果通过宿主回调显示字段错误。成功账户名保存在应用偏好，演示凭据留在当前页面进程内 | [认证组件](../jobsui/src/main/java/com/jobs/ui/JobsAuthCard.java)、[示例宿主](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) |
| WebSocket 双向通信 | 搜索「WebSocket」进入 `JobsWebSocketDemoVC`。可编辑指定服务器，默认 `ws://192.168.1.15:8765`，连接后收发纯文本。地址和消息只保留在本页，离开释放连接。使用 OkHttp 原生 WebSocket。 | [连接与页面](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/LanChatLab.java) |
| 自动巡检 | 从工程根运行原生 .command 入口，默认由调用方选定在线目标。启动已安装 App，确认前台 UI 并输出步骤、截图、布局与结果。单次运行独立落盘。已用设备命令替身验证执行链和产物，实际设备待验。 | [巡检入口](../Scripts/【MacOS】🧪设备巡检.command/README.md) |

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、Demo 移植边界 <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a></span><!-- jobs-toc:heading-end -->

- 计时、图形控件、手势、二维码、Code128 与本地 PDF 使用 Android 原生视图和平台 API。验证码倒计时起始值为 7 秒。计时器及动画在离页时清理。
- 五套数据库对应五个独立 SQLite 文件，用户记录可增删查改且重启保留。Swift 对应数据库引擎的特有 API 待适配。
- HTTP 页面区分本地 fixture 与 HTTPS 实际网络。WebSocket 页面支持局域网 IPv4 的 `ws://` 和 `wss://`。配套接口可用性取决于运行环境，CONNECT 需要具备隧道能力的代理实现。
- PWA、微应用、mPaaS 与双会话使用项目自有 WebView 容器或本地适配；系统能力、平台专有 SDK、相册及签名等限制见逐路由。
- Android 17 目标下，大屏设备可能忽略横竖屏 Demo 的强制方向。HTTP 示例默认使用公开端点。Android 17 首次连接局域网时请求局域网权限。 [Android 17 行为变化](https://developer.android.com/about/versions/17/behavior-changes-17) · [局域网权限](https://developer.android.com/privacy-and-security/local-network-permission)
- 其余待移植入口可定位 Swift 源码。 [逐路由对照](<./Android 路由对照表.md>)

「首页联动」子目录的第一条保留页签说明，第二条只显示标题。返水示例接入页签点按、横滑切页及左侧菜单联动，另一条入口支持三种分栏。Swift 的返佣下拉刷新和页签渐变仍待对齐。 [HomeLinkageLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/feature-pages/HomeLinkageLab.java)

当前目录登记 104 条接入、6 条部分实现、6 条二级目录、53 条待移植，具体 ID 见[逐路由对照](<./Android 路由对照表.md>)。平台专属 Swift SDK 的等价能力、已有 Demo 的逐页实屏外观、设置的可选 TabBar 与开屏媒体、侧栏诊断及左右浮控仍需核验或实现。

## <span id="jobs-toc-heading-4" data-jobs-toc="v2">三、验证记录 <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a></span><!-- jobs-toc:heading-end -->

2026-12-12 主题配色。shell 模块的 ShellColors.java 统一表面、文字、按压反馈、搜索高亮及页面强调色。Ui 沿用原字段名，现有设置与系统配置决定 dark 状态。已在隔离工作副本构建 Debug APK。

| 验证项 | 证据范围 |
| --- | --- |
| 2026-12-13 首页时钟 | JDK 17 离线构建 Debug APK 通过（SHA-256 前 12 位 `1b4a67dc279f`）。API 36 模拟器实测短按进入世界时钟、导航标题居中、拖动吸边、拖回起点与取消不关闭、原地长按松手立即隐藏、冷启动保持隐藏、设置恢复。多指中断与真机待验。 |
| 2026-12-01 WebSocket 双向通信 | JDK 25 下完成 Debug APK 构建与 Lint。Pixel 10／API 37 模拟器用临时 ADB reverse 接至原 Dart 终端，实际验证连接、两个方向的文本和 Unicode、断开，留存截图及 UI XML。物理设备 Wi‑Fi 联调待验。 |
| 2026-12-01 自动巡检与本仓 CI | Pixel 10／API 37 实测已安装 App 的启动和前台界面，验证生成 PNG、UI XML 及结果 JSON。本仓 workflow 通过 actionlint。 |
| 2026-11-29 UI 对齐构建与路由校验 | JDK 17 下 `:app:assembleDebug`、`:app:lintDebug` 均通过，Lint 0 错误、3 警告。18 组及 169 条记录通过构建输入校验，编译产物注册表的 110 个可运行 ID 与对照表逐条一致。APK 摘要、构建和注册表在 [UIParity](../build/UIParity/)。 |
| 2026-11-29 UI 对齐模拟器 | Pixel 10／API 37 实验室首页、菜单全展开与收缩、搜索空态、按 ID 搜索且保留第 12 组、取消返回、联系人 M 索引点击、浮钟进入世界时钟、抽屉与最近使用、设置导航右侧空白及黑夜模式重启恢复已抽验。Swift 首页基准来自 iOS 27.2 模拟器的运行截图。 |
| 2026-11-29 Demo 页面抽验 | 以最终 Debug APK 在 Pixel 10／API 37 经真实搜索和导航打开五个容器 Demo 与两条首页联动子路由。返水默认页和切到任务页已实看，分栏页已打开。截图和逐条打开回执在 [UIParity](../build/UIParity/)。外部服务、设备权限及 169 条页面的完整逐页视觉验收仍待覆盖。 |
| 2026-11-29 刷新 Demo 构建 | JDK 17 下 `:app:assembleDebug` 通过，校验 18 组、168 条路由。 |
| 2026-11-29 刷新 Demo 模拟器验收 | Pixel 10 Android API 37 实际搜索仅一个入口，核验说明与折叠选项顺序。切换双球动画后，实测左右侧拉分别减卡和加卡，上下拉刷新并加载列表。横向、竖向各截取一张加载状态，模拟失败保留数据。 |
| 2026-11-29 消息 Demo 构建 | JDK 17 下 `:app:assembleDebug` 通过并生成 Debug APK。 |
| 2026-11-29 消息 Demo 模拟器验收 | Pixel 10 Android API 37 实测目录两行、普通列表与返回、模态列表／网格、长按置顶／取消置顶、左滑删除并取消、自定义动作横向滚动与回写、勾选两条后确认删除。 |
| 2026-11-29 头像与搜索历史构建 | JDK 17 下实际执行 `:app:assembleDebug`，校验 18 组、169 条路由并生成 Debug APK。 |
| 2026-11-29 模拟器交互 | API 37 模拟器从目录进入 Demo，核对面板分组、取消、系统相册和相机入口。实测下拉展开、原样片解码失败后恢复视频播放、喇叭开关、切页后再进入恢复静音及上拉收起。搜索历史实测图标单删、左清空右取消、取消保留和确认清空。实际听感和真机照片采集待验证。 |
| 头像与认证模块 | 2026-11-28 完成 `:app:assembleDebug` 和 `:jobsui:lintDebug`。在 API 37 模拟器从目录进入两个 Demo。验证下拉展开、手动翻到视频、静音开关、混合媒体停止自动翻页、移除视频后恢复自动翻页和收起。认证验证确认密码不一致、注册门禁、焦点清除、显隐入口、宿主回传的字段错误及找回密码。触感和实际音频输出待真机验证。 |
| JobsAppDoor 编译回归（2026-11-28） | `FieldRow` 明确调用外层 `JobsAuthCard.text` 创建行内错误提示。JDK 21 下 `:app:assembleDebug` 通过，校验 18 组、169 条路由。新 APK 已安装，API 37 模拟器已观察到 `com.jobs.androidjava/.MainActivity` 恢复为前台。 |
| SDK 37.2 构建 | 独立源码快照使用 Studio 自带 JDK 25，通过 SDK Manager 安装、输入校验、`:app:assembleDebug` 和 `:app:lintDebug`。Lint 为 0 错误、4 警告。APK 已校验签名、目录资源、启动 Activity、最低 API 26 和目标 API 37。三个模块的 Gradle Tooling API 均返回 SDK 37.2 的 `android.jar`。日志和 APK 在本机 `build/SDK37Regression/`。 |
| SDK 37.2 模拟器抽测 | 本次生成的 APK 已在 API 37 模拟器通过冷启动、按控制器 ID 搜索、7 秒倒计时。日志和截图在本机 `build/SDK37Regression/`。 |
| 前次模拟器抽测 | 前次构建还通过了本地 SQLite 记录重启读回、主题循环与持久化及语言重启恢复。日志和截图在本机 `build/CIRegression/`。 |
| 托管构建 | workflow 配置与 Bash 语法已校验，构建步骤已在本机复跑。GitHub 托管运行待源码纳入 Git 后验收。 [Android Actions](../../.github/workflows/android-native-demo-build.yml) |



当前源码按首页 Section 整理。19 个原有分组的路由 ID、排序、初始值、偏好键和页面打开／退出方式沿用现有实现。具体 Demo 与跨组共享源码见[分组源码导航](<../demos/src/main/java/com/jobs/androidjava/demos/Sections/README.md>)。

本轮已核对分组 README 的源码链接，并用 JDK 解析 Demo 模块 16 个 Java 文件。隔离 Gradle 编译在文件锁服务创建本机套接字时被沙箱拦截，APK 构建与设备运行待验。

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
