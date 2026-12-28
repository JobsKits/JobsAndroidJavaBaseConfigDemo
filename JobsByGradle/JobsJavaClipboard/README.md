# JobsJavaClipboard · Android Java

[![Android Java](https://img.shields.io/badge/Android-Java-14765d?logo=android)](https://developer.android.com/)

![Jobs出品，必属精品](https://picsum.photos/1500/400)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#%E5%89%8D%E8%A8%80)
- [一、使用与约束](#jobs-toc-heading-2)
- [二、环境与接入](#jobs-toc-heading-3)
- [三、架构与关键流程](#jobs-toc-heading-4)
- [四、验证与评分](#jobs-toc-heading-5)

</details>
<!-- jobs-toc:end -->

---

## 🔥 <span id="前言">前言</span>

> 当前总行数：33（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

仅在用户点击后读写文本。服务不可用或系统拒绝时返回空结果或失败状态。

[本地官网](./.官网/index.html)和各子站顶栏可切换三种主题与十种语言，默认跟随系统。浏览器保存选择，示例代码保留原文。 [Pages 发布路径](https://jobskits.github.io/JobsAndroidJavaBaseConfigDemo/JobsByGradle/JobsJavaClipboard/) · [目录](../README.md) · [真实调用](../../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ToolLabs.java) · [规约](./AGENTS.md)。线上状态以部署结果为准。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、使用与约束 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

从剪贴板示例输入文字，再选择复制或读取。

前台按需读取，不轮询。网页演示只读写页面变量，系统剪贴板保持不变。

**数据库与版本**　数据归系统剪贴板，组件不另存副本。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、环境与接入 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

最低 API 26，编译平台 37.2，Build Tools 37.0.0，JVM 17。验证使用 AGP 9.5.3、Gradle 9.8.2、JDK 25。

无额外 Gradle 运行依赖。

复制 JobsJavaClipboard 到宿主 JobsByGradle 目录，在根构建脚本声明同版本 com.android.library，保留 Google 与 Maven Central。示例参数由实际页面提供。

```groovy
// settings.gradle
include ':JobsJavaClipboard'
project(':JobsJavaClipboard').projectDir = file('JobsByGradle/JobsJavaClipboard')

// app/build.gradle
dependencies {
    implementation project(':JobsJavaClipboard')
}
```

```java
boolean copied = JobsClipboard.copy(activity, "Demo", input.getText());
CharSequence text = JobsClipboard.read(activity);
```

## <span id="jobs-toc-heading-4" data-jobs-toc="v2">三、架构与关键流程 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

```mermaid
flowchart LR
    A["Java 宿主"] --> B["JobsJavaClipboard"]
    B --> C["Android SDK"]
```

```mermaid
flowchart TD
    P0["用户点按"] --> P1["查询系统服务"] --> P2["读写首项文本"] --> P3["处理空数据或拒绝"]
```

## <span id="jobs-toc-heading-5" data-jobs-toc="v2">四、验证与评分 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

从工程根执行。设备用例需要已连接的测试设备。

```bash
./gradlew :JobsJavaClipboard:assembleDebug :JobsJavaClipboard:connectedDebugAndroidTest
```

**80/100**　工程自评。库构建 30/30，已生成 JobsJavaClipboard-debug.aar。宿主接入 25/25，主工程及最小宿主完成构建。剪贴板访问 20/30，已验证缺少系统服务时读写安全返回。运行环境 5/15，已覆盖API 36 · arm64 模拟器。

2026-12-26 · API 36 · arm64 模拟器 · 1 项通过。缺少系统服务时读写安全返回。 [逐项记录](./.官网/验证记录.json)

**待验**　未触碰用户剪贴板，跨应用读取策略待真机验证。 尚未进行真机验证。

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
