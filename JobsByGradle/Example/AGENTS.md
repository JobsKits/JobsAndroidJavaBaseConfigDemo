# Java Example · AI 协作规约

[![Android Java](https://img.shields.io/badge/Android-Java-14765d?logo=android)](https://developer.android.com/)

![Jobs出品，必属精品](https://picsum.photos/1500/400)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#%E5%89%8D%E8%A8%80)
- [一、隔离要求](#scope)
- [二、验证](#check)

</details>
<!-- jobs-toc:end -->

---

## 🔥 <span id="前言">前言</span>

> 当前总行数：9（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

遵循[项目规约](../../AGENTS.md)与[组件规约](../AGENTS.md)。本示例用于检验第三方宿主能否只依赖公开 API 完成接入。操作及预期结果见[演示清单](./README.md)。

## 一、<span id="scope">隔离要求</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

仅用 Java。禁止依赖主工程的页面、翻译器、目录、资源、构建产物及跨仓源码。使用相对路径，保留独立命名空间、应用 ID 和本地化资源。新增库同时更新设置、依赖及[单屏调用](./consumer/src/main/java/com/jobs/example/MainActivity.java)，保留用户可观察的结果。默认离线，禁止自动改写剪贴板或提交凭据。

## 二、<span id="check">验证</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

在项目根执行 `./gradlew -p JobsByGradle/Example :consumer:assembleDebug`。在隔离设备核对冷启动、图码、PDF、重开数据库、媒体选择、刷新和退出释放。改路径后还应在含空格与中文的目录复编。记录实际交互及未测项。

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
