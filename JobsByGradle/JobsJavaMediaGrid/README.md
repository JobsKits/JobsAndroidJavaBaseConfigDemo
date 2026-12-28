# JobsJavaMediaGrid · Android Java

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

按稳定 ID 去重，按三列呈现最多九项媒体。支持拖动换位、拖入删除区以及只读预览。

[本地官网](./.官网/index.html)和各子站顶栏可切换三种主题与十种语言，默认跟随系统。浏览器保存选择，示例代码保留原文。 [Pages 发布路径](https://jobskits.github.io/JobsAndroidJavaBaseConfigDemo/JobsByGradle/JobsJavaMediaGrid/) · [目录](../README.md) · [真实调用](../../demos/src/main/java/com/jobs/androidjava/demos/Sections/media-and-navigation/MediaGridLab.java) · [规约](./AGENTS.md)。线上状态以部署结果为准。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、使用与约束 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

打开九宫格，编辑模式点击末尾的添加格。只读模式点按或长按进入全屏。

本地项使用 Uri。远程预览由 PreviewResolver 提供，切页或退出时取消。Android 9 起可用系统动图解码，更低版本显示静态图。多语言宿主可用 new JobsMediaGrid(activity, panel::t) 传入译文查询函数，预览、音量和错误提示随页面语言更新。

**数据库与版本**　组件持有显示列表，文件和访问授权由宿主管理。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、环境与接入 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

最低 API 26，编译平台 37.2，Build Tools 37.0.0，JVM 17。验证使用 AGP 9.5.3、Gradle 9.8.2、JDK 25。

无额外 Gradle 运行依赖。

复制 JobsJavaMediaGrid 到宿主 JobsByGradle 目录，在根构建脚本声明同版本 com.android.library，保留 Google 与 Maven Central。示例参数由实际页面提供。

```groovy
// settings.gradle
include ':JobsJavaMediaGrid'
project(':JobsJavaMediaGrid').projectDir = file('JobsByGradle/JobsJavaMediaGrid')

// app/build.gradle
dependencies {
    implementation project(':JobsJavaMediaGrid')
}
```

```java
JobsMediaGrid grid = new JobsMediaGrid(activity);
grid.bind(items, true, onAdd, onChange, null);
```

## <span id="jobs-toc-heading-4" data-jobs-toc="v2">三、架构与关键流程 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

```mermaid
flowchart LR
    A["Java 宿主"] --> B["JobsJavaMediaGrid"]
    B --> C["Android SDK"]
```

```mermaid
flowchart TD
    P0["按 ID 去重并限九项"] --> P1["计算添加格"] --> P2["编辑或预览"] --> P3["回传新顺序"]
```

## <span id="jobs-toc-heading-5" data-jobs-toc="v2">四、验证与评分 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

从工程根执行。设备用例需要已连接的测试设备。

```bash
./gradlew :JobsJavaMediaGrid:assembleDebug :JobsJavaMediaGrid:connectedDebugAndroidTest
```

**81/100**　工程自评。库构建 30/30，已生成 JobsJavaMediaGrid-debug.aar。宿主接入 25/25，主工程及最小宿主完成构建。网格与预览 21/30，已验证去重、添加格位置与只读清空，尾行空位不撑高网格。运行环境 5/15，已覆盖API 36 · arm64 模拟器。

2026-12-26 · API 36 · arm64 模拟器 · 2 项通过。去重、添加格位置与只读清空，尾行空位不撑高网格。 [逐项记录](./.官网/验证记录.json)

**待验**　未验证真机拖拽触感与远程媒体授权。 尚未进行真机验证。

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
