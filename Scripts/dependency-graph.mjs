import assert from 'node:assert/strict';
import { randomUUID } from 'node:crypto';
import { lstatSync, mkdirSync, readFileSync, realpathSync, renameSync, rmSync, writeFileSync } from 'node:fs';
import { dirname, join, posix } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const root = fileURLToPath(new URL('../', import.meta.url));
const sorted = items => [...new Set(items)].sort();

function read(path) {
  const file = join(root, path);
  assert(!posix.isAbsolute(path) && !path.split('/').includes('..') && realpathSync(file) === file,
    '清单必须是仓库内的普通文件');
  return readFileSync(file, 'utf8');
}

// 仅读取本仓使用的 Groovy 字面量声明，不运行构建脚本或访问 Maven。
function gradle(path) {
  return read(path).replace(/\/\*[\s\S]*?\*\/|\/\/[^\n]*/g, '');
}

function moduleNames(list, prefix) {
  const names = list.split(',').map(item => item.trim()).filter(Boolean).map(item => {
    const name = item.match(/^['"](:?\w+)['"]$/)?.[1];
    assert(name?.startsWith(prefix), '无法识别模块清单');
    return name.replace(/^:/, '');
  });
  assert(names.length && names.length === new Set(names).size, '模块清单为空或重复');
  return names;
}

function dependencies(path, versions) {
  const text = gradle(path);
  const blocks = [...text.matchAll(/^\s*dependencies\s*\{([^{}]*)\}/gm)];
  assert.equal(blocks.length, [...text.matchAll(/^\s*dependencies\b/gm)].length, path + ' 含动态依赖块');
  const result = [];
  for (const [, block] of blocks) {
    for (const line of block.split('\n').map(s => s.trim()).filter(Boolean)) {
      const row = line.match(/^(api|implementation|compileOnly|runtimeOnly|testImplementation|androidTestImplementation)\s+(.+)$/);
      assert(row, path + ' 含未支持的依赖配置');
      const local = row[2].match(/^project\(['"]:(\w+)['"]\)$/);
      if (local) {
        result.push(local[1]);
        continue;
      }
      const external = row[2].match(/^['"]([\w.-]+:[\w.-]+):([\w.+-]+)['"]$/);
      assert(external, path + ' 含非字面量依赖');
      const [, id, version] = external;
      assert(!versions.has(id) || versions.get(id) === version, id + ' 的声明版本有冲突');
      versions.set(id, version);
      result.push(id);
    }
  }
  return result;
}

function declarations() {
  const settings = gradle('settings.gradle');
  assert(/apply from: ['"]JobsByGradle\/modules\.gradle['"]/.test(settings), '缺少组件注册');
  const hosts = [...settings.matchAll(/^\s*include\s+(.+)$/gm)].flatMap(([, list]) => moduleNames(list, ':'));
  const modules = gradle('JobsByGradle/modules.gradle').match(/\[([^\]]+)\]\.each\b/);
  assert(modules && hosts.includes('app'), '未识别主工程模块');
  const internal = moduleNames(modules[1], 'Jobs');
  const versions = new Map();
  const specs = [];
  function add(name, path) {
    const rows = dependencies(path, versions);
    specs.push({ name, path, dependencies: rows });
  }
  for (const name of hosts) add(name, name + '/build.gradle');
  for (const name of internal) add(name, 'JobsByGradle/' + name + '/build.gradle');
  add('Example/consumer', 'JobsByGradle/Example/consumer/build.gradle');
  return {
    specs, internal, versions, entries: ['app'],
    notes: [
      '按 Gradle 清单静态读取主工程、组件和独立 Example/consumer，包含本地与设备测试依赖。直连从 app 计算。',
      '版本取自 Maven 坐标。未解析传递依赖、构建插件与运行时变体，测试依赖不代表随应用打包。'
    ]
  };
}

function graph() {
  const { specs, internal, versions, entries, notes } = declarations();
  const byName = new Map(specs.map(spec => [spec.name, spec]));
  assert.equal(specs.length, byName.size, '清单名称重复');
  const edges = [];
  for (const name of sorted(byName.keys())) {
    const spec = byName.get(name);
    spec.dependencies = sorted(spec.dependencies);
    for (const dependency of spec.dependencies) {
      assert(byName.has(dependency) || versions.has(dependency), '未登记的依赖 ' + dependency);
      edges.push([name, dependency]);
    }
  }
  const nodes = sorted([...byName.keys(), ...versions.keys()]);
  return {
    schemaVersion: 1, nodes, internal: sorted(internal), edges,
    direct: sorted(entries.flatMap(name => byName.get(name).dependencies)),
    versions: Object.fromEntries(sorted(versions.keys()).map(name => [name, versions.get(name)])),
    specs: sorted(byName.keys()).map(name => byName.get(name)),
    resolved: null, notes
  };
}

function existing(path) {
  try {
    const stat = lstatSync(path);
    assert(!stat.isSymbolicLink(), '拒绝写入符号链接');
    return stat;
  } catch (error) {
    if (error.code !== 'ENOENT') throw error;
  }
}

function replace(path, output) {
  const temp = path + '.' + randomUUID() + '.tmp';
  try {
    writeFileSync(temp, output, { flag: 'wx' });
    renameSync(temp, path);
  } finally {
    rmSync(temp, { force: true });
  }
}

export function syncDependencyGraph(check = false) {
  const data = graph();
  const output = JSON.stringify(data, null, 2) + '\n';
  const dir = join(root, '.官网/Dependencies');
  for (const folder of [dirname(dir), dir]) {
    const stat = existing(folder);
    if (stat) assert(stat.isDirectory(), '图谱目录无效');
  }
  const path = join(dir, 'graph.json');
  const current = existing(path) && readFileSync(path, 'utf8') === output;
  if (check) {
    assert(current, '依赖底稿缺失或过期，请运行 node Scripts/dependency-graph.mjs');
    return;
  }

  // file:// 无法直接读取 JSON，缓存只服务本地双击预览。
  const cache = join(dir, 'offline.js');
  const script = 'window.JobsGraph = ' + output;
  const cached = existing(cache) && readFileSync(cache, 'utf8') === script;
  mkdirSync(dir, { recursive: true });
  if (!current) {
    replace(path, output);
    console.log('已同步官网依赖图谱，%d 个节点，%d 条边。', data.nodes.length, data.edges.length);
  }
  if (!cached) replace(cache, script);
}

if (process.argv[1] && pathToFileURL(realpathSync(process.argv[1])).href === import.meta.url) {
  const args = process.argv.slice(2);
  assert(!args.length || (args.length === 1 && args[0] === '--check'), '用法 node Scripts/dependency-graph.mjs [--check]');
  syncDependencyGraph(args.length === 1);
}
