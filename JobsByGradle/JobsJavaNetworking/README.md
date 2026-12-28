# JobsJavaNetworking · Android Java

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

> 当前总行数：35（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

封装有响应上限的 HTTPS 请求和可取消的 WebSocket 会话。网页演示只使用本地数据。

[本地官网](./.官网/index.html)和各子站顶栏可切换三种主题与十种语言，默认跟随系统。浏览器保存选择，示例代码保留原文。 [Pages 发布路径](https://jobskits.github.io/JobsAndroidJavaBaseConfigDemo/JobsByGradle/JobsJavaNetworking/) · [目录](../README.md) · [真实调用](../../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java) · [规约](./AGENTS.md)。线上状态以部署结果为准。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、使用与约束 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

打开 JobsNetworkingListDemoVC.requestAPI 发送 HTTPS 请求，或进入 JobsWebSocketDemoVC 体验聊天。JobsNetworkingDemoVC 只展示离线分页。

同步请求放在工作线程。request 超限报错，preview 允许截断。网络权限、局域网确认和界面更新由宿主控制。

**数据库与版本**　仅在内存中维护当前状态，组件不写业务数据库。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、环境与接入 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

最低 API 26，编译平台 37.2，Build Tools 37.0.0，JVM 17。验证使用 AGP 9.5.3、Gradle 9.8.2、JDK 25。

[okhttp 4.12.0](https://github.com/square/okhttp)（外援）

复制 JobsJavaNetworking 到宿主 JobsByGradle 目录，在根构建脚本声明同版本 com.android.library，保留 Google 与 Maven Central。示例参数由实际页面提供。

```groovy
// settings.gradle
include ':JobsJavaNetworking'
project(':JobsJavaNetworking').projectDir = file('JobsByGradle/JobsJavaNetworking')

// app/build.gradle
dependencies {
    implementation project(':JobsJavaNetworking')
}
```

```java
try (JobsNetworking client = new JobsNetworking()) {
    JobsNetworking.Reply reply = client.request(url, "GET", null, null, 4096);
    int status = reply.code;
}
```

## <span id="jobs-toc-heading-4" data-jobs-toc="v2">三、架构与关键流程 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

```mermaid
flowchart LR
    A["Java 宿主"] --> B["JobsJavaNetworking"]
    B --> C0["okhttp 4.12.0"]
```

```mermaid
flowchart TD
    P0["检查地址与方法"] --> P1["发送请求"] --> P2["限制响应字节"] --> P3["回传结果或取消"]
```

## <span id="jobs-toc-heading-5" data-jobs-toc="v2">四、验证与评分 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

从工程根执行。设备用例需要已连接的测试设备。

```bash
./gradlew :JobsJavaNetworking:assembleDebug :JobsJavaNetworking:testDebugUnitTest
```

**83/100**　工程自评。库构建 30/30，已生成 JobsJavaNetworking-debug.aar。宿主接入 25/25，主工程及最小宿主完成构建。请求与取消 23/30，已验证离线传输替身、响应上限、取消与 WebSocket 地址检查。运行环境 5/15，已覆盖JBR 25 · JUnit 4。

2026-12-26 · JBR 25 · JUnit 4 · 7 项通过。离线传输替身、响应上限、取消与 WebSocket 地址检查。 [逐项记录](./.官网/验证记录.json)

**待验**　未接真实外部服务，局域网权限及断网重连待验。 尚未进行真机验证。

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
