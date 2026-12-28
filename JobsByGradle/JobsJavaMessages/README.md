# JobsJavaMessages · Android Java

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

> 当前总行数：34（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

通过稳定标识配置标题、摘要、置顶和侧滑动作。支持自定义行、选择控件和删除确认。

[本地官网](./.官网/index.html)和各子站顶栏可切换三种主题与十种语言，默认跟随系统。浏览器保存选择，示例代码保留原文。 [Pages 发布路径](https://jobskits.github.io/JobsAndroidJavaBaseConfigDemo/JobsByGradle/JobsJavaMessages/) · [目录](../README.md) · [真实调用](../../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) · [规约](./AGENTS.md)。线上状态以部署结果为准。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、使用与约束 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

进入「消息 → 进阶系统消息页面」，长按置顶，左滑选择操作。

不传动作时使用默认删除，空列表关闭侧滑。业务数据修改由宿主回调处理。

**数据库与版本**　示例选择与删除保留至模态关闭。持久化消息由宿主负责。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、环境与接入 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

最低 API 26，编译平台 37.2，Build Tools 37.0.0，JVM 17。验证使用 AGP 9.5.3、Gradle 9.8.2、JDK 25。

无额外 Gradle 运行依赖。

复制 JobsJavaMessages 到宿主 JobsByGradle 目录，在根构建脚本声明同版本 com.android.library，保留 Google 与 Maven Central。示例参数由实际页面提供。

```groovy
// settings.gradle
include ':JobsJavaMessages'
project(':JobsJavaMessages').projectDir = file('JobsByGradle/JobsJavaMessages')

// app/build.gradle
dependencies {
    implementation project(':JobsJavaMessages')
}
```

```java
JobsMessageItem item = new JobsMessageItem("42", "订单已发货")
        .bySummary("查看物流")
        .byPinned(true);
```

## <span id="jobs-toc-heading-4" data-jobs-toc="v2">三、架构与关键流程 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

```mermaid
flowchart LR
    A["Java 宿主"] --> B["JobsJavaMessages"]
    B --> C["Android SDK"]
```

```mermaid
flowchart TD
    P0["组装消息"] --> P1["绑定行与动作"] --> P2["侧滑或长按"] --> P3["宿主处理回调"]
```

## <span id="jobs-toc-heading-5" data-jobs-toc="v2">四、验证与评分 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

从工程根执行。设备用例需要已连接的测试设备。

```bash
./gradlew :JobsJavaMessages:assembleDebug :JobsJavaMessages:connectedDebugAndroidTest
```

**82/100**　工程自评。库构建 30/30，已生成 JobsJavaMessages-debug.aar。宿主接入 25/25，主工程及最小宿主完成构建。操作配置与侧滑 22/30，已验证侧滑动作列表快照、空动作列表和回调置顶。运行环境 5/15，已覆盖API 36 · arm64 模拟器。

2026-12-26 · API 36 · arm64 模拟器 · 1 项通过。侧滑动作列表快照、空动作列表和回调置顶。 [逐项记录](./.官网/验证记录.json)

**待验**　未验证无障碍服务下的整组多选。 尚未进行真机验证。

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
