# JobsJavaUI · Android Java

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

把宿主色表、文字翻译和密度换算传给视图。触觉和提示音随视图一起装载和释放。

[本地官网](./.官网/index.html)和各子站顶栏可切换三种主题与十种语言，默认跟随系统。浏览器保存选择，示例代码保留原文。 [Pages 发布路径](https://jobskits.github.io/JobsAndroidJavaBaseConfigDemo/JobsByGradle/JobsJavaUI/) · [目录](../README.md) · [真实调用](../../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) · [规约](./AGENTS.md)。线上状态以部署结果为准。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、使用与约束 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

认证表单与头像都从 reusableStyle 取得宿主配色。

主题归宿主控制。换肤时重新传入色表，音效只在采样就绪后播放。

**数据库与版本**　仅在内存中维护当前状态，组件不写业务数据库。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、环境与接入 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

最低 API 26，编译平台 37.2，Build Tools 37.0.0，JVM 17。验证使用 AGP 9.5.3、Gradle 9.8.2、JDK 25。

无额外 Gradle 运行依赖。

复制 JobsJavaUI 到宿主 JobsByGradle 目录，在根构建脚本声明同版本 com.android.library，保留 Google 与 Maven Central。示例参数由实际页面提供。

```groovy
// settings.gradle
include ':JobsJavaUI'
project(':JobsJavaUI').projectDir = file('JobsByGradle/JobsJavaUI')

// app/build.gradle
dependencies {
    implementation project(':JobsJavaUI')
}
```

```java
JobsUiStyle style = new JobsUiStyle(Color.WHITE, Color.BLACK, Color.GRAY,
        Color.LTGRAY, Color.BLUE, Color.WHITE, Color.RED, key -> key);
view.setBackground(style.background(view.getContext(), style.surface, style.border, 12));
```

## <span id="jobs-toc-heading-4" data-jobs-toc="v2">三、架构与关键流程 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

```mermaid
flowchart LR
    A["Java 宿主"] --> B["JobsJavaUI"]
    B --> C["Android SDK"]
```

```mermaid
flowchart TD
    P0["宿主配色与翻译"] --> P1["JobsUiStyle"] --> P2["生成圆角背景"] --> P3["视图反馈与释放"]
```

## <span id="jobs-toc-heading-5" data-jobs-toc="v2">四、验证与评分 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

从工程根执行。设备用例需要已连接的测试设备。

```bash
./gradlew :JobsJavaUI:assembleDebug :JobsJavaUI:connectedDebugAndroidTest
```

**86/100**　工程自评。库构建 30/30，已生成 JobsJavaUI-debug.aar。宿主接入 25/25，主工程及最小宿主完成构建。外观与反馈 26/30，已验证宿主翻译、尺寸换算与色值。运行环境 5/15，已覆盖API 36 · arm64 模拟器。

2026-12-26 · API 36 · arm64 模拟器 · 1 项通过。宿主翻译、尺寸换算与色值。 [逐项记录](./.官网/验证记录.json)

**待验**　未在不同厂商设备验证振动与提示音。 尚未进行真机验证。

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
