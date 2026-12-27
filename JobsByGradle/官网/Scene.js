;(() => {
  'use strict'
  const stage = document.querySelector('.stage')
  let canvas = stage.querySelector('canvas')
  const name = document.documentElement.dataset.page
  const feature = name.replace(/^Jobs(?:Java|Kotlin)/, '')
  const groups = JSON.parse(stage.dataset.segments || '[]')
  const actions = [...document.querySelectorAll('.actions button')]
  const output = document.querySelector('.interactive output')
  const surface = document.createElement('canvas')
  surface.width = 900
  surface.height = 550
  const c = surface.getContext('2d')
  const accent = '#08766f',
    ink = '#123547',
    light = '#dff4ef',
    white = '#fff',
    blue = '#3874be'
  const tau = Math.PI * 2
  const round = (x, y, w, h, r, fill) => {
    c.fillStyle = fill
    c.beginPath()
    c.roundRect(x, y, w, h, r)
    c.fill()
  }
  const label = (value, x, y, size = 27, color = ink, weight = 600, align = 'left') => {
    c.font = weight + ' ' + size + 'px system-ui,sans-serif'
    c.textBaseline = 'middle'
    c.textAlign = align
    c.fillStyle = color
    const text = window.jobsTranslate?.(value) ?? value
    c.fillText(text, x, y, groups.length ? 215 : 660)
  }
  const dot = (x, y, r, color) => {
    c.fillStyle = color
    c.beginPath()
    c.arc(x, y, r, 0, tau)
    c.fill()
  }
  const pictures = [
    '#4579ad',
    '#d69349',
    '#60a797',
    '#995694',
    '#3a737d',
    '#608949',
    '#de6b59',
    '#6452b1',
    '#197e82',
  ]
  function landscape(x, y, w, h, i) {
    c.save()
    round(x, y, w, h, 16, pictures[i % 9])
    c.clip()
    dot(x + w * 0.72, y + h * 0.33, h * 0.15, '#fff3c5')
    for (let j = 0; j < 2; j++) {
      c.beginPath()
      c.moveTo(x - w * 0.4, y + h * 1.2)
      c.lineTo(x + w * (0.24 + j * 0.56), y + h * (0.17 + j * 0.33))
      c.lineTo(x + w * (1 + j * 0.8), y + h * 1.3)
      c.fillStyle = j ? '#122b4566' : '#e4fffa9c'
      c.fill()
    }
    c.restore()
  }
  let index = 0,
    selected = '',
    timer = null,
    active = false,
    remaining = 7000,
    endTime = 0
  let page = 1,
    clip = '',
    sent = 0,
    waiting = 0,
    rows = 3,
    order = [0, 1, 2, 3, 4, 5],
    count = 0
  let hint = '',
    visible = true
  const codes = []
  function change(i) {
    index = i
    count++
    if (feature === 'Timer') {
      if (active) remaining = Math.max(0, endTime - performance.now())
      active = i === 0
      if (i === 2 || (active && !remaining)) remaining = 7000
      endTime = performance.now() + remaining
    }
    if (feature === 'PDF') page = Math.max(1, Math.min(2, page + (i === 0 ? -1 : i === 1 ? 1 : 0)))
    if (feature === 'MediaGrid') {
      if (i === 0 && order.length < 9) order.push(order.length)
      if (i === 1 && order.length > 1) [order[0], order[1]] = [order[1], order[0]]
      if (i === 2 && order.length) order.pop()
    }
    if (feature === 'MobileDB') {
      if (i === 0) waiting++
      if (i === 2) {
        sent += waiting
        waiting = 0
      }
    }
    if (feature === 'Refresh') rows = i === 0 ? 3 : i === 1 ? Math.min(9, rows + 3) : rows
    if (feature === 'Clipboard' && i !== 1) clip = i === 0 ? 'Jobs Android' : ''
    actions.forEach((b, n) => {
      b.classList.toggle('active', i === n)
      b.setAttribute('aria-pressed', String(i === n))
    })
    paint()
  }
  // 角度从十二点方向顺时针计算。扇区、数字和图例共用整份组件清单。
  const total = groups.reduce((sum, group) => sum + group.count, 0)
  const legend = [...document.querySelectorAll('.legend [data-filter]')]
  let boundary = 0
  const sectors = groups.map((group) => {
    const start = boundary
    const share = group.count / total
    const end = start + tau * share
    boundary = end
    const mid = (start + end) / 2
    const value = document.createElement('span')
    value.className = 'sector-value'
    value.setAttribute('aria-hidden', 'true')
    value.translate = false
    const number = document.createElement('b')
    number.textContent = group.count
    const percent = document.createElement('span')
    value.append(number, percent)
    canvas.parentElement.append(value)
    const button = legend.find((item) => item.dataset.filter === group.name)
    return { group, start, end, share, x: Math.sin(mid), y: Math.cos(mid), value, percent, button }
  })
  function formatShares() {
    const format = new Intl.NumberFormat(document.documentElement.lang, {
      style: 'percent',
      minimumFractionDigits: 1,
      maximumFractionDigits: 1,
    })
    for (const { share, percent, button } of sectors) {
      percent.textContent = format.format(share)
      button?.setAttribute('aria-description', percent.textContent)
    }
  }
  if (sectors.length) {
    formatShares()
    addEventListener('jobs-site-language', formatShares)
  }
  function placeValue(value, x, y) {
    value.style.left = x * 100 + '%'
    value.style.top = y * 100 + '%'
  }
  const flatRing = { x: 450, y: 270, radius: 202, width: 106 }
  function drawCatalog() {
    c.clearRect(0, 0, 900, 550)
    const target = groups.find((g) => g.name === selected)
    if (!renderer) {
      const { x, y, radius, width } = flatRing
      c.save()
      c.lineWidth = width
      c.globalAlpha = 0.72
      for (const sector of sectors) {
        c.strokeStyle = sector.group.color
        c.beginPath()
        c.arc(x, y, radius, sector.start - Math.PI / 2 + 0.018, sector.end - Math.PI / 2 - 0.018)
        c.stroke()
        placeValue(sector.value, (x + radius * sector.x) / surface.width, (y - radius * sector.y) / surface.height)
      }
      c.restore()
    }
    label(target?.count || total, 450, 245, 94, ink, 780, 'center')
    label(selected || '原生组件', 450, 324, 29, accent, 650, 'center')
  }
  function drawScreen() {
    const i = index
    c.clearRect(0, 0, 900, 550)
    round(0, 0, 900, 550, 30, '#f7fcfe')
    round(0, 0, 900, 84, 0, ink)
    label(name, 42, 43, 32, white, 750)
    dot(800, 42, 8, '#75dfca')
    dot(830, 42, 8, '#f2bb70')
    dot(860, 42, 8, '#a1bff5')
    switch (feature) {
      case 'UI': {
        const [bg, fg, button] = [
          [white, ink, accent],
          [ink, white, '#136fa4'],
          ['#000', white, '#000'],
        ][i]
        round(90, 125, 720, 375, 24, bg)
        label('通知偏好', 137, 192, 42, fg)
        label('接收新消息提醒', 137, 277, 31, fg)
        round(633, 247, 122, 60, 30, '#34bea8')
        dot(724, 277, 23, white)
        round(134, 365, 622, 82, 16, button)
        label('保存', 445, 405, 32, white, 700, 'center')
        hint = ['白色表面 · 青色强调', '深色表面 · 浅色文字', '黑色表面 · 白色文字'][i]
        break
      }
      case 'Auth': {
        const mode = ['登录', '新用户注册', '找回密码'][i]
        label(mode, 148, 144, 37)
        const fields = ['用户名     Jobs', '密码         ••••••••', '确认密码  ••••••••']
        fields.slice(0, i === 0 ? 2 : 3).forEach((t, n) => {
          round(144, 188 + n * 75, 612, 63, 14, '#e4eff5')
          label(t, 172, 219 + n * 75, 25)
        })
        if (!i) label('□ 记住密码', 150, 378, 25, accent)
        round(144, 435, 612, 70, 16, accent)
        label(mode, 450, 470, 30, white, 700, 'center')
        hint = ['登录模式 · 可记住密码', '注册模式 · 两次输入密码', '找回模式 · 显示确认字段'][i]
        break
      }
      case 'Avatar': {
        const small = i === 2 || !count
        landscape(170, small ? 212 : 116, 560, small ? 198 : 370, i)
        if (i === 1) {
          dot(450, 302, 63, '#11364dd0')
          label('▶', 456, 305, 52, white, 650, 'center')
        }
        label(i === 1 ? '视频 · 静音' : '照片', 200, small ? 252 : 160, 28, white)
        label('●  ○  ○', 450, 512, 23, accent, 600, 'center')
        hint = small ? '已收起 · 停止播放' : i === 1 ? '视频已选 · 暂停轮播' : '已展开 · 照片预览'
        break
      }
      case 'Refresh': {
        label(
          i === 2 ? '加载失败，保留当前数据' : i === 1 ? '已加载更多' : '下拉刷新',
          102,
          138,
          33,
          i === 2 ? '#a43a24' : accent,
        )
        for (let n = 0; n < rows; n++) {
          const x = 100 + (n % 3) * 244,
            y = 190 + Math.floor(n / 3) * 104
          round(x, y, 219, 84, 16, light)
          dot(x + 38, y + 42, 12, pictures[n])
          label('项目 ' + (n + 1), x + 70, y + 42)
        }
        hint = (i === 2 ? '加载失败 · ' : '刷新结束 · ') + rows + ' 项'
        break
      }
      case 'PhotoSource': {
        landscape(45, 108, 810, 414, 1)
        if (!count) {
          round(155, 203, 590, 190, 21, white)
          for (const [n, v] of ['相册', '照相'].entries()) label(v, 450, 249 + n * 93, 32, ink, 650, 'center')
          round(155, 409, 590, 76, 18, '#bc304d')
          label('取消', 450, 447, 30, white, 650, 'center')
        } else {
          round(211, 265, 478, 94, 15, ink)
          label(['已选择相册', '已选择相机', '已取消'][i], 450, 312, 34, white, 640, 'center')
        }
        hint = count
          ? ['已关闭 · onAlbum()', '已关闭 · onCamera()', '已关闭 · 未触发回调'][i]
          : '选择来源查看回调'
        break
      }
      case 'Messages': {
        const data = ['物流更新', '订单已发货', '欢迎使用']
        if (count && i === 0) data.unshift(data.splice(1, 1)[0])
        data.forEach((value, n) => {
          const slide = n === 1 && i === 1
          round(67, 118 + n * 136, 766, 111, 18, '#e9f1f4')
          const x = slide ? 32 : 112
          dot(x + 24, 174 + n * 136, 25, pictures[n])
          label(value, x + 82, 174 + n * 136, 32)
          if (slide) {
            round(636, 254, 197, 111, 12, '#b92b46')
            label('删除', 734, 311, 32, white, 700, 'center')
          }
        })
        if (count && i === 0) label('置顶', 677, 173, 27, accent)
        hint = count ? ['订单移至首行', '左滑显示删除按钮', '恢复原始列表'][i] : '三条消息 · 暂无置顶'
        break
      }
      case 'MediaGrid': {
        order.forEach((n, t) => landscape(179 + (t % 3) * 184, 104 + Math.floor(t / 3) * 143, 172, 132, n))
        if (order.length < 9)
          label(
            '＋',
            265 + (order.length % 3) * 184,
            170 + Math.floor(order.length / 3) * 143,
            68,
            accent,
            450,
            'center',
          )
        hint = order.length + ' / 9 · ' + (order.length === 9 ? '已到上限' : '添加格位于末尾')
        break
      }
      case 'MobileDB': {
        for (const [n, t] of ['待发送', '已确认'].entries()) {
          round(87 + n * 384, 127, 344, 292, 24, n ? '#d4f4eb' : '#ffeacb')
          label(n ? sent : waiting, 259 + n * 384, 236, 94, n ? accent : '#994e07', 780, 'center')
          label(t, 259 + n * 384, 345, 31, ink, 600, 'center')
        }
        label('A   /   SQLite', 450, 475, 33, ink, 660, 'center')
        hint = !count
          ? '空队列 · 模拟账号 A'
          : ['新消息已排队', '重开后待发数保持不变', '重复回执不会增加已确认数'][i]
        break
      }
      case 'Barcode': {
        const code = codes[i],
          qr = i !== 2
        c.imageSmoothingEnabled = false
        if (code?.naturalWidth) c.drawImage(code, qr ? 270 : 60, qr ? 108 : 186, qr ? 360 : 780, qr ? 360 : 246)
        if (i === 1) {
          dot(450, 288, 32, white)
          dot(450, 288, 26, blue)
          label('J', 450, 286, 38, white, 650, 'center')
        }
        hint = qr ? 'https://jobs.dev/hello' : 'JOBS-2025-10-18'
        label(hint, 450, 498, 29, ink, 600, 'center')
        break
      }
      case 'Timer': {
        if (active) remaining = Math.max(0, endTime - performance.now())
        if (!remaining) active = false
        dot(450, 308, 191, light)
        dot(450, 308, 160, white)
        c.strokeStyle = accent
        c.lineWidth = 30
        c.beginPath()
        c.arc(450, 308, 175, -Math.PI / 2, (tau * remaining) / 7000 - Math.PI / 2)
        c.stroke()
        label((remaining / 1000).toFixed(1) + ' s', 450, 308, 72, ink, 750, 'center')
        hint = active
          ? '倒计时运行中'
          : !remaining
            ? '倒计时结束'
            : remaining === 7000
              ? '已就绪 · 7 秒'
              : '计时暂停'
        break
      }
      case 'Networking': {
        for (let n = 0; n < 2; n++) {
          round(52 + n * 555, 184, 238, 222, 26, n ? ink : accent)
          label(n ? '服务端' : '客户端', 171 + n * 555, 295, 37, white, 700, 'center')
        }
        label('GET →', 450, 232, 36, ink, 650, 'center')
        label(['← 200', '← 4136 B', '×'][i], 450, 361, 37, i ? '#b13c2d' : accent, 700, 'center')
        hint = ['200 OK · 本地响应', '超过 4096 B · 拒绝结果', '取消任务 · 停止读取'][i]
        break
      }
      case 'Clipboard': {
        for (const [n, v] of ['输入', '模拟剪贴板', '读取结果'].entries()) {
          const y = 127 + n * 132
          round(66, y, 768, 105, 18, n === 1 ? light : '#e4edf2')
          label(v, 100, y + 53, 29, accent)
          label(
            n === 0 ? 'Jobs Android' : n === 1 ? clip || '空' : i === 1 ? clip || '空' : '—',
            445,
            y + 53,
            32,
          )
        }
        hint = ['仅在本页暂存', '读取结果 · ' + (clip || '空'), '已清空页面样例'][i]
        if (!count) hint = '未写入 · 系统剪贴板保持不变'
        break
      }
      case 'PDF': {
        const z = i === 2 ? 1.3 : 1
        c.save()
        c.translate(450, 320)
        c.scale(z, z)
        round(-185, -190, 375, 392, 8, '#c2d3df')
        round(-193, -197, 375, 392, 8, white)
        label('Jobs Android PDF', -153, -133, 30)
        label('Page ' + page + ' of 2', -153, -70, 24)
        round(-153, -19, 285, 11, 3, blue)
        c.restore()
        hint = '第 ' + page + ' 页 / 2 · ' + Math.round(z * 100) + '%'
        break
      }
    }
    output.textContent = hint
  }

  let renderer,
    scene,
    camera,
    body,
    texture,
    tiles = [],
    plane
  let lastX = 0,
    lastY = 0
  const T = window.THREE
  let projected
  function render() {
    if (!renderer) {
      canvas.width = 900
      canvas.height = 550
      canvas.getContext('2d')?.drawImage(surface, 0, 0)
      return
    }
    texture.needsUpdate = true
    renderer.render(scene, camera)
    // 用顶面中点的屏幕投影定位，圆盘倾斜或扇区升起时文字保持正立。
    for (const tile of tiles) {
      const { center, sector } = tile.userData
      projected.copy(center).applyMatrix4(tile.matrixWorld).project(camera)
      placeValue(sector.value, (1 + projected.x) / 2, (1 - projected.y) / 2)
    }
  }
  function paint() {
    clearTimeout(timer)
    if (groups.length) drawCatalog()
    else drawScreen()
    render()
    if (visible && active && !document.hidden) timer = setTimeout(paint, 100)
  }
  function fallback() {
    if (canvas.parentElement) {
      const replacement = canvas.cloneNode(false)
      canvas.replaceWith(replacement)
      canvas = replacement
    }
    renderer = null
    tiles.length = 0
    stage.dataset.renderer = '2d'
    if (sectors.length) {
      canvas.onclick = (event) => {
        const rect = canvas.getBoundingClientRect()
        const x = ((event.clientX - rect.left) / rect.width) * surface.width - flatRing.x
        const y = ((event.clientY - rect.top) / rect.height) * surface.height - flatRing.y
        if (Math.abs(Math.hypot(x, y) - flatRing.radius) > flatRing.width / 2) return
        const angle = (Math.atan2(x, -y) + tau) % tau
        sectors.find((s) => angle >= s.start && angle < s.end)?.button?.click()
      }
    }
    paint()
  }
  function init() {
    if (!T) return fallback()
    try {
      const context = canvas.getContext('webgl2', { antialias: true, alpha: true })
      if (!context) return fallback()
      renderer = new T.WebGLRenderer({ canvas, context, antialias: true, alpha: true })
      renderer.setSize(1250, 800, false)
      scene = new T.Scene()
      camera = new T.OrthographicCamera(-5, 5, 3.2, -3.2, 0.1, 80)
      camera.position.z = 14
      scene.add(new T.HemisphereLight(0xffffff, 0xe0f1f1, 2.2))
      const key = new T.DirectionalLight(0xffffff, 2)
      key.position.set(3, 5, 7)
      scene.add(key)
      body = new T.Group()
      scene.add(body)
      texture = new T.CanvasTexture(surface)
      texture.colorSpace = T.SRGBColorSpace
      const face = new T.MeshBasicMaterial({ map: texture, transparent: true })
      if (groups.length) {
        projected = camera.position.clone()
        const outer = 2.82
        const inner = 1.66
        const depth = 0.48
        const bevel = 0.045
        const radius = (outer + inner) / 2
        for (const sector of sectors) {
          const angle = Math.PI / 2 - sector.start
          const end = Math.PI / 2 - sector.end
          const s = new T.Shape()
          s.absarc(0, 0, outer, end + 0.022, angle - 0.022, false)
          s.absarc(0, 0, inner, angle - 0.022, end + 0.022, true)
          s.closePath()
          const geo = new T.ExtrudeGeometry(s, {
            depth,
            bevelEnabled: true,
            bevelSegments: 4,
            steps: 1,
            bevelSize: bevel,
            bevelThickness: bevel,
            curveSegments: 48,
          })
          const tile = new T.Mesh(geo, new T.MeshStandardMaterial({ color: sector.group.color, roughness: 0.37 }))
          tile.userData.sector = sector
          tile.userData.center = tile.position.clone().set(radius * sector.x, radius * sector.y, depth + bevel)
          tiles.push(tile)
          body.add(tile)
        }
        body.rotation.x = -0.38
        plane = new T.Mesh(new T.PlaneGeometry(10, 6.4), face)
        plane.position.z = 1.7
        scene.add(plane)
      } else {
        const s = new T.Shape()
        const x = 4.2,
          y = 2.65,
          r = 0.38
        s.moveTo(-x + r, -y)
        s.lineTo(x - r, -y)
        s.quadraticCurveTo(x, -y, x, -y + r)
        s.lineTo(x, y - r)
        s.quadraticCurveTo(x, y, x - r, y)
        s.lineTo(-x + r, y)
        s.quadraticCurveTo(-x, y, -x, y - r)
        s.lineTo(-x, -y + r)
        s.quadraticCurveTo(-x, -y, -x + r, -y)
        const device = new T.Mesh(
          new T.ExtrudeGeometry(s, { depth: 0.32, bevelSize: 0.055, bevelThickness: 0.06, bevelSegments: 6 }),
          new T.MeshStandardMaterial({ color: 0x1f384b, metalness: 0.23, roughness: 0.32 }),
        )
        body.add(device)
        plane = new T.Mesh(new T.PlaneGeometry(8.23, 5.06), face)
        plane.position.z = 0.39
        body.add(plane)
        body.rotation.set(-0.12, -0.14, 0.02)
      }
      stage.dataset.renderer = 'webgl'
      canvas.addEventListener('webglcontextlost', fallback, { once: true })
      canvas.onpointermove = (e) => {
        if (matchMedia('(prefers-reduced-motion: reduce)').matches || e.pointerType === 'touch') return
        const b = canvas.getBoundingClientRect()
        lastX = (e.clientX - b.left) / b.width - 0.5
        lastY = (e.clientY - b.top) / b.height - 0.5
        body.rotation.y = lastX * 0.57
        body.rotation.x = (groups.length ? -0.38 : -0.1) + lastY * 0.42
        render()
      }
      canvas.onclick = (e) => {
        if (!groups.length) {
          change(count ? (index + 1) % 3 : 0)
          return
        }
        const b = canvas.getBoundingClientRect()
        const ray = new T.Raycaster()
        ray.setFromCamera(
          new T.Vector2((2 * (e.clientX - b.left)) / b.width - 1, 1 - (2 * (e.clientY - b.top)) / b.height),
          camera,
        )
        const hit = ray.intersectObjects(tiles)[0]
        hit?.object.userData.sector.button?.click()
      }
    } catch {
      fallback()
    }
  }
  if (feature === 'Barcode') {
    for (const sample of document.querySelectorAll('img[hidden]')) {
      const image = new Image()
      codes.push(image)
      image.onload = paint
      image.src = sample.src
    }
  }
  actions.forEach((b, i) => (b.onclick = () => change(i)))
  addEventListener('category', (e) => {
    selected = e.detail
    for (const tile of tiles) tile.position.z = tile.userData.sector.group.name === selected ? 0.48 : 0
    paint()
  })
  addEventListener('jobs-site-language', paint)
  document.addEventListener('visibilitychange', paint)
  new IntersectionObserver(([e]) => {
    visible = e.isIntersecting
    paint()
  }).observe(stage)
  init()
  paint()
})()
