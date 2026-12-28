# JobsJavaMobileDB 维护规约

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

在应用私有目录演练写入、重开、重复确认和回滚。自定义数据库接口按租约管理异步请求。 遵循 [上层规约](../AGENTS.md)，先读[接入说明](./README.md)、[模块声明](./build.gradle)和[真实调用](../../demos/src/main/java/com/jobs/androidjava/demos/Sections/database/MobileDatabaseLab.java)。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、组件边界 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

维护 Java 实现。公开入口与配套源码见 [src/main](./src/main/)，核对 Demo、JobsMobileDB。在工作线程使用独立测试目录。自定义业务初始化后先等 ready，再 call，最后 closeAsync。取消不代表事务回滚，按原操作标识核对。 JobsJavaMobileDB 封装 JobsMobileDB 0.1.0-dev，SQLite 3.53.0。数据保存在应用私有目录，账号隔离。内核版本依据原随包验证记录，非系统 SQLite。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、变更与验证 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

修改实现后联动宿主调用、独立示例、测试和[官网资料](./.官网/组件.json)。保持 [README](./README.md) 与 [官网](./.官网/index.html) 一致，更新流程、依赖、真实返回值、评分证据。核验 离线发送、重开、重复确认 的三维演示及降级交互。

在工程根执行以下命令，验证 实际 JNI 写入、发送、重开、确认及非法路径。变更涉及 持久化与 JNI 时补回归用例，检查失败和退出路径。仅在 arm64 模拟器运行，另两种 ABI 未运行。

```bash
./gradlew :JobsJavaMobileDB:assembleDebug :JobsJavaMobileDB:connectedDebugAndroidTest
```

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
