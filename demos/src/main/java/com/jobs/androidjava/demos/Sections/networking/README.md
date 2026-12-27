# 网络请求 Section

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

> 当前总行数：28（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

在功能实验室首页展开「网络请求」进入本组。以下入口与应用目录使用同一组 ID，跨组共用的实现通过源码链接定位。

真实请求和 WebSocket 连接由 [JobsJavaNetworking](../../../../../../../../../../JobsByGradle/JobsJavaNetworking/) 处理。离线分支使用示例自带的数据，CONNECT 入口展示代理隧道说明。

## 一、<span id="details">示例与源码</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

本组实现或页面文件有 [LanChatLab.java](<LanChatLab.java>)、[NetworkLabs.java](<NetworkLabs.java>)。

| 应用内入口 | 路由 ID | 源码或分派 |
| --- | --- | --- |
| 请求接口 | `JobsNetworkingListDemoVC.requestAPI` | [NetworkLabs.java](<NetworkLabs.java>) |
| 上传文件 | `JobsNetworkingListDemoVC.uploadFile` | [NetworkLabs.java](<NetworkLabs.java>) |
| 同步并发请求 | `JobsNetworkingListDemoVC.concurrentRequests` | [NetworkLabs.java](<NetworkLabs.java>) |
| 下载文件到本地 | `JobsNetworkingListDemoVC.downloadToLocal` | [NetworkLabs.java](<NetworkLabs.java>) |
| 一般数据请求 | `JobsNetworkingListDemoVC.generalRequest` | [NetworkLabs.java](<NetworkLabs.java>) |
| 🌍 JobsNetworking 本地模拟数据 | `JobsNetworkingDemoVC` | [NetworkLabs.java](<NetworkLabs.java>) |
| GET | `YTKNetworkDemoVC.GET` | [NetworkLabs.java](<NetworkLabs.java>) |
| POST | `YTKNetworkDemoVC.POST` | [NetworkLabs.java](<NetworkLabs.java>) |
| PUT | `YTKNetworkDemoVC.PUT` | [NetworkLabs.java](<NetworkLabs.java>) |
| DELETE | `YTKNetworkDemoVC.DELETE` | [NetworkLabs.java](<NetworkLabs.java>) |
| PATCH | `YTKNetworkDemoVC.PATCH` | [NetworkLabs.java](<NetworkLabs.java>) |
| HEAD | `YTKNetworkDemoVC.HEAD` | [NetworkLabs.java](<NetworkLabs.java>) |
| OPTIONS | `YTKNetworkDemoVC.OPTIONS` | [NetworkLabs.java](<NetworkLabs.java>) |
| CONNECT | `YTKNetworkDemoVC.CONNECT` | [NetworkLabs.java](<NetworkLabs.java>) |
| TRACE | `YTKNetworkDemoVC.TRACE` | [NetworkLabs.java](<NetworkLabs.java>) |
| ↔️ WebSocket 双向通信 | `JobsWebSocketDemoVC` | [LanChatLab.java](./LanChatLab.java) |
| 🛜 Moya网络请求框架 | `MoyaDemoVC` | [NetworkLabs.java](<NetworkLabs.java>) |
| 🛜 Alamofire网络请求框架 | `AFDemoVC` | [NetworkLabs.java](<NetworkLabs.java>) |

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
