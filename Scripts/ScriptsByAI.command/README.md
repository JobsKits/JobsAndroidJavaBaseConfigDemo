# ScriptsByAI

![Jobs出品，必属精品](https://picsum.photos/1500/400)

<!-- jobs-toc:start -->
<!-- jobs-toc:source {"v":2,"token":"[toc]"} -->
<details>
<summary>📚 目录（点击展开 / 收起）</summary>

- [🔥 前言](#jobs-toc-heading-1)
- [一、安装清单](#skills)
- [二、运行与检查](#run)

</details>
<!-- jobs-toc:end -->

---

## <span id="jobs-toc-heading-1" data-jobs-toc="v2">🔥 前言</span><!-- jobs-toc:heading-end -->

> 当前总行数：12（有效行，不计空行、以 # 开头的行和代码围栏行，代码正文计入）

同步 Android Java 工程所需的项目级 Codex Skills。

## 一、<span id="skills">安装清单</span>

- 公共 Skills 为 `jobs-github-actions`、`jobs-git-repository`、`jobs-markdown-docs`、`jobs-macos-shell`。
- 工程额外安装 `jobs-gui`。JobsSkills 提供 Android 原生平台规范，项目以 `jobs-gui` 取得 Android 开发指导。 [工程清单](./Skills.list)
- 安装源是 [JobsSkills](https://github.com/JobsKits/JobsSkills) 的默认分支。每次运行同步清单里的最新内容。

## 二、<span id="run">运行与检查</span>

在工程根目录执行。

```zsh
./Scripts/ScriptsByAI.command/ScriptsByAI.command
```

脚本先展示同步范围，按回车继续，`Ctrl+C` 取消。自动化入口可传入 `--yes`。脚本用 zsh 运行。进入安装前检查 Node.js 22.20 或以上、`npx`、通过 `npx` 实际启动的 `skills` CLI 和 Git。任一步失败时返回非零退出码，诊断写入退出时打印的临时日志。安装工具由 npm 提供，Skill 内容通过 GitHub 获取。 [Vercel CLI](https://github.com/vercel-labs/skills#install-a-skill)

同步结果写入当前工程的 `.agents/skills/`，实际提交号记录在 `skills-lock.json`。本脚本负责的 Skill 目录、锁文件和同步锁均由项目 Git 忽略。
