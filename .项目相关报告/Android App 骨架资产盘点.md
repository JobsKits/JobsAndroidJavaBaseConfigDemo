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
- [四、2026-12-26 组件命名、语言与验收](#jobs-by-gradle)
  - [4.1、按库复核](#acceptance)
  - [4.2、组件命名与多语言回归](#rebuild)
- [五、2026-12-26 逐路由多语言验收](#route-locales)
  - [5.1、复验方法](#repeat-route-locales)
- [六、2026-12-27 逐路由主题验收](#route-themes)
  - [6.1、复验方法](#repeat-route-themes)

</details>
<!-- jobs-toc:end -->

---

## <span id="jobs-toc-heading-1" data-jobs-toc="v2">🔥 前言</span><!-- jobs-toc:heading-end -->

> 当前总行数：163（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

2026-11-29 依据 [Swift UIKit App 骨架资产盘点](<../../JobsBaseConfig@JobsSwiftBaseConfigDemo/.项目相关报告/App骨架功能盘点.md>) 核对。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、入口及状态 <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a></span><!-- jobs-toc:heading-end -->

18 组、144 个一级入口与当前 Swift 目录按 ID 逐条核对，另有 25 个子入口，当时共 169 条。2026-12-20 目录为 19 组、148 个一级入口及 25 个子入口，共 173 条。 [逐路由对照](<./Android 路由对照表.md>)

| 资产 | 行为、默认值及持久化 | 源码及差异 |
| --- | --- | --- |
| [Bazel 8.5.0](../README.md#bazel) | 在子仓根目录运行 `./bazelw build //:assemble`，由本仓 Gradle Wrapper 导出 Debug APK 和 13 个 AAR。保留原工具链。构建不改变 App 默认值、持久化或页面生命周期。 | [目标](../BUILD.bazel) · [实现](../Bazel/project.rb)。单库、独立示例和全量检查见[验收](#bazel-build) |
| [工程官网首屏](../.官网/index.html#overview)与[交互体验](../.官网/index.html#lab) | 2026-12-27。两个 [**Three.js**](https://threejs.org/) 手机各自维护导航、搜索与示例状态。默认进入首页，首组展开、浮钟开启，主题和语言继承官网。浏览器允许时按手机分别保存设置、置顶、最近使用、搜索历史及本地消息计数。离页停止页面计时，重载清除示例输入 | [手机投影](../.官网/lab.js) · [屏幕交互](../.官网/phone.js) · [样式](../.官网/phone.css) · [资源同步](../.官网/Tools/phone.mjs)。依据[随包目录](../shell/src/main/assets/catalog.json)及路由表还原 19 组 173 条入口，其中 53 条保留宿主待移植说明。网页仅模拟原生行为，存储、外部网络和设备能力采用本地样本，未接入系统权限或真实服务。 [交互布局](../.官网/lab.js)由中间手机决定桌面三栏高度。左右各自滚动，切换示例后详情回顶。首屏标题为完整工程名 `JobsAndroidJavaBaseConfigDemo`，名称前不加图标。下方手机在首页时，右栏按[页面](../.官网/index.html)中 `#demo-nearby` 的 `data-examples` 顺序列出五个快捷示例，点选仅在下方手机打开。点机内手势条回首页，点边框或按 Home 复位角度。面板滚动位置不跨刷新保存。 |
| [官网机内搜索](../.官网/phone.js) | 右上角菜单 → 搜索 Demo。空输入显示历史或提示。按空格拆词，兼容全角输入。每个词都须命中标题、副标题、导航标题、区段、分组、上级标题、路由 ID 或类型名。父项命中时只列父项，点开查看子项。命中的置顶项单独列在前面。提交或点结果后按手机分别在浏览器本地去重保留 20 条，支持单删和确认清空。详情返回保留查询，取消回到原列表。 | 2026-12-28。按[检索规则](../shell/src/main/java/com/jobs/androidjava/shell/Catalog.java)和[首页](../app/src/main/java/com/jobs/androidjava/MainActivity.java)核对。离线浏览器按 1360、320 像素两档验证双机隔离、搜索、置顶、返回和历史恢复。按宿主目录及十种语言对照分组号、结果 ID 和顺序。未复测原生设备及线上站点。 |
| 工程官网本地核验 | 在工程根执行 `node .官网/Tools/phone.mjs --check` 可对照目录、翻译、路由状态和资源。更新时去掉 `--check` 后重新生成 | 2026-12-27。离线浏览器逐条检查 173 条路由可打开、有内容并可返回。主站在 1360 与 320 像素宽度实测双机独立、浮钟、搜索、倒计时、九宫格预览、英文、黑夜与刷新后恢复浮钟偏好。另在隔离浏览器验证离线共享练习授权、消息确认、翻页、切号及演示账号注册、登录、退出。对已接入及部分实现的页面执行 350 次按钮触发，未观察到脚本异常。未逐项复验全部操作和多语言翻译，未做同屏像素比对、原生设备或线上验收。 |
| 首页 → 设备适配 → [Unity WebGL](../.官网/index.html#lab/UnityDemoVC) 或 [Flutter Web](../.官网/index.html#lab/FlutterDemoVC) | 默认选中对应标签，离线练习不启动引擎。Web 点击或外部示例回包经 WebMessagePort 校验后回显宿主累计条数。初值 0，地址和日志仅当前页有效，切换标签断开引擎，退出释放通道。 | [宿主](../demos/src/main/java/com/jobs/androidjava/demos/Sections/device-integrations/EngineBridgeLab.java) · [随包页](../demos/src/main/assets/jobs_bridge.html)。2026-12-31。JDK 25 编译 Debug APK 和 AndroidTest APK，11 种语言目录检查通过。官网手机在 Chrome 以 1350 和 360 像素宽度实点两个入口，网页回包、拒绝非回环明文地址、切换语言和主题保留计数、返回移除页面通过。连接实际 Flutter Web 示例，Dart 返回 1、2。浏览器阻止子页自动聚焦，点击有效。原生设备与 Unity 实例待验。 |
| 首页 → 直播项目相关 → [JobsRemoteKits](../demos/src/main/java/com/jobs/androidjava/demos/Sections/live-media/README.md) | 默认未共享。拒绝后继续观看，允许 30 秒内可点击练习画布，收回或过期后拒绝输入，停止时清屏。离页释放页面，授权与画面不持久化。仅在本地演示，未接入跨网会话、系统录屏或键鼠。 | [路由](../demos/src/main/java/com/jobs/androidjava/demos/DemoRegistry.java) · [JobsRemoteKitsLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/live-media/JobsRemoteKitsLab.java) · [内置资源](../demos/src/main/assets/jobsremote.html)。Debug APK 已在 API 36 模拟器验证搜索、拒绝、再申请、授权、点击、收回、拦截和停止清屏。真机待验。 [授权](./JobsRemoteKits/allowed.png) · [收回](./JobsRemoteKits/denied.png) |
| 首页 → 数据库 → [**JobsMobileDB**](../demos/src/main/java/com/jobs/androidjava/demos/Sections/database/README.md) | 2026-12-15。默认 A，每页 50 条。账号独立持久化，切换和页码仅在当前页生效。后台执行读写，离页丢弃回调。重开、重复确认和回滚均核对数据。确认清空仅影响当前模拟账号，万条测速单独落库。 | [MobileDatabaseLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/database/MobileDatabaseLab.java) · [**JNI**](https://docs.oracle.com/en/java/javase/25/docs/specs/jni/) · [本地模块](../JobsByGradle/JobsJavaMobileDB/README.md) · [验证记录](./JobsMobileDB/verification.json) · [逐步结果](./JobsMobileDB/ui.jsonl) · [实屏](./JobsMobileDB/reopen.png)。已在模拟器强停后重启，确认待发 1 条。重复确认后再重开，待发 0 条、已发送 1 条。另测翻页、回滚、切号、万条测速、清空和返回。本地构建和模拟器流程通过，真机待验。 |
| 安装与启动 | Debug APK 的应用标识 `com.jobs.androidjava`。开屏默认启用，可跳过。标题栏避让系统栏及刘海 | [Activity](../app/src/main/java/com/jobs/androidjava/MainActivity.java)、[本地资源](../app/src/main/res/) |
| <span id="tablet-window">平板窗口</span> | 按当前窗口安全区重排目录和设置，内容列最大宽度 840 dp。开屏和独立 Demo 仍用可用窗口宽度。首组按浮钟高度留位，关闭后收回间距。调整窗口不主动重建页面，拖动吸边保持在当前首页实例，沿用显隐偏好。 | [窗口声明](../app/src/main/AndroidManifest.xml) · [页面](../app/src/main/java/com/jobs/androidjava/MainActivity.java) · [浮钟](../shell/src/main/java/com/jobs/androidjava/shell/CatalogFloatingClock.java) · [宽度断言](../app/src/androidTest/java/com/jobs/androidjava/RouteThemeTest.java) |
| 平板验收 · 2026-12-31 | Debug APK 和测试包构建通过。Pixel Tablet API 37 模拟器已实测横竖屏、400 dp 窄窗、打开抽屉后旋转、点遮罩关闭与功能菜单。两套 App 并排运行并调整为 440／770 dp，浮层跟随各自窗口。主题状态、明暗切换与首页语言共 3 项仪器测试通过。实体平板待验。 [官网手机预览](../.官网/phone.css)在 320、834 和 1360 px 下均核对两部手机的浮钟与首组间距。 | [工程说明](../README.md) |
| 首页与目录 | 默认展开首组。右上功能菜单包含搜索、全部展开或收缩、设置。分组卡内显示原始序号、数量、状态和带图标的条目。条目显示本地化标题和业务副标题，隐藏与路由 ID 或类型名相同的副标题，长按支持置顶。折叠、滚动连续性和分组排序沿用宿主状态，置顶保存在应用偏好。 | [目录壳](../app/src/main/java/com/jobs/androidjava/MainActivity.java) · [目录数据](../shell/src/main/assets/catalog.json) |
| 搜索和最近 | 菜单打开独立搜索并聚焦输入。支持原文、本地化标题与副标题、导航标题、区段、分组和控制器 ID，结果沿用原分组序号和行配置。网络示例显示操作名，原始 Swift 文件标题仍可搜索。搜索前的首页滚动和展开状态在取消后恢复。历史最多 20 条，支持图标单删及清空确认。最近从抽屉进入，记录最多 30 条，按最近打开时间排序。历史与最近均保存在应用偏好。 | [搜索和最近](../app/src/main/java/com/jobs/androidjava/MainActivity.java) |
| 主题和语言 | 主题和语言默认跟随系统，设置页保存变更，重启后恢复。[主题切换](#route-themes)按跟随系统、白天、黑夜循环，保留当前路由。可选择系统语言或 11 种具体语言。19 个分组、标题、导航和区段使用本地词典，切换后重建页面。示例、输入框、读屏提示、操作状态与内置网页共用应用词典。原始数据与本地化检查范围见[逐路由验收](#route-locales)。 | [标题](../shell/src/main/assets/titles.json) · [界面文案](../shell/src/main/assets/ui-strings.json) |
| 设置和侧栏 | 首页左上打开抽屉，宽度取安全区的一半，最多 360 dp。短窗可滚动。抽屉显示应用图标、安装时间、最近及设置。设置页右上留空，主题整行循环，语言可展开。返回回顶部及收缩默认开启，应用偏好持久化。 | [目录壳](../app/src/main/java/com/jobs/androidjava/MainActivity.java) |
| 构建输入 | Gradle `preBuild` 自动检查目录唯一性、文案字典和启动资源。SDK Platform 37.2，目标 API 37，最低 API 26。包清单同时供 SDK Manager、Gradle 与 CI 使用。AGP 9.5.3 与 Wrapper 9.8.2 支持 Studio 的 JDK 25 | [SDK 包清单](../gradle/android-sdk-packages.txt)、[App 配置](../app/build.gradle)、[Wrapper](../gradle/wrapper/gradle-wrapper.properties) |
| 本地复用 | `app` 依赖 `shell` 和 `demos`。示例通过本地 Gradle project 接入 13 个 Java 库。认证、头像与刷新分开构建，共用 [JobsJavaUI](../JobsByGradle/JobsJavaUI/) 的样式和触感反馈。头像依赖照片来源面板，播放视频使用 Media3。 | [组件清单](../JobsByGradle/modules.gradle) · [本地设置](../settings.gradle)、[演示注册](../demos/src/main/java/com/jobs/androidjava/demos/DemoRegistry.java) |
| 计时与交互 | 秒表、倒计时、节流和防抖由组件管理。验证码按钮倒计时从 7 秒开始，示例在离页时取消定时任务。 | [JobsJavaTimer](../JobsByGradle/JobsJavaTimer/src/main/java/com/jobs/timer/JobsTimer.java) · [示例](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) |
| 二维码／条形码 | 生成普通二维码、带标记二维码和 Code 128，点击图码复制原文到系统剪贴板。位图只在当前页面展示。 | [JobsJavaBarcode](../JobsByGradle/JobsJavaBarcode/src/main/java/com/jobs/barcode/JobsBarcode.java) · [示例](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java) |
| 系统剪贴板 | 通过复制和粘贴操作读写系统剪贴板。剪贴板由系统管理，示例不另存副本。 | [JobsJavaClipboard](../JobsByGradle/JobsJavaClipboard/src/main/java/com/jobs/clipboard/JobsClipboard.java) · [入口](../demos/src/main/java/com/jobs/androidjava/demos/Sections/system-hardware/README.md) |
| PDF | 生成两页样例，写到应用缓存目录，翻页时由宿主负责渲染，离页释放渲染器。 | [JobsJavaPDF](../JobsByGradle/JobsJavaPDF/src/main/java/com/jobs/pdf/JobsPDF.java) · [示例](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java) |
| HTTP | 网络示例通过组件发起请求并限制响应读取量。本地模拟数据可离线浏览。CONNECT 入口只展示代理隧道说明。 | [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/src/main/java/com/jobs/networking/JobsNetworking.java) · [示例](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) |
| 九宫格与朋友圈 | 基础功能与导航容器下两个独立入口。三列最多九项，添加、换位、拖删后资源补位，添加格留在末尾。只读长按显示图片、动图或视频，视频默认静音并可横滑、上下拖退出。朋友圈支持行内显示／收起、点赞取消、外点／滚动收起菜单和键盘评论。随包样例含开屏片 `welcome_video.mp4`，编辑和评论只存于当前页面。九宫格的编辑开关、媒体列表与临时相机文件在同页换色时交接，离开时清理。空位和照片格使用相同的正方形测量规则。英文搜索与尾行高度已在模拟器验证，真机触感和完整手势待验。 | [独立组件](../JobsByGradle/JobsJavaMediaGrid/) · [示例](../demos/src/main/java/com/jobs/androidjava/demos/Sections/media-and-navigation/MediaGridLab.java) |
| 下拉头像为轮播图 | 导航栏下默认折叠。点头像从屏底打开照片来源面板，两项带图标的相册和照相同组，取消独立红底白字。通过相册或相机选取的照片只留在本页。下拉展开、上拉收起，样例含本地图片和视频。Media3 播放当前视频，默认静音，右上角喇叭切换声音，缓冲时显示中央转圈。当前视频发生解码错误时软件优先重试一次，再失败则恢复封面。视频存在时停止自动翻页，移除后按开关恢复。离页、退后台和收起停止播放及翻页。 | [头像组件](../JobsByGradle/JobsJavaAvatar/src/main/java/com/jobs/ui/JobsAvatarHistoryView.java)、[照片来源面板](../JobsByGradle/JobsJavaPhotoSource/src/main/java/com/jobs/photosource/JobsPhotoSourceSheet.java)、[示例宿主](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) |
| 消息 | 目录沿用 `MessageListDemoVC`，入口显示「消息」，页内为「一般站内信消息」和「进阶系统消息页面」两行。普通入口延续原列表及偏好持久化。进阶入口在独立模态中展示默认列表和双列网格，编辑用图标，勾选为绿色方框。删除先确认，左侧红底白字「删除」，右侧「取消」。左滑默认提供删除，单行可配置其它动作并横向滚动。长按默认提供置顶、取消置顶及删除，可由调用方关闭。进阶样例的选择、置顶和删除保留至当前模态关闭。 | [消息组件](../JobsByGradle/JobsJavaMessages/src/main/java/com/jobs/messages/JobsMessagesDialog.java) · [示例宿主](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) |
| JobsSwiftRefresher | 目录保留一个入口。页面依次显示说明、默认折叠的动画插件、横向和竖向刷新。系统菊花与双球动画同时作用于横竖四端，方向分别更新卡片及列表。竖向保留重新加载、加载更多和失败模拟。数据与动画选择为当前页面状态，离页取消待完成任务。 | [刷新组件](../JobsByGradle/JobsJavaRefresh/src/main/java/com/jobs/ui/JobsRefreshDemoView.java) |
| 悬浮时间 | 首页默认开启。轻点进入标题居中的世界时钟，原地长按松手直接关闭，通过设置中的「悬浮时间」重新开启，显隐偏好重启恢复。拖动后吸附左右边缘，位置在当前进程内保留。拖回起点、取消或多指中断不会关闭。关闭、离开首页或退到后台暂停首页时钟更新。 | [时间浮控](../shell/src/main/java/com/jobs/androidjava/shell/CatalogFloatingClock.java) · [世界时钟和设置](../app/src/main/java/com/jobs/androidjava/MainActivity.java) |
| 联系人字母索引 | 系统控件组进入。原生列表紧靠导航栏，按 A–Z 和 # 分段。右侧索引可点按或拖动，滚动同步当前字母。缺图头像按姓名稳定取色，点按有反馈。样例和索引位置为页面状态。 | [联系人 Demo](../demos/src/main/java/com/jobs/androidjava/demos/Sections/system-ui/ContactIndexLab.java) |
| 微应用与容器 | 五条现有目的页统一为说明、状态、相关操作、预览和运行日志。保留各自原生宿主、账号存储和 WebView 实现。 | [容器 Demo](../demos/src/main/java/com/jobs/androidjava/demos/Sections/micro-apps/ContainerLabs.java) |
| JobsAppDoor | 登录、注册、找回密码和双风格入口。默认掩码，获得焦点且有文本时显示清除键。提交结果通过宿主回调显示字段错误。成功账户名保存在应用偏好，演示凭据留在当前页面进程内 | [认证组件](../JobsByGradle/JobsJavaAuth/src/main/java/com/jobs/ui/JobsAuthCard.java)、[示例宿主](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) |
| WebSocket 双向通信 | 搜索「WebSocket」进入 `JobsWebSocketDemoVC`。可编辑指定服务器，默认 `ws://192.168.1.15:8765`，连接后收发纯文本。地址和消息只保留在本页，离开释放连接。通过 [JobsWebSocket](../JobsByGradle/JobsJavaNetworking/src/main/java/com/jobs/networking/JobsWebSocket.java) 管理 OkHttp 连接。 | [连接与页面](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/LanChatLab.java) |
| 自动巡检 | 从工程根运行原生 .command 入口，默认由调用方选定在线目标。启动已安装 App，确认前台 UI 并输出步骤、截图、布局与结果。单次运行独立落盘。已用设备命令替身验证执行链和产物，实际设备待验。 | [巡检入口](../Scripts/【MacOS】🧪设备巡检.command/README.md) |

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、Demo 移植边界 <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a></span><!-- jobs-toc:heading-end -->

- 图形控件和手势沿用 Android 原生视图。图码基于 ZXing Core，PDF 基于平台 API。页面负责清理计时器和动画。
- 五套数据库对应五个独立 SQLite 文件，用户记录可增删查改且重启保留。Swift 对应数据库引擎的特有 API 待适配。
- HTTP 页面区分本地 fixture 与 HTTPS 实际网络。WebSocket 页面支持局域网 IPv4 的 `ws://` 和 `wss://`。配套接口可用性取决于运行环境，CONNECT 需要具备隧道能力的代理实现。
- PWA、微应用、mPaaS 与双会话使用项目自有 WebView 容器或本地适配；系统能力、平台专有 SDK、相册及签名等限制见逐路由。
- Android 17 目标下，大屏设备可能忽略横竖屏 Demo 的强制方向。HTTP 示例默认使用公开端点。Android 17 首次连接局域网时请求局域网权限。 [Android 17 行为变化](https://developer.android.com/about/versions/17/behavior-changes-17) · [局域网权限](https://developer.android.com/privacy-and-security/local-network-permission)
- 其余待移植入口可定位 Swift 源码。 [逐路由对照](<./Android 路由对照表.md>)

「首页联动」子目录的第一条保留页签说明，第二条只显示标题。返水示例接入页签点按、横滑切页及左侧菜单联动，另一条入口支持三种分栏。Swift 的返佣下拉刷新和页签渐变仍待对齐。 [HomeLinkageLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/feature-pages/HomeLinkageLab.java)

截至 2026-12-31，目录登记 108 条接入、8 条部分实现、6 条二级目录、51 条待移植，具体 ID 见[逐路由对照](<./Android 路由对照表.md>)。平台专属 Swift SDK 的等价能力、各页滚动、弹窗与交互后的外观、设置的可选 TabBar 与开屏媒体、侧栏诊断及左右浮控仍需核验或实现。

## <span id="jobs-toc-heading-4" data-jobs-toc="v2">三、验证记录 <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a></span><!-- jobs-toc:heading-end -->

<span id="bazel-build">**2026-12-31 · Bazel 本机验收**</span>　原工作区与不含 `local.properties` 的临时源码副本均可独立构建。连续两次构建及测试均实际调用 Gradle。实测 `prepare`、`assemble`、单库 `JobsJavaUI`、`example`、`verify` 和 `tests` 通过。隔离副本复跑 CI 的 `checked` 与示例构建。主包、13 个 AAR 和独立示例均已核对，JVM 测试 17 项通过，主包签名检查通过。只编译设备测试包，未执行设备巡检。

[构建工作流](../.github/workflows/native-android-build.yml)通过 actionlint。[官网说明](../.官网/index.html#bazel)已核对本地与导出版本。未推送，远端执行和发布待验。

2026-12-12 主题配色。shell 模块的 ShellColors.java 统一表面、文字、按压反馈、搜索高亮及页面强调色。Ui 沿用原字段名，现有设置与系统配置决定 dark 状态。已在隔离工作副本构建 Debug APK。

| 验证项 | 证据范围 |
| --- | --- |
| 2026-12-13 首页时钟 | JDK 17 离线构建 Debug APK 通过（SHA-256 前 12 位 `1b4a67dc279f`）。API 36 模拟器实测短按进入世界时钟、导航标题居中、拖动吸边、拖回起点与取消不关闭、原地长按松手立即隐藏、冷启动保持隐藏、设置恢复。多指中断与真机待验。 |
| 2026-12-01 WebSocket 双向通信 | JDK 25 下完成 Debug APK 构建与 Lint。Pixel 10／API 37 模拟器用临时 ADB reverse 接至原 Dart 终端，实际验证连接、两个方向的文本和 Unicode、断开，留存截图及 UI XML。物理设备 Wi‑Fi 联调待验。 |
| 2026-12-01 自动巡检与本仓 CI | Pixel 10／API 37 实测已安装 App 的启动和前台界面，验证生成 PNG、UI XML 及结果 JSON。本仓 workflow 通过 actionlint。 |
| 2026-11-29 UI 对齐构建与路由校验 | JDK 17 下 `:app:assembleDebug`、`:app:lintDebug` 均通过，Lint 0 错误、3 警告。18 组及 169 条记录通过构建输入校验，编译产物注册表的 110 个可运行 ID 与对照表逐条一致。APK 摘要、构建和注册表在 `build/UIParity/`（历史本机产物）。 |
| 2026-11-29 UI 对齐模拟器 | Pixel 10／API 37 实验室首页、菜单全展开与收缩、搜索空态、按 ID 搜索且保留第 12 组、取消返回、联系人 M 索引点击、浮钟进入世界时钟、抽屉与最近使用、设置导航右侧空白及黑夜模式重启恢复已抽验。Swift 首页基准来自 iOS 27.2 模拟器的运行截图。 |
| 2026-11-29 Demo 页面抽验 | 以最终 Debug APK 在 Pixel 10／API 37 经真实搜索和导航打开五个容器 Demo 与两条首页联动子路由。返水默认页和切到任务页已实看，分栏页已打开。截图和逐条打开回执在 `build/UIParity/`（历史本机产物）。外部服务、设备权限及 169 条页面的完整逐页视觉验收仍待覆盖。 |
| 2026-11-29 刷新 Demo 构建 | JDK 17 下 `:app:assembleDebug` 通过，校验 18 组、168 条路由。 |
| 2026-11-29 刷新 Demo 模拟器验收 | Pixel 10 Android API 37 实际搜索仅一个入口，核验说明与折叠选项顺序。切换双球动画后，实测左右侧拉分别减卡和加卡，上下拉刷新并加载列表。横向、竖向各截取一张加载状态，模拟失败保留数据。 |
| 2026-11-29 消息 Demo 构建 | JDK 17 下 `:app:assembleDebug` 通过并生成 Debug APK。 |
| 2026-11-29 消息 Demo 模拟器验收 | Pixel 10 Android API 37 实测目录两行、普通列表与返回、模态列表／网格、长按置顶／取消置顶、左滑删除并取消、自定义动作横向滚动与回写、勾选两条后确认删除。 |
| 2026-11-29 头像与搜索历史构建 | JDK 17 下实际执行 `:app:assembleDebug`，校验 18 组、169 条路由并生成 Debug APK。 |
| 2026-11-29 模拟器交互 | API 37 模拟器从目录进入 Demo，核对面板分组、取消、系统相册和相机入口。实测下拉展开、原样片解码失败后恢复视频播放、喇叭开关、切页后再进入恢复静音及上拉收起。搜索历史实测图标单删、左清空右取消、取消保留和确认清空。实际听感和真机照片采集待验证。 |
| 头像与认证模块 | 2026-11-28 完成 `:app:assembleDebug` 和当时的 UI 模块 Lint。在 API 37 模拟器从目录进入两个 Demo。验证下拉展开、手动翻到视频、静音开关、混合媒体停止自动翻页、移除视频后恢复自动翻页和收起。认证验证确认密码不一致、注册门禁、焦点清除、显隐入口、宿主回传的字段错误及找回密码。触感和实际音频输出待真机验证。 |
| JobsAppDoor 编译回归（2026-11-28） | `FieldRow` 明确调用外层 `JobsAuthCard.text` 创建行内错误提示。JDK 21 下 `:app:assembleDebug` 通过，校验 18 组、169 条路由。新 APK 已安装，API 37 模拟器已观察到 `com.jobs.androidjava/.MainActivity` 恢复为前台。 |
| SDK 37.2 构建 | 独立源码快照使用 Studio 自带 JDK 25，通过 SDK Manager 安装、输入校验、`:app:assembleDebug` 和 `:app:lintDebug`。Lint 为 0 错误、4 警告。APK 已校验签名、目录资源、启动 Activity、最低 API 26 和目标 API 37。三个模块的 Gradle Tooling API 均返回 SDK 37.2 的 `android.jar`。日志和 APK 在本机 `build/SDK37Regression/`。 |
| SDK 37.2 模拟器抽测 | 本次生成的 APK 已在 API 37 模拟器通过冷启动、按控制器 ID 搜索、7 秒倒计时。日志和截图在本机 `build/SDK37Regression/`。 |
| 前次模拟器抽测 | 前次构建还通过了本地 SQLite 记录重启读回、主题循环与持久化及语言重启恢复。日志和截图在本机 `build/CIRegression/`。 |
| 托管构建 | workflow 配置与 Bash 语法已校验，构建步骤已在本机复跑。GitHub 托管运行待源码纳入 Git 后验收。 [本仓 Android Actions](../.github/workflows/native-android-build.yml) |

当前源码按首页 Section 整理。19 个原有分组的路由 ID、排序、初始值、偏好键和页面打开／退出方式沿用现有实现。具体 Demo 与跨组共享源码见[分组源码导航](<../demos/src/main/java/com/jobs/androidjava/demos/Sections/README.md>)。

此前整理分组时已核对 README 的源码链接，并用 JDK 解析 Demo 模块 16 个 Java 文件。该次隔离编译受本机套接字限制。本轮已重新完成构建与设备抽验，见下表。

## 四、<span id="jobs-by-gradle">2026-12-26 组件命名、语言与验收</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

主工程由 3 个宿主模块和 [13 个可单独构建的库](../JobsByGradle/README.md)组成。原有 5 个库迁入 `JobsByGradle`，从 UI 和页面中继续拆出认证、头像、刷新、计时、网络、图码、剪贴板和 PDF。自建实现及宿主只使用 Java，沿用已有 JNI 与外部依赖。认证示例的口令下限保留 4 位。独立示例单独传入 8 位。

| 入口与实现 | 默认值、数据与退出 | 本轮实际验证 |
| --- | --- | --- |
| 首页 → Demo 菜单 → 搜索 `QRCodeDemoVC` | 显示普通二维码、中心标记二维码及 Code 128。点按才复制，位图随页面释放 | Debug APK 冷启动并从首页进入，按界面截图回读 3 个图码，均与原文一致 |
| [独立示例](../JobsByGradle/Example/consumer/src/main/java/com/jobs/example/MainActivity.java) | 单页离线，默认解析本地地址，生成二维码并计时。PDF 在缓存中创建并关闭。私有 `example.db` 跨启动保留，退出时异步关库 | 独立 APK 冷启动，预览 PDF 1/1，打开数据库成功。原图和 PDF 图码均回读成功 |
| 示例加号、头像、下拉、登录 | 头像默认一张，自动播放关闭。媒体来源返回内置图标，刷新计数随页面重建归零。表单仅返回离线提示 | 选择照相回调后头像总数由 1 变 2，下拉显示第 1 次刷新。未操作真实拍照或系统剪贴板 |
| [本地组件官网](../JobsByGradle/.官网/index.html) | 顶栏并排选择主题和语言，均默认跟随系统，偏好保存在浏览器。交互使用本地样本，刷新重置演示数据 | 目录及 13 个子站在离线浏览器验证筛选、主题、页面操作、两类流程图及 320、390、768、1390 宽度。原站用 WebGL，导出站关闭 WebGL 验证二维交互。用替身检查复制内容，不触碰系统剪贴板 |

| 检查 | 范围与结果 |
| --- | --- |
| 构建与静态检查 | JBR 25，Gradle 9.8.2，AGP 9.5.3，平台 37.2。`verifyJobsByGradle` 通过，13/13 个 Debug AAR。App 和 13 个库的 Lint 为 0 错误，原仓 6 条警告，干净副本 5 条警告，分类见验收清单 |
| 自动化用例 | 3 库的 17 项 JVM 用例、10 库的 12 项设备用例与 App 的 1 项首页语言测试均通过，共 30 项。`verifyJobsOnDevice` 使用 API 36 arm64 模拟器。[组件记录示例](../JobsByGradle/JobsJavaMobileDB/.官网/验证记录.json) |
| APK | 干净副本主包 SHA-256 前 12 位 `d090d6207da6`，示例 `1743b999a768`。两次构建均通过签名和 ZIP 检查。示例和原仓逐字节一致。原仓主包 `d3bee5c85027` 的解包差异限于 `classes8.dex`。 |
| 数据库分发 | [现有清单](./JobsMobileDB/SHA256SUMS)按本仓根路径校验，库目录的 [SHA256SUMS](../JobsByGradle/JobsJavaMobileDB/SHA256SUMS) 可单独校验。[2026-12-15 记录](./JobsMobileDB/verification.json)与[当时的摘要](./JobsMobileDB/SHA256SUMS.2026-12-15)保留旧路径作为历史证据 |
| 验收边界 | 本表为此前的组件抽验。173 条路由的首屏另见[逐路由验收](#route-locales)。网络测试使用受控样本，未重新验证外部网络、实体机或其他 ABI。两份工作流仅本地静态核验，未推送，Pages 未发布 |

### 4.1、<span id="acceptance">按库复核</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

本表记录 2026-12-26 的执行结果。逐一解包检查 AAR，确认清单与类文件存在。测试记录链接指向各库最近一次复验。按[验收命令](../JobsByGradle/README.md)复跑可核对最新结果。

| 组件说明 | 主工程调用 | Debug AAR | 已通过的测试 | 本地官网 |
| --- | --- | --- | --- | --- |
| [JobsJavaUI](../JobsByGradle/JobsJavaUI/README.md) | [样式与反馈](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) | 通过 | [设备 · 1 项](../JobsByGradle/JobsJavaUI/.官网/验证记录.json) | [查看演示](../JobsByGradle/JobsJavaUI/.官网/index.html) |
| [JobsJavaAuth](../JobsByGradle/JobsJavaAuth/README.md) | [登录与注册](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) | 通过 | [设备 · 1 项](../JobsByGradle/JobsJavaAuth/.官网/验证记录.json) | [查看演示](../JobsByGradle/JobsJavaAuth/.官网/index.html) |
| [JobsJavaAvatar](../JobsByGradle/JobsJavaAvatar/README.md) | [头像历史轮播](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) | 通过 | [设备 · 1 项](../JobsByGradle/JobsJavaAvatar/.官网/验证记录.json) | [查看演示](../JobsByGradle/JobsJavaAvatar/.官网/index.html) |
| [JobsJavaRefresh](../JobsByGradle/JobsJavaRefresh/README.md) | [四向边缘刷新](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | 通过 | [设备 · 2 项](../JobsByGradle/JobsJavaRefresh/.官网/验证记录.json) | [查看演示](../JobsByGradle/JobsJavaRefresh/.官网/index.html) |
| [JobsJavaPhotoSource](../JobsByGradle/JobsJavaPhotoSource/README.md) | [照片来源选择](../demos/src/main/java/com/jobs/androidjava/demos/Sections/media-and-navigation/MediaGridLab.java) | 通过 | [设备 · 2 项](../JobsByGradle/JobsJavaPhotoSource/.官网/验证记录.json) | [查看演示](../JobsByGradle/JobsJavaPhotoSource/.官网/index.html) |
| [JobsJavaMessages](../JobsByGradle/JobsJavaMessages/README.md) | [消息列表与侧滑](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) | 通过 | [设备 · 1 项](../JobsByGradle/JobsJavaMessages/.官网/验证记录.json) | [查看演示](../JobsByGradle/JobsJavaMessages/.官网/index.html) |
| [JobsJavaMediaGrid](../JobsByGradle/JobsJavaMediaGrid/README.md) | [九宫格与预览](../demos/src/main/java/com/jobs/androidjava/demos/Sections/media-and-navigation/MediaGridLab.java) | 通过 | [设备 · 2 项](../JobsByGradle/JobsJavaMediaGrid/.官网/验证记录.json) | [查看演示](../JobsByGradle/JobsJavaMediaGrid/.官网/index.html) |
| [JobsJavaMobileDB](../JobsByGradle/JobsJavaMobileDB/README.md) | [离线消息数据库](../demos/src/main/java/com/jobs/androidjava/demos/Sections/database/MobileDatabaseLab.java) | 通过 | [设备 · 1 项](../JobsByGradle/JobsJavaMobileDB/.官网/验证记录.json) | [查看演示](../JobsByGradle/JobsJavaMobileDB/.官网/index.html) |
| [JobsJavaBarcode](../JobsByGradle/JobsJavaBarcode/README.md) | [二维码与条形码](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java) | 通过 | [JVM · 4 项](../JobsByGradle/JobsJavaBarcode/.官网/验证记录.json) | [查看演示](../JobsByGradle/JobsJavaBarcode/.官网/index.html) |
| [JobsJavaTimer](../JobsByGradle/JobsJavaTimer/README.md) | [计时与防抖](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) | 通过 | [JVM · 6 项](../JobsByGradle/JobsJavaTimer/.官网/验证记录.json) | [查看演示](../JobsByGradle/JobsJavaTimer/.官网/index.html) |
| [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/README.md) | [请求与实时通信](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) | 通过 | [JVM · 7 项](../JobsByGradle/JobsJavaNetworking/.官网/验证记录.json) | [查看演示](../JobsByGradle/JobsJavaNetworking/.官网/index.html) |
| [JobsJavaClipboard](../JobsByGradle/JobsJavaClipboard/README.md) | [系统剪贴板](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) | 通过 | [设备 · 1 项](../JobsByGradle/JobsJavaClipboard/.官网/验证记录.json) | [查看演示](../JobsByGradle/JobsJavaClipboard/.官网/index.html) |
| [JobsJavaPDF](../JobsByGradle/JobsJavaPDF/README.md) | [PDF 生成与翻页](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java) | 通过 | [设备 · 1 项](../JobsByGradle/JobsJavaPDF/.官网/验证记录.json) | [查看演示](../JobsByGradle/JobsJavaPDF/.官网/index.html) |

### 4.2、<span id="rebuild">组件命名与多语言回归</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

[回归验收清单](./JobsByGradle/回归验收.json) · [组件目录](./JobsByGradle/组件目录.png) · [英文首页](./JobsByGradle/英文首页.png) · [中文首页](./JobsByGradle/中文首页.png) · [英文搜索](./JobsByGradle/英文搜索.png) · [朋友圈操作](./JobsByGradle/朋友圈操作.png) · [主工程图码](./JobsByGradle/主工程图码.png) · [独立示例 PDF](./JobsByGradle/独立示例PDF.png)

- 组件按 `JobsJava` 加功能名命名。以 `JobsJavaUI` 为例，目录、`:JobsJavaUI`、`JobsJavaUI-debug.aar` 和官网名称对应。13 个库保留原有公开入口和 JNI 符号。宿主、独立示例分别有 136 和 56 处字节码调用，均覆盖 13 库。改名没有改变调用签名。随后 Java 主包的九宫格改用带翻译函数的构造方法，独立示例保留原构造方法。
- 从 Git 跟踪文件和未忽略新文件复制干净工程，不带构建产物及 `local.properties`。在本机 SDK 与已下载依赖下用 `--offline --no-build-cache` 构建，原仓另加 `--rerun-tasks`。13 份 AAR 的清单、编译类与摘要检查通过。独立示例迁到含中文和空格的路径后单独编译，产物逐字节一致。13 段官网接入代码在临时宿主中补充导入和参数后编译通过。
- 原仓和干净副本的 `MediaGridLab.class` 完全相同。反汇编核对了 D8 生成的翻译回调，原仓通过合成方法转调，干净副本直接调用，目标都是 `DemoPanel.t`。原仓 APK 也单独通过了首页、图码和九宫格检查。首次检查遇到模拟器桌面和系统界面无响应，等待恢复后重新冷启动。示例 PDF 切页时再次读取布局成功。
- `:app:verifyDemoInputs` 遍历 19 个分组、173 条路由，检查标题、副标题、导航和区段译文。临时副本中删除「九宫格」英文值并将「朋友圈」英文值改回中文，构建如期失败。[首页语言测试](../app/src/androidTest/java/com/jobs/androidjava/HomeLanguageTest.java) 在 11 种语言下读取 19 个分组、首组标题和两条副标题。英文首屏未检测到汉字。设置改为简体中文后冷启动，随后恢复跟随系统，冷启动显示英文。截图时长按关闭悬浮时钟，结束后重新开启。
- 英文搜索 `Media Grid` 或 `GIFs` 均可进入九宫格。朋友圈的末行空位曾撑高网格，新增用例 `emptySlotsDoNotStretchTheLastRow` 在修复前失败。[JobsJavaMediaGrid](../JobsByGradle/JobsJavaMediaGrid/) 改为用正方形空位，复测通过。首屏可见操作栏，实际点开显示 `Like` 和 `Comment`。本节记录首组回归。后续核查覆盖所有路由首屏，仍需母语审校。
- 本地目录、13 个子站及导出页共 28 个页面版本。源站启用 WebGL，导出站关闭 WebGL。共 1336 项浏览器检查通过。更新测试记录后重新检查 2 个网格页面，其余 26 份 HTML 沿用本轮结果。窄屏调整后检查 144 个视口样本，未发现文字遮挡或横向溢出。未发布远端页面。

## 五、<span id="route-locales">2026-12-26 逐路由多语言验收</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

[逐页截图与文字](./多语言验收/index.html) · [安装包、路由与截图摘要](./多语言验收/验收.json) · [首页英文](./多语言验收/首页-英文.png) · [冷启动简体中文](./多语言验收/首页-简体中文.png) · [世界时钟](./多语言验收/世界时钟.png)

本次在 API 36 arm64 模拟器上从真实宿主按 ID 逐页打开。简体中文、繁体中文、藏文、英文、日文、法文、西班牙文、德文、俄文、韩文和菲律宾语各 173 页，共 1,903 个首屏。每种语言覆盖 108 条已接入、6 条部分实现、6 条子目录以及 53 条待移植说明。结果按语言、路由 ID 与[路由表](<./Android 路由对照表.md>)对齐。待移植页不计作功能实现。

| 入口及源码 | 默认、状态与生命周期 | 已验范围和差异 |
| --- | --- | --- |
| 设置 → 应用语言 · [Preferences.java](../shell/src/main/java/com/jobs/androidjava/shell/Preferences.java) | 默认跟随系统，遍历语言偏好，中文优先识别显式文字变体，菲律宾语兼容 fil。无匹配时沿用英文。手动选择保存在应用偏好。 | 跟随英文系统启动，在设置切换为简体中文，结束进程后冷启动仍为中文。点击时钟验证城市名和时间。为查看首组，截图时将浮窗拖到右下方。[默认位置](./多语言验收/首页-默认位置.png)会遮住部分标题。 |
| [宿主入口](../app/src/main/java/com/jobs/androidjava/MainActivity.java) · [示例面板](../demos/src/main/java/com/jobs/androidjava/demos/DemoPanel.java) | 从应用词典读取标题、动作、提示、动态参数及读屏文字。示例使用当前语言创建，离页清理。待移植页按需打开原始路径，不改源码标识。 | 核对标题、返回键和占位状态。读取显示中的文本控件、提示与无障碍说明。对非中日文检查意外汉字，另外比较跨语种相同的英文片段，修正五个网络示例的文件名式标题。 |
| [联系人](../demos/src/main/java/com/jobs/androidjava/demos/Sections/system-ui/ContactIndexLab.java) · [容器](../demos/src/main/java/com/jobs/androidjava/demos/Sections/micro-apps/ContainerLabs.java) · [远程练习](../demos/src/main/java/com/jobs/androidjava/demos/Sections/live-media/JobsRemoteKitsLab.java) | 非中文界面的中文样例姓名使用拼音。内置网页随当前语言装载，离页释放 WebView。原始文件名、技术专名、协议、用户输入及响应数据保留。 | 可执行脚本的内置页等正文与绘制就绪后取证。本地正文预览关闭脚本，检查输入框、加载进度及成像。远程练习另用本地脚本模拟授权、拒绝、输入、过期和停止。Java 离线包另用 11 种语言模拟 7 个状态分支。 |
| [构建检查](../app/build.gradle) · [逐页测试](../app/src/androidTest/java/com/jobs/androidjava/RouteLanguageTest.java) | 构建检查 19 组、173 条路由及每种语言 769 个界面词条的键集、非空值和格式参数。测试暂时关闭开屏，在退出时恢复语言、开屏和最近使用。 | 在隔离副本故意删除法文值、置空藏文值、将英文替换为中文、修改德文格式参数，构建逐项报错。调试包内的目录和两份词典与源码逐字节一致。 |

- 通过主工程、13 份 AAR、独立接入示例、17 项 JVM 测试、12 项组件设备测试和 2 项宿主设备测试。主应用和 13 个组件的 Lint 合计 0 错误，9 条警告。组件依赖、公开 API 与官网接入示例没有变化。已复核项目官网入口、依赖图及组件验证记录，未发布。
- 模拟器高负载曾出现启动、读取和截图超时。仅纳入复跑成功且图文齐备的批次。窗口为 540 × 960、210 dpi，PixelCopy 保存 270 × 480 JPEG。浏览器检查全部 1,903 张图可解码，并抽查排版。实际检查限首屏和列出的交互，不包含每个滚动位置、弹窗、系统界面、外部服务、实体机或逐句母语审校。

### 5.1、<span id="repeat-route-locales">复验方法</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

从子仓根目录在专用测试设备执行。常规 `verifyJobsOnDevice` 运行首页的全部语言检查和英文逐页检查。下列命令仅运行逐页测试，可将语言参数缩小到单个值。

```bash
./gradlew --no-parallel :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.jobs.androidjava.RouteLanguageTest \
  -Pandroid.testInstrumentationRunnerArguments.jobsLocales=zh-Hans,zh-Hant,bo,en,ja,fr,es,de,ru,ko,tl
```

本次取证直接安装 Debug 主包和测试包，按语言调用测试运行器。在本机先选定专用测试设备。以下以英文为例，取证目录含 `routes.jsonl` 及按目录顺序从 0 编号的截图。Gradle 设备测试可能卸载测试包，先导出再运行其他设备任务。

```bash
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest
adb install -r -t app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -e class com.jobs.androidjava.RouteLanguageTest \
  -e jobsLocales en -e jobsEvidence true \
  com.jobs.androidjava.test/androidx.test.runner.AndroidJUnitRunner
adb exec-out run-as com.jobs.androidjava tar -cf - -C files/route-audit en > build/route-en.tar
```

## 六、<span id="route-themes">2026-12-27 逐路由主题验收</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

[四图对照](./主题验收/index.html) · [安装包、主题、颜色和截图摘要](./主题验收/验收.json) · [冷启动首页](./主题验收/HomeDark.png) · [侧栏](./主题验收/Drawer.png)

在 API 36 arm64 专用模拟器上以简体中文依次打开 19 组 173 条路由。每页先后检查系统深色时固定白天、系统浅色时固定黑夜，以及跟随系统的两种外观。跟随时留在当前页切换一次系统明暗，87 页浅转深、86 页深转浅。共 692 个应用窗口。108 条已接入、6 条部分实现、6 条子目录和 53 条待移植说明分开计数。后者只核对占位页面。

| 入口和源码 | 行为、默认值、持久化和生命周期 | 本轮核验及边界 |
| --- | --- | --- |
| 设置 → 主题切换 · [Preferences.java](../shell/src/main/java/com/jobs/androidjava/shell/Preferences.java) · [宿主](../app/src/main/java/com/jobs/androidjava/MainActivity.java) | 整行循环切换。默认跟随系统，白天与黑夜固定。选择保存在 `jobs-shell` 的 `theme` 整数（0、1、2），刷新后仍在设置页。 | 实际点击[白天](./主题验收/SettingsLight.png)、[黑夜](./主题验收/SettingsDark.png)、[跟随系统](./主题验收/SettingsSystem.png)。冷启动读取上次的黑夜偏好。实点时曾复现换色后只剩遮罩。改为测量时按可用宽度布局，复查换色后菜单宽度等于遮罩宽度的一半。 |
| [颜色表](../shell/src/main/java/com/jobs/androidjava/shell/ShellColors.java) · [原生样式](../app/src/main/res/values/styles.xml) · [悬浮时钟](../shell/src/main/java/com/jobs/androidjava/shell/CatalogFloatingClock.java) | 按应用实际明暗匹配原生主题、窗口、系统栏图标、输入控件、按钮、菜单及浮窗。侧栏按之前的展开状态恢复。 | 逐页校验标题、背景、顶栏文字及表面色、主题强调色。系统绘制的启动帧、权限窗口、输入法和第三方界面由系统或对应应用决定。两个 Android 工程的语义角色一致，具体色值沿用各自色表。 |
| [页面状态](../app/src/main/java/com/jobs/androidjava/ThemeViewState.java) · [示例面板](../demos/src/main/java/com/jobs/androidjava/demos/DemoPanel.java) · [截图保护](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | 同页重建时交接结构、提示和类型匹配的非密码输入框与滚动位置，临时状态不写磁盘。旧菜单和对话框关闭，重新打开读取新主题。 | 单独操作九宫格编辑开关、截图保护、字符串压缩输入框。核对切换后的选中状态、窗口保护标志、文本、焦点与选区，离页后复查窗口标志。密码框不复制。计时、登录示例临时账号和其他页面私有状态可能随重建重置。 |
| [九宫格](../demos/src/main/java/com/jobs/androidjava/demos/Sections/media-and-navigation/MediaGridLab.java) · [JobsJavaPhotoSource](../JobsByGradle/JobsJavaPhotoSource/README.md) | 编辑状态、媒体顺序与相机草稿在同页重建时保留。图库或相机有待返回结果时先交付回调再刷新。真正离页时清理临时文件。 | 打开[白天面板](./主题验收/SheetLight.png)后切换系统外观，旧面板关闭，[九宫格保留编辑状态](./主题验收/GridDark.png)，重新打开显示[黑夜面板](./主题验收/SheetDark.png)。面板关闭不触发相册或相机回调。组件设备测试共 2 项。拍照、外部选择器返回、排序及进程终止后的恢复未做完整实测。 |
| [内嵌页](../demos/src/main/java/com/jobs/androidjava/demos/Sections/micro-apps/ContainerLabs.java) · [远程练习](../demos/src/main/java/com/jobs/androidjava/demos/Sections/live-media/JobsRemoteKitsLab.java) | 自有网页采用宿主提供的背景、文字、控件和强调色。原始照片、视频、二维码及品牌素材保留内容色。 | 设备核对可运行脚本的首屏内嵌页 `color-scheme`。另在桌面浏览器反向设置系统明暗，核对本工程 4 个本地页面 × 11 种语言 × 2 种外观。外部网址不强制改色。 |

- [逐页测试](../app/src/androidTest/java/com/jobs/androidjava/RouteThemeTest.java)在 540 × 960、210 dpi 窗口采集 270 × 480 JPEG。核对 4,132 组原生文本与背景色采样。扫描取最近的可识别不透明底色，九宫格和朋友圈的白色播放标记另有深色半透明背景。已结合截图复核这两处。记录用于定位疑点，不能据此认定所有图层都通过无障碍对比度测试。
- 主工程、13 个组件 AAR、独立接入示例、17 项 JVM 测试、13 项组件设备测试和 3 项宿主设备测试通过。主应用与 13 个组件的 Lint 汇总为 0 错误、9 条警告。应用及测试包摘要与截图批次相符。离线浏览器逐一解码四组截图并检查路由锚点。部分首帧出现视频封面占位、随机验证码差异，或返水页签在布局后才滚动到选中内容。未穷举弹窗、每个滚动位置、实体设备、其他 Android 版本或全部语言与主题的组合。
- 本地浏览器核对项目官网、组件目录与 13 个组件站点，在 390 像素宽度下切换三种模式、验证手动选择刷新后恢复、跟随系统时响应明暗变化。网页偏好保存在浏览器，独立于 App。
- 2026-12-27 在[工程官网](../.官网/index.html)与[本地组件目录](../JobsByGradle/.官网/index.html)及 13 个子站逐页核对三种主题、十种语言与跟随系统。桌面 Chrome 断网实测 320 和 1360 像素、刷新恢复，工程首页另验 390、768 和 1080 像素。[工程偏好](../.官网/preferences.js)使用 `JobsAndroidJavaBaseConfigDemo.main.` 前缀，[组件主题](../JobsByGradle/.官网/Site.js)使用 `jobs.gradle.theme`，[语言控件](../JobsByGradle/.官网/Language.js)使用 `jobs-component-language`。禁用存储时可在当前页切换。
- 已核对[离线词典](../JobsByGradle/.官网/LanguageData.js)和[生成、导出流程](../Scripts/组件官网.mjs/README.md)。目录搜索和筛选、示例选中项及源码在切换时保留。英文模式实测导出页中两类流程图、主要正文与演示反馈。部分语种的技术说明、图表和演示保留原文，未逐句审校或上线。
- 2026-12-28 官网版本区间　[生成器](../Scripts/组件官网.mjs/组件官网.mjs)按各库 `minSdk` 展示 API 区间，[目录](../JobsByGradle/.官网/index.html)取各库的交集。当前 13 个组件均为 `[26, +∞)`。区间随页面加载，无独立偏好或持久化。离线 [**Chrome**](https://www.google.com/chrome/) 核对 14 页，覆盖 320、375、1280 像素、十种语言切换、三种主题与刷新恢复。未发布。
- 2026-12-27 [组件目录分类环图](../JobsByGradle/.官网/index.html)按全量组件清单显示各组数量和占比，百分比独立四舍五入到一位小数。圆心默认显示总数，点选扇区或图例后显示分类及数量并筛选列表，再次点击取消。筛选不改变占比分母，刷新后恢复全部分类，不保存选中项。[绘制与交互](../JobsByGradle/.官网/Scene.js)及[布局](../JobsByGradle/.官网/Site.css)已在 Chrome 离线验证源码和导出页，覆盖 320、390、768、1360 像素、三种主题、十种语言、五组点选、WebGL 和二维回退。见[桌面截图](./JobsByGradle/官网分类占比.png)及[窄屏截图](./JobsByGradle/官网分类占比-窄屏.png)，未做真机或线上验证。

### 6.1、<span id="repeat-route-themes">复验方法</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

普通 `verifyJobsOnDevice` 只抽查两条路由的固定明暗，不改设备模式。全量检查使用专用模拟器，先指定 `ANDROID_SERIAL` 并确认初始模式为 `no`。下面的命令会切换该模拟器的系统外观。依次检查操作状态和四种画面。每次均须见到 `OK (1 test)`，在下一次设备构建卸载应用前导出。若中断，检查并恢复原系统设置。

```bash
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest
adb install -r -t app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
(
  set -e
  test "$(adb shell cmd uimode night)" = "Night mode: no"
  trap 'adb shell cmd uimode night no' EXIT
  for mode in state dark light follow; do
    if [ "$mode" = light ]; then adb shell cmd uimode night yes; else adb shell cmd uimode night no; fi
    adb shell am instrument -w -e class com.jobs.androidjava.RouteThemeTest \
      -e jobsThemeAudit "$mode" com.jobs.androidjava.test/androidx.test.runner.AndroidJUnitRunner
  done
  adb exec-out run-as com.jobs.androidjava tar -cf - -C files/theme-audit dark light follow > build/route-themes.tar
)
```

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
