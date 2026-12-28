# JobsAndroidJavaBaseConfigDemo · AI 协作规约

[![Android Java](https://img.shields.io/badge/Android-Java-14765d?logo=android)](https://developer.android.com/)

![Jobs出品，必属精品](https://picsum.photos/1500/400)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#%E5%89%8D%E8%A8%80)
- [一、语言与模块边界](#language)
- [二、页面与数据](#behavior)
- [三、验收和交付](#verification)
- [四、按差异同步官网](#website-sync)

</details>
<!-- jobs-toc:end -->

---

## 🔥 <span id="前言">前言</span>

> 当前总行数：27（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

本仓是一套独立的原生 Android Java 工程。开始前查阅[蓝皮书](./README.md)、[资产盘点](<./.项目相关报告/Android App 骨架资产盘点.md>)、[路由表](<./.项目相关报告/Android 路由对照表.md>)和目标目录的规约。存在 `.codegraph/` 时先用 CodeGraph 定位真实调用方。核对工作树和所有权，保留已有改动。

## 一、<span id="language">语言与模块边界</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

- Jobs 自建的 App、组件、测试与[独立示例](./JobsByGradle/Example/README.md)均使用 Java。禁止引用 Kotlin 工程的 Jobs 组件或复制其编译产物。只有明确要求的互调教学 Demo 可以例外，必须隔离源码、范围和验收，保留普通模块的语言检查。
- 使用原生 Java 与 Android Views。可取消任务保留句柄，在页面离开时解除监听、停止计时并释放播放器。不要为本仓添加 Kotlin 插件、扩展或委托层。
- [app](./app/) 负责应用入口，[shell](./shell/) 负责路由资源、语言与外观，[demos](./demos/) 持有页面、权限、业务状态及回调。[JobsByGradle](./JobsByGradle/AGENTS.md) 只依赖平台、声明的外部依赖及下层库。公开签名引用的库用 `api`，内部实现用 `implementation`。
- 先检查同名 API 和调用场景，按可单独使用的功能拆分。模块名统一为 `JobsJava` 加功能名，目录、Gradle 项目名、AAR 基名及官网同名，例如 `JobsJavaUI`。保留可兼容的业务 API、路由 ID 与 JNI 符号。新增组件要登记[清单](./JobsByGradle/modules.gradle)、宿主和独立示例。App 与组件只通过公开接口协作。跨工程对照行为，不要求另一仓参与构建。
- 仅维护 Jobs 自有源码。不得手改第三方实现、原生二进制、构建输出或生成的网页。保留许可证和原生包校验记录。路径以工程为基准，禁止提交本机 SDK 路径、密钥和真实账户。

## 二、<span id="behavior">页面与数据</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

- 保留 [catalog.json](./shell/src/main/assets/catalog.json) 的稳定 ID、顺序与搜索入口。改动路由、默认值、权限、状态恢复、持久化或离页清理时同步资产盘点和路由表。主工程登录示例现有口令下限为 4 位，宿主传入策略。
- 使用主题色和本地化资源，检查夜间模式、语言改变、旋转、返回及重复进入。UI 变更回到主线程，页面退出后忽略旧回调。数据库只在私有目录用模拟数据验证，JNI 入口、ABI 与压缩规则一并核对。
- 首页分组和路由标题放入[标题词典](./shell/src/main/assets/titles.json)，副标题、导航、区段、按钮及无障碍说明复用[界面词典](./shell/src/main/assets/ui-strings.json)。保留原路由 ID 和原文检索。修改目录时检查 11 种语言，运行 `:app:verifyDemoInputs` 和 `:app:connectedDebugAndroidTest`，用英文和简体中文检查搜索、详情与重启恢复。
- 组件变更先补契约测试，再核对主工程入口、最小接入、独立说明和官网。具体步骤见[生成与核验](./Scripts/组件官网.mjs/README.md)。本地编辑 Markdown 保留 `[toc]`，沿用[目录过滤器](./.jobs-markdown-toc/README.md)。

## 三、<span id="verification">验收和交付</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

使用工程自带 Wrapper，JDK 25、JVM 17 和 [SDK 清单](./gradle/android-sdk-packages.txt)。先跑受影响的库，再在仓库根验证。设备任务只使用已授权的测试设备，先用 `adb devices -l` 核对目标。

```bash
./gradlew verifyJobsByGradle
./gradlew -p JobsByGradle/Example :consumer:assembleDebug
./gradlew --no-parallel verifyJobsOnDevice
node Scripts/组件官网.mjs/组件官网.mjs --check
node .jobs-markdown-toc/MarkdownToc.mjs verify
```

有代码变更先按脚本说明在实测后更新验证记录。区分编译、单测、模拟器、真机与远端验收。记录失败和未测项，不用生成页面替代设备测试。未经授权不提交、推送或发布。

## 四、<span id="website-sync">按差异同步官网</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

- 每次项目代码有变更，同轮对照 [**Git**](https://git-scm.com/) 的 `git status --short`、`git diff --name-status` 与 `git diff --cached --name-status`，覆盖未跟踪、移动和删除。已提交的区间用明确的基线和目标核对。只检查并更新受影响的入口、行为与说明，无可见影响时记录判断依据，保留其他改动。
- [项目官网](./.官网/index.html)使用完整名称 `JobsAndroidJavaBaseConfigDemo`。组件 API、接入或验证变化同步该包说明、示例、单包官网、[JobsByGradle 目录](./JobsByGradle/.官网/index.html)与对应项目入口。路由、交互和资源变化复验站内展示，区分网页模拟和设备实测。工程流程、脚本或测试结果变化更新对应说明及证据。
- settings.gradle、JobsByGradle/modules.gradle、主工程与独立示例的 build.gradle 改变时，按[脚本说明](./Scripts/README.md#dependency-graph)更新[依赖底稿](./.官网/Dependencies/graph.json)。人从项目官网查上下游，AI 读同一份文件，禁止手改生成数据或另存长报告。代码、发布资源、脚本及 `.项目相关报告/` 分开管理，排除密钥、机器路径、缓存和厂商源码。
- 交付前执行 `node Scripts/dependency-graph.mjs --check` 和 `node --test Scripts/dependency-graph.test.mjs`，在项目官网核对受影响的入口、关系和版本。使用 [**GitHub Pages**](https://pages.github.com/) 前确认发布白名单、部署分支和交互页面。提交与推送需要明确授权，不联动父仓或其他平台。

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
