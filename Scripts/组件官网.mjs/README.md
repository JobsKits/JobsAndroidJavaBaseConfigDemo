# Android Java 组件官网生成与验收

[![Android Java](https://img.shields.io/badge/Android-Java-14765d?logo=android)](https://developer.android.com/)

![Jobs出品，必属精品](https://picsum.photos/1500/400)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#%E5%89%8D%E8%A8%80)
- [一、检查已保存的页面](#check)
- [二、实现或测试变更后](#record)
- [三、本地预览和发布边界](#publish)

</details>
<!-- jobs-toc:end -->

---

## 🔥 <span id="前言">前言</span>

> 当前总行数：23（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

[生成器](./组件官网.mjs) 读取[组件清单](../../JobsByGradle/modules.gradle)、Gradle 配置、同语言源码、真实调用、各库 `.官网/组件.json` 与 `.官网/验证记录.json`。生成组件目录、各库 README、规约和站点。使用 Node.js 24，无需安装 npm 依赖。

## 一、<span id="check">检查已保存的页面</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

从子仓根执行。`--check` 只读，能同时识别本机 Markdown 目录标记和仓库存储的展开目录。无参数运行会同步生成文件。官网正文或交互需要分别修改组件资料、[生成器](./组件官网.mjs)、[演示](../../JobsByGradle/.官网/Scene.js)、[控制逻辑](../../JobsByGradle/.官网/Site.js)或[样式](../../JobsByGradle/.官网/Site.css)。数据库分发说明的源片段位于[模板](./原生库说明.md.inc)。

```bash
node Scripts/组件官网.mjs/组件官网.mjs --check
node .jobs-markdown-toc/MarkdownToc.mjs verify
```

## 二、<span id="record">实现或测试变更后</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

选择单一授权测试设备，按顺序构建并实际测试。下面的环境变量是本次复测示例，复用时必须替换成当次真实环境。若命中缓存导致 XML 早于输入，给相应 Gradle 测试任务加 `--rerun-tasks` 后重测。

```bash
./gradlew verifyJobsByGradle
./gradlew -p JobsByGradle/Example :consumer:assembleDebug
./gradlew --no-parallel verifyJobsOnDevice
JOBS_TEST_JVM="JBR 25 · JUnit 4" JOBS_TEST_DEVICE="API 36 · arm64 模拟器" \
  node Scripts/组件官网.mjs/组件官网.mjs --record
node Scripts/组件官网.mjs/组件官网.mjs --check
```

`--record` 检查 AAR、主 APK、示例 APK、XML 结果时间及测试名称。失败、跳过或缺项时停止。记录区分大小写的模块名、AAR 文件名，以及模块名、构建脚本与实现、资源及测试的摘要，日期按测试报告修改时间的 UTC 日期取值。评分为工程自评，按实际覆盖范围复核，单项成功不代表全面覆盖。

## 三、<span id="publish">本地预览和发布边界</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

直接打开[汇总页](../../JobsByGradle/.官网/index.html)。顶栏并排提供主题与语言，均默认跟随系统。浏览器本地保存选择，禁用存储时只在当前页生效。更新界面与动态提示时同时核对[公共词典和选择器](../../JobsByGradle/.官网/Language.js)与[组件文案](../../JobsByGradle/.官网/LanguageData.js)，包名、接口和示例保留原文。逐站核对三种主题、十种语言与系统跟随、刷新恢复、手机宽度、目录过滤、三维操作、无 WebGL 时的二维降级、流程图缩放、代码复制和依赖链接。Three.js 与 Mermaid 随站加载，保留其许可。演示使用本地样本，实际 Android 行为以设备结果为准。

分类环图按组件清单计算各组数量和占比，百分比按当前语言显示一位小数。更新清单后，对照图例检查每个扇区。点选数字应按组筛选，再点一次恢复全部，分母始终为完整清单的组件总数。分别在三维模式和二维回退下复查，窄屏注意最小扇区的文字边距。

```bash
out="$(mktemp -d)"
node Scripts/组件官网.mjs/导出.mjs "$out/site"
```

[导出程序](./导出.mjs) 只写入尚不存在的目标，逐项核对站内链接。对外文件只包括网页、样式、脚本和许可。[Pages 工作流](../../.github/workflows/website-pages.yml) 面向 main，部署需仓库 Pages 采用 GitHub Actions。离线预览和导出均不会发布。

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
