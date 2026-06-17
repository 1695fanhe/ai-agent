<template>
  <ChatRoom
    title="AI 超级智能体"
    :chat-id="chatId"
    empty-hint="描述你的任务，智能体将分步执行并实时返回结果"
    placeholder="例如：帮我分析并总结某个主题..."
    :loading="loading"
    :messages="messages"
    @send="onSend"
  />
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import ChatRoom from '@/components/ChatRoom.vue'
import { chatWithManus } from '@/api/chat'
import { createChatId } from '@/utils/chatId'

const chatId = ref('')
const messages = ref([])
const loading = ref(false)
let abort = null

onMounted(() => {
  chatId.value = createChatId()
})

onUnmounted(() => abort?.())

function onSend(text) {
  if (loading.value) return

  messages.value.push({ id: `u_${Date.now()}`, role: 'user', content: text })

  const aiId = `a_${Date.now()}`
  messages.value.push({ id: aiId, role: 'ai', content: '', streaming: true })
  loading.value = true
  abort?.()

  abort = chatWithManus(text, chatId.value, {
    onMessage(chunk) {
      const m = messages.value.find((x) => x.id === aiId)
      if (!m) return
      if (m.content) m.content += '\n\n'
      m.content += chunk
    },
    onError(e) {
      const m = messages.value.find((x) => x.id === aiId)
      if (m) {
        m.content = m.content || `出错了：${e.message}`
        m.streaming = false
      }
      loading.value = false
    },
    onComplete() {
      const m = messages.value.find((x) => x.id === aiId)
      if (m) m.streaming = false
      loading.value = false
    },
  })
}
</script>
