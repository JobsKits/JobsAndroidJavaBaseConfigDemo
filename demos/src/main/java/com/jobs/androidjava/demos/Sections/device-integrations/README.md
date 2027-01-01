# 设备适配 Section

![Jobs出品，必属精品](https://picsum.photos/1500/400)

---

## 🔥 <span id="前言">前言</span>

> 当前总行数：11（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

在功能实验室首页展开「设备适配」进入本组。以下入口与应用目录使用同一组 ID，跨组共用的实现通过源码链接定位。

## 一、<span id="details">示例与源码</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

| 应用内入口 | 路由 ID | 源码或分派 |
| --- | --- | --- |
| 🚀 Unity WebGL | `UnityDemoVC` | [宿主](EngineBridgeLab.java) · [随包交互页](../../../../../../../assets/jobs_bridge.html) |
| 🐦 Flutter Web | `FlutterDemoVC` | [宿主](EngineBridgeLab.java) · [随包交互页](../../../../../../../assets/jobs_bridge.html) |

在 Web 标签点「发送 +1」检查宿主回包。在 Unity 或 Flutter 标签点「演练 +1」只演练消息，不加载引擎。连接真实构建时填入可信的 HTTPS 示例地址，回环地址指向运行 App 的设备，是否允许明文回环取决于系统策略。

页面接受 `jobs.v1` 协议。示例需响应 `hello` 并返回 `ready`，收到 `increment` 后回传同一请求 ID、引擎名和整数结果。仅匹配当前窗口及来源的回包才转交宿主。切换标签或离开页面断开连接。

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
