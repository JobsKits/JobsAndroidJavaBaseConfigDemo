# JobsJavaMediaGrid 维护规约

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

按稳定 ID 去重，按三列呈现最多九项媒体。支持拖动换位、拖入删除区以及只读预览。 遵循 [上层规约](../AGENTS.md)，先读[接入说明](./README.md)、[模块声明](./build.gradle)和[真实调用](../../demos/src/main/java/com/jobs/androidjava/demos/Sections/media-and-navigation/MediaGridLab.java)。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、组件边界 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

维护 Java 实现。公开入口与配套源码见 [src/main](./src/main/)，核对 JobsMediaGrid、JobsMediaItem、JobsMediaPreview、MediaImages。本地项使用 Uri。远程预览由 PreviewResolver 提供，切页或退出时取消。Android 9 起可用系统动图解码，更低版本显示静态图。多语言宿主可用 new JobsMediaGrid(activity, panel::t) 传入译文查询函数，预览、音量和错误提示随页面语言更新。 组件持有显示列表，文件和访问授权由宿主管理。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、变更与验证 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

修改实现后联动宿主调用、独立示例、测试和[官网资料](./.官网/组件.json)。保持 [README](./README.md) 与 [官网](./.官网/index.html) 一致，更新流程、依赖、真实返回值、评分证据。核验 添加一项、交换位置、删除一项 的三维演示及降级交互。

在工程根执行以下命令，验证 去重、添加格位置与只读清空，尾行空位不撑高网格。变更涉及 网格与预览 时补回归用例，检查失败和退出路径。未验证真机拖拽触感与远程媒体授权。

```bash
./gradlew :JobsJavaMediaGrid:assembleDebug :JobsJavaMediaGrid:connectedDebugAndroidTest
```

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
