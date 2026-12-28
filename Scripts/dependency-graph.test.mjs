import assert from 'node:assert/strict';
import { spawnSync } from 'node:child_process';
import { copyFileSync, existsSync, mkdirSync, mkdtempSync, readFileSync, rmSync, statSync, symlinkSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import { after, test } from 'node:test';
import { fileURLToPath } from 'node:url';

const root = fileURLToPath(new URL('../', import.meta.url));
const dir = mkdtempSync(join(tmpdir(), 'jobs graph '));
const read = path => readFileSync(path, 'utf8');
const graphFile = '.官网/Dependencies/graph.json';
const baseline = read(join(root, graphFile));
const graph = JSON.parse(baseline);
const output = join(dir, graphFile);
const cache = join(dirname(output), 'offline.js');
const script = 'Scripts/dependency-graph.mjs';
after(() => rmSync(dir, { recursive: true, force: true }));

function run(fails = false, ...options) {
  const res = spawnSync(process.execPath, [join(dir, script), ...options], { cwd: tmpdir(), encoding: 'utf8' });
  assert.equal(res.status, fails ? 1 : 0, res.stderr);
}

const manifests = ['settings.gradle', 'JobsByGradle/modules.gradle'];
const source = 'app/build.gradle';
const change = text => text.replace("implementation project(':demos')", "implementation 'org.example:sample:1.2'");
const invalid = text => text.replace("implementation project(':demos')", 'implementation libs.unresolved');
const expected = ['app', 'org.example:sample'];
const known = ['app', 'demos'];
const transitive = ['demos', graph.internal[0]];

for (const path of [script, ...manifests, ...graph.specs.map(spec => spec.path)]) {
  const target = join(dir, path);
  mkdirSync(dirname(target), { recursive: true });
  copyFileSync(join(root, path), target);
}

test('缺失底稿时核验只读，首次生成可复现且覆盖真实入口', () => {
  run(true, '--check');
  assert(!existsSync(dirname(output)));
  run();
  assert.equal(read(output), baseline);
  assert.equal(read(cache), 'window.JobsGraph = ' + baseline);
  assert.equal(graph.schemaVersion, 1);
  assert.equal(graph.resolved, null);
  for (const edge of [known, transitive]) {
    assert(graph.edges.some(([from, to]) => from === edge[0] && to === edge[1]));
  }
  assert(graph.direct.includes(known[1]));
  assert.equal(new Set(graph.nodes).size, graph.nodes.length);
  assert(graph.edges.every(row => row.every(name => graph.nodes.includes(name))));
  assert(!baseline.includes(root));
});

test('内容不变时不改写，缓存可独立恢复', () => {
  const original = statSync(output).ino;
  rmSync(cache);
  run(false, '--check');
  assert(!existsSync(cache));
  run();
  assert.equal(statSync(output).ino, original);
  assert.equal(read(cache), 'window.JobsGraph = ' + baseline);
});

test('清单变化触发过期，输入损坏或未知参数保留上一版', () => {
  const target = join(dir, source);
  const original = read(target);
  try {
    writeFileSync(target, change(original));
    run(true, '--check');
    assert.equal(read(output), baseline);
    run();
    const updated = read(output);
    assert(JSON.parse(updated).edges.some(([from, to]) => from === expected[0] && to === expected[1]));
    assert.equal(read(cache), 'window.JobsGraph = ' + updated);
    writeFileSync(target, invalid(original));
    run(true);
    writeFileSync(target, original);
    run(true, '--unknown');
    assert.equal(read(output), updated);
    assert.equal(read(cache), 'window.JobsGraph = ' + updated);
  } finally {
    writeFileSync(target, original);
  }
});

test('拒绝跟随输出符号链接', { skip: process.platform === 'win32' }, () => {
  for (const path of [cache, output, dirname(output)]) {
    const target = join(dir, 'outside');
    rmSync(path, { force: true, recursive: true });
    mkdirSync(target, { recursive: true });
    symlinkSync(target, path);
    run(true);
    assert(!existsSync(join(target, 'graph.json')));
    rmSync(path);
    run();
  }
});
