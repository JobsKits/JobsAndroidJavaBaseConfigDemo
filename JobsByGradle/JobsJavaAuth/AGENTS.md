# JobsJavaAuth 维护规约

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

同一张表单处理登录、注册和找回密码。校验输入后向宿主提交，宿主可以把错误返回到具体字段。 遵循 [上层规约](../AGENTS.md)，先读[接入说明](./README.md)、[模块声明](./build.gradle)和[真实调用](../../demos/src/main/java/com/jobs/androidjava/demos/Sections/shared/BusinessLabs.java)。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、组件边界 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

维护 Java 实现。公开入口与配套源码见 [src/main](./src/main/)，核对 JobsAuthCard。账号建议与认证结果由 Host 提供。切换模式清空密码，演示口令下限为 4 位，生产规则由业务方决定。 组件不落库。宿主负责账号历史，示例密码只在内存中使用。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、变更与验证 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

修改实现后联动宿主调用、独立示例、测试和[官网资料](./.官网/组件.json)。保持 [README](./README.md) 与 [官网](./.官网/index.html) 一致，更新流程、依赖、真实返回值、评分证据。核验 登录、注册、找回密码 的三维演示及降级交互。

在工程根执行以下命令，验证 三种模式的标题和切换期间不触发提交。变更涉及 表单与字段反馈 时补回归用例，检查失败和退出路径。未覆盖口令校验及登录成功回调。

```bash
./gradlew :JobsJavaAuth:assembleDebug :JobsJavaAuth:connectedDebugAndroidTest
```

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
