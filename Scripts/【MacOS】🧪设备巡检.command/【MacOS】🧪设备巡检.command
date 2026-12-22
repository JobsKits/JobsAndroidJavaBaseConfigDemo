#!/bin/zsh
# shell: zsh
# 脚本自述：
# - 目的：启动所选设备已安装的 App，核对可见界面并保存巡检证据。
# - 范围：所选设备及本轮结果目录。启动前可取消。

typeset -r app_package='com.jobs.androidjava'
typeset -r bridge_name='adb'
typeset -r script_name="${0:t}"
typeset -r command_timeout=45
typeset -a device_bridge=() step_names=() step_details=()
typeset tool_request='' requested_device='' selected_device=''
typeset output_parent="${TMPDIR:-/tmp}" result_dir='' audit_error='' remote_path=''
typeset -i auto_confirm=0 active_pid=0 watchdog_pid=0 result_code=1

# 展示用途、影响范围及参数。
jobs_intro_text() {
  if [[ -t 1 && -n "${TERM:-}" && "$TERM" != dumb && -z "${NO_COLOR+x}" &&
        "${PLAIN_OUTPUT:-0}" != 1 && "${IS_SOURCETREE_RUNTIME:-0}" != 1 ]]; then
    printf '\033[0;32m%s\033[0m\n' "$@"
  else
    printf '%s\n' "$@"
  fi
}
show_usage() {
  jobs_intro_text "在设备启动已安装的 $app_package，核对可见界面并保存启动日志、布局、截图与结果 JSON。"
  jobs_intro_text "用法：$script_name [--device ID] [--tool 路径] [--output-dir 目录] [--yes]"
  jobs_intro_text "工具默认从 PATH 查找 $bridge_name；结果默认保存到独立的系统临时目录。"
}
# 解析巡检参数并保持路径的原始边界。
parse_options() {
  local key value
  while (( $# )); do
    case "$1" in
      --device|--tool|--output-dir)
        (( $# >= 2 )) || { print -u2 -r -- "缺少参数值：$1"; exit 2; }
        key="$1"
        value="$2"
        shift 2
        ;;
      --device=*|--tool=*|--output-dir=*)
        key="${1%%=*}"
        value="${1#*=}"
        shift
        ;;
      --yes) auto_confirm=1; shift; continue ;;
      -h|--help) show_usage; exit 0 ;;
      *) print -u2 -r -- "无法识别的参数：$1"; exit 2 ;;
    esac
    if [[ -z "$value" ]]; then
      print -u2 -r -- "缺少参数值：$key"
      exit 2
    fi
    case "$key" in
      --device) requested_device="$value" ;;
      --tool) tool_request="$value" ;;
      --output-dir) output_parent="$value" ;;
    esac
  done
}
# 取得启动 App 的确认，自动化须显式授权。
confirm_inspection() {
  local answer=''
  show_usage
  (( auto_confirm )) && return 0
  if [[ ! -t 0 ]]; then
    print -u2 -r -- '非交互执行时请显式传入 --yes。'
    exit 2
  fi
  local intro_input
  while true; do
    if [[ -t 0 && -t 2 && -n "${TERM:-}" && "$TERM" != dumb && -z "${NO_COLOR+x}" &&
          "${PLAIN_OUTPUT:-0}" != 1 && "${JOBS_PLAIN_OUTPUT:-0}" != 1 && "${IS_SOURCETREE_RUNTIME:-0}" != 1 ]] &&
       ! /usr/bin/env | LC_ALL=C /usr/bin/grep -iE '^(SOURCETREE|SOURCE_TREE)' >/dev/null; then
      printf '\033[1;31m%s\033[0m' '按回车继续，Ctrl+C 取消。' >&2
    else
      printf '%s' '按回车继续，Ctrl+C 取消。' >&2
    fi
    IFS= read -r intro_input || exit 130
    [[ -z "$intro_input" ]] && break
  done
}
# 创建私有结果目录并保留原始调用位置给显式路径。
prepare_output() {
  setopt NO_NOMATCH PIPE_FAIL
  if [[ ! -d "$output_parent" ]]; then
    print -u2 -r -- "结果父目录不存在：$output_parent"
    exit 1
  fi
  result_dir="$(umask 077; /usr/bin/mktemp -d "${output_parent:A}/jobs-app-inspection.XXXXXXXX")" || exit 1
  print -r -- "结果目录  $result_dir"
}
# 把命令错误与巡检记录分开收集。
record_step() {
  step_names+=("$1")
  step_details+=("$2")
  print -r -- "$1  $2"
}
# 为单次设备命令设置限时，取消时一并回收计时进程。
watch_command() {
  local monitored_pid="$1" timer
  trap 'kill -TERM "$timer" 2>/dev/null' TERM
  /bin/sleep "$command_timeout" &
  timer=$!
  wait "$timer" || return 0
  kill -0 "$monitored_pid" 2>/dev/null || return 0
  : > "$result_dir/.command.timeout"
  kill -TERM "$monitored_pid" 2>/dev/null || return 0
  /bin/sleep 1 &
  timer=$!
  wait "$timer" || return 0
  kill -KILL "$monitored_pid" 2>/dev/null || true
}
# 停止后台计时，并保留设备命令自己的退出状态。
stop_watchdog() {
  if (( watchdog_pid )); then
    kill -TERM "$watchdog_pid" 2>/dev/null || true
    wait "$watchdog_pid" 2>/dev/null || true
    watchdog_pid=0
  fi
}
# 运行设备命令，分开保存二进制输出和错误。
capture_command() {
  local output_file="$1" detail rc
  shift
  /bin/rm -f -- "$result_dir/.command.timeout"
  audit_error=''
  "$@" > "$output_file" 2> "$result_dir/.command.stderr" &
  active_pid=$!
  (watch_command "$active_pid") </dev/null >/dev/null 2>&1 &
  watchdog_pid=$!
  wait "$active_pid"
  rc=$?
  active_pid=0
  stop_watchdog
  if [[ -f "$result_dir/.command.timeout" ]]; then
    audit_error="$bridge_name 命令超时（${command_timeout} 秒）：${(j: :)@}"
    return 1
  fi
  (( rc == 0 )) && return 0
  detail="$(/usr/bin/iconv -c -f UTF-8 -t UTF-8 < "$result_dir/.command.stderr")"
  if [[ -z "$detail" && "$output_file" != "$result_dir/screen.png" ]]; then
    detail="$(/usr/bin/iconv -c -f UTF-8 -t UTF-8 < "$output_file")"
  fi
  audit_error="$bridge_name 命令退出 $rc：${(j: :)@}"
  [[ -z "$detail" ]] || audit_error+=$'\n'"$detail"
  return 1
}
# 验证二进制截图开头的 PNG 标识。
verify_screenshot() {
  local signature
  signature="$(/usr/bin/od -An -tx1 -N8 "$result_dir/screen.png" 2>/dev/null)" || return 1
  [[ "${signature//[[:space:]]/}" == 89504e470d0a1a0a ]]
}
# 查找指定的工具并要求设备选择唯一。
choose_device() {
  local tool="${tool_request:-$bridge_name}" row
  local -a targets=()
  if [[ "$tool" == */* ]]; then
    tool="${tool:A}"
    [[ -f "$tool" && -x "$tool" ]] || tool=''
  else
    tool="$(whence -p -- "$tool")"
  fi
  if [[ -z "$tool" ]]; then
    audit_error="未找到 $bridge_name。请在开发工具中配置 PATH 或传入 --tool。"
    return 1
  fi
  capture_command "$result_dir/.command.stdout" "$tool" "${list_arguments[@]}" || return 1
  while IFS= read -r row; do
    parse_device_line "${row%$'\r'}" && targets+=("$REPLY")
  done < "$result_dir/.command.stdout"
  if [[ -n "$requested_device" ]] && (( ${targets[(Ie)$requested_device]} )); then
    selected_device="$requested_device"
  elif [[ -z "$requested_device" ]] && (( ${#targets} == 1 )); then
    selected_device="${targets[1]}"
  else
    audit_error="请选择一个已连接且可用的设备（--device）。可用目标：${(j:, :)targets}"
    (( ${#targets} )) || audit_error+='无'
    return 1
  fi
  device_bridge=("$tool" "$device_option" "$selected_device")
  record_step '确认巡检目标' "$selected_device"
}
# 把文本转为 JSON 字符串，转义引号、反斜杠和控制字符。
write_json_string() {
  local value="$1" control escaped
  local -i code
  value="${value//\\/\\\\}"
  value="${value//\"/\\\"}"
  value="${value//$'\0'/\\u0000}"
  for code in {1..31}; do
    printf -v escaped '\\u%04x' "$code"
    printf -v control '%b' "$escaped"
    value="${value//${(b)control}/$escaped}"
  done
  printf '"%s"' "$value"
}
# 写入与现有巡检消费方兼容的结构化结果。
write_result() {
  local -i index
  printf '{\n  "package": '
  write_json_string "$app_package"
  printf ',\n  "device": '
  if [[ -n "$selected_device" ]]; then
    write_json_string "$selected_device"
  else
    printf '%s' 'null'
  fi
  printf ',\n  "passed": %s,\n  "steps": [' "$([[ "$result_code" == 0 ]] && print true || print false)"
  for (( index = 1; index <= ${#step_names}; index++ )); do
    (( index == 1 )) || printf ','
    printf '\n    {"name": '
    write_json_string "${step_names[index]}"
    printf ', "detail": '
    write_json_string "${step_details[index]}"
    printf '}'
  done
  printf '\n  ]'
  if [[ -n "$audit_error" ]]; then
    printf ',\n  "error": '
    write_json_string "$audit_error"
  fi
  printf '\n}\n'
}
# 回收本轮设备临时文件，清理失败作为单独步骤保留。
finish_inspection() {
  local original_error="$audit_error"
  if [[ -n "$remote_path" ]]; then
    cleanup_remote || record_step '清理本轮临时文件失败' "$audit_error"
    remote_path=''
  fi
  audit_error="$original_error"
  /bin/rm -f -- "$result_dir/.command.stdout" "$result_dir/.command.stderr" "$result_dir/.command.timeout"
  if ! write_result > "$result_dir/result.json"; then
    print -u2 -r -- '无法生成巡检报告。'
    return 1
  fi
}
# 中断时停止本轮本机命令并产出取消结果。
cancel_inspection() {
  trap '' INT TERM
  if (( active_pid )); then
    kill -TERM "$active_pid" 2>/dev/null || true
    kill -KILL "$active_pid" 2>/dev/null || true
    wait "$active_pid" 2>/dev/null || true
    active_pid=0
  fi
  stop_watchdog
  audit_error='用户取消'
  result_code="$1"
  [[ -z "$result_dir" ]] || finish_inspection
  exit "$result_code"
}
# 执行巡检并准确返回验证状态。
run_inspection() {
  trap 'cancel_inspection 130' INT
  trap 'cancel_inspection 143' TERM
  if choose_device && inspect_device; then
    result_code=0
  else
    print -u2 -r -- "$audit_error"
  fi
  finish_inspection || exit 1
  exit "$result_code"
}

typeset -r device_option='-s'
typeset -ar list_arguments=(devices)

# 仅接受 adb 标记为 device 的在线目标。
parse_device_line() {
  local -a fields=("${=1}")
  [[ "${fields[2]:-}" == device ]] || return 1
  REPLY="${fields[1]}"
}
# 启动 Android Activity，验证前台 UI 并获取截图。
inspect_device() {
  local activity="$app_package/.MainActivity" layout="$result_dir/layout.xml"
  local attempt output identifier
  capture_command "$result_dir/launch.txt" "${device_bridge[@]}" shell am start -W -n "$activity" || return 1
  if [[ "$(< "$result_dir/launch.txt")" != *'Status: ok'* ]]; then
    audit_error="启动 Activity 未成功：$(< "$result_dir/launch.txt")"
    return 1
  fi
  record_step '启动 Activity' "$activity"
  if ! identifier="$(/usr/bin/uuidgen)" || [[ -z "$identifier" ]]; then
    audit_error='无法分配本轮设备临时文件名。'
    return 1
  fi
  remote_path="/data/local/tmp/jobs-inspection-$identifier.xml"
  for attempt in {1..4}; do
    /bin/rm -f -- "$layout"
    if capture_command "$result_dir/.command.stdout" "${device_bridge[@]}" shell uiautomator dump "$remote_path" &&
       capture_command "$result_dir/.command.stdout" "${device_bridge[@]}" pull "$remote_path" "$layout"; then
      if output="$(/usr/bin/xmllint --nonet --xpath "boolean(//node[@package='$app_package'])" "$layout" 2>&1)"; then
        [[ "$output" == true ]] && break
      else
        audit_error="布局 XML 无法解析：$output"
      fi
    fi
    if (( attempt == 4 )); then
      [[ -n "$audit_error" ]] || audit_error="当前可见界面中没有 $app_package。请确认设备已解锁并处理系统弹窗。"
      return 1
    fi
    [[ -z "$audit_error" ]] || record_step '重新获取可见界面' "$audit_error"
    /bin/sleep 1
  done
  record_step '核对应用界面' 'layout.xml'
  capture_command "$result_dir/screen.png" "${device_bridge[@]}" exec-out screencap -p || return 1
  if ! verify_screenshot; then
    audit_error='未取得有效 PNG 截图。'
    return 1
  fi
  record_step '保存截图' 'screen.png'
}
# 仅删除本轮 UUID 对应的设备布局文件。
cleanup_remote() {
  capture_command "$result_dir/.command.stdout" "${device_bridge[@]}" shell rm -f "$remote_path"
}

main() {
  parse_options "$@" # 解析设备、工具及输出目录。
  confirm_inspection # 取得启动所选设备应用的确认。
  prepare_output # 为本次巡检创建独立证据目录。
  run_inspection # 运行设备流程并返回实际结果。
}

main "$@"

