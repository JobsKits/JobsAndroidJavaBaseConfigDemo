# <span id="前言">Android 路由对照表</span>

![Jobs出品，必属精品](https://picsum.photos/1500/400)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#jobs-toc-heading-1)
- [一、范围](#jobs-toc-heading-2)
- [二、逐路由](#jobs-toc-heading-3)

</details>
<!-- jobs-toc:end -->

---

## <span id="jobs-toc-heading-1" data-jobs-toc="v2">🔥 前言</span><!-- jobs-toc:heading-end -->

> 当前总行数：187（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

与 [Swift UIKit App 骨架资产盘点](<../../JobsBaseConfig@JobsSwiftBaseConfigDemo/.项目相关报告/App骨架功能盘点.md>) 使用同一控制器 ID。Swift 目录 18 组、144 个一级路由按当前源码逐条核对。两个 Android 工程各追加 25 个二级入口，另含「九宫格」「朋友圈」「离线消息与回执」和「JobsRemoteKits」四个入口，共 173 条。截至 2026-12-26，已按[随包目录](../shell/src/main/assets/catalog.json)核对 19 组、148 个一级入口和 25 个二级入口。下表列出 Java 示例源码，已拆分的功能可沿链接查看 [JobsByGradle](../JobsByGradle/README.md) 中的组件。执行范围见 [App 骨架资产盘点](<./Android App 骨架资产盘点.md>)。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、范围 <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a></span><!-- jobs-toc:heading-end -->

| 已接入 | 部分实现 | 子目录 | 待移植 | 总计 |
| --- | --- | --- | --- | --- |
| 108 | 8 | 6 | 51 | 173 |

「已接入」对应可执行的本地实现或平台适配。「部分实现」对应具体行为受平台接口或演示环境限制。源码接通与运行回归见资产盘点。 [路由注册](../demos/src/main/java/com/jobs/androidjava/demos/DemoRegistry.java)

[明暗主题实屏](./主题验收/index.html)按下表顺序逐条对应。每条均包含固定白天、固定黑夜和跟随系统切换前后的画面。部分实现、子目录和待移植说明仅按当前可见内容核查。[验证边界](<./Android App 骨架资产盘点.md#route-themes>)

[多语言实屏](./多语言验收/index.html)按本表的路由 ID 和实现状态逐项对应。每条路由可比较 11 种语言的首屏和界面文字。Swift 入口列保留原名，Android 的网络示例标题使用本地化操作名。子目录和待移植说明分别计数。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、逐路由 <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a></span><!-- jobs-toc:heading-end -->

| Android 简体中文分组 | Swift UIKit 入口 | 控制器 ID | 状态 | 本工程 | Swift |
| --- | --- | --- | --- | --- | --- |
| 基础功能与导航容器 | 九宫格 | `media-grid` | 已接入 | [示例](../demos/src/main/java/com/jobs/androidjava/demos/Sections/media-and-navigation/MediaGridLab.java) · [JobsJavaMediaGrid](../JobsByGradle/JobsJavaMediaGrid/) | — |
| 基础功能与导航容器 | 朋友圈 | `media-grid-moments` | 已接入 | [示例](../demos/src/main/java/com/jobs/androidjava/demos/Sections/media-and-navigation/MediaGridLab.java) · [JobsJavaMediaGrid](../JobsByGradle/JobsJavaMediaGrid/) | — |
| 微应用与容器技术学习 | 微应用 / 微程序：JS 与 Native 白名单桥接 | `JobsMicroApplicationDemoVC` | 已接入 | [ContainerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/micro-apps/ContainerLabs.java) | — |
| 微应用与容器技术学习 | 应用多开：宿主内独立账号会话 | `JobsMultiSessionDemoVC` | 已接入 | [ContainerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/micro-apps/ContainerLabs.java) | — |
| 微应用与容器技术学习 | mPaaS：平台能力协议与本地适配器 | `JobsMPaaSDemoVC` | 部分实现 | [ContainerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/micro-apps/ContainerLabs.java) | — |
| 微应用与容器技术学习 | 沙箱环境：命名空间文件与越界拒绝 | `JobsSandboxDemoVC` | 已接入 | [ContainerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/micro-apps/ContainerLabs.java) | — |
| 微应用与容器技术学习 | PWA：原生离线包与 Service Worker | `JobsPWADemoVC` | 部分实现 | [ContainerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/micro-apps/ContainerLabs.java) | — |
| 数据库 | [**JobsMobileDB**](../demos/src/main/java/com/jobs/androidjava/demos/Sections/database/README.md) | `JobsMobileDBDemo` | 已接入 | [MobileDatabaseLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/database/MobileDatabaseLab.java) · [JobsJavaMobileDB](../JobsByGradle/JobsJavaMobileDB/) | — |
| 数据库 | Core Data本地数据库示例 | `JobsCoreDataDemoVC` | 已接入 | [DatabaseLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/database/DatabaseLabs.java) | — |
| 数据库 | FMDB示例 | `FMDBDemoVC` | 已接入 | [DatabaseLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/database/DatabaseLabs.java) | — |
| 数据库 | Realm示例 | `JobsRealmDemoVC` | 已接入 | [DatabaseLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/database/DatabaseLabs.java) | — |
| 数据库 | WCDB 示例 | `WCDBDemoVC` | 已接入 | [DatabaseLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/database/DatabaseLabs.java) | — |
| 数据库 | ObjectBox | `ObjectBoxDemoVC` | 已接入 | [DatabaseLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/database/DatabaseLabs.java) | — |
| 系统能力与硬件通信 | 应用间跳转 | `JobsAppJumpDemoVC` | 已接入 | [ToolLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) | — |
| 系统能力与硬件通信 | Rust OCR 离线识别 | `JobsRustOCRDemoVC` | 待移植 | — | — |
| 系统能力与硬件通信 | ARKit · 空间实验室 | `JobsARKitDemoVC` | 待移植 | — | — |
| 系统能力与硬件通信 | Core Text 排版实验 | `CoreTextLearningDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 系统能力与硬件通信 | 设备越狱风险检测与业务门禁 | `JobsDeviceGuardDemoVC` | 已接入 | [ToolLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) | — |
| 系统能力与硬件通信 | 本地录音与音频管理 | `JobsAudioRecorderDemoVC` | 待移植 | — | — |
| 系统能力与硬件通信 | 语音消息与倍速播放 | `JobsVoicePlaybackDemoVC` | 待移植 | — | — |
| 系统能力与硬件通信 | 📶 JobsBluetooth 全能力 Demo | `JobsBluetoothDemoVC` | 待移植 | — | — |
| 系统能力与硬件通信 | 🧭 CoreMotion DSL Demo | `JobsCoreMotionDemoVC` | 待移植 | — | — |
| 系统能力与硬件通信 | 🪟 SceneDelegate 多场景与窗口会话 | `JobsSceneDelegateDemoVC` | 待移植 | — | — |
| 系统能力与硬件通信 | 📳 动作切换 App 图标 | `JobsMotionAppIconDemoVC` | 待移植 | — | — |
| 系统能力与硬件通信 | 📸 截屏后 Tips 提示 | `JobsScreenshotTipsDemoVC` | 待移植 | — | — |
| 系统能力与硬件通信 | 🙈 禁止截屏：敏感内容保护 | `JobsScreenshotProtectionDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 系统能力与硬件通信 | 📱 全局横竖屏切换 | `JobsLandscapeSwitchDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 系统能力与硬件通信 | 📋 系统剪贴板及粘贴提示 | `JobsClipboardCueDemoVC` | 已接入 | [ToolLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) · [JobsJavaClipboard](../JobsByGradle/JobsJavaClipboard/) | — |
| 系统能力与硬件通信 | 📱 iOS Widget | `JobsWidgetDemoVC` | 待移植 | — | — |
| 计时器与动画 | 🐯 节流防抖 | `JobsWorkerDemoVC` | 已接入 | [TimerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) · [JobsJavaTimer](../JobsByGradle/JobsJavaTimer/) | — |
| 计时器与动画 | 🧠 任务中枢@TaskCenter | `TaskCenterComponentDemoVC` | 已接入 | [ExtraLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java) | — |
| 计时器与动画 | ⏰ JobsSwiftTimer | `TimerDemoVC` | 已接入 | [TimerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) · [JobsJavaTimer](../JobsByGradle/JobsJavaTimer/) | — |
| 计时器与动画 | 🛠️ Jobs时间管理大师 | `JobsTimerMgrDemoVC` | 已接入 | [TimerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) · [JobsJavaTimer](../JobsByGradle/JobsJavaTimer/) | — |
| 计时器与动画 | 🎲 时时彩@单页面管理多个Timer | `JobsMultiTimerTableDemoVC` | 已接入 | [ExtraLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java) | — |
| 计时器与动画 | 动态时钟图标｜顺/逆时针 | `JobsImageRotationDemoVC` | 已接入 | [TimerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) | — |
| 计时器与动画 | 🏷️ 动效数字按钮 | `AnimatedButtonNumberDemoVC` | 已接入 | [TimerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) | — |
| 计时器与动画 | 🐎 跑马灯 / 🛞 轮播图 | `JobsMarqueeDemoVC` | 已接入 | [TimerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) | — |
| 计时器与动画 | 下拉头像为轮播图 | `JobsAvatarHistoryDemoVC` | 已接入 | [BusinessLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) · [JobsJavaAvatar](../JobsByGradle/JobsJavaAvatar/) | [JobsJavaPhotoSource](../JobsByGradle/JobsJavaPhotoSource/) 提供相册和照相入口，头像组件处理展开手势和 Media3 轮播 |
| 计时器与动画 | 💥 倒计时按钮 | `JobsCountdownDemoVC` | 已接入 | [TimerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) · [JobsJavaTimer](../JobsByGradle/JobsJavaTimer/) | — |
| 计时器与动画 | 时钟 | `ClockDemoVC` | 已接入 | [TimerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) | — |
| 计时器与动画 | 🎲 抽奖轮盘@仿系统减速曲线 | `LuckyWheelDemoVC` | 已接入 | [ExtraLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java) | — |
| 计时器与动画 | 🧧 红包雨 | `RedPacketRainDemoVC` | 已接入 | [ExtraLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java) | — |
| 计时器与动画 | 💣 任意UIView.layer@导火索倒计时效果 | `JobsCountdownLayerDemoVC` | 已接入 | [TimerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) · [JobsJavaTimer](../JobsByGradle/JobsJavaTimer/) | — |
| 计时器与动画 | 系统进度条 | `JobsSysProgressDemoVC` | 已接入 | [TimerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) | — |
| 计时器与动画 | 自定义进度条（进度值+前进方向） | `JobsProgressDemoVC` | 已接入 | [TimerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) | — |
| 文本标签 | 🏷️ 动效数字标签 | `AnimationEffectLabelDemoVC` | 已接入 | [TimerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) | — |
| 文本标签 | 🏷️ UILabel+Scrolling｜四种定尺寸文字策略 | `UILabelScrollingDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 文本标签 | 🏷️ UILabel / UIButton.titleLabel 表现列表 | `JobsLabelBehaviorDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 文本标签 | 🏷️ 可交互自定义 Label | `JobsInteractiveLabelDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 文本标签 | • 带小圆点文本及对齐 | `JobsBulletTextDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 文本标签 | 🔄 UILabel 文字旋转 | `JobsLabelRotationDemoVC` | 已接入 | [ExtraLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java) | — |
| 阿里巴巴矢量图标库 | JobsIconfont｜图片、图标字体与文字字体 | `JobsIconfontDemoListVC` | 子目录 | 同主导航 | — |
| 阿里巴巴矢量图标库 | ↳ 远程图片与错误兜底 | `JobsIconfontDemoListVC.remoteImage` | 待移植 | — | — |
| 阿里巴巴矢量图标库 | ↳ 列表复用与防串图 | `JobsIconfontDemoListVC.reuse` | 待移植 | — | — |
| 阿里巴巴矢量图标库 | ↳ 缓存命中、清理与重载 | `JobsIconfontDemoListVC.cache` | 待移植 | — | — |
| 阿里巴巴矢量图标库 | ↳ Icon Font / Unicode / UIImage | `JobsIconfontDemoListVC.iconFont` | 待移植 | — | — |
| 阿里巴巴矢量图标库 | ↳ 阿里妈妈文字字体 | `JobsIconfontDemoListVC.textFont` | 待移植 | — | — |
| 第三方框架 | 🔽 下拉三角小菜单 | `FSPopoverDemoVC` | 待移植 | — | — |
| 第三方框架 | 🏞️ 利用第三方进行图片加载 | `PicLoadDemoVC` | 待移植 | — | — |
| 第三方框架 | 🍚 选择器 | `BRPickerDemoVC` | 已接入 | [ToolLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) | — |
| 第三方框架 | 🌛 朋友圈@GKPhotoBrowserByUIKit | `GKPhotoBrowserByUIKitDemoVC` | 待移植 | — | — |
| 第三方框架 | 🌛 朋友圈@GKPhotoBrowserByTexture | `GKPhotoBrowserByTextureSwiftSupportDemoVC` | 待移植 | — | — |
| 第三方框架 | 📖 Texture | `ComponentKitLikeKitchenSinkVC` | 待移植 | — | — |
| 第三方框架 | 📅 日历 | `LunarDemoVC` | 已接入 | [ToolLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) | — |
| 第三方框架 | 📊 Excel | `XLSXDemoVC` | 待移植 | — | — |
| 第三方框架 | 🪵 PDF | `PDFDemoVC` | 已接入 | [ExtraLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java) · [JobsJavaPDF](../JobsByGradle/JobsJavaPDF/) | — |
| 第三方框架 | 😝 PromiseKit | `PromiseKitDemoVC` | 待移植 | — | — |
| 第三方框架 | 🧒 Lottie动画 | `LottieDemoVC` | 待移植 | — | — |
| 第三方框架 | ☠️ 骨架屏 | `SkeletonViewDemoVC` | 待移植 | — | — |
| 第三方框架 | 🌹 弹出方式 | `SwiftEntryKitDemoVC` | 待移植 | — | — |
| 第三方框架 | 💬 LiveChat | `LiveChatDemoVC` | 待移植 | — | — |
| 网络请求 | 🌍 JobsNetworking 公共网络接口 | `JobsNetworkingListDemoVC` | 子目录 | 同主导航 | — |
| 网络请求 | ↳ Demo@ 请求接口.swift | `JobsNetworkingListDemoVC.requestAPI` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) · [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/) | — |
| 网络请求 | ↳ Demo@ 上传文件.swift | `JobsNetworkingListDemoVC.uploadFile` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) · [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/) | — |
| 网络请求 | ↳ Demo@ 同步并发请求.swift | `JobsNetworkingListDemoVC.concurrentRequests` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) · [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/) | — |
| 网络请求 | ↳ Demo@ 下载文件到本地.swift | `JobsNetworkingListDemoVC.downloadToLocal` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) · [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/) | — |
| 网络请求 | ↳ Demo@ 一般数据请求.swift | `JobsNetworkingListDemoVC.generalRequest` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) · [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/) | — |
| 网络请求 | 🌍 JobsNetworking 本地模拟数据 | `JobsNetworkingDemoVC` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) | — |
| 网络请求 | 🐒 猿题库网络请求框架@Objc | `YTKNetworkDemoVC` | 子目录 | 同主导航 | — |
| 网络请求 | ↳ GET | `YTKNetworkDemoVC.GET` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) · [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/) | — |
| 网络请求 | ↳ POST | `YTKNetworkDemoVC.POST` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) · [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/) | — |
| 网络请求 | ↳ PUT | `YTKNetworkDemoVC.PUT` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) · [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/) | — |
| 网络请求 | ↳ DELETE | `YTKNetworkDemoVC.DELETE` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) · [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/) | — |
| 网络请求 | ↳ PATCH | `YTKNetworkDemoVC.PATCH` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) · [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/) | — |
| 网络请求 | ↳ HEAD | `YTKNetworkDemoVC.HEAD` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) · [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/) | — |
| 网络请求 | ↳ OPTIONS | `YTKNetworkDemoVC.OPTIONS` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) · [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/) | — |
| 网络请求 | ↳ CONNECT | `YTKNetworkDemoVC.CONNECT` | 部分实现 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) | — |
| 网络请求 | ↳ TRACE | `YTKNetworkDemoVC.TRACE` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) · [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/) | — |
| 网络请求 | ↔️ WebSocket 双向通信 | `JobsWebSocketDemoVC` | 已接入 | [LanChatLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/LanChatLab.java) · [JobsJavaNetworking](../JobsByGradle/JobsJavaNetworking/) | 可编辑局域网地址、双向文本 |
| 网络请求 | 🛜 Moya网络请求框架 | `MoyaDemoVC` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) | — |
| 网络请求 | 🛜 Alamofire网络请求框架 | `AFDemoVC` | 已接入 | [NetworkLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) | — |
| 设备适配 | 🚀 Unity | `UnityDemoVC` | 部分实现 | [EngineBridgeLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/device-integrations/EngineBridgeLab.java) | — |
| 设备适配 | 🐦 Swift ➤ Flutter | `FlutterDemoVC` | 部分实现 | [EngineBridgeLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/device-integrations/EngineBridgeLab.java) | — |
| 直播项目相关 | JobsRemoteKits | `JobsRemoteKitsDemo` | 已接入 | [JobsRemoteKitsLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/live-media/JobsRemoteKitsLab.java) | — |
| 直播项目相关 | ⏺️ 本地录制到系统相册 | `HKLocalRecordVC` | 待移植 | — | — |
| 直播项目相关 | 🌘 直播间@滚动留言 | `LiveCommentDemoVC` | 待移植 | — | — |
| 直播项目相关 | 📺 直播推流 | `HKLiveVC` | 待移植 | — | — |
| 直播项目相关 | 📹 播放器@BMPlayer(🛜 网络流量监控) | `BMPlayerDemoVC` | 待移植 | — | — |
| 直播项目相关 | 📹 播放器@PNPlayer | `PNPlayerDemoVC` | 待移植 | — | — |
| 炫技特效 | 🗜️ UITableViewCell的折叠效果 | `FoldTableDemoVC` | 待移植 | — | — |
| 炫技特效 | 👛 钱包卡片效果 | `JobsWalletDemoVC` | 待移植 | — | — |
| 炫技特效 | ☁️ 镂空特效 | `TransparentRegionVC` | 待移植 | — | — |
| 炫技特效 | 🧩 打马赛克 | `MosaicDemoListVC` | 子目录 | 同主导航 | — |
| 炫技特效 | ↳ 整图粗细马赛克 | `MosaicDemoListVC.wholeImage` | 待移植 | — | — |
| 炫技特效 | ↳ 手势涂抹马赛克 | `MosaicDemoListVC.brush` | 待移植 | — | — |
| 炫技特效 | 👍 长按点赞冒泡 | `JobsLongPressLikeDemoVC` | 待移植 | — | — |
| 炫技特效 | 🔴 抖音双球刷新动画 | `JobsDouyinRefreshDemoVC` | 待移植 | — | — |
| 炫技特效 | 🌍 球形特效（可拖动点选） | `SphereDemoVC` | 已接入 | [ExtraLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java) | — |
| 炫技特效 | 🔘 不规则形状按钮 | `IrregularButtonDemoVC` | 已接入 | [ExtraLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java) | — |
| 炫技特效 | 🃏 GXCard 式滑动卡片堆 | `JobsCardStackDemoVC` | 待移植 | — | — |
| 炫技特效 | ↕️ 指定 Y 区间拖动并吸附 | `JobsDockingScrollDemoVC` | 已接入 | [ExtraLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java) | — |
| 炫技特效 | 🧭 苹果滑动开锁@带骨架屏的呼吸效果 | `SlideToUnlockDemoVC` | 待移植 | — | — |
| 炫技特效 | 🔒 手势解锁 | `GestureUnlockDemoVC` | 待移植 | — | — |
| 炫技特效 | ⏱️ 仪表盘 | `FTDashboadDemoVC` | 已接入 | [TimerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) | — |
| 系统控件 | 🔘 按钮的替代解决方案 | `JobsButtonDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 系统控件 | 🔘 按钮 | `UIButtonDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 系统控件 | 🔘 依据状态为按钮设置不同背景颜色 | `UIButtonBackgroundColorDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 系统控件 | 🌞 BaseWebView | `BaseWebViewDemoVC` | 已接入 | [ContainerLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/micro-apps/ContainerLabs.java) | — |
| 系统控件 | ✍️ UITextField | `UITextFieldDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 系统控件 | ✍️ UITextView | `UITextViewDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 系统控件 | ✍️ 手写板｜本地保存与离开确认 | `JobsHandwritingDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 系统控件 | 🗄️ UITableView | `EmptyTableViewDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 系统控件 | 联系人字母索引 | `JobsContactIndexDemoVC` | 已接入 | [ContactIndexLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/system-ui/ContactIndexLab.java) | 独立列表、A–Z／# 索引和姓名头像 |
| 系统控件 | 🗄️ UITableView设置圆角和边距 | `UITableViewCellCornerDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 系统控件 | 🗄️ UICollectionView | `EmptyCollectionViewDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 系统控件 | 💬 JobsSwiftComment | `JobsSwiftCommentDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 系统控件 | 🔍 JobsSwiftSearcher | `JobsSwiftSearcherDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 系统控件 | 👆 3D Touch / Context Menu | `JobsContextMenuDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 系统控件 | 😂 按钮完全覆盖在 Cell 上 | `JobsButtonCoverCellDemoListVC` | 子目录 | 同主导航 | — |
| 系统控件 | ↳ UITableViewCell 形式 | `JobsButtonCoverCellDemoListVC.tableView` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 系统控件 | ↳ UICollectionViewCell 形式 | `JobsButtonCoverCellDemoListVC.collectionView` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 系统控件 | 🧭 系统导航栏@富文本标题 | `JobsNavigationDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 实用工具集 | 🪲 JobsDebugPanel 调试面板与环境切换 | `JobsDebugPanelDemoVC` | 待移植 | — | — |
| 实用工具集 | 📢 本地通知 | `LocalNotificationDemoVC` | 待移植 | — | — |
| 实用工具集 | 🧹 JobsSwiftRefresher | `JobsSwiftRefresherDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) · [JobsJavaRefresh](../JobsByGradle/JobsJavaRefresh/) | 共用一组选项的横向／竖向刷新演示 |
| 实用工具集 | ⌨️ 键盘 | `KeyboardDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 实用工具集 | 📷 相机/相册/录像与照片滤镜 | `PhotoAlbumDemoVC` | 部分实现 | [ToolLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) | — |
| 实用工具集 | 🔐 图片加盐后转字符串存取 | `JobsSaltedImageStoreDemoVC` | 待移植 | — | — |
| 实用工具集 | 🎲 随机数测试模块 | `JobsRandomNumberDemoVC` | 已接入 | [ToolLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) | — |
| 实用工具集 | 🌍 JobsSwiftCountryCodeCtrl | `JobsSwiftCountryCodeCtrlDemoVC` | 待移植 | — | — |
| 实用工具集 | 📅 JobsSwiftCalendar | `JobsSwiftCalendarDemoVC` | 已接入 | [ToolLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) | — |
| 实用工具集 | 📊 JobsSwiftExcel｜任意冻结列与四种文字策略 | `JobsSwiftExcelDemoVC` | 待移植 | — | — |
| 实用工具集 | 🔥 JobsSwiftPatch | `JobsSwiftPatchDemoVC` | 待移植 | — | — |
| 实用工具集 | 🕹️ ControlEvents | `JobsControlEventsDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 实用工具集 | ➕ 数字步进输入 | `JobsSwiftNumberStepperDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 实用工具集 | 图形验证码 | `JobsSwiftGraphicCaptchaDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 实用工具集 | 🌍 JobsTabBarCtrl | `TabBarDemoVC` | 待移植 | — | — |
| 实用工具集 | 🏷️ Toast | `ToastDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 实用工具集 | ⚠️ 系统的弹出框 | `UIAlertDemoVC` | 已接入 | [ControlLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) | — |
| 实用工具集 | 🐎 二维码/条形码 | `QRCodeDemoVC` | 已接入 | [ExtraLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ExtraLabs.java) · [JobsJavaBarcode](../JobsByGradle/JobsJavaBarcode/) | — |
| 实用工具集 | 👮 中国大陆公民身份证号码校验 | `CNIDDemoVC` | 已接入 | [ToolLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) | — |
| 实用工具集 | 🧧 TraitChange | `TraitChangeDemoVC` | 待移植 | — | — |
| 实用工具集 | 🚀 JobsOpen | `JobsOpenDemoVC` | 已接入 | [ToolLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) | — |
| 实用工具集 | SnapKit 约束动画 | `SnapKitAnimationDemoVC` | 待移植 | — | — |
| 一些常见功能模块页面 | 消息 | `MessageListDemoVC` | 已接入 | [BusinessLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) · [JobsJavaMessages](../JobsByGradle/JobsJavaMessages/) | 普通站内信与进阶消息弹窗 |
| 一些常见功能模块页面 | 📝 图文发帖编辑与草稿存取 | `JobsPostDraftDemoVC` | 已接入 | [BusinessLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) | — |
| 一些常见功能模块页面 | 🔥 编辑个人资料 | `LGOEditProfileDemoVC` | 已接入 | [BusinessLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) | — |
| 一些常见功能模块页面 | 🏠 首页联动 | `HomeLinkageDemoListVC` | 子目录 | 同主导航 | — |
| 一些常见功能模块页面 | ↳ 🏠 首页联动 | `HomeLinkageDemoListVC.cashback` | 部分实现 | [HomeLinkageLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/feature-pages/HomeLinkageLab.java) | 页签点击／横滑与菜单联动已接入，Swift 下拉刷新与渐变指示器待对齐 |
| 一些常见功能模块页面 | ↳ 🧭 首页联动切换子页面@Pod | `HomeLinkageDemoListVC.linkageMenu` | 已接入 | [HomeLinkageLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/feature-pages/HomeLinkageLab.java) | 子目录仅显示标题，支持三种分栏与菜单联动 |
| 一些常见功能模块页面 | 🔑 JobsAppDoor｜双风格认证 | `JobsAppDoorDemoVC` | 已接入 | [BusinessLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) · [JobsJavaAuth](../JobsByGradle/JobsJavaAuth/) | 认证组件提供表单，宿主模拟账号流程 |
| 分段导航 | 首页联动 | `CashbackRootVC` | 部分实现 | [HomeLinkageLab.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/feature-pages/HomeLinkageLab.java) | 页签点击／横滑与菜单联动已接入，Swift 下拉刷新与渐变指示器待对齐 |
| 富文本/普通文本处理 | 📚 Markdown 文档浏览器 | `JobsMarkdownDocumentsDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 富文本/普通文本处理 | 🌋 富文本 | `RichTextDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 富文本/普通文本处理 | 🌋 普通文本和富文本的融合数据类型 | `JobsTextDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 富文本/普通文本处理 | 🗜️ 字符串压缩、解压 | `JobsStringCompressionDemoVC` | 已接入 | [ToolLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) | — |
| 安全推页面（高度自定义） | 🧩 UIView支持上下左右Push和原路返回 | `JobsViewPushDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 安全推页面（高度自定义） | 🗂️ 侧滑抽屉：方向、比例与跟随模式 | `JobsSideDrawerDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 安全推页面（高度自定义） | ⛑️ 支持上下左右安全Push和原路返回 | `SafetyPushDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 安全推页面（高度自定义） | ⛑️ 安全Present | `SafetyPresentDemoVC` | 已接入 | [ParityLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ParityLabs.java) | — |
| 其他 | 📦 本地 SPM 综合能力 | `SwiftPackageManagerDemoVC` | 待移植 | — | — |
| 其他 | 🛢️ 解码 | `SafeCodableDemoVC` | 已接入 | [ToolLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) | — |
| 其他 | ❄️ 雪花算法 | `SnowflakeDemoVC` | 已接入 | [ToolLabs.java](../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) | — |

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
