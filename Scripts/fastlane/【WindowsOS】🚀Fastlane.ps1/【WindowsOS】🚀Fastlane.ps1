#Requires -Version 5.1
# 脚本自述：
# - 脚本名称：WindowsOS Fastlane 本地任务菜单。
# - 核心用途：读取工程的 tasks.tsv，只执行选中的一个 Fastlane 任务。
# - 影响范围：依赖、构建、测试可能联网，更新缓存和本地产物。无自动上传。
# - 运行提示：双击同名 .cmd 或传入 --help；无参数要求交互终端和 fzf。
# - 请通过独立 PowerShell 进程使用，保留终端编码、颜色和工具失败码。
# BEGIN JOBS_TERMINAL_STYLE_V1 - session-only colors; no profile or registry changes.
function New-JobsTerminalStyleState {
    if ($PSVersionTable.PSVersion.Major -lt 5) { return @{ JobsTerminalPlainFallback = $true; Before = @{} } }
    if ([Environment]::OSVersion.Platform -ne [PlatformID]::Win32NT -or $Host.Name -ne 'ConsoleHost') { return $null }
    if ([Console]::IsInputRedirected -or [Console]::IsOutputRedirected -or [Console]::IsErrorRedirected) { return $null }
    if ((Test-Path Env:NO_COLOR) -or $env:TERM -ieq 'dumb' -or $env:PLAIN_OUTPUT -eq '1') { return $null }
    foreach ($key in [Environment]::GetEnvironmentVariables().Keys) {
        if ([string]$key -match '^(?i:SOURCE_?TREE)') { return $null }
    }
    if (-not ('Jobs.TerminalStyleV1.Native' -as [type])) {
        try {
        Add-Type -ErrorAction Stop -TypeDefinition @'
using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.Runtime.InteropServices;
using System.Text;
using System.Text.RegularExpressions;
namespace Jobs.TerminalStyleV1 {
    public static class Native {
        [StructLayout(LayoutKind.Explicit, Size=20, CharSet=CharSet.Unicode)]
        public struct InputRecord {
            [FieldOffset(0)] public ushort Kind;
            [FieldOffset(4)] public int Down;
            [FieldOffset(8)] public ushort Repeat;
            [FieldOffset(10)] public ushort Key;
            [FieldOffset(12)] public ushort Scan;
            [FieldOffset(14)] public char Character;
            [FieldOffset(16)] public uint Modifiers;
        }
        [DllImport("kernel32.dll")] static extern IntPtr GetStdHandle(int n);
        [DllImport("kernel32.dll")] static extern IntPtr GetConsoleWindow();
        [DllImport("kernel32.dll")] static extern bool GetConsoleMode(IntPtr h, out uint mode);
        [DllImport("kernel32.dll")] static extern bool SetConsoleMode(IntPtr h, uint mode);
        [DllImport("kernel32.dll")] static extern uint WaitForSingleObject(IntPtr h, uint milliseconds);
        [DllImport("kernel32.dll")] static extern bool GetNumberOfConsoleInputEvents(IntPtr h, out uint count);
        [DllImport("kernel32.dll", CharSet=CharSet.Unicode, ExactSpelling=true)] static extern bool ReadConsoleInputW(IntPtr h, [Out] InputRecord[] records, uint count, out uint read);
        [DllImport("kernel32.dll", CharSet=CharSet.Unicode, ExactSpelling=true)] static extern bool WriteConsoleInputW(IntPtr h, InputRecord[] records, uint count, out uint written);
        const string OwnerName = "JOBS_TERMINAL_STYLE_WINDOWS_OWNER";
        static readonly string[] Keys = { "10", "11", "4;0", "4;1", "4;2", "4;3", "4;4", "4;5", "4;6", "4;7", "4;8", "4;9", "4;10", "4;11", "4;12", "4;13", "4;14", "4;15" };
        static readonly string[] Hex = { "000000", "ff5f56", "5fd787", "ffd75f", "5fafff", "d787ff", "5fd7ff", "eeeeee", "9e9e9e", "ff8787", "87ffaf", "ffff87", "87bfff", "ffafff", "afffff", "ffffff" };
        static readonly Regex Reply = new Regex("\\x1b\\](?<key>10|11|4;[0-9]{1,2});(?<rgb>rgb:[0-9a-f]{1,4}/[0-9a-f]{1,4}/[0-9a-f]{1,4})(?:\\x07|\\x1b\\\\)", RegexOptions.IgnoreCase);
        public sealed class State {
            public IntPtr Input, Output;
            public uint OutputMode;
            public ConsoleColor Foreground, Background;
            public Dictionary<string,string> Original, Applied;
            public string Owner, PreviousOwner, Recovery;
            public bool Active, ModeChanged, Fallback;
            public Dictionary<string,string> EnvironmentBefore = new Dictionary<string,string>();
        }
        static string Escape(string key, string value) { return "\x1b]" + key + ";" + value + "\x07"; }
        static string Rgb(string hex) { return "rgb:" + hex.Substring(0,2) + "/" + hex.Substring(2,2) + "/" + hex.Substring(4,2); }
        static string Normal(string rgb) {
            string[] parts = rgb.Substring(4).Split('/');
            for (int n=0; n<3; n++) {
                int maximum = (1 << (4 * parts[n].Length)) - 1;
                int value = Convert.ToInt32(parts[n],16);
                parts[n] = ((value * 65535L + maximum/2) / maximum).ToString("x4");
            }
            return String.Join("/",parts);
        }
        // Preserve unrelated key/window records instead of consuming user input during color queries.
        static Dictionary<string,string> Query(State state) {
            uint pending;
            if (!GetNumberOfConsoleInputEvents(state.Input,out pending) || pending != 0) { return null; }
            StringBuilder commands = new StringBuilder();
            foreach (string key in Keys) { commands.Append(Escape(key,"?")); }
            Console.Write(commands.ToString());
            List<InputRecord> records = new List<InputRecord>();
            List<int> characterIndices = new List<int>();
            StringBuilder text = new StringBuilder();
            Dictionary<string,string> result = new Dictionary<string,string>();
            Stopwatch timer = Stopwatch.StartNew();
            try {
                while (timer.ElapsedMilliseconds < 600) {
                    if (result.Count == Keys.Length && GetNumberOfConsoleInputEvents(state.Input,out pending) && pending == 0) { break; }
                    if (WaitForSingleObject(state.Input,20) != 0) { continue; }
                    InputRecord[] item = new InputRecord[1]; uint read;
                    if (!ReadConsoleInputW(state.Input,item,1,out read) || read != 1) { break; }
                    int index = -1;
                    if (item[0].Kind == 1 && item[0].Character != '\0') {
                        if (item[0].Down != 0) { index = text.Length; text.Append(item[0].Character); }
                        else if (text.Length != 0 && text[text.Length-1] == item[0].Character) { index = text.Length-1; }
                    }
                    records.Add(item[0]); characterIndices.Add(index);
                    foreach (Match match in Reply.Matches(text.ToString())) {
                        string key = match.Groups["key"].Value;
                        if (Array.IndexOf(Keys,key) >= 0) { result[key] = match.Groups["rgb"].Value; }
                    }
                }
            } finally {
                bool[] used = new bool[text.Length];
                foreach (Match match in Reply.Matches(text.ToString())) {
                    for (int n=match.Index; n<match.Index+match.Length; n++) { used[n] = true; }
                }
                List<InputRecord> replay = new List<InputRecord>();
                for (int n=0; n<records.Count; n++) {
                    int index = characterIndices[n];
                    if (index < 0 || !used[index]) { replay.Add(records[n]); }
                }
                if (replay.Count != 0) {
                    uint written;
                    if (!WriteConsoleInputW(state.Input,replay.ToArray(),(uint)replay.Count,out written) || written != replay.Count) {
                        Console.Error.WriteLine("[Jobs] Could not replay terminal input; color protection is unavailable.");
                        result.Clear();
                    }
                }
            }
            return result.Count == Keys.Length ? result : null;
        }
        static void Plain(State state) {
            foreach (string key in new string[] { "NO_COLOR", "PLAIN_OUTPUT", "FORCE_COLOR", "CLICOLOR", "ANSI_COLORS_DISABLED" }) {
                state.EnvironmentBefore[key] = Environment.GetEnvironmentVariable(key);
                Environment.SetEnvironmentVariable(key, key == "FORCE_COLOR" || key == "CLICOLOR" ? "0" : "1");
            }
            state.Fallback = true;
        }
        public static void Enter(State state) {
            try {
                state.Input = GetStdHandle(-10); state.Output = GetStdHandle(-11);
                uint inputMode;
                if (!GetConsoleMode(state.Input,out inputMode) || !GetConsoleMode(state.Output,out state.OutputMode)) { Plain(state); return; }
                IntPtr window = GetConsoleWindow();
                if (window == IntPtr.Zero) { Plain(state); return; }
                string identity = window.ToInt64().ToString("x");
                state.PreviousOwner = Environment.GetEnvironmentVariable(OwnerName);
                if (!String.IsNullOrEmpty(state.PreviousOwner)) {
                    string[] owner = state.PreviousOwner.Split(':');
                    int pid; long started;
                    if (owner.Length == 3 && owner[0] == identity && Int32.TryParse(owner[1],out pid) && Int64.TryParse(owner[2],out started)) {
                        try { if (Process.GetProcessById(pid).StartTime.ToUniversalTime().Ticks == started) { return; } } catch {}
                    }
                }
                state.Foreground = Console.ForegroundColor; state.Background = Console.BackgroundColor;
                if ((state.OutputMode & 4) == 0) {
                    if (!SetConsoleMode(state.Output,state.OutputMode | 4)) { Plain(state); return; }
                    state.ModeChanged = true;
                }
                state.Original = Query(state);
                if (state.Original == null) { Restore(state); Plain(state); return; }
                state.Applied = new Dictionary<string,string>();
                state.Applied["10"] = "rgb:ff/ff/ff"; state.Applied["11"] = "rgb:00/00/00";
                for (int n=0; n<16; n++) { state.Applied["4;"+n] = Rgb(Hex[n]); }
                StringBuilder restore = new StringBuilder();
                foreach (string key in Keys) { restore.Append(Escape(key,state.Original[key])); }
                string encoded = Convert.ToBase64String(Encoding.UTF8.GetBytes(restore.ToString()));
                state.Recovery = Path.Combine(Path.GetTempPath(),"JobsTerminalStyle-"+Process.GetCurrentProcess().Id+"-"+Guid.NewGuid().ToString("N")+".ps1");
                string manual = "# Restore only the session colors saved by this Jobs script.\r\n"+
                    "if ([Console]::IsOutputRedirected) { throw 'Run in the original console.' }\r\n"+
                    "Add-Type -Namespace Jobs -Name RecoveryConsole -MemberDefinition '[System.Runtime.InteropServices.DllImport(\"kernel32.dll\")] public static extern System.IntPtr GetStdHandle(int n); [System.Runtime.InteropServices.DllImport(\"kernel32.dll\")] public static extern bool GetConsoleMode(System.IntPtr h, out uint m); [System.Runtime.InteropServices.DllImport(\"kernel32.dll\")] public static extern bool SetConsoleMode(System.IntPtr h, uint m);'\r\n"+
                    "$h = [Jobs.RecoveryConsole]::GetStdHandle(-11); [uint32]$m = 0\r\n"+
                    "if (-not [Jobs.RecoveryConsole]::GetConsoleMode($h, [ref]$m)) { throw 'Run in the original console.' }\r\n"+
                    "try {\r\nif (-not [Jobs.RecoveryConsole]::SetConsoleMode($h, ($m -bor 4))) { throw 'Cannot enable terminal recovery.' }\r\n"+
                    "[Console]::Write([Text.Encoding]::UTF8.GetString([Convert]::FromBase64String('"+encoded+"')))\r\n"+
                    "[Console]::ForegroundColor = [ConsoleColor]"+((int)state.Foreground)+"\r\n"+
                    "[Console]::BackgroundColor = [ConsoleColor]"+((int)state.Background)+"\r\n"+
                    "[Console]::Write([string][char]27 + '[39;49m')\r\n"+
                    "} finally { [void][Jobs.RecoveryConsole]::SetConsoleMode($h, $m) }\r\n";
                File.WriteAllText(state.Recovery,manual,new UTF8Encoding(false));
                state.Owner = identity+":"+Process.GetCurrentProcess().Id+":"+Process.GetCurrentProcess().StartTime.ToUniversalTime().Ticks;
                Environment.SetEnvironmentVariable(OwnerName,state.Owner);
                state.Active = true;
                foreach (string key in Keys) { Console.Write(Escape(key,state.Applied[key])); }
                Console.ForegroundColor = ConsoleColor.White; Console.BackgroundColor = ConsoleColor.Black;
                Dictionary<string,string> check = Query(state);
                foreach (string key in Keys) {
                    if (check == null || Normal(check[key]) != Normal(state.Applied[key])) { Restore(state); Plain(state); return; }
                }
            } catch (Exception error) {
                Restore(state); Plain(state);
                Console.Error.WriteLine("[Jobs] Terminal style unavailable: " + error.Message);
            }
        }
        public static void Restore(State state) {
            if (state == null) { return; }
            try {
                if (state.Active) {
                    Dictionary<string,string> current = Query(state);
                    bool complete = current != null;
                    if (current != null) {
                        bool restoreForeground = Console.ForegroundColor == ConsoleColor.White && Normal(current["10"]) == Normal(state.Applied["10"]) && Normal(current["4;15"]) == Normal(state.Applied["4;15"]);
                        bool restoreBackground = Console.BackgroundColor == ConsoleColor.Black && Normal(current["11"]) == Normal(state.Applied["11"]) && Normal(current["4;0"]) == Normal(state.Applied["4;0"]);
                        foreach (string key in Keys) {
                            if (Normal(current[key]) == Normal(state.Applied[key])) { Console.Write(Escape(key,state.Original[key])); }
                            else if (Normal(current[key]) != Normal(state.Original[key])) {
                                complete = false; Console.Error.WriteLine("[Jobs] Kept a concurrent color change: " + key);
                            }
                        }
                        if (restoreForeground) { Console.ForegroundColor = state.Foreground; Console.Write("\x1b[39m"); }
                        if (restoreBackground) { Console.BackgroundColor = state.Background; Console.Write("\x1b[49m"); }
                    }
                    if (complete) {
                        Dictionary<string,string> check = Query(state);
                        foreach (string key in Keys) { if (check == null || Normal(check[key]) != Normal(state.Original[key])) { complete = false; } }
                    }
                    if (complete) { File.Delete(state.Recovery); }
                    else { Console.Error.WriteLine("[Jobs] Color restore needs review. Manual recovery: powershell -NoProfile -File \""+state.Recovery+"\""); }
                }
            } catch (Exception error) {
                Console.Error.WriteLine("[Jobs] Color restore failed: "+error.Message+"; recovery: "+state.Recovery);
            } finally {
                if (state.Owner != null && Environment.GetEnvironmentVariable(OwnerName) == state.Owner) { Environment.SetEnvironmentVariable(OwnerName,state.PreviousOwner); }
                state.Active = false;
                uint currentMode;
                if (state.ModeChanged && GetConsoleMode(state.Output,out currentMode) && currentMode == (state.OutputMode | 4)) { SetConsoleMode(state.Output,state.OutputMode); }
                state.ModeChanged = false;
                if (state.Fallback) {
                    foreach (KeyValuePair<string,string> pair in state.EnvironmentBefore) {
                        string applied = pair.Key == "FORCE_COLOR" || pair.Key == "CLICOLOR" ? "0" : "1";
                        if (Environment.GetEnvironmentVariable(pair.Key) == applied) { Environment.SetEnvironmentVariable(pair.Key,pair.Value); }
                    }
                    state.Fallback = false;
                }
            }
        }
    }
}
'@
        } catch {
            [Console]::Error.WriteLine('[Jobs] Terminal style setup failed; using plain output: ' + $_.Exception.Message)
            return @{ JobsTerminalPlainFallback = $true; Before = @{} }
        }
    }
    return New-Object Jobs.TerminalStyleV1.Native+State
}
# Guard setup is optional; failure keeps business behavior and the user's original terminal settings.
function Start-JobsTerminalStyle {
    param($State)
    if ($State -is [Collections.IDictionary] -and $State.Contains('JobsTerminalPlainFallback')) {
        foreach ($key in @('NO_COLOR', 'PLAIN_OUTPUT', 'FORCE_COLOR', 'CLICOLOR', 'ANSI_COLORS_DISABLED')) {
            $State.Before[$key] = [Environment]::GetEnvironmentVariable($key)
            [Environment]::SetEnvironmentVariable($key, $(if (@('FORCE_COLOR', 'CLICOLOR') -contains $key) { '0' } else { '1' }))
        }
        return
    }
    if ($null -ne $State) { [Jobs.TerminalStyleV1.Native]::Enter($State) }
}
# A finally block also runs for script exit and Ctrl+C; direct .NET calls avoid stopped pipelines.
function Stop-JobsTerminalStyle {
    param($State)
    if ($State -is [Collections.IDictionary] -and $State.Contains('JobsTerminalPlainFallback')) {
        foreach ($key in $State.Before.Keys) {
            $applied = if (@('FORCE_COLOR', 'CLICOLOR') -contains $key) { '0' } else { '1' }
            if ([Environment]::GetEnvironmentVariable($key) -ceq $applied) { [Environment]::SetEnvironmentVariable($key, $State.Before[$key]) }
        }
        return
    }
    if ($null -ne $State) { [Jobs.TerminalStyleV1.Native]::Restore($State) }
}
# 在统一的错误出口携带确切的失败码。
function Stop-JobsTask([int]$Code, [string]$Reason) {
    $failure = [Exception]::new($Reason)
    $failure.Data['JobsCode'] = $Code
    throw $failure
}
# 颜色只用于本次交互窗口，不写入日志或管道。
function Write-JobsPrompt([string]$Text, [string]$Color = 'Green') {
    if ($script:UseColor) { Write-Host $Text -ForegroundColor $Color }
    else { Write-Host $Text }
}
# 首屏按完整空回车确认，显式传参时直接校验参数。
function Show-JobsIntro([bool]$Interactive) {
    Write-JobsPrompt 'Fastlane · Windows 本地工程任务'
    Write-JobsPrompt '每次只执行一项。依赖、测试和构建可能联网并写缓存或产物。日志保存在临时目录。'
    Write-JobsPrompt '不自动安装工具、不上传。使用 --help 查看命令行参数。'
    if (-not $Interactive) { return }
    if ($Host.Name -ne 'ConsoleHost' -or [Console]::IsInputRedirected -or [Console]::IsOutputRedirected -or
        $env:IS_SOURCETREE_RUNTIME -eq '1') {
        Stop-JobsTask 64 '菜单需要交互终端。自动化请使用 --help 中的参数。'
    }
    $before = [Console]::TreatControlCAsInput
    try {
        [Console]::TreatControlCAsInput = $true
        do {
            Write-JobsPrompt '请直接按回车继续，Esc 或 Ctrl+C 取消。' Red
            $empty = $true
            while ($true) {
                $key = [Console]::ReadKey($true)
                if ([int]$key.KeyChar -in 3,4,26,27) { Stop-JobsTask 130 '已取消。' }
                if ($key.Key -eq 'Enter') { break }
                $empty = $false
            }
        } until ($empty)
    } finally {
        [Console]::TreatControlCAsInput = $before
    }
}
# 说明当前入口允许的命令，不开放任意参数透传。
function Show-JobsHelp {
    $prefix = ''
    if ($script:ParentMenu) {
        Write-Host '--projects                         查看 Windows 工程和检出状态'
        $prefix = '--project AndroidJava '
    }
    Write-Host ($prefix + '--list          读取本地任务清单')
    Write-Host ($prefix + '--lanes         解析 Fastfile 中的任务')
    Write-Host ($prefix + '--version       查看 Fastlane 版本')
    Write-Host ($prefix + '--run version   查看工程版本')
    Write-Host ($prefix + '--run check     检查工程环境，其余任务见 --list')
    Write-Host '--help 或 -h 查看帮助，无参数进入交互菜单。'
}
# 仅从父仓的固定子模块路径取名，不跟随任意配置值或路径。
function Get-JobsProjects {
    $modules = [IO.Path]::Combine($script:Root, '.gitmodules')
    if (-not [IO.File]::Exists($modules)) { Stop-JobsTask 66 '父仓缺少 .gitmodules。' }
    $allowed = @('AndroidJava','AndroidKotlin','Flutter','HarmonyOSArkTS','HarmonyOSCangjie','JavaScript','RN','UniApp','Vue3')
    $seen = @{}
    foreach ($line in [IO.File]::ReadAllLines($modules, $script:Utf8)) {
        if ($line -cnotmatch '^\s*path\s*=\s*(JobsBaseConfig@Jobs([A-Za-z0-9]+)BaseConfigDemo)\s*$') { continue }
        $folder = $Matches[1]
        $name = $Matches[2]
        if ($name -cnotin $allowed -or $seen.ContainsKey($name)) { continue }
        $seen[$name] = $true
        $dir = [IO.Path]::Combine($script:Root, $folder, 'Scripts', 'fastlane')
        $label = $folder
        if (-not [IO.File]::Exists([IO.Path]::Combine($dir, 'Fastfile')) -or
            -not [IO.File]::Exists([IO.Path]::Combine($dir, 'tasks.tsv'))) { $label += ' · 未就绪' }
        "$name`t$label"
    }
    if ($seen.Count -eq 0) { Stop-JobsTask 66 '未找到已登记的 Windows 工程。' }
}
# 拒绝越出目标工程的目录链接和缺失的配置。
function Get-JobsDirectory([string]$Project, [string[]]$Projects) {
    $dir = $script:Root
    $parts = @('Scripts', 'fastlane')
    if ($script:ParentMenu) {
        if ($Project -cnotin ($Projects | ForEach-Object { ($_ -split "`t")[0] })) {
            Stop-JobsTask 64 '工程名无效，请使用 --projects 查看 Windows 工程。'
        }
        $parts = @("JobsBaseConfig@Jobs${Project}BaseConfigDemo") + $parts
    }
    foreach ($part in $parts) {
        $dir = [IO.Path]::Combine($dir, $part)
        if (-not [IO.Directory]::Exists($dir)) { Stop-JobsTask 66 "未检出或缺少目录 $dir" }
        if ([IO.File]::GetAttributes($dir) -band [IO.FileAttributes]::ReparsePoint) {
            Stop-JobsTask 66 "请使用真实工程目录 $dir"
        }
    }
    foreach ($name in 'Fastfile','tasks.tsv','Appfile','Gemfile','Gemfile.lock') {
        $file = [IO.Path]::Combine($dir, $name)
        if ($name -in 'Fastfile','tasks.tsv' -and -not [IO.File]::Exists($file)) { Stop-JobsTask 66 "缺少文件 $file" }
        if ([IO.File]::Exists($file) -and ([IO.File]::GetAttributes($file) -band [IO.FileAttributes]::ReparsePoint)) {
            Stop-JobsTask 66 "配置不能是链接 $file"
        }
    }
    return $dir
}
# 校验整份 UTF-8 清单，排除依赖 Xcode 的 Flutter 模拟器构建。
function Get-JobsTasks([string]$Directory) {
    $file = [IO.Path]::Combine($Directory, 'tasks.tsv')
    $seen = @{}
    try { $rows = [IO.File]::ReadAllLines($file, $script:Utf8) }
    catch { Stop-JobsTask 65 "无法按 UTF-8 读取 $file" }
    foreach ($row in $rows) {
        if ($row -cnotmatch '^([a-z][a-z0-9_]*)\t([^\x00-\x1f\x7f]+)$' -or
            -not $Matches[2].Trim() -or $seen.ContainsKey($Matches[1])) {
            Stop-JobsTask 65 "任务清单格式错误或存在重名项 $file"
        }
        $name = $Matches[1]
        $seen[$name] = $true
        if ($name -cne 'ios_simulator') { $row }
    }
    if ($seen.Count -eq 0 -or ($seen.Count -eq 1 -and $seen.ContainsKey('ios_simulator'))) {
        Stop-JobsTask 65 '没有可供 Windows 使用的任务。'
    }
}
# 仅取 PATH 中的实际程序，Windows 允许 RubyInstaller 的 .bat / .cmd 包装。
function Find-JobsTool([string]$Name, [string]$Hint) {
    $names = @($Name)
    if ([Environment]::OSVersion.Platform -eq [PlatformID]::Win32NT) {
        $names = @("$Name.exe", "$Name.bat", "$Name.cmd")
    }
    foreach ($file in $names) {
        $tool = Get-Command -Name $file -CommandType Application -All -ErrorAction SilentlyContinue |
            Where-Object { $_.Source -notmatch '\\WindowsApps\\' } | Select-Object -First 1
        if ($tool) { return $tool.Source }
    }
    Stop-JobsTask 69 "找不到 $Name。$Hint"
}
# 屏蔽用户默认键位和自动选择，要求可运行的 fzf。
function Initialize-JobsPicker {
    foreach ($variable in 'FZF_DEFAULT_OPTS','FZF_DEFAULT_OPTS_FILE','FZF_DEFAULT_COMMAND') {
        [Environment]::SetEnvironmentVariable($variable, $null)
    }
    $script:Picker = Find-JobsTool 'fzf' '请先准备 fzf，或使用 --list 和 --run。'
    $version = & $script:Picker --version
    if ($LASTEXITCODE -ne 0 -or -not $version) { Stop-JobsTask 69 'fzf 版本检查失败。' }
    Write-Host "fzf · $script:Picker · $version"
}
# 左键返回上层前吸收连发键，避免误选。取消和失败不执行默认项。
function Select-JobsRow([string]$Title, [string[]]$Rows) {
    $options = @('--layout=reverse','--no-multi','--no-sort','--cycle','--height=80%',
        '--header=↑/↓ 选择，回车确认，← 返回上一层，Esc 或 Ctrl+C 取消',
        "--prompt=$Title › ", '--bind=up:up,down:down','--expect=left')
    if ($script:UseColor) { $options += '--color=header:bold:red,prompt:bold:red' }
    else { $options += '--no-color' }
    while ($true) {
        $result = @($Rows | & $script:Picker @options)
        $code = $LASTEXITCODE
        if ($code -in 0,1 -and $result.Count -gt 0 -and $result[0] -ceq 'left') {
            $clock = [Diagnostics.Stopwatch]::StartNew()
            while ($clock.ElapsedMilliseconds -lt 125) {
                if ([Console]::KeyAvailable) { [void][Console]::ReadKey($true) }
                else { Start-Sleep -Milliseconds 10 }
            }
            return $null
        }
        if ($code -eq 130) { Stop-JobsTask 130 '已取消。' }
        if ($code -eq 1) { Write-JobsPrompt '没有匹配项，请重新选择。' Red; continue }
        if ($code -ne 0 -or $result.Count -eq 0 -or $result[-1] -cnotin $Rows) {
            Stop-JobsTask 69 'fzf 未返回有效选项，请检查版本和终端。'
        }
        return ($result[-1] -split "`t")[0]
    }
}
# 区分全局 Fastlane 与锁定的 bundle exec，不跨模式降级。
function Get-JobsRunner([string]$Directory) {
    $env:FASTLANE_SKIP_DOCS = '1'
    $env:FASTLANE_OPT_OUT_USAGE = '1'
    $env:FASTLANE_SKIP_UPDATE_CHECK = '1'
    $env:FASTLANE_DISABLE_COLORS = '1'
    $env:FASTLANE_HIDE_CHANGELOG = '1'
    $env:SKIP_SLOW_FASTLANE_WARNING = '1'
    $env:LANG = 'en_US.UTF-8'
    $env:LC_ALL = 'en_US.UTF-8'
    if ([Environment]::OSVersion.Platform -eq [PlatformID]::Win32NT) {
        $env:RUBYOPT = ("$env:RUBYOPT -EUTF-8").Trim()
    }
    if (-not $env:JOBS_FASTLANE_BUNDLE -or $env:JOBS_FASTLANE_BUNDLE -ceq '0') {
        $app = Find-JobsTool 'fastlane' '请先准备 Ruby 和 Fastlane，或按 README 启用 Bundler。'
        return @{ Path = $app; Prefix = @() }
    }
    if ($env:JOBS_FASTLANE_BUNDLE -cne '1') { Stop-JobsTask 64 'JOBS_FASTLANE_BUNDLE 只允许 0 或 1。' }
    $app = Find-JobsTool 'bundle' '请检查 Ruby 和 Bundler。'
    $env:BUNDLE_GEMFILE = [IO.Path]::Combine($Directory, 'Gemfile')
    if (-not [IO.File]::Exists($env:BUNDLE_GEMFILE) -or -not [IO.File]::Exists("$env:BUNDLE_GEMFILE.lock")) {
        Stop-JobsTask 66 '锁定模式需要 Gemfile 和 Gemfile.lock。'
    }
    $env:BUNDLE_FROZEN = 'true'
    $env:BUNDLE_AUTO_INSTALL = 'false'
    $env:BUNDLE_DISABLE_VERSION_CHECK = 'true'
    & $app check | Out-Host
    if ($LASTEXITCODE -ne 0) { Stop-JobsTask 69 "依赖尚未就绪，请检查 Ruby 并在 $Directory 执行 bundle install。" }
    return @{ Path = $app; Prefix = @('exec', 'fastlane') }
}
# 只记录无控制码的文本，日志错误单独报告，保留业务退出码。
function Write-JobsLine([string]$Line, [string]$Color = '') {
    $plain = $Line -replace '\x1b\[[0-?]*[ -/]*[@-~]|\x1b\][^\x07\x1b]*(?:\x07|\x1b\\)|[\x00-\x08\x0b-\x1f\x7f]', ''
    if ($Color) { Write-JobsPrompt $plain $Color }
    else { Write-Host $plain }
    if (-not $script:LogFailed) {
        try { $script:Log.WriteLine($plain) }
        catch { $script:LogFailed = $true }
    }
}
# 在配置目录启动一次，逐行显示并写入独立日志，退出后还原位置。
function Invoke-JobsLane([string]$Directory, [string]$Lane) {
    Push-Location -LiteralPath $Directory
    try {
        $runner = Get-JobsRunner $Directory
        $params = $runner.Prefix + @($Lane)
        $file = [IO.Path]::Combine([IO.Path]::GetTempPath(), ('JobsFastlane.' + [guid]::NewGuid().ToString('N') + '.log'))
        try { $script:Log = [IO.StreamWriter]::new([IO.File]::Open($file, 'CreateNew', 'Write', 'Read'), $script:Utf8) }
        catch { Stop-JobsTask 73 "无法创建日志 $file" }
        $script:LogFailed = $false
        try {
            $script:Log.AutoFlush = $true
            Write-JobsLine "配置目录 · $Directory"
            Write-JobsLine "运行命令 · $($runner.Path) $params"
            Write-JobsLine "日志 · $file"
            if ($script:LogFailed) { Stop-JobsTask 74 '日志写入失败，未执行任务。' }
            $oldPreference = $ErrorActionPreference
            try {
                # Windows PowerShell 5.1 会把原生 stderr 包装成错误记录。
                $ErrorActionPreference = 'Continue'
                $global:LASTEXITCODE = 69
                & $runner.Path @params 2>&1 | ForEach-Object { Write-JobsLine ([string]$_) }
                $code = $LASTEXITCODE
            } finally {
                $ErrorActionPreference = $oldPreference
            }
            $tint = if ($code -eq 0) { 'Green' } else { 'Red' }
            Write-JobsLine "Fastlane 退出码 $code" $tint
        } finally {
            try { $script:Log.Dispose() }
            catch { $script:LogFailed = $true }
        }
        if ($script:LogFailed) {
            [Console]::Error.WriteLine("日志写入不完整 $file")
            if ($code -eq 0) { return 74 }
        }
        return $code
    } finally {
        Pop-Location
    }
}
# 交互和参数模式共用同一套目录、清单和执行校验。
function Invoke-JobsRequest([string[]]$Arguments) {
    $interactive = $Arguments.Count -eq 0
    if ($Arguments.Count -eq 1 -and $Arguments[0] -cin '--help','-h') {
        Show-JobsHelp
        return 0
    }
    $projects = @()
    $project = ''
    if ($script:ParentMenu) {
        $projects = @(Get-JobsProjects)
        if ($Arguments.Count -eq 1 -and $Arguments[0] -ceq '--projects') {
            foreach ($line in $projects) { Write-Host $line }
            return 0
        }
        if (-not $interactive) {
            if ($Arguments.Count -lt 3 -or $Arguments[0] -cne '--project') {
                Stop-JobsTask 64 '需要 --project 工程短名 和一个操作，请查看 --help。'
            }
            $project = $Arguments[1]
            $Arguments = $Arguments[2..($Arguments.Count - 1)]
        }
    }
    if ($interactive) { Initialize-JobsPicker }
    while ($true) {
        if ($interactive -and $script:ParentMenu) {
            $project = Select-JobsRow '工程' $projects
            if (-not $project) {
                Show-JobsIntro $true
                continue
            }
        }
        $directory = Get-JobsDirectory $project $projects
        $tasks = @(Get-JobsTasks $directory)
        if ($interactive) {
            $rows = $tasks + @("--version`t查看 Fastlane 版本", "--lanes`t查看 Fastfile 的公开任务")
            $choice = Select-JobsRow "$project 任务" $rows
            if (-not $choice) {
                if (-not $script:ParentMenu) { Show-JobsIntro $true }
                continue
            }
            if ($choice.StartsWith('--')) { $Arguments = @($choice) }
            else { $Arguments = @('--run', $choice) }
        }
        if ($Arguments.Count -eq 1) {
            switch -CaseSensitive ($Arguments[0]) {
                '--list' {
                    foreach ($line in $tasks) { Write-Host $line }
                    return 0
                }
                '--version' { return Invoke-JobsLane $directory '--version' }
                '--lanes' { return Invoke-JobsLane $directory 'lanes' }
            }
        }
        if ($Arguments.Count -eq 2 -and $Arguments[0] -ceq '--run') {
            foreach ($line in $tasks) {
                $lane = ($line -split "`t")[0]
                if ($lane -ceq $Arguments[1]) {
                    Write-Host "任务 · $line"
                    return Invoke-JobsLane $directory $lane
                }
            }
            Stop-JobsTask 64 '未登记的 Windows 任务，请先查看 --list。'
        }
        Stop-JobsTask 64 '参数无效，请查看 --help。'
    }
}
# 只保存本次启动器会修改的环境变量，便于退出时精确还原。
function Save-JobsEnvironment {
    $saved = @{}
    foreach ($name in 'FASTLANE_SKIP_DOCS','FASTLANE_OPT_OUT_USAGE','FASTLANE_SKIP_UPDATE_CHECK',
        'FASTLANE_DISABLE_COLORS','FASTLANE_HIDE_CHANGELOG','SKIP_SLOW_FASTLANE_WARNING',
        'BUNDLE_GEMFILE','BUNDLE_FROZEN','BUNDLE_AUTO_INSTALL','BUNDLE_DISABLE_VERSION_CHECK',
        'FZF_DEFAULT_OPTS','FZF_DEFAULT_OPTS_FILE','FZF_DEFAULT_COMMAND','LANG','LC_ALL','RUBYOPT') {
        $saved[$name] = [Environment]::GetEnvironmentVariable($name)
    }
    return $saved
}
# 入口只编排终端保护、确认、路径和请求，失败与中断都走恢复分支。
function Main([string[]]$Arguments) {
    $ErrorActionPreference = 'Stop'
    $PSNativeCommandUseErrorActionPreference = $false
    $script:Utf8 = [Text.UTF8Encoding]::new($false, $true)
    $OutputEncoding = $script:Utf8
    $oldOutput = [Console]::OutputEncoding
    $style = $null
    $saved = @{}
    $code = 130
    try {
        [Console]::OutputEncoding = $script:Utf8
        if ($Arguments.Count -eq 0 -and $env:IS_SOURCETREE_RUNTIME -ne '1') {
            $style = New-JobsTerminalStyleState
            Start-JobsTerminalStyle $style
        }
        $script:UseColor = $null -ne $style -and -not (Test-Path Env:NO_COLOR)
        Show-JobsIntro ($Arguments.Count -eq 0)
        $saved = Save-JobsEnvironment
        $scripts = [IO.Directory]::GetParent($PSScriptRoot).Parent
        $script:ParentMenu = $scripts.Name -ceq '.Scripts'
        $script:Root = $scripts.Parent.FullName
        $code = Invoke-JobsRequest $Arguments
    } catch {
        $code = 1
        if ($_.Exception.Data.Contains('JobsCode')) { $code = $_.Exception.Data['JobsCode'] }
        [Console]::Error.WriteLine($_.Exception.Message)
    } finally {
        foreach ($key in $saved.Keys) { [Environment]::SetEnvironmentVariable($key, $saved[$key]) }
        Stop-JobsTerminalStyle $style
        [Console]::OutputEncoding = $oldOutput
    }
    return $code
}
exit (Main $args)
