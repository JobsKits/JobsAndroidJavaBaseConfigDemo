;(() => {
  'use strict'
  const one = (selector) => document.querySelector(selector)
  const all = (selector) => [...document.querySelectorAll(selector)]
  const root = document.documentElement
  const theme = one('#theme')
  const validTheme = (value) => ['auto', 'light', 'dark'].includes(value) ? value : 'auto'
  root.dataset.theme = validTheme(root.dataset.theme)
  theme.value = root.dataset.theme
  theme.onchange = () => {
    theme.value = validTheme(theme.value)
    root.dataset.theme = theme.value
    try {
      localStorage.setItem('jobs.gradle.theme', theme.value)
    } catch {}
  }
  const aside = one('aside')
  const [up, down] = aside.children
  up.onclick = () => window.scrollTo(0, 0)
  const sections = all('section')
  const nav = all('nav a')
  const header = one('header')
  let requested = location.hash
  down.onclick = () => {
    requested = ''
    window.scrollTo(0, root.scrollHeight)
    onScroll()
  }
  function onScroll() {
    const height = root.scrollHeight - innerHeight
    aside.hidden = height <= 1
    up.disabled = scrollY <= 1
    down.disabled = scrollY >= height - 1
    const atTop = header.offsetHeight + 18
    const current = sections.filter((s) => s.getBoundingClientRect().top <= atTop).pop()
    // 靠近页尾的短分组无法上移至顶栏下方，优先高亮实际跳转目标。
    let active = current
    if (down.disabled && !aside.hidden) {
      active = sections.find((section) =>
        '#' + section.id === requested && section.getBoundingClientRect().bottom > atTop
      ) || sections.at(-1)
    } else if (requested && current && requested !== '#' + current.id) {
      requested = ''
    }
    for (const a of nav) {
      const selected = a.hash === '#' + active?.id
      a.classList.toggle('current', selected)
      if (selected) a.setAttribute('aria-current', 'location')
      else a.removeAttribute('aria-current')
    }
  }
  for (const a of nav) {
    a.addEventListener('click', () => {
      requested = a.hash
      requestAnimationFrame(onScroll)
    })
  }
  addEventListener('hashchange', () => {
    requested = location.hash
    onScroll()
  })
  addEventListener('scroll', onScroll, { passive: true })
  new ResizeObserver(onScroll).observe(document.body)
  onScroll()
  all('.copy').forEach((button) => {
    button.onclick = async () => {
      const text = button.parentElement.querySelector('code').textContent
      try {
        await navigator.clipboard.writeText(text)
        button.textContent = '已复制'
      } catch {
        button.parentElement.querySelector('details').open = true
        const range = new Range()
        range.selectNodeContents(button.parentElement.querySelector('code'))
        const selection = getSelection()
        selection.removeAllRanges()
        selection.addRange(range)
        button.textContent = '请手动复制'
      }
      setTimeout(() => (button.textContent = '复制'), 1800)
    }
  })
  if (one('.filters')) {
    const input = one('input')
    // 原有搜索词在切换语言后仍能命中同一组件。
    const cards = all('.links a')
    const search = new Map(cards.map(a => [a, a.textContent.toLowerCase()]))
    let filter = ''
    const update = () => {
      let count = 0
      const query = input.value.toLowerCase().trim()
      cards.forEach((a) => {
        const label = a.textContent.toLowerCase()
        if (!search.get(a).includes(label)) search.set(a, search.get(a) + ' ' + label)
        a.hidden =
          (filter && a.dataset.group !== filter) ||
          !search.get(a).includes(query)
        if (!a.hidden) count++
      })
      one('output').textContent = count ? count + ' 个组件' : '未找到组件'
      all('[data-filter]').forEach((b) => {
        b.classList.toggle('active', b.dataset.filter === filter)
        b.setAttribute('aria-pressed', String(b.dataset.filter === filter))
      })
      dispatchEvent(new CustomEvent('category', { detail: filter }))
    }
    all('[data-filter]').forEach(
      (b) =>
        (b.onclick = () => {
          filter = b.dataset.filter === filter ? '' : b.dataset.filter
          if (!b.dataset.filter) input.value = ''
          update()
        }),
    )
    input.oninput = update
    addEventListener('jobs-site-language', update)
    update()
  }
  function enableZoom(box) {
    const target = box.querySelector('.mermaid')
    const viewport = box.querySelector('.viewport')
    const [plus, minus, reset] = box.querySelectorAll('button')
    const points = new Map()
    let scale = 1
    let x = 0
    let y = 0
    let middleAnchor = null
    const apply = () => {
      target.style.transform = `translate(${x}px,${y}px) scale(${scale})`
      viewport.style.touchAction = scale > 1 ? 'none' : 'pan-y'
    }
    const position = (e) => {
      const rect = viewport.getBoundingClientRect()
      return { x: e.clientX - rect.left - rect.width / 2, y: e.clientY - rect.top - rect.height / 2 }
    }
    // 变换以视口中心为原点，缩放前后保持同一图中位置位于光标或双指中心。
    const zoom = (factor, from = { x: 0, y: 0 }, to = from) => {
      const next = Math.max(0.5, Math.min(6, scale * factor))
      x = to.x - (from.x - x) * (next / scale)
      y = to.y - (from.y - y) * (next / scale)
      scale = next
      apply()
    }
    const pinch = () => {
      const [a, b] = points.values()
      return {
        distance: Math.hypot(a.x - b.x, a.y - b.y),
        center: { x: (a.x + b.x) / 2, y: (a.y + b.y) / 2 },
      }
    }
    plus.onclick = () => zoom(1.25)
    minus.onclick = () => zoom(1 / 1.25)
    reset.onclick = () => {
      x = y = 0
      scale = 1
      apply()
    }
    viewport.tabIndex = 0
    viewport.setAttribute('role', 'group')
    viewport.setAttribute('aria-label', '图表。加减键缩放，方向键移动，数字 0 复位')
    viewport.onkeydown = (e) => {
      if (e.ctrlKey || e.metaKey || e.altKey) return
      if (e.key === '+' || e.key === '=') plus.click()
      else if (e.key === '-') minus.click()
      else if (e.key === '0') reset.click()
      else if (e.key === 'ArrowRight') x += 24
      else if (e.key === 'ArrowLeft') x -= 24
      else if (e.key === 'ArrowDown') y += 24
      else if (e.key === 'ArrowUp') y -= 24
      else return
      e.preventDefault()
      apply()
    }
    viewport.addEventListener(
      'wheel',
      (e) => {
        e.preventDefault()
        const unit = e.deltaMode === 1 ? 16 : e.deltaMode === 2 ? viewport.clientHeight : 1
        zoom(Math.exp((-e.deltaY * unit) / 500), position(e))
      },
      { passive: false },
    )
    viewport.onpointerdown = (e) => {
      if (e.button !== 0 && e.button !== 1) return
      const point = position(e)
      if (e.button === 1) {
        e.preventDefault()
        middleAnchor = point
      }
      viewport.setPointerCapture(e.pointerId)
      points.set(e.pointerId, point)
    }
    viewport.onpointermove = (e) => {
      const previous = points.get(e.pointerId)
      if (!previous) return
      const point = position(e)
      const before = points.size === 2 ? pinch() : null
      points.set(e.pointerId, point)
      if (before) {
        const after = pinch()
        if (before.distance && after.distance)
          zoom(after.distance / before.distance, before.center, after.center)
      } else if (middleAnchor) {
        zoom(Math.exp((previous.y - point.y) / 200), middleAnchor)
      } else if (points.size === 1) {
        x += point.x - previous.x
        y += point.y - previous.y
        apply()
      }
    }
    const release = (e) => {
      points.delete(e.pointerId)
      if (!points.size) middleAnchor = null
    }
    viewport.onpointerup = viewport.onpointercancel = viewport.onlostpointercapture = release
  }
  if (window.mermaid && one('.graph')) {
    mermaid.initialize({
      startOnLoad: false,
      theme: 'base',
      securityLevel: 'strict',
      themeVariables: {
        primaryColor: '#ddf5f3',
        primaryTextColor: '#113747',
        primaryBorderColor: '#2a837d',
        lineColor: '#527486',
        fontFamily: 'system-ui, sans-serif',
      },
    })
    // 始终从原图翻译节点名称，保留源码、缩放比例和拖动位置。
    const charts = all('.graph').map((box, index) => {
      enableZoom(box)
      const target = box.querySelector('.mermaid')
      return { target, index, source: target.textContent }
    })
    let frame, revision = 0
    function drawCharts() {
      const current = ++revision
      cancelAnimationFrame(frame)
      frame = requestAnimationFrame(async () => {
        for (const { target, index, source } of charts) {
          const diagram = source.replace(/"([^"]+)"/g, (token, label) =>
            window.jobsTranslate ? JSON.stringify(window.jobsTranslate(label)) : token,
          )
          const { svg } = await mermaid.render('diagram-' + current + '-' + index, diagram)
          if (current !== revision) return
          target.innerHTML = svg
          target.dataset.renderedLang = root.lang
        }
      })
    }
    addEventListener('jobs-site-language', drawCharts)
    drawCharts()
  }
})()
