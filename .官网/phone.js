// 两个手机分别拥有导航栈、输入和偏好。所有文字节点都用 textContent，样例不访问设备接口。
(() => {
  'use strict'
  const { project, groups, dictionaries, remote, bridge } = window.JobsMobileCatalog
  const android = project.includes('Android')
  const ark = project.includes('ArkTS')
  const cj = project.includes('Cangjie')
  const locales = { 'zh-CN': 'zh-Hans', 'zh-TW': 'zh-Hant' }
  const languages = {
    auto: '跟随系统', 'zh-Hans': '🇨🇳 简体中文', 'zh-Hant': '🇨🇳 繁體中文', bo: '🇨🇳 བོད་ཡིག', en: '🇺🇸 English',
    ja: '🇯🇵 日本語', fr: '🇫🇷 Français', es: '🇪🇸 Español', de: '🇩🇪 Deutsch', ru: '🇷🇺 Русский', ko: '🇰🇷 한국어', tl: '🇵🇭 Filipino'
  }
  const bridgeTabs = { UnityDemoVC: 'unity', FlutterDemoVC: 'flutter' }
  const entries = new Map()
  function register(row, group) {
    entries.set(row.id, { ...row, group })
    row.children?.forEach(child => register(child, group))
  }
  groups.forEach(group => group.children.forEach(row => register(row, group)))
  const translate = (locale, key) => dictionaries[locale]?.[key] || key
  const title = (entry, locale) => entry.localizedTitles?.[locale] || translate(locale, entry.title)
  const labels = entry => Object.fromEntries(['zh-CN','zh-TW','bo','en','ja','fr','es','de','ru','ko'].map(lang => [lang, title(entry, locales[lang] || lang)]))
  const routes = [...entries.values()].map(entry => ({
    id: entry.id, title: title(entry, 'zh-Hans'), group: title(entry.group, 'zh-Hans'), source: entry.sourcePath, titles: labels(entry), groups: labels(entry.group)
  }))
  const normalize = text => String(text).normalize('NFKC').toLowerCase().trim()
  const pad = value => String(value).padStart(2, '0')
  const symbols = { JobsMicroApplicationDemoVC: '▱', JobsMultiSessionDemoVC: '①', JobsMPaaSDemoVC: '⌘', JobsSandboxDemoVC: '⬡', JobsPWADemoVC: '✥' }
  function symbol(row) {
    if (symbols[row.id]) return symbols[row.id]
    const choices = { 'clock|timer': '◷', cylinder: '▤', text: '≡', 'network|globe': '◎', 'photo|video': '▧',
      person: '♙', arrow: '↗', envelope: '✉', chart: '▥', square: '▣', star: '☆', play: '▷' }
    return Object.entries(choices).find(([pattern]) => new RegExp(pattern).test(row.icon))?.[1] || '◇'
  }

  function mount(root, { onRoute, lang, dark, slot, point }) {
    const position = point || (event => {
      const box = root.getBoundingClientRect()
      return { x: (event.clientX - box.left) * root.clientWidth / box.width, y: (event.clientY - box.top) * root.clientHeight / box.height }
    })
    const storageKey = project + '.phone.' + slot
    const prefs = {
      installed: Date.now(), pinned: [], recent: [], history: [], order: [], clock: true, collapse: true,
      top: true, splash: false, theme: 0, language: 'auto', follow: true, release: true, wrap: android
    }
    try { Object.assign(prefs, JSON.parse(localStorage.getItem(storageKey))) } catch {}
    const save = () => {
      try { localStorage.setItem(storageKey, JSON.stringify(prefs)) } catch {}
    }
    save()
    const session = {}
    const stack = [{ id: '', scroll: 0 }]
    const current = () => stack.at(-1)
    const expanded = new Set([groups[0].id])
    const clock = { x: android ? 8 : 15, y: android ? 50 : 62 }
    let locale, night, screen, content, overlay, activeField, toastTimer
    let spin = 0, spinning = true, visible = true
    const cleanups = []
    const t = text => translate(locale, text)
    const label = row => title(row, locale)
    const format = (key, ...values) => t(key).replace(/%@|%d|%s/g, () => values.shift())
    const history = (key, value, limit) => {
      if (!value) return
      prefs[key] = [value, ...prefs[key].filter(item => item !== value)].slice(0, limit)
      save()
    }
    function node(parent, tag, name, text) {
      const item = document.createElement(tag)
      if (name) item.className = 'jp-' + name
      if (text != null) item.textContent = text
      parent.append(item)
      return item
    }
    const div = (parent, name, text) => node(parent, 'div', name, text)
    function button(parent, text, action, name = 'action', aria) {
      const item = node(parent, 'button', name, text)
      item.type = 'button'
      if (aria) item.setAttribute('aria-label', aria)
      item.onclick = action
      return item
    }
    function field(parent, hint, value, change, type = 'text') {
      const el = node(parent, type === 'multiline' ? 'textarea' : 'input', 'field')
      if (type !== 'multiline') el.type = type
      el.placeholder = t(hint)
      el.setAttribute('aria-label', el.placeholder)
      el.autocomplete = 'off'
      el.value = value ?? ''
      el.oninput = () => change(el.value)
      return el
    }
    function picture(parent, source, name = 'logo') {
      const image = node(parent, 'img', name)
      image.alt = ''
      image.draggable = false
      image.src = source
      return image
    }
    function tick(fn, delay = 1000) {
      const perform = () => {
        if (root.isConnected && visible && !document.hidden) fn()
      }
      const timer = setInterval(perform, delay)
      cleanups.push(() => clearInterval(timer))
      fn()
    }
    function toast(text) {
      root.querySelector('.jp-toast')?.remove()
      clearTimeout(toastTimer)
      const el = div(root, 'toast', text)
      el.setAttribute('role', 'status')
      toastTimer = setTimeout(() => el.remove(), 2000)
    }
    const focus = item => item?.focus({ preventScroll: true })
    function closeLayer() {
      if (!overlay) return false
      overlay.remove()
      overlay = null
      screen.inert = false
      screen.style.transform = ''
      focus(activeField)
      return true
    }
    function layer(name) {
      closeLayer()
      activeField = root.contains(document.activeElement) ? document.activeElement : null
      overlay = div(root, 'shade')
      overlay.onclick = event => { if (event.target === overlay) closeLayer() }
      const panel = div(overlay, name)
      panel.setAttribute('role', 'dialog')
      panel.tabIndex = -1
      screen.inert = true
      focus(panel)
      return panel
    }
    function dialog(text, accept, confirm = '确定') {
      const panel = layer('dialog')
      div(panel, 'copy', text)
      const row = div(panel, 'line')
      button(row, t(accept ? '取消' : '关闭'), closeLayer)
      if (accept) button(row, t(confirm), () => { closeLayer(); accept() }, 'primary')
    }
    function remember() {
      const page = current()
      page.scroll = content?.scrollTop || 0
      if (page.id === '@search') history('history', page.query?.trim(), 20)
    }
    function open(id) {
      if (!id) return home()
      if (id[0] !== '@' && !entries.has(id)) return
      remember()
      if (entries.has(id)) history('recent', id, 30)
      stack.push({ id, scroll: 0 })
      render()
    }
    function back() {
      if (closeLayer() || stack.length === 1) return
      const page = stack.pop()
      if (!current().id && entries.has(page.id)) {
        if (prefs.collapse) expanded.clear()
        if (prefs.top) current().scroll = 0
      }
      render()
      if (ark && prefs.release && entries.has(page.id)) toast(format('已退出 %@', label(entries.get(page.id))))
    }
    function home() {
      stack.length = 1
      stack[0].scroll = 0
      render()
    }
    function refresh() {
      current().scroll = content.scrollTop
      render()
    }
    function update(next) {
      lang = next.lang
      dark = next.dark
      if (locale === language() && night === isNight()) return
      if (current().refreshBridge) {
        locale = language()
        night = isNight()
        root.lang = locale
        root.dataset.night = String(night)
        screen.querySelector('.jp-bar').remove()
        toolbar(current())
        screen.prepend(screen.lastElementChild)
        current().refreshBridge()
        return
      }
      const fields = [...root.querySelectorAll('input,textarea')]
      const index = fields.indexOf(document.activeElement)
      const caret = fields[index]?.selectionStart
      const modal = overlay?.firstElementChild?.className
      refresh()
      if (modal === 'jp-drawer') drawer()
      if (modal === 'jp-menu') menu()
      if (index >= 0) {
        const selected = root.querySelectorAll('input,textarea')[index]
        focus(selected)
        if (selected && caret != null) selected.setSelectionRange(caret, caret)
      }
    }
    function language() { return prefs.language === 'auto' ? locales[lang] || lang : prefs.language }
    function isNight() { return prefs.theme ? prefs.theme === 2 : dark }

    function toolbar(page) {
      const bar = div(screen, 'bar')
      if (page.id === '@search') {
        const input = field(bar, cj ? '搜索 Demo' : '输入关键词搜索 Demo', page.query, value => {
          page.query = value
          content.scrollTop = 0
          results(page)
        }, 'search')
        input.enterKeyHint = 'search'
        input.onkeydown = event => {
          if (event.key !== 'Enter' || event.isComposing) return
          history('history', input.value.trim(), 20)
          input.blur()
        }
        button(bar, t('取消'), back, 'text')
        focus(input)
        return
      }
      const lead = button(bar, page.id ? '‹' : '☷', page.id ? back : drawer, page.id ? 'back' : 'nav', t(page.id ? '返回' : '侧滑菜单'))
      const center = div(bar, 'title')
      if (!page.id) {
        const top = div(center, 'titleLine')
        picture(top, 'Phone/logo.png')
        node(top, 'span', '', t('功能实验室'))
        div(center, 'subtitle', project)
        const more = button(bar, cj ? '⊙' : '⋯', menu, 'nav', t('功能菜单'))
        more.setAttribute('aria-haspopup', 'dialog')
      } else {
        if (cj) lead.textContent += ' ' + t('返回')
        const info = entries.get(page.id)
        const heading = { '@settings': '设置', '@clock': '世界时钟', '@recent': android ? '最近浏览' : '最近使用',
          '@pins': '已置顶', '@order': '功能菜单', '@user': '用户信息', '@log': '崩溃日志', '@inbox': '一般站内信消息' }
        div(center, 'titleLine', info ? android && info.navigationTitle ? t(info.navigationTitle) : label(info) : t(heading[page.id]))
        if (ark && info?.subtitle && info.id !== 'JobsMicroApplicationDemoVC') div(center, 'subtitle', t(info.subtitle))
        div(bar, 'filler')
      }
    }
    function menu() {
      const panel = layer('menu')
      const item = (glyph, key, action) => button(panel, glyph + '  ' + t(key), action, 'choice', t(key))
      item('⌕', '搜索 Demo', () => open('@search'))
      item(expanded.size ? '⌃' : '⌄', expanded.size ? '全部收缩' : '全部展开', () => {
        if (expanded.size) expanded.clear()
        else groups.forEach(group => expanded.add(group.id))
        refresh()
      })
      item('⚙', '设置', () => open('@settings'))
    }
    function drawer() {
      const panel = layer('drawer')
      if (ark && prefs.follow) screen.style.transform = 'translateX(50%)'
      picture(panel, 'Phone/logo.png')
      if (!cj) div(panel, 'note', new Date(prefs.installed).toLocaleString(locale))
      const item = (key, glyph, id) => button(panel, glyph + '  ' + t(key), () => open(id), 'choice', t(key))
      if (ark) { item('用户信息', '♙', '@user'); item('崩溃日志', '⚠', '@log') }
      item(android ? '最近浏览' : '最近使用', '◷', '@recent')
      item('设置', '⚙', '@settings')
      if (!android) button(panel, 'ⓘ  ' + t('关于'), () => dialog(project), 'choice')
    }
    function hold(item, show) {
      let timer, start
      const stop = () => clearTimeout(timer)
      item.oncontextmenu = event => { event.preventDefault(); stop(); show() }
      item.onpointerdown = e => {
        if (!e.isPrimary || e.button) return stop()
        start = position(e)
        timer = setTimeout(show, 550)
      }
      item.onpointermove = e => {
        if (!start) return
        const pos = position(e)
        if (Math.hypot(pos.x - start.x, pos.y - start.y) > 9) stop()
      }
      item.onpointerup = item.onpointerleave = item.onpointercancel = stop
      cleanups.push(stop)
    }
    function line(parent, titleText, value, action) {
      const el = button(parent, null, action, 'choice')
      node(el, 'span', '', titleText)
      node(el, 'span', 'muted', value)
      return el
    }
    function pin(item, group = false) {
      const key = group ? 'order' : 'pinned'
      const pinned = prefs[key].includes(item.id)
      const panel = layer('menu')
      button(panel, t(pinned ? '取消置顶' : '置顶'), () => {
        if (pinned) prefs[key] = prefs[key].filter(id => id !== item.id)
        else prefs[key].unshift(item.id)
        save()
        refresh()
      }, 'choice')
    }
    function highlight(cell, tokens) {
      if (!tokens?.length) return
      const label = cell.textContent
      const lower = label.toLowerCase()
      const hit = new Set()
      for (const token of tokens) {
        for (let start = lower.indexOf(token); start !== -1; start = lower.indexOf(token, start + token.length)) {
          for (let i = start; i < start + token.length; i++) hit.add(i)
        }
      }
      if (!hit.size) return
      cell.replaceChildren()
      for (let i = 0; i < label.length;) {
        const start = i
        while (i < label.length && hit.has(i) === hit.has(start)) i++
        const text = label.slice(start, i)
        if (hit.has(start)) node(cell, 'mark', 'match', text)
        else cell.append(text)
      }
    }
    function row(parent, entry, tokens) {
      const item = button(parent, null, () => open(entry.id), 'entry', label(entry))
      item.dataset.routeId = entry.id
      if (android && entry.id.startsWith('media-grid')) {
        const path = entry.id === 'media-grid'
          ? 'M1 12Q12 0 23 12Q12 24 1 12M8 12a4 4 0 1 0 8 0a4 4 0 1 0-8 0'
          : 'M2 6h6l2-3h4l2 3h6v14H2ZM8 13a4 4 0 1 0 8 0a4 4 0 1 0-8 0'
        item.innerHTML = '<svg class="jp-symbol" viewBox="0 0 24 24" aria-hidden="true"><path fill="currentColor" fill-rule="evenodd" d="' + path + '"/></svg>'
      } else node(item, 'span', 'symbol', symbol(entry))
      const cell = div(item, 'cell')
      highlight(div(cell, 'rowname', label(entry)), tokens)
      if (entry.subtitle && entry.subtitle !== entry.id && entry.subtitle !== entry.swiftType) {
        highlight(div(cell, 'hint', t(entry.subtitle)), tokens)
      }
      node(item, 'span', 'arrow', '›')
      hold(item, () => pin(entry))
      return item
    }
    function ordered() {
      const order = new Set([...prefs.order, ...groups.map(g => g.id)])
      return [...order].map(id => groups.find(group => group.id === id)).filter(Boolean)
    }
    function searchMatches(tokens) {
      const matches = new Set()
      function visit(entry, ancestors) {
        const names = [entry.title, label(entry)]
        const text = normalize([...ancestors, ...names, entry.id, entry.swiftType, entry.subtitle,
          t(entry.subtitle), entry.navigationTitle, t(entry.navigationTitle), entry.section, t(entry.section)].join(' '))
        if (tokens.every(token => text.includes(token))) matches.add(entry.id)
        entry.children?.forEach(child => visit(child, [...ancestors, ...names]))
      }
      for (const group of groups) {
        for (const item of group.children) visit(item, [group.title, t(group.title)])
      }
      return matches
    }
    function catalog(query) {
      const searching = query != null
      const tokens = searching ? normalize(query).split(/\s+/).filter(Boolean) : []
      const matches = searching ? searchMatches(tokens) : null
      const pins = prefs.pinned.map(id => entries.get(id)).filter(Boolean)
      const isPinned = entry => prefs.pinned.includes(entry.id)
      // 保留首页组号。父项命中时，从父项进入下级，搜索列表不重复展开。
      const list = ordered().filter(group => !group.children.every(isPinned))
      if (pins.length) list.unshift({ id: '@pins', title: '已置顶', children: pins })
      function collect(entry) {
        if (!isPinned(entry) && matches.has(entry.id)) return [entry]
        return entry.children?.flatMap(collect) || []
      }
      let count = 0
      list.forEach((group, index) => {
        const fixed = group.id === '@pins'
        let rows = group.children
        if (searching) {
          rows = fixed ? pins.filter(entry => matches.has(entry.id)) : rows.flatMap(collect)
        } else if (!fixed) rows = rows.filter(item => !isPinned(item))
        if (!rows.length) return
        count++
        const card = div(content, 'card')
        const shown = fixed || searching || expanded.has(group.id)
        const trigger = button(card, null, () => {
          if (fixed || searching) return
          if (shown) expanded.delete(group.id)
          else expanded.add(group.id)
          refresh()
        }, 'group')
        trigger.dataset.groupId = group.id
        trigger.setAttribute('aria-expanded', String(shown))
        node(trigger, 'span', 'badge', searching ? index + 1 : count)
        const cell = div(trigger, 'cell')
        const name = div(cell, 'name', label(group))
        highlight(name, tokens)
        name.append('（' + rows.length + '）')
        div(cell, 'hint', format('示例数：%d', rows.length) + ' · ' + t(fixed ? '已置顶' : shown ? '已展开' : '点击展开'))
        node(trigger, 'span', 'arrow', shown ? '⌄' : '›')
        if (shown) {
          let section = ''
          for (const entry of rows) {
            if (entry.section && entry.section !== section) {
              section = entry.section
              div(card, 'section', t(section))
            }
            row(card, entry, tokens)
          }
        }
      })
      if (!count) div(content, 'note', t('没有搜索结果'))
    }
    function results(page) {
      // 即时输入会反复替换列表，先取消上一批结果的长按回调。
      cleanups.splice(0).forEach(stop => stop())
      content.replaceChildren()
      if (page.query?.trim()) return catalog(page.query)
      if (!prefs.history.length) {
        div(content, 'note', t('暂无搜索历史'))
        return button(content, t('输入关键词，查找 Demo。'), () => focus(screen.querySelector('input')), 'text')
      }
      line(content, t('搜索历史'), t('清空'), () => dialog(t(cj ? '清空搜索历史？' : '确认清空搜索历史？'), () => {
        prefs.history = []
        save()
        refresh()
      }, '清空'))
      prefs.history.forEach(term => {
        const group = div(content, 'line')
        button(group, term, () => { page.query = term; page.scroll = 0; refresh() }, 'choice')
        button(group, '×', () => {
          prefs.history = prefs.history.filter(text => text !== term)
          save()
          refresh()
        }, 'text', t('删除') + ' ' + term)
      })
    }

    function floating() {
      if (prefs.clock) {
        const timer = button(screen, null, event => {
          if (!event.detail) open('@clock')
        }, 'clock', t('世界时钟'))
        div(timer, 'clockLabel', t('当前时间'))
        const time = div(timer, 'time')
        tick(() => { time.textContent = new Date().toLocaleTimeString(locale, { hour12: !!prefs.hour12 }) })
        const move = () => { timer.style.left = clock.x + 'px'; timer.style.top = clock.y + 'px' }
        move()
        let start
        timer.oncontextmenu = e => e.preventDefault()
        timer.onpointerdown = event => {
          if (!event.isPrimary || event.button) { start = null; return }
          timer.setPointerCapture(event.pointerId)
          start = { ...position(event), clockX: clock.x, clockY: clock.y, time: performance.now() }
        }
        timer.onpointermove = event => {
          if (!start) return
          const pos = position(event)
          const dx = pos.x - start.x, dy = pos.y - start.y
          if (!start.drag && Math.hypot(dx, dy) < 5) return
          start.drag = true
          clock.x = Math.min(root.clientWidth - timer.offsetWidth, Math.max(0, start.clockX + dx))
          clock.y = Math.min(root.clientHeight - timer.offsetHeight, Math.max(50, start.clockY + dy))
          move()
        }
        timer.onpointercancel = () => { start = null }
        timer.onpointerup = () => {
          if (!start) return
          if (start.drag) {
            const right = root.clientWidth - timer.offsetWidth
            clock.x = clock.x > right / 2 ? right : 0
            move()
          } else if (performance.now() - start.time >= 450) {
            prefs.clock = false
            save()
            refresh()
          } else open('@clock')
          start = null
        }
      }
      if (android) return
      button(screen, t('按'), () => {
        content.scrollTop = content.scrollTop > 0 ? 0 : content.scrollHeight
      }, 'jump', t('切换列表顶部与底部'))
      const counter = button(screen, spin, () => { spinning = !spinning }, 'spin', t('暂停旋转计时'))
      tick(() => {
        counter.textContent = spin
        counter.setAttribute('aria-pressed', String(spinning))
        counter.style.transform = 'rotate(' + spin % 18 * 20 + 'deg)'
        if (spinning) spin++
      })
      if (ark && prefs.tabs) {
        const tabs = div(screen, 'tabs')
        button(tabs, t('首页'), home, 'text')
        button(tabs, t('消息'), () => open('MessageListDemoVC'), 'text')
        button(tabs, t('我的'), () => open('@user'), 'text')
      }
    }
    function worldTime() {
      if (ark) line(content, t(prefs.hour12 ? '12小时制' : '24小时制'), '⇄', () => {
        prefs.hour12 = !prefs.hour12
        save()
        refresh()
      })
      let zones
      if (android) {
        zones = [...new Set([Intl.DateTimeFormat().resolvedOptions().timeZone, 'Asia/Shanghai', 'Asia/Tokyo', 'Europe/Paris', 'America/New_York'])]
          .map(zone => [zone.split('/').at(-1).replaceAll('_', ' '), zone])
      } else if (ark) {
        zones = [['当前时区'], ['北京', 'Asia/Shanghai'], ['东京', 'Asia/Tokyo'], ['新加坡', 'Asia/Singapore'], ['伦敦', 'Europe/London'],
          ['巴黎', 'Europe/Paris'], ['纽约', 'America/New_York'], ['洛杉矶', 'America/Los_Angeles'], ['悉尼', 'Australia/Sydney']]
      } else {
        const offsets = [-720,-660,-600,-570,-540,-480,-420,-360,-300,-240,-210,-180,-120,-60,0,60,120,180,210,240,270,300,330,345,360,390,420,480,540,570,600,630,660,720,765,780,840]
        zones = [['当前时间'], ...offsets.map(n => ['UTC' + (n < 0 ? '−' : '+') + pad(Math.floor(Math.abs(n) / 60)) + ':' + pad(Math.abs(n) % 60), 'UTC', n])]
      }
      const clocks = zones.map(([name, zone, offset = 0]) => {
        const row = div(content, 'zone')
        node(row, 'span', '', t(name))
        const value = node(row, 'time', '')
        const formatter = new Intl.DateTimeFormat(locale, {
          timeZone: zone, hour: '2-digit', minute: '2-digit', second: '2-digit', hour12: !!prefs.hour12, ...(cj ? { month: '2-digit', day: '2-digit' } : {})
        })
        return () => { value.textContent = formatter.format(Date.now() + offset * 60000) }
      })
      tick(() => clocks.forEach(redraw => redraw()))
    }
    function settings(page) {
      const panel = div(content, 'panel')
      const change = (key, value) => { prefs[key] = value; save(); refresh() }
      const toggle = (key, on, off) => line(panel, t(prefs[key] ? on : off), '›', () => change(key, !prefs[key]))
      const state = (key, name, yes = '开', no = '关') => line(panel, t(name), t(prefs[key] ? yes : no), () => change(key, !prefs[key]))
      if (cj) {
        state('splash', '下次开屏')
        state('top', '返回', '回顶部', '保留位置')
        state('clock', '悬浮时间')
      } else {
        toggle('splash', '下次开屏：开', '下次开屏：关')
        toggle('top', '返回：回顶部并刷新', '返回：保持原样')
        if (ark) toggle('clock', '悬浮时间：开', '悬浮时间：关')
      }
      const theme = ['跟随系统', '白天', '黑夜'][prefs.theme]
      line(panel, cj ? t('主题切换') : t('主题切换：' + theme), cj ? t(theme) : '', () => change('theme', (prefs.theme + 1) % 3))
      if (ark) {
        toggle('follow', '侧滑菜单：内容跟随', '侧滑菜单：内容固定')
        toggle('tabs', '启动入口：TabBar', '启动入口：Demo 列表')
        toggle('release', '销毁提示：开', '销毁提示：关')
      }
      line(panel, t('返回首页时收缩分组'), prefs.collapse ? '✓' : '', () => change('collapse', !prefs.collapse))
      if (android) toggle('clock', '悬浮时间：开', '悬浮时间：关')
      const languagePanel = div(content, 'panel')
      const selected = t(languages[prefs.language])
      line(languagePanel, cj ? t('应用语言') : format('应用语言：%@', selected), cj ? selected : t(page.languages ? '收起' : '展开'), () => {
        page.languages = !page.languages
        refresh()
      })
      if (page.languages) Object.entries(languages).forEach(([key, label]) => {
        line(languagePanel, t(label), key === prefs.language ? '✓' : '', () => {
          page.languages = android
          change('language', key)
        })
      })
      if (!android) state('wrap', '列表主/副标题', '多行显示', '尾部截断')
      if (android) {
        const extra = div(content, 'panel')
        line(extra, t('功能菜单'), '›', () => open('@order'))
        line(extra, t('已置顶'), '›', () => open('@pins'))
        line(extra, t('世界时钟'), '›', () => open('@clock'))
      }
    }
    function reorder() {
      const sorted = ordered()
      sorted.forEach((group, i) => {
        const cell = div(content, 'line')
        div(cell, 'cell', label(group))
        for (const step of [-1, 1]) {
          button(cell, step === -1 ? '↑' : '↓', () => {
            const sequence = sorted.map(value => value.id)
            sequence.splice(i, 1)
            sequence.splice(i + step, 0, group.id)
            prefs.order = sequence
            save()
            refresh()
          }).disabled = !sorted[i + step]
        }
      })
    }

    function render() {
      closeLayer()
      cleanups.splice(0).forEach(stop => stop())
      root.replaceChildren()
      const page = current()
      locale = language()
      night = isNight()
      root.lang = locale
      root.dataset.system = android ? 'android' : cj ? 'cj' : 'ark'
      root.dataset.night = String(night)
      root.dataset.wrap = String(prefs.wrap)
      screen = div(root, 'screen')
      toolbar(page)
      content = div(screen, 'body')
      if (!page.id || page.id === '@search') content.classList.add('jp-list')
      switch (page.id) {
      case '': catalog(); floating(); break
      case '@search': results(page); break
      case '@clock': worldTime(); break
      case '@settings': settings(page); break
      case '@order': reorder(); break
      case '@user': picture(content, 'Phone/logo.png'); div(content, 'copy', project); break
      case '@log': div(content, 'note', t('暂无数据')); break
      case '@recent':
      case '@pins': {
        const list = (page.id === '@recent' ? prefs.recent : prefs.pinned).map(id => entries.get(id)).filter(Boolean)
        if (!list.length) div(content, 'note', t('暂无记录'))
        list.forEach(entry => row(content, entry))
        break
      }
      case '@inbox': inbox(); break
      default: {
        const entry = entries.get(page.id)
        if (cj && entry.subtitle && !bridgeTabs[page.id]) div(content, 'copy', t(entry.subtitle))
        if (entry.children?.length) entry.children.forEach(child => row(content, child))
        else if (entry.pending) {
          div(content, 'note', t(cj ? '此 Demo 的仓颉交互待移植' : '此 Demo 待移植'))
          const source = entry.source || entry.sourceRelativeToSwift
          if (android && source) button(content, t('源文件路径'), () => dialog(source))
          if (ark) div(content, 'hint', page.id)
        } else demo(page)
      }
      }
      content.scrollTop = page.scroll
      onRoute(page.id)
    }
    function inbox() {
      for (let i = 1; i <= 20; i++) {
        const body = android ? t('这是消息正文示例') + ' ' + i : format('这是第 %@ 条消息预览内容（演示用）', i)
        line(content, android ? t('消息') + ' ' + i : format('消息 %@', i), '›', () => dialog(body))
      }
    }
    function splash() {
      const cover = div(root, 'cover')
      picture(cover, 'Phone/splash.jpg', 'art')
      const dismiss = () => { cover.remove(); screen.inert = false }
      const timer = setTimeout(dismiss, android ? 1200 : ark ? 1650 : 3000)
      button(cover, t('跳过'), () => { clearTimeout(timer); dismiss() })
      cleanups.push(() => clearTimeout(timer))
      screen.inert = true
    }
    root.addEventListener('keydown', event => {
      if (event.key === 'Escape') { event.preventDefault(); event.stopPropagation(); back() }
    })
    let edge
    root.addEventListener('pointerdown', event => {
      edge = event.isPrimary && !current().id && !event.target.closest('.jp-clock') ? position(event) : null
    })
    root.addEventListener('pointerup', event => {
      if (!edge) return
      const at = position(event)
      if (Math.abs(at.y - edge.y) < 65 && !overlay && edge.x < 30 && at.x - edge.x > 55) drawer()
      else if (overlay && edge.x - at.x > 55) closeLayer()
      edge = null
    })
    if ('IntersectionObserver' in window) {
      const observer = new IntersectionObserver(([state]) => { visible = state.isIntersecting })
      observer.observe(root)
    }
    render()
    if (prefs.splash) splash()
    return { open, back, home, update }

    function demo(page) {
      const { id } = page
      const sample = android ? t('本地模拟') : 'Web · Offline'
      const action = (text, run, parent = content, primary = false) => button(parent, t(text), run, primary ? 'primary' : 'action')
      const input = (hint, key, value = '', kind = 'text', parent = content) => {
        page[key] ??= value
        return field(parent, hint, page[key], value => { page[key] = value }, kind)
      }
      const output = text => div(content, 'readout', text)
      const note = text => div(content, 'note', t(text))
      const mutate = fn => () => { fn(); refresh() }
      const toggle = key => mutate(() => { page[key] = !page[key] })
      const local = session[id] ??= {}
      if (bridgeTabs[id]) {
        const frame = node(content, 'iframe', 'remote')
        frame.title = 'Unity · Web · Flutter'
        const target = location.protocol === 'file:' ? '*' : location.origin
        let count = 0
        function receive(event) {
          if (event.source !== frame.contentWindow || typeof event.data !== 'string' ||
              (target !== '*' && event.origin !== target)) return
          const match = /^jobs:([1-9][0-9]{0,8}):(web|unity|flutter):(click|reply)$/.exec(event.data)
          if (!match) return
          frame.contentWindow.postMessage('jobs:ack:' + match[1] + ':' + (++count), target)
        }
        window.addEventListener('message', receive)
        page.refreshBridge = () => {
          frame.contentWindow.postMessage('jobs:appearance:' + locale + ':' + (night ? 'dark' : 'light'), target)
        }
        cleanups.push(() => {
          window.removeEventListener('message', receive)
          delete page.refreshBridge
        })
        frame.onload = () => {
          if (!frame.isConnected) return
          page.refreshBridge()
          frame.contentWindow.postMessage('jobs:select:' + bridgeTabs[id], target)
        }
        // Only the packaged page runs here. Its own sandboxed iframe contains the optional engine build.
        frame.srcdoc = bridge
        return
      }
      if (id === 'JobsRemoteKitsDemo') {
        // 复用本仓内置练习及其沙箱。只注入本仓词典、语言和色表。
        const frame = node(content, 'iframe', 'remote')
        frame.title = 'JobsRemoteKits'
        frame.setAttribute('sandbox', 'allow-scripts')
        if (android) {
          const colors = night ? '--ink:#f3f6ff;--paper:#101625;--note:#bdc8df;--soft:#273754;--line:#455778;'
            : '--ink:#17191e;--paper:white;--note:#515868;--soft:#f0f1f7;--line:#d5d6dc;'
          const theme = colors + '--accent:#215ac9;--danger:#a91b36;--on-accent:white'
          frame.srcdoc = remote.replace(/\{\{([^{}]+)\}\}/g, (_, key) => {
            if (key === 'lang') return locale
            if (key === 'theme') return theme
            return t(key).replaceAll('&', '&amp;').replaceAll('"', '&quot;').replaceAll('<', '&lt;')
          })
        } else {
          const settings = { language: locale, theme: night ? 'dark' : 'light' }
          frame.srcdoc = remote.replace(/let settings = \{ language: 'system', theme: 'system' \};/, () => 'let settings = ' + JSON.stringify(settings) + ';')
        }
        return
      }
      if (['media-grid','media-grid-moments','JobsMediaGridDemo','JobsMomentsGridDemo'].includes(id)) {
        const moments = /moments/i.test(id)
        page.assets ??= android ? ['first.png','welcome.mp4','animation.gif','second.png'] : ['splash.jpg','welcome.mp4','animation.gif']
        page.edit ??= !android
        const editing = !moments && page.edit
        if (moments) {
          div(content, 'name', t(android ? '林  林晴' : '林遥'))
          const summary = android ? t('周末见了很久没见的朋友。吃过饭沿着河边散步，看见街灯倒映在水面上。我们拍了几张照片，也录了一段视频。临别的时候聊起了以前没能一起去的地方，约好了等下一次有空再去走走。')
            : cj ? t(page.show ? '把旧照片重新整理了几页，看到以前写下的日期。那天遇到的朋友拍了一段短片，回来以后还一起听了好几次。' : '把旧照片重新整理了几页，看到以前写下的日期…')
            : t('沿着岸边走到日落，停下来拍了几张照片。风吹过长街，路灯一点一点亮起来。') + (page.show ? t('我们想起很久以前也在这里走过，于是把那天的故事重新说了一遍。') : '…')
          div(content, 'copy', android && !page.show ? summary.slice(0, 61) + '…' : summary)
          button(content, t(page.show ? '收起' : '显示'), toggle('show'), 'text')
        } else if (cj) {
          action(editing ? '完成编辑' : '编辑', toggle('edit'))
        } else {
          const edit = line(content, t('编辑模式'), '', toggle('edit'))
          edit.setAttribute('role', 'switch')
          edit.setAttribute('aria-checked', String(editing))
        }
        const preview = index => {
          const panel = layer('preview')
          const file = page.assets[index]
          if (file.endsWith('.mp4')) {
            const media = node(panel, 'video', 'media')
            media.src = 'Phone/' + file
            media.playsInline = media.controls = media.muted = true
            media.play().catch(() => {})
          } else picture(panel, 'Phone/' + file, 'media')
          const controls = div(panel, 'line')
          button(controls, '‹', () => preview(index - 1), 'action', t('上一页')).disabled = !index
          action(t('关闭') + '  ' + (index + 1) + ' / ' + page.assets.length, closeLayer, controls)
          button(controls, '›', () => preview(index + 1), 'action', t('下一页')).disabled = index + 1 === page.assets.length
          panel.onkeydown = event => {
            if (event.key === 'ArrowLeft' && index) preview(index - 1)
            if (event.key === 'ArrowRight' && index + 1 < page.assets.length) preview(index + 1)
          }
        }
        const grid = div(content, 'grid')
        const cards = []
        page.assets.forEach((file, index) => {
          const tile = div(grid, 'tile')
          cards.push(tile)
          const video = file.endsWith('.mp4')
          const name = t(video ? '开屏视频' : file.endsWith('.gif') ? '动图' : '照片')
          const control = button(tile, '', () => preview(index), 'asset', name)
          picture(control, 'Phone/' + (video ? 'splash.jpg' : file), 'art')
          if (video) node(control, 'span', 'play', '▶')
          if (!editing) return
          button(tile, '−', mutate(() => page.assets.splice(index, 1)), 'remove', t('删除'))
          control.style.touchAction = 'none'
          let seed, target
          control.onpointerdown = event => {
            seed = position(event)
            control.setPointerCapture(event.pointerId)
          }
          control.onpointermove = event => {
            if (!seed) return
            const pos = position(event)
            if (Math.hypot(pos.x - seed.x, pos.y - seed.y) < 10) return
            control.style.pointerEvents = 'none'
            const under = document.elementFromPoint(event.clientX, event.clientY)?.closest('.jp-tile')
            target = cards.indexOf(under)
            cards.forEach((tile, i) => tile.classList.toggle('jp-target', target === i))
          }
          control.onpointercancel = () => { seed = null; refresh() }
          control.onpointerup = () => {
            seed = null
            if (target == null) return
            if (target >= 0) page.assets.splice(target, 0, ...page.assets.splice(index, 1))
            refresh()
          }
        })
        if (editing && page.assets.length < 9) button(grid, '+', () => {
          const options = layer('dialog')
          div(options, 'copy', t('添加媒体'))
          const list = div(options, 'grid')
          for (const file of [android ? 'first.png' : 'splash.jpg', 'animation.gif', 'logo.png']) {
            const tile = button(list, '', mutate(() => page.assets.push(file)), 'asset', t('照片'))
            picture(tile, 'Phone/' + file, 'art')
          }
          action('取消', closeLayer, options)
        }, 'plus', t('添加媒体'))
        if (moments) {
          const controls = div(content, 'line')
          div(controls, 'hint', '10:09')
          if (page.more) {
            action(page.liked ? '♥ 1' : '♡ ' + t('点赞'), mutate(() => { page.liked = !page.liked; page.more = false }), controls)
            action('评论', mutate(() => { page.reply = true; page.more = false }), controls)
          }
          action('⋯', toggle('more'), controls)
          if (page.liked) div(content, 'hint', '♥ 1')
          if (page.reply) {
            focus(input('写评论', 'comment'))
            action('发送', () => {
              if (!page.comment.trim()) return
              page.posted = page.comment.trim()
              page.comment = ''
              page.reply = false
              refresh()
            })
          }
          if (page.posted) div(content, 'copy', page.posted)
        }
        return
      }
      if (id === 'JobsMobileDBDemo') {
        page.account ??= 'A'
        page.number ??= 1
        const key = 'db' + page.account
        const box = prefs[key] ??= { sent: 0, pending: 0 }
        const total = box.pending + box.sent
        const max = Math.max(1, Math.ceil(total / 50))
        const sync = fn => mutate(() => { fn(); save() })
        note('JobsMobileDB · ' + sample)
        div(content, 'copy', page.account + '   ·   ' + page.number + '/' + max + '\n' + t('待发送') + ' ' + box.pending + '   ·   ' + t('已发送') + ' ' + box.sent)
        const pair = () => div(content, 'line')
        const insert = pair()
        action('写入 1,000 条', sync(() => { box.sent += 1000 }), insert, true)
        action('离线发送', sync(() => box.pending++), insert, true)
        const receipt = pair()
        action('重开校验', () => {
          try {
            const saved = JSON.parse(localStorage.getItem(storageKey))?.[key]
            toast(t('重开校验') + (saved?.pending === box.pending && saved?.sent === box.sent ? ' ✓' : ' ×'))
          } catch { toast(t('本地写入失败')) }
        }, receipt)
        action('重复确认', sync(() => { if (box.pending) { box.sent++; box.pending-- } }), receipt).disabled = !box.pending
        const account = pair()
        action('回滚校验', () => {
          const before = { ...box }
          box.pending++
          Object.assign(box, before)
          toast(t('回滚校验') + ' · ' + total)
        }, account)
        action('切换账号', mutate(() => { page.account = page.account === 'A' ? 'B' : 'A'; page.number = 1 }), account)
        const reset = pair()
        action('万条测速', () => {
          const start = performance.now()
          const fixture = new Map()
          for (let i = 0; i < 10000; i++) fixture.set(i, { id: i, sent: true })
          toast('JS Map · ' + fixture.size + ' · ' + (performance.now() - start).toFixed(2) + ' ms')
        }, reset)
        action('清空本账号', () => dialog(t('清空账号 %s？').replace('%s', page.account), sync(() => { box.sent = box.pending = 0; page.number = 1 })), reset)
        const pages = div(content, 'line')
        action('上一页', mutate(() => page.number--), pages).disabled = page.number === 1
        action('下一页', mutate(() => page.number++), pages).disabled = page.number === max
        for (let i = (page.number - 1) * 50; i < Math.min(page.number * 50, total); i++) div(content, 'copy', '#' + (i + 1) + '  ' + t(i < box.sent ? '已发送' : '待发送'))
        return
      }
      if (id === 'JobsWebSocketDemoVC') {
        note('WebSocket · ' + sample)
        input('WebSocket 地址', 'address', 'ws://localhost:8765')
        input('输入待发送消息', 'message')
        note(page.online ? '已连接' : ark ? '未连接' : '等待连接')
        const actions = div(content, 'line')
        action('连接', () => {
          if (!/^wss?:\/\/\S+$/.test(page.address)) return toast(t('WebSocket 地址'))
          page.online = true
          refresh()
        }, actions).disabled = page.online
        action('发送', () => {
          if (!page.message.trim()) return
          page.history = [page.message, ...(page.history || [])]
          page.message = ''
          refresh()
        }, actions, true).disabled = !page.online
        action('断开', toggle('online'), actions).disabled = !page.online
        page.history?.forEach(message => div(content, 'copy', '↔ ' + message))
        return
      }
      if (id === 'MessageListDemoVC') {
        action('一般站内信消息', () => open('@inbox'))
        action('进阶系统消息页面', () => {
          const panel = layer('sheet')
          action('关闭', closeLayer, panel)
          page.items ??= Array.from({ length: 20 }, (_, i) => i + 1)
          page.items.forEach(i => {
            const group = div(panel, 'line')
            const item = action(format('消息 %@', i), () => {
              item.textContent = format('这是第 %@ 条消息预览内容（演示用）', i)
            }, group)
            button(group, '×', () => { group.remove(); page.items = page.items.filter(n => n !== i) }, 'text', t('删除'))
          })
        })
        return
      }
      if (/^JobsCountdown(Layer)?DemoVC$|^TimerDemoVC$/.test(id) || android && id === 'JobsTimerMgrDemoVC') {
        const down = id.includes('Countdown')
        if (down && android) {
          const seconds = input('倒计时（秒）', 'seconds', 7, 'number')
          seconds.min = 1
          seconds.max = 3600
          seconds.disabled = !!page.start
        }
        page.elapsed ??= 0
        const duration = () => Math.min(3600, Math.max(1, Number(page.seconds) || 7)) * 1000
        const time = () => page.elapsed + (page.start ? performance.now() - page.start : 0)
        const value = output('')
        if (!ark) note(cj ? '7 秒验证码倒计时' : down ? page.start ? '倒计时中' : '就绪' : page.start ? '计时中' : '计时已停止')
        const lap = ms => pad(Math.floor(ms / 60000)) + ':' + pad(Math.floor(ms / 1000) % 60) + '.' + pad(Math.floor(ms % 1000 / 10))
        const start = mutate(() => {
          if (down && time() >= duration()) page.elapsed = 0
          page.start = performance.now()
        })
        const pause = mutate(() => { page.elapsed = time(); page.start = 0 })
        if (android || !page.start) action(ark ? '开始' : down ? '开始倒计时' : '开始计时', start, content, true).disabled = !!page.start
        if (android || page.start) action(android ? down ? '暂停倒计时' : '暂停计时' : '暂停', pause).disabled = !page.start
        if (down && android) action('继续计时', start).disabled = !page.elapsed || !!page.start
        if (!down) action(ark ? '记次' : '记录分段', mutate(() => { (page.laps ??= []).unshift(lap(time())) }))
        action(down || ark ? '重置' : '归零', mutate(() => { page.start = page.elapsed = 0; page.laps = [] }))
        page.laps?.forEach(text => div(content, 'copy', text))
        tick(() => {
          value.textContent = ark ? format('%@ 秒', down ? Math.ceil(Math.max(0, duration() - time()) / 1000) : (time() / 1000).toFixed(1)) : down ? Math.ceil(Math.max(0, duration() - time()) / 1000) + (cj ? '' : ' s') : lap(time())
          if (down && page.start && time() >= duration()) {
            page.start = 0
            page.elapsed = duration()
            refresh()
            toast(t('倒计时结束'))
          }
        }, down ? 120 : 40)
        return
      }
      if (cj && id === 'JobsTextDemoVC') {
        note('纯文本统计')
        const area = input('输入或粘贴多行文本', 'text', '', 'multiline')
        const stats = note('')
        const update = () => {
          page.text = area.value
          stats.textContent = format('字符 %@ · 词 %@ · 行 %@', [...page.text].length, page.text.match(/\S+/g)?.length || 0, page.text ? page.text.split('\n').length : 0)
        }
        area.oninput = update
        update()
        action('清空', mutate(() => { page.text = '' }))
        return
      }
      if (id === 'JobsMicroApplicationDemoVC') {
        note(ark
          ? '直接联调｜读取宿主信息，再测试未授权调用和错误参数。也可以在网页输入 1–140 字并保存草稿，结果会同时显示在网页和原生日志。'
          : '内置网页只可调用宿主信息和草稿保存。')
        if (ark) {
          note('接入自己的网页｜以 microapp-lesson.html 为模板，把页面及资源打进业务包。网页负责界面和参数，宿主负责白名单校验和草稿存储。')
          note('消息约定｜JS 调用 jobsLab.postMessage(action, value)。宿主返回 JSON，网页通过 window.receiveNative 处理回包。')
        }
        const reply = key => { result.textContent = t(key); toast(result.textContent) }
        action('JS → Native：读取宿主信息', () => reply(ark ? 'HarmonyOS 宿主已响应。允许 getHostInfo 和 saveDraft。' : 'getHostInfo · ' + project))
        action(ark ? '测试拒绝：越权读取通讯录' : '调用未注册能力', () => reply('已拒绝。该调用不在宿主白名单内。'))
        action(ark ? 'JS 提交错误草稿参数' : '提交错误草稿参数', () => reply('已拒绝。草稿需包含 1–140 个字符。'))
        action('重新加载业务包', mutate(() => { page.draft = local.draft || '' }))
        if (android) action('读取已保存草稿', () => reply(local.draft || '暂无数据'))
        const lesson = div(content, 'copy')
        div(lesson, 'name', t(ark ? '微应用 / Native-JS Bridge' : '教学微应用'))
        input(ark ? '输入文字' : '微应用草稿', 'draft', local.draft || '', 'text', lesson).maxLength = 140
        action('保存草稿', () => {
          if (!page.draft.trim()) return reply('已拒绝。草稿需包含 1–140 个字符。')
          local.draft = page.draft
          reply('草稿已保存到宿主。')
        }, lesson, true)
        const result = note(ark ? '微应用加载完成。' : '内置业务包已载入')
        return
      }
      if (/CoreData|FMDB|Realm|WCDB|ObjectBox/.test(id)) {
        local.users ??= []
        if (android) note('Android SQLite 本地数据库 · 各演示独立保存用户记录')
        const editor = index => {
          const panel = layer('dialog')
          const person = local.users[index]
          const name = field(panel, '姓名', person?.name, () => {})
          const age = field(panel, '年龄', person?.age, () => {}, 'number')
          action('保存', () => {
            if (!name.value.trim() || !age.value || !Number.isInteger(+age.value) || +age.value < 0 || +age.value > 150) return toast(t('请输入姓名和 0 到 150 的年龄'))
            local.users[index] = { name: name.value.trim(), age: Number(age.value) }
            refresh()
          }, panel, true)
          if (person) action('删除', () => dialog(t('删除选中的记录？'), mutate(() => local.users.splice(index, 1))), panel)
          action('取消', closeLayer, panel)
        }
        action(android ? '新增用户' : '新增', () => editor(local.users.length), content, true)
        if (android) action('重新读取', refresh)
        action(android ? '清空用户' : '清空', () => dialog(t('清空这个 Demo 的记录？'), mutate(() => { local.users = [] })))
        if (!local.users.length) note(android ? '暂无用户，可新增一条记录。' : '暂无记录')
        local.users.forEach((user, index) => line(content, user.name, user.age + '  ›', () => editor(index)))
        return
      }
      if (/Networking|YTKNetwork|MoyaDemo|^AFDemo/.test(id)) {
        note(ark ? '本地样例离线执行。GET 返回内置列表，POST 校验并回显 JSON。' : 'HTTPS · httpbin.org · ' + t('本地模拟'))
        const method = id.split('.')[1]
        const methods = id === 'JobsNetworkingDemoVC' ? ['GET','POST','PUT','PATCH','DELETE']
          : /Moya|^AF/.test(id) ? ['GET /zen','GET /users/apple','POST'] : [method || 'GET']
        if (methods.some(name => /POST|PATCH|PUT/.test(name))) input('演示请求体', 'payload', '{"name":"Jobs"}', 'multiline')
        function run(verb) {
          if (verb === 'CONNECT') return dialog('CONNECT · HTTP proxy tunnel')
          feedback.textContent = t('请求中')
          clearTimeout(page.token)
          page.token = setTimeout(() => {
            feedback.textContent = JSON.stringify({ mode: 'offline', action: verb, body: page.payload || '' }, null, 2)
          }, 800)
        }
        methods.forEach(verb => action(methods.length === 1 && !method?.match(/^[A-Z]+$/) ? ark ? '发送请求' : '开始请求' : verb, () => run(verb)))
        action(ark ? '取消' : '取消请求', () => { clearTimeout(page.token); feedback.textContent = t('取消请求') })
        const feedback = div(content, 'copy', t(ark ? '未开始' : '等待请求'))
        cleanups.push(() => clearTimeout(page.token))
        return
      }
      if (id === 'ClockDemoVC') {
        const clock = output('')
        tick(() => { clock.textContent = new Date().toLocaleTimeString(locale, { hour12: false }) })
        note('本地时间')
        return
      }
      if (/Worker|TaskCenter|TimerMgr|MultiTimer/.test(id)) {
        if (ark && id.includes('Worker')) {
          note('输入停止 600 毫秒再提交，重复文本不重复发出。')
          const text = input('连续输入以观察防抖', 'words')
          const last = note(t('最近提交') + ' · ' + (page.last || '—'))
          text.addEventListener('input', () => {
            clearTimeout(page.delay)
            page.delay = setTimeout(() => {
              if (page.words === page.last) return
              page.last = page.words
              last.textContent = t('最近提交') + ' · ' + page.words
            }, 600)
          })
          cleanups.push(() => clearTimeout(page.delay))
          page.taps ??= 0
          page.calls ??= 0
          action('快速连点以观察节流', () => {
            page.taps++
            if (!page.next || performance.now() > page.next) {
              page.calls++
              page.next = performance.now() + 600
            }
            status.textContent = format('点按 %@ 次 · 执行 %@ 次', page.taps, page.calls)
          }, content, true)
          const status = note(format('点按 %@ 次 · 执行 %@ 次', page.taps, page.calls))
          return
        }
        if (ark) {
          page.jobs ??= (id.includes('MultiTimer')
            ? [['计时一',5000],['计时二',8000],['计时三',12000]]
            : [['A 持续任务',1000,true],['B 持续任务',1800,true],['一次性任务',3000]])
            .map(([name, period, repeats]) => ({ name, period, repeats, elapsed: 0, start: 0 }))
          function adjust(task, mode) {
            if (mode === 'start' && !task.start) {
              if (task.elapsed >= task.period && !task.repeats) task.elapsed = 0
              task.start = performance.now()
            } else if (mode === 'pause' && task.start) {
              task.elapsed += performance.now() - task.start
              task.start = 0
            } else if (mode === 'reset') task.start = task.elapsed = 0
          }
          const controls = div(content, 'line')
          for (const [text, mode] of [['全部开始','start'],['全部暂停','pause'],['全部重置','reset']]) {
            action(text, mutate(() => page.jobs.forEach(task => adjust(task, mode))), controls, mode === 'start')
          }
          for (const task of page.jobs) {
            const group = div(content, 'copy')
            div(group, 'name', t(task.name))
            const status = div(group, 'hint')
            const buttons = div(group, 'line')
            const toggle = action(task.start ? '暂停' : '开始', mutate(() => adjust(task, task.start ? 'pause' : 'start')), buttons, true)
            action('重置', mutate(() => adjust(task, 'reset')), buttons)
            tick(() => {
              const elapsed = task.elapsed + (task.start ? performance.now() - task.start : 0)
              if (!task.repeats && elapsed >= task.period) {
                task.start = 0
                task.elapsed = task.period
                status.textContent = t('已完成')
                toggle.textContent = t('开始')
              } else {
                const left = (task.period - elapsed % task.period) / 1000
                status.textContent = t(task.start ? '运行中' : elapsed ? '已暂停' : '未开始') + ' · ' + format('%@ 秒', left.toFixed(1))
                  + (task.repeats ? ' · ' + format('%@ 次', Math.floor(elapsed / task.period)) : '')
              }
            }, 100)
          }
          return
        }
        if (id.includes('MultiTimer')) {
          page.start ??= Date.now()
          action('重置全部倒计时', mutate(() => { page.start = Date.now() }))
          const rows = Array.from({ length: 20 }, () => div(content, 'copy'))
          tick(() => rows.forEach((row, i) => {
            row.textContent = '#' + pad(i + 1) + '　' + Math.max(0, 10 + i - Math.floor((Date.now() - page.start) / 1000)) + ' s'
          }))
          return
        }
        const worker = id.includes('Worker')
        const value = output(0)
        const status = note('等待任务')
        page.elapsed ??= 0
        const elapsed = () => page.elapsed + (page.start ? Date.now() - page.start : 0)
        action(worker ? '启动分步任务' : '开始心跳', () => {
          if (worker) page.elapsed = 0
          if (!page.start || worker) page.start = Date.now()
        }, content, true)
        action(worker ? '取消' : '暂停心跳', () => {
          page.elapsed = worker ? 0 : elapsed()
          page.start = 0
        })
        if (!worker) {
          action('调度 3 次任务', () => { page.batch = Date.now() })
          action('取消批次任务', () => { page.batch = 0; status.textContent = t('等待任务') })
        }
        tick(() => {
          const seconds = Math.floor(elapsed() / 1000)
          value.textContent = worker ? Math.min(5, seconds) + ' / 5' : format('心跳 %d', seconds)
          if (page.batch) status.textContent = Math.min(3, Math.floor((Date.now() - page.batch) / 1000)) + ' / 3'
          if (worker) status.textContent = t(seconds >= 5 ? '已完成' : page.start ? '运行中' : '等待启动')
        }, 250)
        return
      }
      if (/Progress|Dashboad/.test(id)) {
        page.progress ??= 0
        const value = output(page.progress + '%')
        const control = input('拖动调整进度', 'progress', 0, 'range')
        const set = n => { page.progress = n; value.textContent = n + '%'; control.value = n }
        control.oninput = () => { page.running = false; set(+control.value) }
        const reset = () => { page.running = false; set(page.reverse ? 100 : 0) }
        const finished = () => page.progress === (page.reverse ? 0 : 100)
        if (ark) action(page.reverse ? '切换正向' : '切换反向', mutate(() => { page.reverse = !page.reverse; reset() }))
        action(page.running ? '暂停' : ark ? '开始' : '播放进度动画', () => {
          if (finished()) reset()
          page.running = !page.running
          refresh()
        })
        action(ark ? '重置' : '归零', mutate(reset))
        tick(() => {
          if (!page.running) return
          set(page.progress + (page.reverse ? -1 : 1))
          if (finished()) { page.running = false; refresh() }
        }, ark ? 25 : 40)
        return
      }
      if (id === 'JobsSwiftNumberStepperDemoVC' || ark && /Button|ControlEvents/.test(id)) {
        page.value ??= 0
        output(page.value)
        const row = div(content, 'line')
        action('−', mutate(() => page.value--), row).disabled = ark && !page.value
        action('+', mutate(() => page.value++), row, true)
        action(ark ? '重置' : '归零', mutate(() => { page.value = 0 }), row)
        if (id.includes('ControlEvents')) hold(action('长按响应', () => {}), () => toast(t('已长按')))
        return
      }
      if (/ToastDemo|UIAlertDemo/.test(id)) {
        const alert = id.includes('Alert')
        if (android) input('提示内容', 'message', 'Jobs Android')
        action(alert ? ark ? '打开对话框' : '打开确认弹窗' : ark ? '显示提示' : '显示 Toast', () => {
          if (alert) dialog(page.message || project, () => toast(t('确定')))
          else toast(page.message || project)
        }, content, true)
        return
      }
      if (/JobsContextMenu|Popover/.test(id)) {
        const show = () => {
          const menu = layer('menu')
          for (const text of ['选项一','选项二','选项三']) action(text, () => { closeLayer(); toast(t(text)) }, menu)
        }
        hold(action(android ? '弹出上下文菜单' : '打开选项', show), show)
        return
      }
      if (id === 'JobsRandomNumberDemoVC') {
        const n = output('—')
        for (const [range, min, max] of [['0 < x < 20',1,19],['0 ≤ x ≤ 30',0,30],['4 < x < 9',5,8],['4 ≤ x ≤ 9',4,9]]) {
          action(range, () => { n.textContent = Math.floor(Math.random() * (max - min + 1)) + min })
        }
        return
      }
      if (id === 'JobsClipboardCueDemoVC') {
        input('复制内容', 'text', '财神到，四季发财！！！！')
        action('复制', () => { session.clipboard = page.text; toast(t('复制')) })
        action(ark ? '↳' : '读取剪贴板', () => dialog(session.clipboard || '—'))
        note(sample)
        return
      }
      if (id === 'SafeCodableDemoVC') {
        input('JSON', 'body', '{"name":"Jobs","age":"18","isVIP":"true"}', 'multiline')
        action(ark ? '解码 JSON' : '解析', () => {
          try {
            const data = JSON.parse(page.body)
            result.textContent = JSON.stringify({ name: String(data.name || ''), age: Number(data.age) || 0, isVIP: String(data.isVIP) === 'true' }, null, 2)
          } catch { result.textContent = 'JSON ×' }
        })
        const result = div(content, 'copy', 'JSON')
        return
      }
      if (/SwiftSearcher/.test(id)) {
        local.history ??= []
        input('输入关键词搜索', 'term')
        action('搜索', mutate(() => {
          const term = page.term.trim()
          if (term) local.history = [term, ...local.history.filter(entry => entry !== term)].slice(0, 12)
        }))
        action(ark ? '清空历史' : '清除搜索历史', mutate(() => { local.history = [] }))
        if (!local.history.length) note(ark ? '暂无记录' : '暂无搜索历史')
        local.history.forEach(item => line(content, item, '↗', mutate(() => { page.term = item })))
        return
      }
      if (/PostDraft|UITextView|SwiftComment/.test(id)) {
        const draft = id.includes('PostDraft')
        const comment = id.includes('Comment')
        const area = input(draft ? '分享此刻的想法' : comment ? '写评论' : '输入文本', 'text', local.draft || '', 'multiline')
        area.maxLength = 140
        const count = note(page.text.length + ' / 140')
        area.addEventListener('input', () => { count.textContent = page.text.length + ' / 140' })
        if (draft) action('保存草稿', () => { local.draft = page.text; toast(t('保存草稿')) })
        if (draft || comment) action(comment ? '发送评论' : '发布', mutate(() => {
          if (page.text.trim()) (page.sent ??= []).unshift(page.text)
          page.text = local.draft = ''
        }), content, true)
        action(draft && android ? '清空草稿' : '清空输入', mutate(() => { page.text = local.draft = '' }))
        page.sent?.forEach(item => div(content, 'copy', item))
        return
      }
      if (id === 'JobsAppDoorDemoVC') {
        // 仿照宿主，演示账户和密码只在当前页面存活，退出路由即丢弃。
        page.accounts ??= new Map(android ? [['Jobs', '123456']] : [])
        page.saved ??= new Map()
        if (android) {
          note('演示账号 Jobs，密码 123456')
          const tabs = div(content, 'line')
          for (const variant of [1, 2]) action('JobsAppDoor ' + variant, mutate(() => { page.variant = variant }), tabs, variant === (page.variant || 1))
        }
        if (page.success) {
          note(t('已登录') + ' · ' + page.username)
          action('退出登录', mutate(() => { page.success = false; page.pass = ''; page.username = '' }))
          return
        }
        const auth = div(content, page.variant === 2 ? 'framed' : 'auth')
        output(t(page.mode || '登录'))
        content.append(auth)
        const account = input('用户名', 'username', '', 'text', auth)
        const candidates = div(auth, 'suggestions')
        const password = input('密码', 'pass', '', page.show ? 'text' : 'password', auth)
        if (page.mode) input('确认密码', 'confirm', '', page.show ? 'text' : 'password', auth)
        else {
          account.addEventListener('input', () => {
            candidates.replaceChildren()
            for (const [name, value] of page.saved) {
              if (!page.username || !normalize(name).includes(normalize(page.username))) continue
              action(name, () => {
                page.username = account.value = name
                page.pass = password.value = value
                candidates.replaceChildren()
              }, candidates)
            }
          })
          const checkbox = line(auth, t('记住密码'), page.remember ? '✓' : '', mutate(() => {
            page.remember = !page.remember
            if (!page.remember) page.saved.delete(page.username.trim())
          }))
          checkbox.setAttribute('aria-pressed', String(!!page.remember))
        }
        action(page.show ? '隐藏密码' : '显示密码', toggle('show'), auth)
        function mode(value) {
          page.mode = value
          page.show = false
          page.pass = page.confirm = ''
          refresh()
        }
        const registering = page.mode === '新用户注册'
        action(registering ? '注册' : page.mode ? '重置密码' : '登录', () => {
          const username = page.username.trim()
          const secret = page.pass.normalize()
          if (!username) return toast(t('请输入有效的用户名'))
          const size = Array.from(secret).length
          if (!size || ((page.mode || ark) && (size < (project.includes('Kotlin') ? 6 : 4) || size > 128))) return toast(t('请输入有效的密码'))
          if (page.mode && secret !== page.confirm.normalize()) return toast(t('两次输入内容不一致'))
          if (registering && page.accounts.has(username)) return toast(t('用户名已经被注册'))
          if (!registering && !page.accounts.has(username)) return toast(t(ark ? '不存在此用户名' : '用户名不存在'))
          if (page.mode) {
            page.accounts.set(username, secret)
            page.saved.delete(username)
            mode('')
            return
          }
          if (page.accounts.get(username) !== secret) return toast(t('密码错误'))
          page.saved.set(username, page.remember ? secret : '')
          page.success = true
          page.pass = ''
          refresh()
        }, auth, true)
        for (const entry of page.mode ? ['返回登录'] : ['新用户注册','找回密码']) {
          action(entry, () => mode(entry === '返回登录' ? '' : entry), auth)
        }
        return
      }
      if (/UITextField|KeyboardDemo/.test(id)) {
        const keyboard = id.includes('Keyboard')
        const user = input(keyboard ? '输入文本' : '用户名', 'username')
        const password = input(keyboard ? '数字键盘' : '密码', 'pass', '', keyboard ? 'number' : page.show ? 'text' : 'password')
        const status = note('')
        const show = () => { status.textContent = ark ? format('已输入 %@ 个字符', page.username.length) : page.username || page.pass ? page.username + '  ·  ' + '•'.repeat(Math.min(20, page.pass.length)) : t('尚未输入') }
        user.addEventListener('input', show)
        password.addEventListener('input', show)
        show()
        if (!keyboard) action(page.show ? '隐藏密码' : '显示密码', toggle('show'))
        action('清空输入', mutate(() => { page.username = page.pass = '' }))
        action(ark ? '收起键盘' : '确认输入', () => ark ? document.activeElement?.blur() : dialog(status.textContent))
        return
      }

      if (id === 'JobsAvatarHistoryDemoVC') {
        const images = android ? ['first.png','second.png','logo.png'] : ['logo.png','splash.jpg']
        if (page.reverse) images.reverse()
        if (page.video) images.push('animation.gif')
        page.index = (page.index || 0) % images.length
        const preview = picture(content, 'Phone/' + images[page.index], 'avatar')
        const status = note('')
        const change = delta => {
          page.index = (page.index + delta + images.length) % images.length
          preview.src = 'Phone/' + images[page.index]
          status.textContent = (page.index + 1) + ' / ' + images.length
        }
        change(0)
        const controls = div(content, 'line')
        action('‹', () => change(-1), controls)
        action('›', () => change(1), controls)
        action(ark ? '本地 GIF' : page.video ? '移除视频' : '加入视频', toggle('video'))
        action(ark ? '⇆' : '替换图片顺序', toggle('reverse'))
        action(page.auto ? '暂停' : ark ? '开始' : '自动翻页', toggle('auto'))
        if (page.auto) tick(() => change(1), 2200)
        return
      }
      if (/Label|TextDemoVC|MarkdownDocuments|CoreText/.test(id) && id !== 'AnimationEffectLabelDemoVC') {
        const rotation = id.includes('Rotation')
        const rich = id.includes('Rich')
        const bullet = id.includes('Bullet')
        if (ark && id.includes('Interactive')) {
          hold(action('轻点或长按此标签', () => toast(t('已轻点')), content, page.emphasis), toggle('emphasis'))
          return
        }
        const start = bullet && android ? ['先打开演示目录','选择要体验的控件','返回继续浏览'].map(text => '• ' + t(text)).join('\n')
          : bullet ? '• ' + t('第一行文字及左侧项目符号') + '\n• ' + t('第二行示例。内容换行后，仍在同一文本段落内。')
          : rich ? '<b>Jobs Demo</b> · <i>Android</i>' : id.includes('Markdown') ? '# Jobs Demo\n**Swift UIKit** · Android\n- Jobs' : 'Jobs'
        const area = input('输入文本', 'text', start, rotation ? 'text' : 'multiline')
        const preview = div(content, 'copy')
        const apply = () => {
          preview.replaceChildren()
          for (const part of page.text.split(/(<b>.*?<\/b>|<i>.*?<\/i>|\*\*.*?\*\*|^# .+$)/gm)) {
            if (/^<b>|^<i>/.test(part)) node(preview, part[1], '', part.slice(3, -4))
            else if (part.startsWith('**')) node(preview, 'b', '', part.slice(2, -2))
            else if (part.startsWith('# ')) div(preview, 'name', part.slice(2))
            else preview.append(part)
          }
        }
        apply()
        if (rotation) {
          area.addEventListener('input', apply)
          const controls = div(content, 'line')
          preview.style.textAlign = 'center'
          preview.style.marginBlock = '80px'
          const set = angle => { preview.style.transform = 'rotate(' + angle + 'deg)' }
          set(ark ? -90 : 0)
          for (const angle of [0,90,180,270]) action(angle + '°', () => set(angle), controls)
        } else {
          action(ark ? '确定' : '更新预览', apply)
          const controls = div(content, 'line')
          action(ark ? 'B' : '粗体', () => { preview.style.fontWeight = '700' }, controls)
          action(ark ? 'I' : '斜体', () => { preview.style.fontStyle = 'italic' }, controls)
          action(ark ? '重置' : '正常', () => { preview.removeAttribute('style') }, controls)
          if (id.includes('Scrolling') || id.includes('Marquee')) action('开始滚动', () => preview.classList.toggle('jp-moving'))
        }
        return
      }
      if (/MultiSession|Sandbox/.test(id)) {
        const sandbox = id.includes('Sandbox')
        page.active ??= 'A'
        const name = page.active
        const other = name === 'A' ? 'B' : 'A'
        const key = sandbox ? 'module-' + name.toLowerCase() : name
        page.drafts ??= {}
        const data = sandbox ? local : page.drafts
        const count = name + 'Count'
        local[count] ??= 0
        const controls = div(content, 'line')
        if (sandbox) action('切换到 module-' + other.toLowerCase(), mutate(() => { page.active = other }), controls)
        else {
          for (const account of ['A','B']) action(format('切换到账户 %s', account), mutate(() => { page.active = account }), controls, name === account)
          output(name + ' · ' + local[count])
          const change = div(content, 'line')
          action('−1', mutate(() => local[count]--), change)
          action('+1', mutate(() => local[count]++), change)
        }
        input(sandbox ? '模块草稿' : '会话草稿', 'draft' + key)
        action(sandbox ? '写入当前模块草稿' : '会话草稿', () => { data[key] = page['draft' + key]; toast(key + ' ✓') })
        action(sandbox ? '重新读取当前模块' : '读取', () => dialog(key + ' · ' + (data[key] || t('未写入'))))
        if (sandbox) action('清空当前模块草稿', mutate(() => { data[key] = page['draft' + key] = '' }))
        return
      }
      if (id === 'JobsMPaaSDemoVC') {
        note('mPaaS · ' + t('本地模拟'))
        action(page.signed ? '退出教学账号' : '登录教学账号', toggle('signed'))
        action('读取注册目录与本地包', () => dialog('jobs.learning.microapp'))
        action('打开已注册微应用', () => page.signed ? open('JobsMicroApplicationDemoVC') : toast(t('已拒绝打开：请先登录教学账号。')))
        action('测试拒绝：未注册 appId', () => toast(t(page.signed ? '已拒绝打开：appId 未注册。' : '已拒绝打开：请先登录教学账号。')))
        return
      }
      if (id === 'JobsPWADemoVC') {
        note('WebView · Service Worker · ' + t('本地模拟'))
        const state = () => t(local.installed && !page.off ? '资源提供器已恢复' : '资源提供器已停用')
        action('安装离线资源', mutate(() => { local.installed = true; page.off = false }))
        action('查看离线状态', () => dialog(state()))
        action('停用 / 恢复资源提供器', toggle('off'))
        action('重载离线资源', refresh)
        action('清空此示例缓存', mutate(() => { local.installed = false }))
        note(state())
        return
      }
      if (/AppJump|JobsOpen/.test(id)) {
        input('HTTPS 网址', 'url', 'https://developer.android.com/', 'url')
        action('在浏览器打开', () => {
          try {
            const url = new URL(page.url)
            if (url.protocol !== 'https:' || url.username || url.password) throw new Error()
            dialog('HTTPS · ' + url.host)
          } catch { toast(t('HTTPS 网址') + ' ×') }
        })
        if (id.includes('Jump')) action('打开 Android 设置', () => open('@settings'))
        note('本地模拟')
        return
      }
      if (id === 'BaseWebViewDemoVC') {
        note('已加载本地页面')
        input('正文', 'body', 'Jobs Android WebView', 'multiline')
        action('渲染本地页面', () => { preview.textContent = page.body })
        const preview = div(content, 'copy', page.body)
        return
      }
      if (id === 'JobsDeviceGuardDemoVC') {
        note('Android · ' + t('本地模拟'))
        action('读取设备信息', () => dialog(project + ' · Web\n' + root.clientWidth + ' × ' + root.clientHeight))
        return
      }
      if (id === 'JobsScreenshotProtectionDemoVC') {
        action('切换截图保护', toggle('protected'))
        note(page.protected ? '截图保护开启' : '截图保护关闭')
        note('本地模拟')
        return
      }
      if (id === 'JobsLandscapeSwitchDemoVC') {
        const panel = picture(content, 'Phone/splash.jpg', 'avatar')
        panel.style.transform = 'rotate(' + (page.mode === '横屏' ? 90 : 0) + 'deg)'
        for (const mode of ['竖屏','横屏','跟随系统']) action(mode, mutate(() => { page.mode = mode }), content, mode === page.mode)
        return
      }
      if (id === 'JobsImageRotationDemoVC') {
        const image = picture(content, 'Phone/logo.png', 'avatar')
        const move = image.animate([{ transform: 'rotate(0deg)' }, { transform: 'rotate(360deg)' }], { duration: 2000, iterations: Infinity })
        move.pause()
        cleanups.push(() => move.cancel())
        action('开始旋转', () => move.play())
        action('暂停旋转', () => move.pause())
        action('重置', () => { move.pause(); move.currentTime = 0 })
        return
      }
      if (/AnimatedButtonNumber|AnimationEffectLabel/.test(id)) {
        const number = output(0)
        action('播放数字动画', () => { page.start = performance.now() })
        action('归零', () => { page.start = 0; number.textContent = '0' })
        tick(() => {
          if (!page.start) return
          number.textContent = Math.min(1000, Math.floor(performance.now() - page.start))
          if (number.textContent === '1000') page.start = 0
        }, 32)
        return
      }
      if (id === 'JobsMarqueeDemoVC') {
        const viewport = div(content, 'clip')
        const item = div(viewport, 'copy', page.value || 'Jobs · Android · Swift UIKit')
        input('跑马灯文字', 'value', item.textContent)
        action('开始', () => { item.textContent = page.value; item.classList.add('jp-moving') })
        action('停止', () => item.classList.remove('jp-moving'))
        return
      }
      if (id === 'LuckyWheelDemoVC') {
        const wheel = button(content, '▲', e => {
          const box = wheel.getBoundingClientRect()
          const a = Math.atan2(e.clientY - box.top - box.height / 2, e.clientX - box.left - box.width / 2)
          status.textContent = '#' + (Math.floor((a * 180 / Math.PI + 810 - turn % 360) / 60) % 6 + 1)
        }, 'wheel', t('可拖动六格轮盘'))
        let turn = 0, running = false, last
        const rotate = next => { turn = next; wheel.style.transform = 'rotate(' + turn + 'deg)' }
        const status = note('点选扇区，或转动轮盘')
        wheel.onpointerdown = event => { last = position(event); wheel.setPointerCapture(event.pointerId) }
        wheel.onpointermove = event => {
          if (!last) return
          const now = position(event)
          rotate(turn + now.x - last.x)
          last = now
        }
        wheel.onpointerup = wheel.onpointercancel = () => { last = null }
        action('转动轮盘', () => { running = true })
        action('停止', () => { running = false; status.textContent = '#' + (Math.floor((360 - turn % 360) / 60) % 6 + 1) })
        tick(() => { if (running) rotate(turn + 9) }, 32)
        return
      }
      if (id === 'RedPacketRainDemoVC') {
        let got = 0, raining = false
        const total = output('0')
        const scene = div(content, 'stage')
        action('开始红包雨', () => { raining = true })
        action('停止生成', () => { raining = false })
        tick(() => {
          if (!raining || scene.childElementCount > 10) return
          const packet = button(scene, '福', () => { total.textContent = ++got; packet.remove() }, 'packet')
          packet.style.left = Math.floor(Math.random() * 85) + '%'
          packet.animate([{ top: '-60px' }, { top: '100%' }], 2700).onfinish = () => packet.remove()
        }, 480)
        return
      }
      if (/BRPicker|LunarDemo|CalendarDemo|EditProfile/.test(id)) {
        const profile = id.includes('Profile')
        if (profile) {
          input('昵称', 'nickname', local.nickname)
          input('电子邮件', 'email', local.email, 'email')
          input('个人简介', 'bio', local.bio, 'multiline')
        }
        page.date ??= profile ? local.date || '2000-01-01' : new Date().toLocaleDateString('sv-SE')
        note(new Date(page.date + 'T12:00:00').toLocaleDateString(locale, { dateStyle: 'full' }))
        if (id.includes('Lunar')) note(new Date(page.date + 'T12:00:00').toLocaleDateString(locale, { calendar: 'chinese' }))
        action(profile ? '选择生日' : '选择年月日', () => {
          const panel = layer('dialog')
          const picker = field(panel, '选择年月日', page.date, () => {}, 'date')
          const controls = div(panel, 'line')
          action('取消', closeLayer, controls)
          action('确定', () => { if (picker.value) { page.date = picker.value; refresh() } }, controls, true)
        })
        if (profile) action('保存', () => {
          const { nickname, email, bio, date } = page
          Object.assign(local, { nickname, email, bio, date })
          toast(t('保存') + ' ✓')
        })
        return
      }
      if (id === 'PDFDemoVC') {
        page.index ??= 0
        note(page.index ? 'PDF 预览' : '点击加载本地 PDF')
        if (page.index) {
          const paper = div(content, 'paper')
          div(paper, 'name', 'Jobs Android PDF')
          div(paper, 'hint', format('第 %d 页 / %d', page.index, 2))
        }
        action('点我加载 PDF', mutate(() => { page.index = 1 }))
        const controls = div(content, 'line')
        action('上一页', mutate(() => page.index--), controls).disabled = page.index !== 2
        action('下一页', mutate(() => page.index++), controls).disabled = page.index !== 1
        return
      }
      if (id === 'SphereDemoVC') {
        const sphere = div(content, 'stage')
        const labels = groups.map(g => button(sphere, label(g), () => toast(label(g)), 'tag'))
        let angle = 0, last
        function paint() {
          labels.forEach((tag, i) => {
            const y = 1 - (i + .5) * 2 / labels.length
            const radius = Math.sqrt(1 - y * y)
            const x = Math.cos(i * 2.4 + angle) * radius
            const z = Math.sin(i * 2.4 + angle) * radius
            tag.style.left = 50 + x * 31 + '%'
            tag.style.top = 50 + y * 43 + '%'
            tag.style.transform = 'translate(-50%, -50%) scale(' + (.8 + z / 3) + ')'
            tag.style.zIndex = Math.round(100 + z * 100)
            tag.style.opacity = .7 + z * .3
          })
        }
        paint()
        sphere.onpointerdown = event => { last = position(event).x; event.target.setPointerCapture(event.pointerId) }
        sphere.onpointermove = event => {
          if (last == null) return
          const x = position(event).x
          angle += (x - last) / 90
          last = x
          paint()
        }
        sphere.onpointerup = sphere.onpointercancel = () => { last = null }
        note('拖动球面，点选标签')
        return
      }
      if (id === 'IrregularButtonDemoVC') {
        const box = div(content, 'stage')
        const value = note('点按图形或外侧空白')
        const target = button(box, t('菱形按钮'), null, 'diamond')
        box.onclick = event => { value.textContent = event.target === target ? '✓' : '×' }
        return
      }
      if (id === 'JobsDockingScrollDemoVC') {
        const box = div(content, 'stage')
        const handle = button(box, t('拖动吸附'), null, 'dock')
        const snap = y => { handle.style.top = (y > box.clientHeight / 2 ? box.clientHeight - handle.offsetHeight : 0) + 'px' }
        const relative = event => position(event).y - box.offsetTop - content.offsetTop + content.scrollTop
        handle.onpointerdown = event => handle.setPointerCapture(event.pointerId)
        handle.onpointermove = event => {
          if (handle.hasPointerCapture(event.pointerId)) handle.style.top = Math.min(box.clientHeight - handle.offsetHeight, Math.max(0, relative(event) - handle.offsetHeight / 2)) + 'px'
        }
        handle.onpointerup = event => snap(relative(event))
        action('吸附顶部', () => snap(0))
        action('吸附底部', () => snap(999))
        return
      }
      if (/ButtonDemo|ButtonBackground|ControlEvents/.test(id)) {
        const sample = action('点击示例按钮', () => { status.textContent = t('点击示例按钮') + ' · ' + ++clicks }, content, true)
        let clicks = 0
        action('切换选中状态', () => sample.setAttribute('aria-pressed', String(sample.getAttribute('aria-pressed') !== 'true')))
        action('启用 / 禁用', () => { sample.disabled = !sample.disabled; status.textContent = t(sample.disabled ? '已禁用' : '已启用') })
        if (id.includes('Background')) action('切换按钮背景', () => { sample.style.background = sample.style.background ? '' : 'var(--jp-chip)' })
        const status = note('等待按钮操作')
        return
      }
      if (id === 'JobsHandwritingDemoVC') {
        note('在下方描画，松开后可继续写下一笔。')
        const canvas = node(content, 'canvas', 'ink')
        canvas.width = 720
        canvas.height = 600
        const ctx = canvas.getContext('2d')
        ctx.lineCap = 'round'
        ctx.lineWidth = 6
        ctx.strokeStyle = getComputedStyle(root).color
        function localPoint(e) {
          const p = position(e)
          return [(p.x - canvas.offsetLeft) * 2, (p.y - canvas.offsetTop - content.offsetTop + content.scrollTop) * 2]
        }
        canvas.onpointerdown = event => {
          canvas.setPointerCapture(event.pointerId)
          ctx.beginPath()
          ctx.moveTo(...localPoint(event))
        }
        canvas.onpointermove = event => {
          if (!canvas.hasPointerCapture(event.pointerId)) return
          ctx.lineTo(...localPoint(event))
          ctx.stroke()
        }
        action('清空手写', () => ctx.clearRect(0, 0, 720, 600))
        return
      }
      if (/TableViewCellCorner|ButtonCoverCell|^Empty|SwiftRefresher/.test(id)) {
        const refreshing = id.includes('Refresher')
        page.count ??= id.startsWith('Empty') ? 0 : refreshing ? 12 : 6
        const controls = div(content, 'line')
        action(refreshing ? '刷新' : '清空全部', mutate(() => { page.count = refreshing ? 12 : 0 }), controls)
        action(refreshing ? '加载更多' : '加载示例数据', mutate(() => { page.count = refreshing ? page.count + 6 : 6 }), controls)
        if (page.count === 0) {
          note('暂无数据')
          action('重新加载', mutate(() => { page.count = 6 }))
        }
        const parent = id.toLowerCase().includes('collection') ? div(content, 'grid') : content
        for (let i = 1; i <= page.count; i++) {
          const text = t(refreshing ? '卡片' : '示例条目') + ' ' + i
          action(text, () => dialog(text), parent)
        }
        return
      }
      if (id === 'JobsContactIndexDemoVC') {
        const names = ['Alice Lin','Amelia Zheng','Beatrice Lou','Benjamin Wu','Caroline Zhao','Dylan','Eric','Fiona','Grace','Helen','Iris','Jobs','Kelly','Lily','Mike','Nora','Owen','Peter','Quinn','Rose','Sam','Tom','Uma','Violet','Will','Xavier','Yuki','Zoe']
        const index = div(screen, 'alphabet')
        let letter
        for (const name of names) {
          if (name[0] !== letter) {
            letter = name[0]
            const anchor = div(content, 'hint', letter)
            button(index, letter, () => { content.scrollTop = anchor.offsetTop }, 'letter')
          }
          line(content, name, '›', () => dialog(name))
        }
        return
      }
      if (id === 'JobsNavigationDemoVC') {
        note('导航样式可随内容变化')
        action('切换导航预览', () => screen.classList.toggle('jp-contrast'))
        action('进入文本输入示例', () => open('UITextFieldDemoVC'))
        return
      }
      if (id === 'PhotoAlbumDemoVC') {
        action('从相册选择图片', () => {
          const panel = layer('dialog')
          for (const file of ['first.png','second.png']) {
            const sample = button(panel, '', mutate(() => { page.photo = file }), 'asset', t('已选图片'))
            picture(sample, 'Phone/' + file, 'art')
          }
        })
        if (page.photo) picture(content, 'Phone/' + page.photo, 'avatar')
        else note('尚未选择图片')
        return
      }
      if (id === 'JobsSwiftGraphicCaptchaDemoVC') {
        page.code ??= Array.from({ length: 5 }, () => 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'[Math.floor(Math.random() * 32)]).join('')
        output(page.code)
        input('输入验证码', 'input')
        action('更换验证码', mutate(() => { page.input = ''; page.code = null }))
        action('校验', () => toast(t(page.input.toUpperCase() === page.code ? '校验通过' : '验证码不匹配')))
        return
      }
      if (id === 'QRCodeDemoVC') {
        for (const [i, data] of ['https://jobs.dev/hello','https://www.google.com','JOBS-2025-10-18'].entries()) {
          const code = button(content, '', () => { session.clipboard = data; toast(t('复制') + ' · ' + data) }, 'code', t('复制') + ' ' + data)
          const sample = picture(code, window.JobsMobileCatalog.barcodes, 'barcode')
          sample.style.top = -[126,351,577][i] + 'px'
          if (i === 2) code.style.height = '82px'
          note([data,'带中心标记的二维码','Code128 条形码'][i])
        }
        return
      }
      if (id === 'CNIDDemoVC') {
        note('只在当前设备执行居民身份证格式和末位校验。')
        input('18 位身份证号码', 'number').maxLength = 18
        action('校验', () => {
          const text = page.number.trim().toUpperCase()
          if (!/^[1-9]\d{16}[\dX]$/.test(text)) return toast(t('格式无效'))
          const date = text.slice(6, 10) + '-' + text.slice(10, 12) + '-' + text.slice(12, 14)
          if (!Number.isFinite(Date.parse(date)) || new Date(date).toISOString().slice(0, 10) !== date) return toast(t('出生日期无效'))
          const sum = [7,9,10,5,8,4,2,1,6,3,7,9,10,5,8,4,2].reduce((acc, value, i) => acc + Number(text[i]) * value, 0)
          toast(t('10X98765432'[sum % 11] === text[17] ? '校验通过' : '校验位不匹配'))
        })
        return
      }
      if (/HomeLinkage|CashbackRoot/.test(id)) {
        const linkage = id.endsWith('.linkageMenu')
        const names = linkage ? ['日常','新人','电子','体育','棋牌'].map(key => t(key) + '.1') : ['活动','任务','VIP','利息宝','返水']
        page.tab ??= names[0]
        const tabs = div(content, 'line')
        for (const name of names) action(name, mutate(() => { page.tab = name }), tabs, page.tab === name)
        output(t(page.tab))
        return
      }
      if (id === 'JobsStringCompressionDemoVC') {
        note('JobsZlib1 · UTF-8 / DEFLATE / Base64')
        const plain = input('待压缩字符串', 'source', '这是一个需要压缩的字符串', 'multiline')
        action('开始压缩', async () => {
          const stream = new Blob([plain.value]).stream().pipeThrough(new CompressionStream('deflate'))
          let raw = ''
          for (const value of new Uint8Array(await new Response(stream).arrayBuffer())) raw += String.fromCharCode(value)
          archive.value = page.archive = btoa(raw)
        })
        const archive = input('Base64 归档', 'archive', '', 'multiline')
        action('开始解压', async () => {
          try {
            const bytes = Uint8Array.from(atob(archive.value), c => c.charCodeAt(0))
            const reader = new Blob([bytes]).stream().pipeThrough(new DecompressionStream('deflate')).getReader()
            const chunks = []
            let size = 0
            for (;;) {
              const { done, value } = await reader.read()
              if (done) break
              if ((size += value.length) > 1024 * 1024) { await reader.cancel(); throw new Error() }
              chunks.push(value)
            }
            plain.value = page.source = await new Blob(chunks).text()
          } catch { toast('Base64 / DEFLATE ×') }
        })
        return
      }
      if (/ViewPush|SideDrawer|SafetyPush|SafetyPresent/.test(id)) {
        if (id.includes('Drawer')) action('打开侧滑菜单', drawer)
        else if (id.includes('Present')) action('安全弹窗', () => dialog(t('导航演示')))
        else {
          action('从右侧推入预览', () => { const panel = layer('drawer'); panel.style.inset = '0 0 0 auto'; action('返回', closeLayer, panel) })
          action('从底部推入预览', () => action('返回', closeLayer, layer('sheet')))
          action('进入按钮示例', () => open('JobsButtonDemoVC'))
        }
        note('导航演示')
        return
      }
      if (id === 'SnowflakeDemoVC') {
        const status = output('0')
        let cursor = 0, running = false
        action('生成 1,000,000 个 ID', () => { cursor = 0; running = true })
        action('停止生成', () => { running = false })
        const sample = note('')
        tick(() => {
          if (!running) return
          const time = BigInt(Date.now()) << 22n
          for (let i = 0; i < 4000 && cursor < 1000000; i++) {
            const serial = time | BigInt(i)
            if (!i) sample.textContent = String(serial)
            cursor++
          }
          status.textContent = cursor.toLocaleString(locale)
          if (cursor >= 1000000) running = false
        }, 25)
      }
    }
  }
  window.JobsPhone = { routes, mount }
})()
