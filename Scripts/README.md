# <span id="前言">工程脚本</span>

![Jobs出品，必属精品](https://picsum.photos/1500/400)

## 🔥 前言

> 当前总行数：15（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

- [Fastlane 本地任务](./fastlane/README.md) · [macOS](./fastlane/【MacOS】🚀Fastlane.command/README.md) 与 [Windows](./fastlane/【WindowsOS】🚀Fastlane.ps1/README.md) 均可检查 SDK、运行 JVM 单测或构建 Debug APK。
- [项目级 Skills 安装](./ScriptsByAI.command/README.md) 使用 Node.js、npx 和 Skills CLI 安装并更新本工程需要的规则。
- [应用启动巡检](./【MacOS】🧪设备巡检.command/README.md) 使用 macOS 的 zsh 和 Android SDK 的 ADB，在指定真机或模拟器启动本工程并保存界面树、截图和结果。 [平板选机与窗口复核](./【MacOS】🧪设备巡检.command/README.md#tablet-check)
- [组件官网](./组件官网.mjs/README.md) 同步组件说明与页面，核对真实调用和测试记录，导出公开站点。

Gradle Wrapper 继续从工程根目录启动，Windows 使用 `gradlew.bat`。

## 一、<span id="dependency-graph">官网依赖图谱</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

[生成器](./dependency-graph.mjs)使用 [**Node.js**](https://nodejs.org) 内置模块离线读取 settings.gradle、JobsByGradle/modules.gradle、主工程与独立示例的 build.gradle。[Gradle 同步任务](./dependency-graph.gradle)挂在主工程 `:app:preBuild` 和 `verifyJobsByGradle` 之前。可用 `./gradlew syncJobsDependencyGraph` 单独触发。构建机的 PATH 没有 Node.js 时会警告并跳过图谱任务。同步异常会报告警告，清单无效时沿用上一版。发布前以只读核验结果为准。

静态读取 Groovy 的字面量项目依赖和 Maven 坐标，含 JVM 测试、设备测试及独立 Example/consumer。直连从 app 计算，组件数只计本仓公共库。动态配置、新的声明写法与版本冲突需先扩展读取器和测试。版本取自声明，未解析运行时传递依赖，故 `resolved` 为 `null`。

从仓库根执行以下命令。第一条按需创建或更新[唯一底稿](../.官网/Dependencies/graph.json)，内容不变不重写。第二条只读，文件缺失或落后时返回非零。第三条在临时副本中[验证生成与失败保护](./dependency-graph.test.mjs)。

```shell
node Scripts/dependency-graph.mjs
node Scripts/dependency-graph.mjs --check
node --test Scripts/dependency-graph.test.mjs
```

[项目官网](../.官网/index.html)展示依赖上下游。自动化读取时先核对 `schemaVersion` 为 1。`specs` 记录相对路径和声明，`edges` 每行依次为使用方、依赖方。`direct` 是宿主直连，`internal` 是本地公共组件。双击预览用的 `offline.js` 可随时重建，不提交或发布。

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
