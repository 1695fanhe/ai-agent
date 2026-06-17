<template>
  <div class="chat-room">
    <header class="chat-header">
      <button type="button" class="back-btn" @click="router.push('/')">← 返回</button>
      <div class="header-info">
        <h1 class="title">{{ title }}</h1>
        <p v-if="chatId" class="chat-id">聊天室 ID: {{ chatId }}</p>
      </div>
    </header>

    <main ref="listRef" class="message-list">
      <p v-if="!messages.length" class="empty-hint">{{ emptyHint }}</p>
      <div
        v-for="msg in messages"
        :key="msg.id"
        class="message-row"
        :class="msg.role === 'user' ? 'message-row--user' : 'message-row--ai'"
      >
        <div class="avatar">{{ msg.role === 'user' ? '我' : 'AI' }}</div>
        <div class="bubble">
          <p class="bubble-text">{{ msg.content }}</p>
          <span v-if="msg.streaming" class="cursor">▋</span>
        </div>
      </div>
    </main>

    <footer class="input-bar">
      <textarea
        v-model="input"
        class="input-field"
        rows="2"
        :placeholder="placeholder"
        :disabled="loading"
        @keydown.enter.exact.prevent="submit"
      />
      <button type="button" class="send-btn" :disabled="loading || !input.trim()" @click="submit">
        {{ loading ? '生成中...' : '发送' }}
      </button>
    </footer>
  </div>
</template>

<script setup>
import { nextTick, ref, toRefs, watch } from 'vue'
import { useRouter } from 'vue-router'

const props = defineProps({
  title: { type: String, required: true },
  chatId: { type: String, default: '' },
  emptyHint: { type: String, default: '开始对话吧' },
  placeholder: { type: String, default: '输入消息，Enter 发送' },
  loading: { type: Boolean, default: false },
  messages: { type: Array, default: () => [] },
})

const emit = defineEmits(['send'])
const { title, chatId, emptyHint, placeholder, loading, messages } = toRefs(props)
const router = useRouter()
const input = ref('')
const listRef = ref(null)

function submit() {
  const text = input.value.trim()
  if (!text || loading.value) return
  emit('send', text)
  input.value = ''
}

watch(
  messages,
  async () => {
    await nextTick()
    if (listRef.value) listRef.value.scrollTop = listRef.value.scrollHeight
  },
  { deep: true }
)
</script>
