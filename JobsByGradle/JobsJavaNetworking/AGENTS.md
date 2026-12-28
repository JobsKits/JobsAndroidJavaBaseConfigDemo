# JobsJavaNetworking 维护规约

[![Android Java](https://img.shields.io/badge/Android-Java-14765d?logo=android)](https://developer.android.com/)

![Jobs出品，必属精品](https://picsum.photos/1500/400)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#%E5%89%8D%E8%A8%80)
- [一、组件边界](#jobs-toc-heading-2)
- [二、变更与验证](#jobs-toc-heading-3)

</details>
<!-- jobs-toc:end -->

---

## 🔥 <span id="前言">前言</span>

> 当前总行数：11（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

封装有响应上限的 HTTPS 请求和可取消的 WebSocket 会话。网页演示只使用本地数据。 遵循 [上层规约](../AGENTS.md)，先读[接入说明](./README.md)、[模块声明](./build.gradle)和[真实调用](../../demos/src/main/java/com/jobs/androidjava/demos/Sections/networking/NetworkLabs.java)。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、组件边界 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

维护 Java 实现。公开入口与配套源码见 [src/main](./src/main/)，核对 JobsNetworking、JobsWebSocket。同步请求放在工作线程。request 超限报错，preview 允许截断。网络权限、局域网确认和界面更新由宿主控制。 仅在内存中维护当前状态，组件不写业务数据库。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、变更与验证 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

修改实现后联动宿主调用、独立示例、测试和[官网资料](./.官网/组件.json)。保持 [README](./README.md) 与 [官网](./.官网/index.html) 一致，更新流程、依赖、真实返回值、评分证据。核验 发送请求、超出上限、取消 的三维演示及降级交互。

在工程根执行以下命令，验证 离线传输替身、响应上限、取消与 WebSocket 地址检查。变更涉及 请求与取消 时补回归用例，检查失败和退出路径。未接真实外部服务，局域网权限及断网重连待验。

```bash
./gradlew :JobsJavaNetworking:assembleDebug :JobsJavaNetworking:testDebugUnitTest
```

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
