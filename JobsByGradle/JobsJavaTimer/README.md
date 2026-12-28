# JobsJavaTimer · Android Java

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

从单调时钟计算经过时间，提供秒表、倒计时、防抖、节流和可取消的周期任务。

[本地官网](./.官网/index.html)和各子站顶栏可切换三种主题与十种语言，默认跟随系统。浏览器保存选择，示例代码保留原文。 [Pages 发布路径](https://jobskits.github.io/JobsAndroidJavaBaseConfigDemo/JobsByGradle/JobsJavaTimer/) · [目录](../README.md) · [真实调用](../../demos/src/main/java/com/jobs/androidjava/demos/Sections/timers/TimerLabs.java) · [规约](./AGENTS.md)。线上状态以部署结果为准。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、使用与约束 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

打开验证码倒计时，开始 7 秒计时后离开页面。

参数以毫秒计，周期必须为正。主线程调度，宿主离页取消任务。保留各自示例的时长配置。

**数据库与版本**　仅在内存中维护当前状态，组件不写业务数据库。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、环境与接入 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

最低 API 26，编译平台 37.2，Build Tools 37.0.0，JVM 17。验证使用 AGP 9.5.3、Gradle 9.8.2、JDK 25。

无额外 Gradle 运行依赖。

复制 JobsJavaTimer 到宿主 JobsByGradle 目录，在根构建脚本声明同版本 com.android.library，保留 Google 与 Maven Central。示例参数由实际页面提供。

```groovy
// settings.gradle
include ':JobsJavaTimer'
project(':JobsJavaTimer').projectDir = file('JobsByGradle/JobsJavaTimer')

// app/build.gradle
dependencies {
    implementation project(':JobsJavaTimer')
}
```

```java
JobsTimer.Countdown timer = new JobsTimer.Countdown(7000L);
timer.start();
long remaining = timer.remaining();
```

## <span id="jobs-toc-heading-4" data-jobs-toc="v2">三、架构与关键流程 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

```mermaid
flowchart LR
    A["Java 宿主"] --> B["JobsJavaTimer"]
    B --> C["Android SDK"]
```

```mermaid
flowchart TD
    P0["开始或恢复"] --> P1["读取单调时钟"] --> P2["更新剩余时间"] --> P3["取消或到期"]
```

## <span id="jobs-toc-heading-5" data-jobs-toc="v2">四、验证与评分 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

从工程根执行。设备用例需要已连接的测试设备。

```bash
./gradlew :JobsJavaTimer:assembleDebug :JobsJavaTimer:testDebugUnitTest
```

**87/100**　工程自评。库构建 30/30，已生成 JobsJavaTimer-debug.aar。宿主接入 25/25，主工程及最小宿主完成构建。计时和取消 27/30，已验证暂停恢复、节流边界、防抖替换与取消。运行环境 5/15，已覆盖JBR 25 · JUnit 4。

2026-12-26 · JBR 25 · JUnit 4 · 6 项通过。暂停恢复、节流边界、防抖替换与取消。 [逐项记录](./.官网/验证记录.json)

**待验**　使用可控时钟测试，未实测深度休眠和负载抖动。 尚未进行真机验证。

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
