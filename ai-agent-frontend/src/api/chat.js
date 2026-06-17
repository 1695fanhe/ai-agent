import request from '@/api/request'
import { streamSseGet } from '@/utils/sse'

/** doChatWithManus - GET /ai/manus/chat?message=&chatId= */
export function chatWithManus(message, chatId, callbacks) {
  const base = (request.defaults.baseURL || 'http://localhost:8123/api').replace(/\/$/, '')
  const url = `${base}/ai/manus/chat?${new URLSearchParams({ message, chatId })}`
  return streamSseGet(url, callbacks)
}
