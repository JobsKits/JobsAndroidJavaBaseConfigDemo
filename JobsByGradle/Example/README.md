# JobsByGradle · Java 独立接入示例

[![Android Java](https://img.shields.io/badge/Android-Java-14765d?logo=android)](https://developer.android.com/)

![Jobs出品，必属精品](https://picsum.photos/1500/400)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#%E5%89%8D%E8%A8%80)
- [一、构建和启动](#build)
- [二、按屏幕顺序体验](#walkthrough)

</details>
<!-- jobs-toc:end -->

---

## 🔥 <span id="前言">前言</span>

> 当前总行数：22（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

[单屏应用](./consumer/src/main/java/com/jobs/example/MainActivity.java) 用一页串起 [13 个库](../README.md)。它有独立的 [settings.gradle](./settings.gradle)、[依赖清单](./consumer/build.gradle)和应用 ID `com.jobs.example.java`，可以和主 App 同时安装。

## 一、<span id="build">构建和启动</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

从[本仓根目录](../../README.md)运行。先配置 JDK 25 和 [Android SDK](../../gradle/android-sdk-packages.txt)。首轮构建需下载依赖，安装时选择经授权的测试目标。

```bash
./gradlew -p JobsByGradle/Example :consumer:assembleDebug
adb devices -l
adb -s "$ANDROID_SERIAL" install -r JobsByGradle/Example/consumer/build/outputs/apk/debug/consumer-debug.apk
adb -s "$ANDROID_SERIAL" shell am start -n com.jobs.example.java/com.jobs.example.MainActivity
```

保留 Example 与各库的同级关系，连同 Wrapper 和 Gradle 配置一起迁移。无需主 App、shell、demos 或另一个语言仓。单独使用某个库时按其 README 选择所需依赖。

## 二、<span id="walkthrough">按屏幕顺序体验</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

| 操作 | 实际调用与可观察结果 |
| --- | --- |
| 打开页面 | JobsJavaUI 提供主题和本地化，JobsJavaMessages 构建摘要。JobsJavaNetworking 只解析 `ws://127.0.0.1:8765`，JobsJavaTimer 记录 JobsJavaBarcode 创建二维码的耗时 |
| 复制地址、预览 PDF | 点复制才会由 JobsJavaClipboard 改写系统剪贴板。JobsJavaPDF 在缓存目录生成一页，预览后关闭文档。二维码内容保持不变 |
| 检查数据库 | JobsJavaMobileDB 用[配置](./consumer/src/main/res/raw/database.json)在应用私有目录打开 `example.db`。文件可跨启动保留，销毁页面时异步关闭 |
| 点加号再选图 | JobsJavaMediaGrid 调用 JobsJavaPhotoSource，选择相册或照相后 JobsJavaAvatar 加入一张内置图标。此处不打开真实相册和相机。默认关闭自动翻页 |
| 滚至顶部下拉 | JobsJavaRefresh 显示递增次数并结束刷新。计数只在当前页面有效 |
| 填写模拟表单 | JobsJavaAuth 使用 8 位示例口令下限，提交后返回离线提示。禁止填入真实凭据 |

[本页维护规约](./AGENTS.md) · [组件官网](../.官网/index.html)

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
