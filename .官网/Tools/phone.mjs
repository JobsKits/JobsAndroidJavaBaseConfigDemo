// 从本仓随包目录、词典和逐路由表派生离线资源。禁止从另一个项目借用详情。
import { readFileSync, existsSync, mkdirSync, writeFileSync } from 'node:fs'
import { resolve } from 'node:path'
import assert from 'node:assert/strict'

const root = resolve(import.meta.dirname, '../..')
const project = 'JobsAndroidJavaBaseConfigDemo'
const destination = resolve(root, '.官网/Phone')
const check = process.argv.includes('--check')
const read = path => readFileSync(resolve(root, path), 'utf8')
const json = path => JSON.parse(read(path))
const emit = (file, value) => {
  const data = Buffer.from(value)
  const path = resolve(destination, file)
  if (existsSync(path) && data.equals(readFileSync(path))) return
  assert(!check, file + ' 需要同步，请重新运行 node .官网/Tools/phone.mjs')
  mkdirSync(destination, { recursive: true })
  writeFileSync(path, data)
}

const android = project.includes('Android')
const platform = android ? 'Android' : 'HarmonyOS'
const files = android ? 'shell/src/main/assets/' : 'entry/src/main/resources/rawfile/'
const groups = json(files + 'catalog.json')
const dictionaries = {}
if (android) {
  const ui = json(files + 'ui-strings.json')
  for (const [key, titles] of Object.entries(json(files + 'titles.json'))) {
    dictionaries[key] = { ...titles, ...ui[key] }
  }
} else {
  for (const { language, values } of json(files + 'catalog-localizations.json')) {
    dictionaries[language] = Object.fromEntries(values)
  }
}
if (project.includes('Cangjie')) {
  // 只取聊天文案，不在官网连接网络。
  const socketLabels = JSON.parse(read(files + 'websocket-chat.html').match(/const labels = (\{[\s\S]*?\n  \});/)[1])
  for (const [locale, labels] of Object.entries(socketLabels)) {
    for (const [key, source] of Object.entries(socketLabels['zh-Hans'])) dictionaries[locale][source] = labels[key]
  }
  // 宿主 withRemoteKits 另行注册，不在 catalog.json 内。
  const extension = read('entry/src/main/cangjie/remote_kits_page.cj')
  const [, id] = extension.match(/let jobsRemoteRoute = "([^"]+)"/)
  const [, title, subtitle] = extension.match(/DemoItem\(jobsRemoteRoute, "([^"]+)", "([^"]+)"/)
  const live = groups.find(group => group.id === 'live-media')
  live.children = [{ id, title, subtitle }, ...live.children.filter(row => row.id !== id)]
}

const table = new Map()
for (const row of read('.项目相关报告/' + platform + ' 路由对照表.md').split('\n')) {
  const match = row.match(/\| `([\w.-]+)` \| (已接入|部分实现|子目录|待移植) \| ([^|]*)/)
  if (!match) continue
  const [, id, status, references] = match
  const source = references.match(/\(\.\.\/([^)]+)\)/)?.[1]
  if (source) assert(existsSync(resolve(root, source)), source)
  assert(!table.has(id), id)
  table.set(id, { status, source })
}
const ids = new Set()
function bind(entry) {
  assert(!ids.has(entry.id), entry.id)
  ids.add(entry.id)
  const record = table.get(entry.id)
  assert(record, entry.id + ' 未登记在路由对照表')
  entry.pending = record.status === '待移植'
  entry.sourcePath = record.source || files + 'catalog.json'
  entry.children?.forEach(bind)
}
groups.forEach(group => group.children.forEach(bind))
assert.equal(ids.size, table.size)
const remote = read((android ? 'demos/src/main/assets/' : files) + 'jobsremote.html')
const bridge = read((android ? 'demos/src/main/assets/' : files) + 'jobs_bridge.html')
const data = { project, groups, dictionaries, remote, bridge }
if (android) {
  // 图码固定为手机端三条样本。使用本仓验证图的原始像素，不调用在线服务。
  data.barcodes = 'data:image/png;base64,' + readFileSync(resolve(root, '.项目相关报告/JobsByGradle/主工程图码.png')).toString('base64')
}
emit('routes.js', '// 由 Tools/phone.mjs 生成。\nwindow.JobsMobileCatalog = ' + JSON.stringify(data) + '\n')
const artwork = android ? 'app/src/main/res/drawable-nodpi/' : files
const media = android ? 'demos/src/main/res/raw/' : files
const assets = {
  'logo.png': artwork + 'jobs_logo.png',
  'splash.jpg': artwork + 'jobs_splash.jpg',
  'welcome.mp4': media + 'welcome_video.mp4',
  'animation.gif': media + (android ? 'jobs_grid_animated.gif' : 'profile-video-preview.gif')
}
if (android) {
  for (const name of ['first', 'second']) assets[name + '.png'] = 'demos/src/main/res/drawable-nodpi/jobs_avatar_' + name + '.png'
}
for (const [file, path] of Object.entries(assets)) emit(file, readFileSync(resolve(root, path)))
console.log(project, groups.length, '组', ids.size, '个路由', Object.keys(dictionaries).length, '种语言')

