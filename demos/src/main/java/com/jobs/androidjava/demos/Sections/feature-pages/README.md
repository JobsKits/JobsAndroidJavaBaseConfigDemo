# 一些常见功能模块页面 Section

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

> 当前总行数：16（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

在功能实验室首页展开「一些常见功能模块页面」进入本组。以下入口与应用目录使用同一组 ID，跨组共用的实现通过源码链接定位。

认证示例通过 [JobsJavaAuth](../../../../../../../../../../JobsByGradle/JobsJavaAuth/) 提交表单并显示宿主返回的字段错误。进阶消息示例使用 [JobsJavaMessages](../../../../../../../../../../JobsByGradle/JobsJavaMessages/) 展示列表、网格和编辑操作。

## 一、<span id="details">示例与源码</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

本组实现或页面文件有 [HomeLinkageLab.java](<HomeLinkageLab.java>)。

| 应用内入口 | 路由 ID | 源码或分派 |
| --- | --- | --- |
| 消息 | `MessageListDemoVC` | [BusinessLabs.java](<../shared/BusinessLabs.java>) |
| 📝 图文发帖编辑与草稿存取 | `JobsPostDraftDemoVC` | [BusinessLabs.java](<../shared/BusinessLabs.java>) |
| 🔥 编辑个人资料 | `LGOEditProfileDemoVC` | [BusinessLabs.java](<../shared/BusinessLabs.java>) |
| 🏠 首页联动 | `HomeLinkageDemoListVC.cashback` | [HomeLinkageLab.java](<HomeLinkageLab.java>) |
| 🧭 首页联动切换子页面@Pod | `HomeLinkageDemoListVC.linkageMenu` | [HomeLinkageLab.java](<HomeLinkageLab.java>) |
| 🔑 JobsAppDoor｜双风格认证 | `JobsAppDoorDemoVC` | [BusinessLabs.java](<../shared/BusinessLabs.java>) |

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
