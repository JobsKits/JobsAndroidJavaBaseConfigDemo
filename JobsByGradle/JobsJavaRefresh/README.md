# JobsJavaRefresh · Android Java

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

> 当前总行数：37（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

给现有滚动视图加入起点和末尾两种加载手势。横向、纵向分别控制，支持系统和双球指示器。

[本地官网](./.官网/index.html)和各子站顶栏可切换三种主题与十种语言，默认跟随系统。浏览器保存选择，示例代码保留原文。 [Pages 发布路径](https://jobskits.github.io/JobsAndroidJavaBaseConfigDemo/JobsByGradle/JobsJavaRefresh/) · [目录](../README.md) · [真实调用](../../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/ControlLabs.java) · [规约](./AGENTS.md)。线上状态以部署结果为准。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、使用与约束 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

从 JobsSwiftRefresher 切换动画插件，分别拖动横向卡片和纵向列表。

重复刷新在结束前被忽略。成功、失败或取消时都要调用 finishRefresh。

**数据库与版本**　仅在内存中维护当前状态，组件不写业务数据库。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、环境与接入 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

最低 API 26，编译平台 37.2，Build Tools 37.0.0，JVM 17。验证使用 AGP 9.5.3、Gradle 9.8.2、JDK 25。

[JobsJavaUI](../JobsJavaUI/.官网/index.html)（自建）

复制 JobsJavaRefresh、JobsJavaUI 到宿主 JobsByGradle 目录，在根构建脚本声明同版本 com.android.library，保留 Google 与 Maven Central。示例参数由实际页面提供。

```groovy
// settings.gradle
include ':JobsJavaRefresh'
project(':JobsJavaRefresh').projectDir = file('JobsByGradle/JobsJavaRefresh')
include ':JobsJavaUI'
project(':JobsJavaUI').projectDir = file('JobsByGradle/JobsJavaUI')

// app/build.gradle
dependencies {
    implementation project(':JobsJavaRefresh')
}
```

```java
JobsEdgeRefreshLayout edge = new JobsEdgeRefreshLayout(scroll, style, false, onRefresh);
edge.refresh(true);
// 在加载回调完成后
edge.finishRefresh();
```

## <span id="jobs-toc-heading-4" data-jobs-toc="v2">三、架构与关键流程 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

```mermaid
flowchart LR
    A["Java 宿主"] --> B["JobsJavaRefresh"]
    B --> C0["JobsJavaUI"]
```

```mermaid
flowchart TD
    P0["到达滚动边缘"] --> P1["触发加载回调"] --> P2["阻止重复进入"] --> P3["结束并移除指示器"]
```

## <span id="jobs-toc-heading-5" data-jobs-toc="v2">四、验证与评分 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

从工程根执行。设备用例需要已连接的测试设备。

```bash
./gradlew :JobsJavaRefresh:assembleDebug :JobsJavaRefresh:connectedDebugAndroidTest
```

**86/100**　工程自评。库构建 30/30，已生成 JobsJavaRefresh-debug.aar。宿主接入 25/25，主工程及最小宿主完成构建。边界刷新与重复调用 26/30，已验证重复触发、状态恢复与指示器切换。运行环境 5/15，已覆盖API 36 · arm64 模拟器。

2026-12-26 · API 36 · arm64 模拟器 · 2 项通过。重复触发、状态恢复与指示器切换。 [逐项记录](./.官网/验证记录.json)

**待验**　未在实体设备验证快速连续边缘手势。 尚未进行真机验证。

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
