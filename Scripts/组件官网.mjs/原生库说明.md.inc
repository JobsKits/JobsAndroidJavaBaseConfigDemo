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

