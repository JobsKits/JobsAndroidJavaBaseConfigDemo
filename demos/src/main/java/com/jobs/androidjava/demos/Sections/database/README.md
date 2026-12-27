# 数据库 Section

![Jobs出品，必属精品](https://picsum.photos/1500/400)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#%E5%89%8D%E8%A8%80)
- [一、示例与源码](#details)

</details>
<!-- jobs-toc:end -->

---

## 🔥 <span id="前言">前言</span>

> 当前总行数：18（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

在功能实验室首页展开「数据库」进入本组。以下入口与应用目录使用同一组 ID，跨组共用的实现通过源码链接定位。

## 一、<span id="details">示例与源码</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

> 本组实现或页面文件有 [DatabaseLabs.java](<DatabaseLabs.java>) 和 [MobileDatabaseLab.java](./MobileDatabaseLab.java)。

| 应用内入口 | 路由 ID | 源码或分派 |
| --- | --- | --- |
| [**JobsMobileDB**](./MobileDatabaseLab.java) | `JobsMobileDBDemo` | [MobileDatabaseLab.java](./MobileDatabaseLab.java) |
| Core Data本地数据库示例 | `JobsCoreDataDemoVC` | [DatabaseLabs.java](<DatabaseLabs.java>) |
| FMDB示例 | `FMDBDemoVC` | [DatabaseLabs.java](<DatabaseLabs.java>) |
| Realm示例 | `JobsRealmDemoVC` | [DatabaseLabs.java](<DatabaseLabs.java>) |
| WCDB 示例 | `WCDBDemoVC` | [DatabaseLabs.java](<DatabaseLabs.java>) |
| ObjectBox | `ObjectBoxDemoVC` | [DatabaseLabs.java](<DatabaseLabs.java>) |

默认打开模拟账号 A，按消息编号倒序显示，每页 50 条。「重开校验」关闭再打开文件并核对计数。「回滚校验」故意触发唯一键冲突。切换至 B 可核对数据隔离。清空操作需确认，仅清除当前账号的演示消息和待发队列。「万条测速」写入独立库，页面继续显示原账号和页码。

[**Gradle**](https://gradle.org/) 以 `:JobsJavaMobileDB` 模块接入，原生库由模块统一打包。[本地模块说明](../../../../../../../../../../JobsByGradle/JobsJavaMobileDB/README.md)

开发版 `0.1.0-dev` 使用明文 [**SQLite**](https://www.sqlite.org/) 3.53.0，仅供模拟数据。2026-12-15 的记录覆盖当时的本地构建和模拟器流程，真机待验。

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
