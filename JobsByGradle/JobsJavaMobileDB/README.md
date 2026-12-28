# JobsJavaMobileDB · Android Java

[![Android Java](https://img.shields.io/badge/Android-Java-14765d?logo=android)](https://developer.android.com/)

![Jobs出品，必属精品](https://picsum.photos/1500/400)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#%E5%89%8D%E8%A8%80)
- [一、使用与约束](#jobs-toc-heading-2)
- [二、环境与接入](#jobs-toc-heading-3)
- [三、架构与关键流程](#jobs-toc-heading-4)
- [四、验证与评分](#jobs-toc-heading-5)
- [五、原生库复核与分发](#%E5%8E%9F%E7%94%9F%E5%BA%93%E5%A4%8D%E6%A0%B8%E4%B8%8E%E5%88%86%E5%8F%91)

</details>
<!-- jobs-toc:end -->

---

## 🔥 <span id="前言">前言</span>

> 当前总行数：45（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

在应用私有目录演练写入、重开、重复确认和回滚。自定义数据库接口按租约管理异步请求。

[本地官网](./.官网/index.html)和各子站顶栏可切换三种主题与十种语言，默认跟随系统。浏览器保存选择，示例代码保留原文。 [Pages 发布路径](https://jobskits.github.io/JobsAndroidJavaBaseConfigDemo/JobsByGradle/JobsJavaMobileDB/) · [目录](../README.md) · [真实调用](../../demos/src/main/java/com/jobs/androidjava/demos/Sections/database/MobileDatabaseLab.java) · [规约](./AGENTS.md)。线上状态以部署结果为准。

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、使用与约束 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

进入「数据库 → JobsMobileDB」，用模拟账号写入数据后重开并确认。

在工作线程使用独立测试目录。自定义业务初始化后先等 ready，再 call，最后 closeAsync。取消不代表事务回滚，按原操作标识核对。

**数据库与版本**　JobsJavaMobileDB 封装 JobsMobileDB 0.1.0-dev，SQLite 3.53.0。数据保存在应用私有目录，账号隔离。内核版本依据原随包验证记录，非系统 SQLite。

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、环境与接入 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

最低 API 26，编译平台 37.2，Build Tools 37.0.0，JVM 17。验证使用 AGP 9.5.3、Gradle 9.8.2、JDK 25。

无额外 Gradle 运行依赖。

复制 JobsJavaMobileDB 到宿主 JobsByGradle 目录，在根构建脚本声明同版本 com.android.library，保留 Google 与 Maven Central。示例参数由实际页面提供。

```groovy
// settings.gradle
include ':JobsJavaMobileDB'
project(':JobsJavaMobileDB').projectDir = file('JobsByGradle/JobsJavaMobileDB')

// app/build.gradle
dependencies {
    implementation project(':JobsJavaMobileDB')
}
```

```java
JSONObject reply = Demo.execute(directory, "A", "seed", 0);
if (!reply.getBoolean("verified")) throw new IllegalStateException("seed");
```

## <span id="jobs-toc-heading-4" data-jobs-toc="v2">三、架构与关键流程 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

```mermaid
flowchart LR
    A["Java 宿主"] --> B["JobsJavaMobileDB"]
    B --> C["JNI · SQLite"]
```

```mermaid
flowchart TD
    P0["写入待发消息"] --> P1["重开数据库"] --> P2["按操作标识确认"] --> P3["验证回执幂等"]
```

## <span id="jobs-toc-heading-5" data-jobs-toc="v2">四、验证与评分 <a href="#前言">🔼</a> <a href="#🔚">🔽</a></span><!-- jobs-toc:heading-end -->

从工程根执行。设备用例需要已连接的测试设备。

```bash
./gradlew :JobsJavaMobileDB:assembleDebug :JobsJavaMobileDB:connectedDebugAndroidTest
```

**86/100**　工程自评。库构建 30/30，已生成 JobsJavaMobileDB-debug.aar。宿主接入 25/25，主工程及最小宿主完成构建。持久化与 JNI 26/30，已验证实际 JNI 写入、发送、重开、确认及非法路径。运行环境 5/15，已覆盖API 36 · arm64 模拟器。

2026-12-26 · API 36 · arm64 模拟器 · 1 项通过。实际 JNI 写入、发送、重开、确认及非法路径。 [逐项记录](./.官网/验证记录.json)

**待验**　仅在 arm64 模拟器运行，另两种 ABI 未运行。 尚未进行真机验证。

**离线消息**　在工作线程使用同一私有目录和模拟账号，按 `seed → send → reopen → ack` 执行。每一步同时验证 `ok` 与 `verified`，重开后应能找到待发消息。详见[设备测试](./src/androidTest/java/com/jobs/mobiledb/)。

**自定义读写**　[示例接口](./src/main/java/com/jobs/mobiledb/Demo.java)只操作模拟数据。业务侧将应用私有的新库文件和迁移、语句配置交给 [JobsMobileDB](./src/main/java/com/jobs/mobiledb/JobsMobileDB.java)，依次等待 `ready()`、`call(command)` 和 `closeAsync()`。自定义文件以 `.db` 结尾，配置可参考[示例数据](../Example/consumer/src/main/res/raw/database.json)。取消后按原操作标识查询回执，避免重复写入。

## 五、<span id="原生库复核与分发">原生库复核与分发</span> <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

[摘要清单](./SHA256SUMS)覆盖模块构建配置、主源码、原生包和许可。会自动转换目录的 Markdown 文档及设备测试单独验证。

**复核原生库**　在本目录执行。以下命令用 [**CMake**](https://cmake.org/) 从[源码归档](./Native/Source.tar.gz)和[桥接源码](./Native/JNI.cpp)重建一个架构，产物在 `$out/package/libjmdb_jni.so`。其他架构替换 `ANDROID_ABI`。首次构建需要下载固定版本依赖，已有本地依赖时可传 `-DJMDB_DEPS_DIR="$JMDB_DEPS_DIR"`。

```shell
shasum -a 256 -c SHA256SUMS
out="$(mktemp -d)"
cmake -S Native -B "$out" -G Ninja \
  -DCMAKE_TOOLCHAIN_FILE="$ANDROID_NDK_HOME/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-26 \
  -DANDROID_STL=c++_static -DCMAKE_BUILD_TYPE=Release
cmake --build "$out" --target jmdb_demo
```

分发时保留[许可](./LICENSE)和[第三方声明](./ThirdPartyNotices.txt)。

<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>
