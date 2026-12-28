# WindowsOS · Fastlane 工程任务菜单

![Jobs出品，必属精品](https://picsum.photos/1500/400)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#%E5%89%8D%E8%A8%80)
- [一、从 PowerShell 运行](#jobs-toc-heading-2)
- [二、首次准备与锁定依赖](#jobs-toc-heading-3)
- [三、日志与故障定位](#jobs-toc-heading-4)

</details>
<!-- jobs-toc:end -->

---

## 🔥 <span id="前言">前言</span>

> 当前总行数：28（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

[双击 【WindowsOS】🚀Fastlane.cmd](./【WindowsOS】🚀Fastlane.cmd)，直接按回车。直接选择当前工程的任务，单独检出也能运行。用 ↑ / ↓ 移动，回车执行一项，← 返回上一层，Esc 或 Ctrl+C 取消。建议先用 `version` 读工程版本，再用 `check` 查工具链。[工程任务与产物](../README.md) · [PowerShell 实现](./【WindowsOS】🚀Fastlane.ps1)

## <span id="jobs-toc-heading-2" data-jobs-toc="v2">一、从 PowerShell 运行 <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a></span><!-- jobs-toc:heading-end -->

在当前脚本包目录运行。带参数时跳过菜单，不需要 [**fzf**](https://github.com/junegunn/fzf)。

```powershell
$menu = ".\【WindowsOS】🚀Fastlane.cmd"
& $menu --list
& $menu --run version
& $menu --run check
& $menu --version
& $menu --lanes
```

| 参数 | 用途 |
| --- | --- |
| `--help` | 查看当前入口的参数 |
| `--list` | 读取本地任务和影响范围，无需 Ruby |
| `--run 任务名` | 只接受清单中的任务，测试或构建可能联网、更新缓存和覆盖产物 |
| `--version` | 查看 Fastlane 工具版本，和工程的 `version` 分开 |
| `--lanes` | 由 Fastlane 解析当前工程的 Fastfile |

## <span id="jobs-toc-heading-3" data-jobs-toc="v2">二、首次准备与锁定依赖 <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a></span><!-- jobs-toc:heading-end -->

入口使用 Windows PowerShell 5.1。也可用 `pwsh -NoProfile -File ".\【WindowsOS】🚀Fastlane.ps1" --help` 检查 PowerShell 7。双击菜单还要把 `fzf.exe` 放到 PATH。准备 [**RubyInstaller**](https://rubyinstaller.org/downloads/) 的 x64 UCRT + Devkit 环境，按 [**Fastlane** 安装说明](https://docs.fastlane.tools/getting-started/android/setup/) 配置 Ruby。默认调用 PATH 中的 `fastlane`，可在自己的 Ruby 环境运行 `gem install fastlane`。启动器不自动安装工具。

如需复用锁文件，先在[上级配置目录](../)用与 `Gemfile.lock` 末尾一致的 [**Bundler**](https://bundler.io/) 执行 `bundle install`。回到当前目录后运行以下命令。锁定模式会先做 `bundle check`，缺依赖时停止。

```powershell
$env:JOBS_FASTLANE_BUNDLE = "1"
& $menu --run version
Remove-Item Env:JOBS_FASTLANE_BUNDLE
```

## <span id="jobs-toc-heading-4" data-jobs-toc="v2">三、日志与故障定位 <a href="#前言" style="font-size:17px; color:green;"><b>🔼</b></a> <a href="#🔚" style="font-size:17px; color:green;"><b>🔽</b></a></span><!-- jobs-toc:heading-end -->

`.cmd` 使用 `-NoProfile`，先检查执行策略。仅在所有作用域均未配置且默认策略为 `Restricted` 时，对本次 PowerShell 子进程使用 `RemoteSigned`。脚本被策略拦截时，检查 `Get-ExecutionPolicy -List`，按所在组织要求使用获准的本地副本或签名版本。入口不改用户或机器策略。

运行时在所选工程的 `Scripts/fastlane/` 执行。每次调用的命令、纯文本输出和退出码写入 `%TEMP%\JobsFastlane.*.log`，以终端显示的路径为准。分享前检查路径和业务信息。若强制关闭后终端配色未恢复，可在原窗口按提示使用本次生成的恢复脚本。

用 `$LASTEXITCODE` 读取结果。取消返回 130，参数错误 64，任务清单无效 65，文件缺失 66，工具或锁定依赖未就绪 69，日志创建或写入失败 73 / 74。业务执行失败优先保留实际退出码。不上传、不提审、不提交代码。

<a id="🔚" href="#前言" style="font-size:17px; color:green; font-weight:bold;">我是有底线的➤点我回到首页</a>
