export function streamSseGet(url, { onMessage, onError, onComplete } = {}) {
  const controller = new AbortController()

  ;(async () => {
    try {
      const res = await fetch(url, {
        method: 'GET',
        headers: { Accept: 'text/event-stream' },
        signal: controller.signal,
      })
      if (!res.ok) throw new Error(`请求失败: ${res.status}`)

      const reader = res.body?.getReader()
      if (!reader) throw new Error('不支持流式响应')

      const decoder = new TextDecoder()
      let buffer = ''

      while (true) {
        const { done, value } = await reader.read()
        if (done) break
        buffer += decoder.decode(value, { stream: true })
        const { payloads, remainder } = parseBuffer(buffer)
        buffer = remainder
        payloads.forEach((c) => c && onMessage?.(c))
      }

      if (buffer.trim()) {
        parseBuffer(buffer + '\n\n').payloads.forEach((c) => c && onMessage?.(c))
      }
      onComplete?.()
    } catch (e) {
      if (e.name !== 'AbortError') onError?.(e)
    }
  })()

  return () => controller.abort()
}

function parseBuffer(buffer) {
  const parts = buffer.split(/\n\n/)
  const remainder = parts.pop() ?? ''
  return { payloads: parts.map(parseBlock).filter(Boolean), remainder }
}

function parseBlock(block) {
  const lines = block.split(/\r?\n/).filter((l) => l.startsWith('data:'))
  if (lines.length) return lines.map((l) => l.slice(5).replace(/^\s/, '')).join('\n')
  const t = block.trim()
  if (!t || t.startsWith(':') || t.startsWith('event:')) return null
  return t
}
