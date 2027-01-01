# <span id="前言">应用启动巡检</span>

![Jobs出品，必属精品](https://picsum.photos/1500/400)

## 🔥 前言

> 当前总行数：10（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

## 一、运行 <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a>

可在 Finder 双击此 .command，或在本工程根目录运行。准备 macOS、可用的 `adb`、已解锁的真机或模拟器，以及该工程已安装的 App。只有一个可用目标时自动选择，多目标时传入 `--device`。

```shell
./Scripts/【MacOS】🧪设备巡检.command/【MacOS】🧪设备巡检.command
./Scripts/【MacOS】🧪设备巡检.command/【MacOS】🧪设备巡检.command --device '<设备 ID>' --yes
```

<span id="tablet-check">**Android 平板**</span>　用 `adb devices` 查看目标，取平板的设备 ID 传给 `--device`。脚本检查应用启动。另在平板打开侧栏，旋转屏幕并缩小分屏窗口，检查目录和浮钟是否留在窗口内，点遮罩收起侧栏。[窗口行为和验证状态](../../README.md#tablet-window)

- 可用 `--tool` 指定工具路径，`--output-dir` 指向一个已存在的结果父目录。
- 工具启动 `com.jobs.androidjava`，核对当前应用的可见界面，再保存 PNG 截图、界面树、启动输出和 `result.json`。默认把本轮产物放进独立的系统临时目录，运行日志会显示实际位置。
- 命令保留应用安装和数据。使用前请解锁目标设备。首次启动的系统权限提示由操作者处理。巡检通过表示应用能启动和绘制界面，网络联调和其它功能需分别检查。 [平台工具说明](https://developer.android.com/tools/adb)

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
