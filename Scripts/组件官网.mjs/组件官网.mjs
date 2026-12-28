import { smudgeMarkdown, withLineCount } from '../../.jobs-markdown-toc/MarkdownToc.mjs'
import { readFileSync, writeFileSync, readdirSync, existsSync, statSync } from 'node:fs'
import { join, resolve, relative } from 'node:path'
import { createHash } from 'node:crypto'

const root = resolve(import.meta.dirname, '../..')
const library = join(root, 'JobsByGradle')
const read = (p) => readFileSync(p, 'utf8')
const check = process.argv.includes('--check')
const record = process.argv.includes('--record')
if (process.argv.length > 3 || (process.argv.length === 3 && !check && !record))
  throw Error('仅支持 --check 或 --record')
const save = (path, data) => {
  const old = existsSync(path) ? read(path) : ''
  if (
    old === data ||
    (old && path.endsWith('.md') && old.includes('<!-- jobs-toc:start -->') && smudgeMarkdown(old) === data)
  )
    return
  if (check) throw Error('需同步 ' + relative(root, path))
  writeFileSync(path, data)
}
const html = (s) =>
  s.replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;')
const list = [...read(join(library, 'modules.gradle')).matchAll(/^\s*'(Jobs[A-Za-z]+)'/gm)].map((m) => m[1])
const language = read(join(root, 'settings.gradle')).match(/JobsAndroid(Java|Kotlin)BaseConfigDemo/)[1]
const modulePrefix = 'Jobs' + language
if (list.some((name) => !name.startsWith(modulePrefix) || name.length === modulePrefix.length))
  throw Error('组件名必须以 ' + modulePrefix + ' 开头并包含功能名称')
const repo = 'JobsAndroid' + language + 'BaseConfigDemo'
const base = 'https://jobskits.github.io/' + repo + '/JobsByGradle/'
const github = 'https://github.com/JobsKits/' + repo + '/tree/main/'
const title = 'Android ' + language + '/JobsByGradle'
const extensions = language === 'Java' ? ['.java', '.kt'] : ['.kt', '.java']
const direct = read(join(root, 'demos/build.gradle'))
const modules = list.map((name) => {
  const dir = join(library, name),
    path = join(dir, '.官网'),
    id = name
  const d = JSON.parse(read(join(path, '组件.json')))
  const gradle = read(join(dir, 'build.gradle'))
  const minSdk = Number(gradle.match(/^\s*minSdk\s*=\s*(\d+)\s*$/m)?.[1])
  if (!minSdk) throw Error(name + ' 缺少明确的 minSdk')
  const files = readdirSync(join(dir, 'src'), { recursive: true })
    .map((f) => f.replaceAll('\\', '/'))
    .sort()
  const sources = files.filter((file) => file.endsWith(extensions[0]))
  const src = sources.filter((f) => f.startsWith('main/'))
  const tests = sources.filter((f) => f.startsWith('test/') || f.startsWith('androidTest/'))
  if (!src.length || !tests.length || files.some((f) => f.endsWith(extensions[1])))
    throw Error(name + ' 语言或测试不符合要求')
  if (
    name !== d.name ||
    language !== d.language ||
    !direct.includes("project(':" + id + "')") ||
    !gradle.includes('com.android.library')
  )
    throw Error(name + ' 清单与接入不一致')
  if (!src.some((f) => read(join(root, d.source)).includes(f.split('/').pop().split('.')[0])))
    throw Error(name + ' 未找到真实调用')
  const deps = [...gradle.matchAll(/(?:implementation|api) project\(':(\w+)'\)/g)].map((m) => {
    const n = list.find((t) => t === m[1])
    if (!n) throw Error('未知组件 ' + m[1])
    return { name: n, url: '../../' + n + '/.官网/index.html', own: true }
  })
  const projects = {
    'com.google.zxing': 'zxing/zxing',
    'com.squareup.okhttp3': 'square/okhttp',
    'org.jetbrains.kotlinx': 'Kotlin/kotlinx.coroutines',
    'androidx.media3': 'androidx/media',
  }
  for (const [, group, artifact, version] of gradle.matchAll(/implementation '([^:]+):([^:]+):([^']+)'/g)) {
    if (!projects[group]) throw Error('缺少上游地址 ' + group)
    deps.push({ name: artifact + ' ' + version, url: 'https://github.com/' + projects[group] })
  }
  const digest = createHash('sha256').update(name).update(gradle)
  for (const file of files.filter((f) => /\.(java|kt|xml|so|wav)$/.test(f)))
    digest.update(file).update(readFileSync(join(dir, 'src', file)))
  for (const test of tests) {
    const text = read(join(dir, 'src', test))
    if (!text.includes('@Test')) throw Error(name + ' 测试类缺少 @Test')
  }
  const sha = digest.digest('hex')
  const jvm = tests.some((f) => f.startsWith('test/'))
  const task = jvm ? 'testDebugUnitTest' : 'connectedDebugAndroidTest'
  const evidencePath = join(path, '验证记录.json')
  if (record) {
    const folder = join(
      dir,
      'build',
      jvm ? 'test-results/testDebugUnitTest' : 'outputs/androidTest-results/connected/debug',
    )
    const environment = jvm ? process.env.JOBS_TEST_JVM : process.env.JOBS_TEST_DEVICE
    if (!environment?.trim()) throw Error('请用 JOBS_TEST_JVM 和 JOBS_TEST_DEVICE 标明实际环境')
    const reports = readdirSync(folder)
      .filter((f) => /^TEST-.*\.xml$/.test(f))
      .map((file) => join(folder, file))
    const latestSource = Math.max(
      statSync(join(dir, 'build.gradle')).mtimeMs,
      ...files
        .filter((f) => /\.(java|kt|xml|so|wav)$/.test(f))
        .map((f) => statSync(join(dir, 'src', f)).mtimeMs),
    )
    if (!reports.length || reports.some((file) => statSync(file).mtimeMs < latestSource))
      throw Error(name + ' 需要用当前源码重新测试')
    const records = reports.map(read)
    const cases = records.flatMap((xml) =>
      [...xml.matchAll(/<testcase\b[^>]*?\bname="([^"]+)"/g)].map((m) => m[1]),
    )
    const declared = tests.flatMap((t) =>
      [...read(join(dir, 'src', t)).matchAll(/@Test\s+(?:public\s+void|fun)\s+(\w+)\(/g)].map((m) => m[1]),
    )
    if (
      !cases.length ||
      records.some((xml) => /<(?:failure|error|skipped)\b/.test(xml)) ||
      declared.sort().join() !== cases.sort().join()
    )
      throw Error('测试不完整 ' + name + JSON.stringify({ cases, declared }))
    if (
      !existsSync(join(library, 'Example/consumer/build/outputs/apk/debug/consumer-debug.apk')) ||
      !existsSync(join(dir, 'build/outputs/aar', id + '-debug.aar')) ||
      !existsSync(join(root, 'app/build/outputs/apk/debug/app-debug.apk'))
    )
      throw Error(name + ' 缺少构建产物')
    save(
      evidencePath,
      JSON.stringify(
        {
          module: name,
          aar: name + '-debug.aar',
          date: new Date(Math.min(...reports.map((file) => statSync(file).mtimeMs))).toISOString().slice(0, 10),
          sha,
          task,
          environment,
          cases,
        },
        null,
        2,
      ) + '\n',
    )
  }
  const verified = JSON.parse(read(evidencePath))
  if (verified.module !== name || verified.aar !== name + '-debug.aar' || !verified.cases?.length || !verified.environment || verified.sha !== sha || verified.task !== task)
    throw Error(name + ' 实现或测试已变，请复验后执行 --record')
  return { ...d, id, path, dir, src, deps, task, verified, jvm, minSdk }
})
if (!modules.length || new Set(list).size !== list.length) throw Error('清单为空或重复')
const nav = '<a href="#前言">🔼</a> <a href="#🔚">🔽</a>'
const end = '<a id="🔚" href="#前言">我是有底线的➤点我回到首页</a>\n'
const header = (t) =>
  '# ' +
  t +
  '\n\n[![Android ' +
  language +
  '](https://img.shields.io/badge/Android-' +
  language +
  '-14765d?logo=android)](https://developer.android.com/)\n\n![Jobs出品，必属精品](https://picsum.photos/1500/400)\n\n[toc]\n\n---\n\n## 🔥 <span id="前言">前言</span>\n\n'
const counted = (source) => withLineCount(source, true)
const code = (type, s) => '```' + type + '\n' + s + '\n```'
const section = (i, t) => '## ' + i + '、' + t + ' ' + nav + '\n\n'
const link = (href, label, kind = '') =>
  `<a href="${html(href)}" class="${kind}" target="_blank" rel="noopener noreferrer">${html(label)}<span aria-hidden="true"> ↗</span></a>`
const block = (name, s) =>
  `<div class="code"><details open><summary>${name}</summary><pre><code>${html(s)}</code></pre></details><button class="copy">复制</button></div>`
const diagram = (title, s) =>
  `<h3>${title}</h3><div class="graph"><div class="tools"><button aria-label="放大">＋</button><button aria-label="缩小">−</button><button>复位</button></div><div class="viewport"><div class="mermaid">${html(s)}</div></div></div>${block('Mermaid 源码', s).replace('details open', 'details')}`
const stats = (items) =>
  `<div class="stats">${items.map(([n, l]) => `<div><b>${n}</b>${l}</div>`).join('')}</div>`
const apiRange = (minSdk) => `[${minSdk}, +∞)`
const groupColors = ['#008278', '#4078df', '#a167ce', '#cf752e', '#597283']
const groups = [...new Set(modules.map((m) => m.group))]
const page = (name, body, sections, desc, isIndex = false) => {
  const prefix = isIndex ? './' : '../../.官网/'
  return `<!DOCTYPE html>
<html lang="zh-Hans" data-page="${name}">
<head>
<meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>${name}</title><meta name="description" content="${html(desc)}">
<script>let mode='auto';try{const value=localStorage.getItem('jobs.gradle.theme');if(['dark','light'].includes(value))mode=value}catch{}document.documentElement.dataset.theme=mode</script>
<link rel="stylesheet" href="${prefix}Site.css">
<script defer src="${prefix}Three.js"></script>
<script defer src="${prefix}Scene.js"></script>
${isIndex ? '' : `<script defer src="${prefix}Mermaid.js"></script>`}
<script defer src="${prefix}Site.js"></script>
<script defer src="${prefix}LanguageData.js"></script>
<script defer src="${prefix}Language.js"></script>
</head>
<body id="top"><header><div class="wrap bar"><a class="brand" href="${prefix}index.html"><i></i>${name}</a>
<nav>${sections.map(([id, t]) => `<a href="#${id}">${t}</a>`).join('')}</nav>
<select id="theme" aria-label="主题"><option value="auto">跟随系统</option><option value="light">白天</option><option value="dark">黑夜</option></select></div></header>
<main class="wrap">${body}</main>
<footer id="end"><div class="wrap">${title} · ${link(github + 'JobsByGradle', '查看源码')} · Three.js r180${isIndex ? '' : ' · Mermaid 11.17.2'}</div></footer>
<aside aria-label="页首与页尾"><button aria-label="回到页首">↑</button><button aria-label="去页尾">↓</button></aside>
</body></html>\n`
}
const table = modules
  .map(
    (d) =>
      `| [${d.name}](./${d.name}/README.md) | ${d.group} | ${d.label} | [本地](./${d.name}/.官网/index.html) · [Pages](${base}${d.name}/) |`,
  )
  .join('\n')
save(
  join(library, 'README.md'),
  counted(
    header(title) +
      `本目录包含 ${modules.length} 个原生 ${language} 组件。[本地官网](./.官网/index.html)和各子站顶栏可切换三种主题与十种语言，默认跟随系统。浏览器保存选择，示例代码保留原文。 [Pages 发布路径](${base}) · [模块清单](./modules.gradle) · [独立示例](./Example/)。线上路径以部署结果为准。

${section('一', '组件目录')}| 组件 | 分组 | 用途 | 官网 |
| --- | --- | --- | --- |
${table}

${section('二', '构建与验收')}在工程根运行。第三条命令需要一台已授权的独立测试设备或模拟器。宿主和最小示例分开构建。

${code('bash', './gradlew verifyJobsByGradle\n./gradlew -p JobsByGradle/Example :consumer:assembleDebug\n./gradlew --no-parallel verifyJobsOnDevice')}

[源码、测试及官网同步](./AGENTS.md) · [工程入口](../README.md)。独立示例映射本目录下的库，不依赖主工程的应用或页面。

` +
      end,
  ),
)
const segments = groups.map((g, i) => ({
  name: g,
  color: groupColors[i],
  count: modules.filter((d) => d.group === g).length,
}))
const overview = `<div class="hero catalog"><div><h1>${title}</h1>
<p>查找 ${modules.length} 个组件的 ${language} 接入代码、依赖和测试记录。</p>
<div class="legend">${segments.map((s) => `<button data-filter="${s.name}"><i style="background:${s.color}"></i>${s.name} <b>${s.count}</b></button>`).join('')}</div></div>
<div class="stage" data-segments='${JSON.stringify(segments)}'><div class="ring"><canvas aria-label="组件分类环图"></canvas></div></div></div>
${stats([
  [modules.length, '自建组件'],
  [groups.length, '功能分组'],
  [apiRange(Math.max(...modules.map((m) => m.minSdk))), '适用 API'],
  [language, '实现语言'],
])}
<section id="catalog"><h2>组件目录</h2><div class="filters"><button data-filter="">全部</button><input type="search" aria-label="搜索组件" placeholder="搜索名称、用途、API"><output aria-live="polite"></output></div>
<div class="links">${modules.map((m) => `<a data-group="${m.group}" href="../${m.name}/.官网/index.html" target="_blank" rel="noopener noreferrer"><span style="color:${groupColors[groups.indexOf(m.group)]}">${m.group}</span><strong>${m.name}</strong><span>${m.label}</span><em>↗</em></a>`).join('')}</div></section>
<section id="guide"><h2>独立接入</h2><p>选择组件后，按依赖清单一并引入所需源码。在项目根目录验证完整示例。</p>${block('Gradle', './gradlew -p JobsByGradle/Example :consumer:assembleDebug')}</section>
<section id="storage"><h2>数据库与版本</h2><p>${modules.find((m) => m.name === modulePrefix + 'MobileDB').storage} <span>其余模块的存储边界见各组件页面。</span> <span>官网仅在浏览器本地保存主题和语言。</span></p></section>`
save(
  join(library, '.官网/index.html'),
  page(
    title,
    overview,
    [
      ['catalog', '组件目录'],
      ['guide', '独立接入'],
      ['storage', '数据库与版本'],
    ],
    'Android 组件与接入示例',
    true,
  ),
)

const categories = {
  UI: [26, '外观与反馈'],
  Auth: [25, '表单与字段反馈'],
  Avatar: [23, '播放状态与手势'],
  Refresh: [26, '边界刷新与重复调用'],
  PhotoSource: [language === 'Java' ? 20 : 25, '宿主退出及选择回调'],
  Messages: [language === 'Java' ? 22 : 26, '操作配置与侧滑'],
  MediaGrid: [language === 'Java' ? 21 : 26, '网格与预览'],
  MobileDB: [26, '持久化与 JNI'],
  Barcode: [26, '码制与回读'],
  Timer: [27, '计时和取消'],
  Networking: [23, '请求与取消'],
  Clipboard: [20, '剪贴板访问'],
  PDF: [26, '文件与渲染'],
}
const sharedRules =
  `- 每次改动同时检查原生 ${language} 入口、主工程和 [独立宿主](./Example/)。从实际调用追踪消费者。不要把页面、目录路由或登录服务依赖带入公共库。
- 库的配置、调用或行为变化时，同轮同步真实示例、测试、组件官网、目录与说明。检查内容放在各自的 ` +
  '`.官网/组件.json`。保留上游许可和原生包，不编辑编译产物。'
save(
  join(library, 'AGENTS.md'),
  counted(
    header(title + ' 维护规约') +
      `本目录管理 [模块清单](./modules.gradle) 及 [组件官网](./.官网/index.html)。每一项都应有独立的 [接入说明](./README.md)、源码、测试和规约。

${section('一', '语言与职责')}${sharedRules}
- 新增模块使用 ${modulePrefix} 前缀，Gradle 项目、目录、AAR 基名和官网保持同名及大小写，独立命名空间。在清单与最小工程同步登记，明确 api 和 implementation。跨语言教学仅限另行标注的 Demo。

${section('二', '交付检查')}在项目根按 [脚本说明](../Scripts/组件官网.mjs/README.md) 检查源码和验证记录，核对单库、整包、示例、设备和页面结果。逐站验证目录和组件页的主题与语言、离线切换和刷新恢复。手机实测与模拟器分开写。禁止仅为更新日期或分数而重录历史结果。

` +
      end,
  ),
)
for (const d of modules) {
  const { name, id, path, dir, desc, label, entry, example, storage, limits, verified: v, source, miss } = d
  const purpose = ':' + id
  const target = base + name + '/'
  const feature = name.slice(modulePrefix.length)
  const [coverage, area] = categories[feature]
  const score = 30 + 25 + coverage + 5
  const proof = `${v.date} · ${v.environment} · ${v.cases.length} 项通过。${d.checks}。`
  const limitations = `${miss} 尚未进行真机验证。`
  const grade = `工程自评。库构建 30/30，已生成 ${v.aar}。宿主接入 25/25，主工程及最小宿主完成构建。${area} ${coverage}/30，已验证${d.checks}。运行环境 5/15，已覆盖${v.environment}。`
  const importNames = d.src.map((s) => s.split('/').pop().split('.')[0])
  const own = d.deps.filter((dep) => dep.own)
  const setup = [name, ...own.map((dep) => dep.name)]
  const install = [
    '// settings.gradle',
    ...setup.flatMap((n) => [
      `include ':${n}'`,
      `project(':${n}').projectDir = file('JobsByGradle/${n}')`,
    ]),
    '',
    '// app/build.gradle',
    `dependencies {\n    implementation project(':${id}')\n}`,
  ].join('\n')
  const commands = `./gradlew :${id}:assembleDebug :${id}:${d.task}`
  const arch =
    `flowchart LR\n    A["${language} 宿主"] --> B["${name}"]\n` +
    (d.deps.length
      ? d.deps.map((dep, i) => `    B --> C${i}["${dep.name}"]`).join('\n')
      : `    B --> C["${feature === 'MobileDB' ? 'JNI · SQLite' : 'Android SDK'}"]`)
  const flow = `flowchart TD\n    ` + d.flow.map((item, i) => `P${i}["${item}"]`).join(' --> ')
  const depText = d.deps.length
    ? d.deps
        .map(
          (dep) =>
            `[${dep.name}](${dep.own ? '../' + dep.name + '/.官网/index.html' : dep.url})（${dep.own ? '自建' : '外援'}）`,
        )
        .join('、')
    : '无额外 Gradle 运行依赖。'
  const toolchain =
    '编译平台 37.2，Build Tools 37.0.0，JVM 17。验证使用 AGP 9.5.3、Gradle 9.8.2、JDK 25。'
  const start =
    '复制 ' +
    setup.join('、') +
    ' 到宿主 JobsByGradle 目录，在根构建脚本声明同版本 com.android.library，保留 Google 与 Maven Central。示例参数由实际页面提供。'
  let extra = ''
  if (feature === 'MobileDB') extra = read(join(import.meta.dirname, '原生库说明.md.inc'))
  const readme =
    header(name + ' · Android ' + language) +
    `${desc}

[本地官网](./.官网/index.html)和各子站顶栏可切换三种主题与十种语言，默认跟随系统。浏览器保存选择，示例代码保留原文。 [Pages 发布路径](${target}) · [目录](../README.md) · [真实调用](../../${source}) · [规约](./AGENTS.md)。线上状态以部署结果为准。

${section('一', '使用与约束')}${entry}

${limits}

**数据库与版本**　${storage}

${section('二', '环境与接入')}最低 API ${d.minSdk}，${toolchain}

${depText}

${start}

${code('groovy', install)}

${code(language.toLowerCase(), example)}

${section('三', '架构与关键流程')}${code('mermaid', arch)}

${code('mermaid', flow)}

${section('四', '验证与评分')}从工程根执行。设备用例需要已连接的测试设备。

${code('bash', commands)}

**${score}/100**　${grade}

${proof} [逐项记录](./.官网/验证记录.json)

**待验**　${limitations}

${extra}${end}`
  save(join(dir, 'README.md'), counted(readme))
  save(
    join(dir, 'AGENTS.md'),
    counted(
      header(name + ' 维护规约') +
        `${desc} 遵循 [上层规约](../AGENTS.md)，先读[接入说明](./README.md)、[模块声明](./build.gradle)和[真实调用](../../${source})。

${section('一', '组件边界')}维护 ${language} 实现。公开入口与配套源码见 [src/main](./src/main/)，核对 ${importNames.join('、')}。${limits} ${storage}

${section('二', '变更与验证')}修改实现后联动宿主调用、独立示例、测试和[官网资料](./.官网/组件.json)。保持 [README](./README.md) 与 [官网](./.官网/index.html) 一致，更新流程、依赖、真实返回值、评分证据。核验 ${d.actions.join('、')} 的三维演示及降级交互。

在工程根执行以下命令，验证 ${d.checks}。变更涉及 ${area} 时补回归用例，检查失败和退出路径。${miss}

${code('bash', commands)}

` +
        end,
    ),
  )
  const deps = d.deps
    .map((t) => link(t.url, (t.own ? '自建 · ' : '外援 · ') + t.name, t.own ? 'own' : 'external'))
    .join(' ')
  const sections = [
    ['env', '适用环境'],
    ['use', '接入示例'],
    ['flow', '架构与流程'],
    ['storage', '数据库与版本'],
    ['quality', '工程评分'],
  ]
  // Embed local code samples so file:// textures stay origin-clean.
  const samples =
    feature === 'Barcode'
      ? ['QR', 'QR_MARKED', 'CODE_128']
          .map((n) => {
            const bytes = readFileSync(join(path, n + '.png')).toString('base64')
            return `<img hidden alt="" src="data:image/png;base64,${bytes}">`
          })
          .join('')
      : ''
  const body = `${samples}<div class="hero"><div><a class="back" href="../../.官网/index.html">← ${title}</a>
<h1>${name}</h1><h3>${label}</h3><p>${desc}</p><p class="small">${entry}</p>
${link(github.replace('/tree/', '/blob/') + source, '查看 ' + language + ' 调用', 'source')}</div>
<div class="interactive"><div class="stage"><canvas aria-label="${label}交互演示"></canvas></div>
<div class="actions">${d.actions.map((a) => `<button>${a}</button>`).join('')}</div><output aria-live="polite"></output><small>网页演示 · 不调用设备服务</small></div></div>
<section id="env"><h2>适用环境</h2>${stats([
    [apiRange(d.minSdk), '适用 API'],
    ['37.2', '编译平台'],
    [17, 'JVM'],
    [d.deps.length, '直接依赖'],
  ])}
<p>适用 API ${apiRange(d.minSdk)}，${toolchain}</p><div class="deps">${deps || '无额外 Gradle 运行依赖。'}</div></section>
<section id="use"><h2>接入示例</h2><p>${start}</p>${block('Gradle', install)}${block(language, example)}<p>${limits}</p></section>
<section id="flow"><h2>架构与流程</h2>${diagram('模块依赖', arch)}${diagram('调用顺序', flow)}</section>
<section id="storage"><h2>数据库与版本</h2><p>${storage} <span>官网仅在浏览器本地保存主题和语言。</span></p>${feature === 'MobileDB' ? '<p>已附 arm64-v8a、armeabi-v7a、x86_64 三种原生库。安装、复核与许可见 ' + link(github + 'JobsByGradle/' + name, '原生库分发说明') + '</p>' : ''}</section>
<section id="quality"><h2>工程评分</h2><strong class="score">${score}<small> / 100</small></strong><p>${grade}</p><mark><span>${miss}</span> <span>尚未进行真机验证。</span></mark>
<p><span>${v.date} · </span><span>${v.environment}</span><span> · ${v.cases.length} 项通过。${d.checks}。</span></p><ul class="tests">${v.cases.map((t) => '<li>' + html(t) + '</li>').join('')}</ul>${block('复验命令', commands)}</section>`
  save(join(path, 'index.html'), page(name, body, sections, desc))
}
console.log(title, modules.length, check ? '已核对' : '已同步')
