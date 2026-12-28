# JobsJavaAvatar · Android Java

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

> 当前总行数：41（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

组合图片、视频和照片来源面板。下拉展开历史，有视频时停止自动翻页，离开页面时停止播放。

[本地官网](./.官网/index.html)和各子站顶栏可切换三种主题与十种语言，默认跟随系统。浏览器保存选择，示例代码保留原文。 [Pages 发布路径](https://jobskits.github.io/JobsAndroidJavaBaseConfigDemo/JobsByGradle/JobsJavaAvatar/) · [目录](../README.md) · [真实调用](../../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java) · [规约](./AGENTS.md)。线上状态以部署结果为准。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、使用与约束 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

打开「下拉头像为轮播图」，展开后左右滑动，点头像选择来源。

默认折叠、视频静音，纯图片多项时允许轮播。将页面活动状态传给 setActive。

**数据库与版本**　媒体由宿主提供，选择状态不跨进程保存。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、环境与接入 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

最低 API 26，编译平台 37.2，Build Tools 37.0.0，JVM 17。验证使用 AGP 9.5.3、Gradle 9.8.2、JDK 25。

[JobsJavaUI](../JobsJavaUI/.官网/index.html)（自建）、[JobsJavaPhotoSource](../JobsJavaPhotoSource/.官网/index.html)（自建）、[media3-exoplayer 1.9.1](https://github.com/androidx/media)（外援）、[media3-ui 1.9.1](https://github.com/androidx/media)（外援）

复制 JobsJavaAvatar、JobsJavaUI、JobsJavaPhotoSource 到宿主 JobsByGradle 目录，在根构建脚本声明同版本 com.android.library，保留 Google 与 Maven Central。示例参数由实际页面提供。

```groovy
// settings.gradle
include ':JobsJavaAvatar'
project(':JobsJavaAvatar').projectDir = file('JobsByGradle/JobsJavaAvatar')
include ':JobsJavaUI'
project(':JobsJavaUI').projectDir = file('JobsByGradle/JobsJavaUI')
include ':JobsJavaPhotoSource'
project(':JobsJavaPhotoSource').projectDir = file('JobsByGradle/JobsJavaPhotoSource')

// app/build.gradle
dependencies {
    implementation project(':JobsJavaAvatar')
}
```

```java
JobsAvatarHistoryView avatar = new JobsAvatarHistoryView(activity, style);
avatar.setMedia(items);
avatar.setActive(true);
```

## <span id="jobs-toc-heading-4" data-jobs-toc="v2">三、架构与关键流程 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

```mermaid
flowchart LR
    A["Java 宿主"] --> B["JobsJavaAvatar"]
    B --> C0["JobsJavaUI"]
    B --> C1["JobsJavaPhotoSource"]
    B --> C2["media3-exoplayer 1.9.1"]
    B --> C3["media3-ui 1.9.1"]
```

```mermaid
flowchart TD
    P0["提供媒体列表"] --> P1["折叠或展开"] --> P2["选择照片或播放视频"] --> P3["离页停止"]
```

## <span id="jobs-toc-heading-5" data-jobs-toc="v2">四、验证与评分 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

从工程根执行。设备用例需要已连接的测试设备。

```bash
./gradlew :JobsJavaAvatar:assembleDebug :JobsJavaAvatar:connectedDebugAndroidTest
```

**83/100**　工程自评。库构建 30/30，已生成 JobsJavaAvatar-debug.aar。宿主接入 25/25，主工程及最小宿主完成构建。播放状态与手势 23/30，已验证初始折叠、自动翻页开关和含视频时禁用自动翻页。运行环境 5/15，已覆盖API 36 · arm64 模拟器。

2026-12-26 · API 36 · arm64 模拟器 · 1 项通过。初始折叠、自动翻页开关和含视频时禁用自动翻页。 [逐项记录](./.官网/验证记录.json)

**待验**　未验证实体设备解码及相机返回。 尚未进行真机验证。

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
