# Android Java/JobsByGradle 维护规约

[![Android Java](https://img.shields.io/badge/Android-Java-14765d?logo=android)](https://developer.android.com/)

![Jobs出品，必属精品](https://picsum.photos/1500/400)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#%E5%89%8D%E8%A8%80)
- [一、语言与职责](#jobs-toc-heading-2)
- [二、交付检查](#jobs-toc-heading-3)

</details>
<!-- jobs-toc:end -->

---

## 🔥 <span id="前言">前言</span>

> 当前总行数：11（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

本目录管理 [模块清单](./modules.gradle) 及 [组件官网](./.官网/index.html)。每一项都应有独立的 [接入说明](./README.md)、源码、测试和规约。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、语言与职责 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

- 每次改动同时检查原生 Java 入口、主工程和 [独立宿主](./Example/)。从实际调用追踪消费者。不要把页面、目录路由或登录服务依赖带入公共库。
- 库的配置、调用或行为变化时，同轮同步真实示例、测试、组件官网、目录与说明。检查内容放在各自的 `.官网/组件.json`。保留上游许可和原生包，不编辑编译产物。
- 新增模块使用 JobsJava 前缀，Gradle 项目、目录、AAR 基名和官网保持同名及大小写，独立命名空间。在清单与最小工程同步登记，明确 api 和 implementation。跨语言教学仅限另行标注的 Demo。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、交付检查 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

在项目根按 [脚本说明](../Scripts/组件官网.mjs/README.md) 检查源码和验证记录，核对单库、整包、示例、设备和页面结果。逐站验证目录和组件页的主题与语言、离线切换和刷新恢复。手机实测与模拟器分开写。禁止仅为更新日期或分数而重录历史结果。

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
