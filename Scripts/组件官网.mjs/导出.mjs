import { readFileSync, mkdirSync, writeFileSync, copyFileSync, existsSync } from 'node:fs'
import { join, resolve } from 'node:path'

const source = resolve(import.meta.dirname, '../../JobsByGradle')
const dest = process.argv[2] && resolve(process.argv[2])
if (!dest || existsSync(dest)) throw Error('请指定一个尚不存在的导出目录')
const read = (path) => readFileSync(path, 'utf8')
const list = [...read(join(source, 'modules.gradle')).matchAll(/^\s*'(Jobs[A-Za-z]+)'/gm)].map((m) => m[1])
if (!list.length) throw Error('组件清单为空')
const base = join(dest, 'JobsByGradle')
mkdirSync(base, { recursive: true })
const files = ['Site.css', 'Scene.js', 'Site.js', 'LanguageData.js', 'Language.js', 'Three.js', 'Mermaid.js', 'Mermaid.LICENSE.txt']
for (const file of files) copyFileSync(join(source, '.官网', file), join(base, file))
const pages = []
for (const name of ['', ...list]) {
  const dir = join(base, name)
  mkdirSync(dir, { recursive: true })
  const content = read(join(source, name, '.官网/index.html'))
    .replaceAll('../../.官网/', '../')
    .replace(/\.\.\/\.\.\/(Jobs\w+)\/\.官网\//g, '../$1/')
    .replace(/\.\.\/(Jobs\w+)\/\.官网\//g, './$1/')
  const file = join(dir, 'index.html')
  writeFileSync(file, content)
  pages.push({ dir, content })
}
for (const { dir, content } of pages) {
  for (const [, url] of content.matchAll(/(?:src|href)="([^"]+)"/g)) {
    if (!/^(https:|#|data:)/.test(url) && !existsSync(join(dir, url))) throw Error('链接失效 ' + url)
  }
}
writeFileSync(
  join(dest, 'index.html'),
  '<!doctype html><html lang="zh-Hans"><meta charset="utf-8"><meta http-equiv="refresh" content="0;url=JobsByGradle/index.html"><title>JobsByGradle</title><a href="JobsByGradle/index.html">JobsByGradle</a></html>',
)
console.log('已核验组件目录与 ' + list.length + ' 个子站')
