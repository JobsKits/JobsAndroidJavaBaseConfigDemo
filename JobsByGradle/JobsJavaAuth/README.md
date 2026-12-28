# JobsJavaAuth · Android Java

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

> 当前总行数：36（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

同一张表单处理登录、注册和找回密码。校验输入后向宿主提交，宿主可以把错误返回到具体字段。

[本地官网](./.官网/index.html)和各子站顶栏可切换三种主题与十种语言，默认跟随系统。浏览器保存选择，示例代码保留原文。 [Pages 发布路径](https://jobskits.github.io/JobsAndroidJavaBaseConfigDemo/JobsByGradle/JobsJavaAuth/) · [目录](../README.md) · [真实调用](../../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) · [规约](./AGENTS.md)。线上状态以部署结果为准。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、使用与约束 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

打开 JobsAppDoor，在三个模式间切换。

账号建议与认证结果由 Host 提供。切换模式清空密码，演示口令下限为 4 位，生产规则由业务方决定。

**数据库与版本**　组件不落库。宿主负责账号历史，示例密码只在内存中使用。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、环境与接入 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

最低 API 26，编译平台 37.2，Build Tools 37.0.0，JVM 17。验证使用 AGP 9.5.3、Gradle 9.8.2、JDK 25。

[JobsJavaUI](../JobsJavaUI/.官网/index.html)（自建）

复制 JobsJavaAuth、JobsJavaUI 到宿主 JobsByGradle 目录，在根构建脚本声明同版本 com.android.library，保留 Google 与 Maven Central。示例参数由实际页面提供。

```groovy
// settings.gradle
include ':JobsJavaAuth'
project(':JobsJavaAuth').projectDir = file('JobsByGradle/JobsJavaAuth')
include ':JobsJavaUI'
project(':JobsJavaUI').projectDir = file('JobsByGradle/JobsJavaUI')

// app/build.gradle
dependencies {
    implementation project(':JobsJavaAuth')
}
```

```java
JobsAuthCard card = new JobsAuthCard(activity, style, 4, host);
card.setMode(JobsAuthCard.Mode.REGISTER);
card.setUsername("Jobs");
```

## <span id="jobs-toc-heading-4" data-jobs-toc="v2">三、架构与关键流程 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

```mermaid
flowchart LR
    A["Java 宿主"] --> B["JobsJavaAuth"]
    B --> C0["JobsJavaUI"]
```

```mermaid
flowchart TD
    P0["切换表单模式"] --> P1["校验输入"] --> P2["Host.submit"] --> P3["Feedback 返回结果"]
```

## <span id="jobs-toc-heading-5" data-jobs-toc="v2">四、验证与评分 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

从工程根执行。设备用例需要已连接的测试设备。

```bash
./gradlew :JobsJavaAuth:assembleDebug :JobsJavaAuth:connectedDebugAndroidTest
```

**85/100**　工程自评。库构建 30/30，已生成 JobsJavaAuth-debug.aar。宿主接入 25/25，主工程及最小宿主完成构建。表单与字段反馈 25/30，已验证三种模式的标题和切换期间不触发提交。运行环境 5/15，已覆盖API 36 · arm64 模拟器。

2026-12-26 · API 36 · arm64 模拟器 · 1 项通过。三种模式的标题和切换期间不触发提交。 [逐项记录](./.官网/验证记录.json)

**待验**　未覆盖口令校验及登录成功回调。 尚未进行真机验证。

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
