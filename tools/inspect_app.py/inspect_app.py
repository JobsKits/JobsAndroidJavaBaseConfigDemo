#!/usr/bin/env python3
"""启动本工程已安装的 App，核对可见界面并保留一次巡检证据。"""

import argparse
import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import time
import uuid
from xml.etree import ElementTree


PACKAGE = 'com.jobs.androidjava'
TOOL = 'adb'
PNG_HEADER = b'\x89PNG\r\n\x1a\n'


def run(*command: str) -> bytes:
    process = subprocess.run(command, capture_output=True, timeout=45, check=False)
    if process.returncode:
        detail = (process.stderr or process.stdout).decode('utf-8', errors='replace').strip()
        raise RuntimeError(f'{command[0]} {command[1:]} 退出 {process.returncode}\n{detail}')
    return process.stdout


def select_device(tool: str, requested: str | None) -> str:
    listing = run(tool, 'devices').decode('utf-8', errors='replace')
    devices = [
        fields[0]
        for line in listing.splitlines()
        if len(fields := line.split()) >= 2 and fields[1] == 'device'
    ]
    if requested in devices:
        return requested
    if requested is None and len(devices) == 1:
        return devices[0]
    ready = ', '.join(devices) or '无'
    raise RuntimeError(f'请选择一个已连接且可用的设备（--device）。可用目标：{ready}')


def record(report: dict, name: str, detail: str) -> None:
    report['steps'].append({'name': name, 'detail': detail})
    print(f'{name}  {detail}', flush=True)


def inspect(tool: str, device: str, directory: Path, report: dict) -> None:
    adb = (tool, '-s', device)
    launched = run(*adb, 'shell', 'am', 'start', '-W', '-n', f'{PACKAGE}/.MainActivity')
    launch_log = launched.decode('utf-8', errors='replace')
    (directory / 'launch.txt').write_text(launch_log, encoding='utf-8')
    if 'Status: ok' not in launch_log:
        raise RuntimeError(f'启动 Activity 未成功：{launch_log.strip()}')
    record(report, '启动 Activity', f'{PACKAGE}/.MainActivity')

    remote = f'/data/local/tmp/jobs-inspection-{uuid.uuid4().hex}.xml'
    layout = directory / 'layout.xml'
    try:
        for attempt in range(4):
            try:
                run(*adb, 'shell', 'uiautomator', 'dump', remote)
                run(*adb, 'pull', remote, str(layout))
                if any(node.get('package') == PACKAGE for node in ElementTree.parse(layout).iter('node')):
                    break
            except (RuntimeError, ElementTree.ParseError) as error:
                if attempt == 3:
                    raise
                record(report, '重新获取可见界面', str(error))
            time.sleep(1)
        else:
            raise RuntimeError(f'当前可见界面中没有 {PACKAGE}。请确认设备已解锁并处理系统弹窗。')
        record(report, '核对应用界面', layout.name)

        screenshot = run(*adb, 'exec-out', 'screencap', '-p')
        if not screenshot.startswith(PNG_HEADER):
            raise RuntimeError('未取得有效 PNG 截图。')
        (directory / 'screen.png').write_bytes(screenshot)
        record(report, '保存截图', 'screen.png')
    finally:
        try:
            run(*adb, 'shell', 'rm', '-f', remote)
        except (RuntimeError, OSError, subprocess.SubprocessError) as error:
            record(report, '清理本轮临时文件失败', str(error))


def main() -> int:
    description = f'在所选目标启动已安装的 {PACKAGE}，保存可见界面、截图和结果。'
    parser = argparse.ArgumentParser(description=description)
    parser.add_argument('--device', help='指明已连接的设备或模拟器 ID')
    parser.add_argument('--tool', help=f'指定 {TOOL} 路径，默认从 PATH 查找')
    parser.add_argument('--output-dir', type=Path, help='在指定的现有目录下创建本轮结果目录')
    parser.add_argument('--yes', action='store_true', help='确认启动应用，适用于非交互执行')
    arguments = parser.parse_args()
    print(description)
    if not arguments.yes:
        if not sys.stdin.isatty():
            parser.error('非交互执行时请显式传入 --yes。')
        try:
            if input('按回车继续，输入其它内容取消。'):
                return 130
        except (EOFError, KeyboardInterrupt):
            return 130

    report = {'package': PACKAGE, 'device': None, 'passed': False, 'steps': []}
    try:
        directory = Path(tempfile.mkdtemp(prefix='jobs-app-inspection-', dir=arguments.output_dir))
    except OSError as error:
        print(error, file=sys.stderr)
        return 1
    print(f'结果目录  {directory}', flush=True)
    status = 1
    try:
        tool = shutil.which(arguments.tool or TOOL)
        if not tool:
            raise RuntimeError(f'未找到 {TOOL}。请在开发工具中配置 PATH 或传入 --tool。')
        device = select_device(tool, arguments.device)
        report['device'] = device
        record(report, '确认巡检目标', device)
        inspect(tool, device, directory, report)
        report['passed'] = True
        status = 0
    except (OSError, subprocess.SubprocessError, RuntimeError, ValueError, ElementTree.ParseError) as error:
        report['error'] = str(error)
        print(error, file=sys.stderr)
    except KeyboardInterrupt:
        report['error'] = '用户取消'
        status = 130
    finally:
        (directory / 'result.json').write_text(
            json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8'
        )
    return status


if __name__ == '__main__':
    sys.exit(main())
