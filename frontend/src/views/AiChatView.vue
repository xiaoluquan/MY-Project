<script setup>
import { ref, nextTick, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const messages = ref([
  {
    role: 'assistant',
    content: '你好！我是AI助手，有什么可以帮助你的吗？',
    time: new Date().toLocaleTimeString()
  }
])
const inputMessage = ref('')
const isLoading = ref(false)
const messagesContainer = ref(null)

function scrollToBottom() {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

function parseContent(content) {
  const thinkRegex = /<think[\s\S]*?>([\s\S]*?)<\/think>/g
  const parts = []
  let lastIndex = 0
  let match

  while ((match = thinkRegex.exec(content)) !== null) {
    if (match.index > lastIndex) {
      parts.push({
        type: 'text',
        content: content.slice(lastIndex, match.index)
      })
    }
    parts.push({
      type: 'think',
      content: match[1].trim()
    })
    lastIndex = match.index + match[0].length
  }

  if (lastIndex < content.length) {
    parts.push({
      type: 'text',
      content: content.slice(lastIndex)
    })
  }

  return parts.length > 0 ? parts : [{ type: 'text', content: content }]
}

async function sendMessage() {
  const content = inputMessage.value.trim()
  if (!content || isLoading.value) return

  messages.value.push({
    role: 'user',
    content: content,
    time: new Date().toLocaleTimeString()
  })

  inputMessage.value = ''
  isLoading.value = true
  scrollToBottom()

  const aiMessageIndex = messages.value.length
  messages.value.push({
    role: 'assistant',
    content: '',
    time: new Date().toLocaleTimeString()
  })

  try {
    const response = await fetch('/api/ai/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Accept': 'text/event-stream'
      },
      body: JSON.stringify({
        messages: messages.value
          .filter(m => m.content)
          .map(m => ({
            role: m.role,
            content: m.content
          }))
      })
    })

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''

      for (const line of lines) {
        if (line.startsWith('data: ')) {
          const data = line.slice(6).trim()
          if (data === '[DONE]' || data === '') continue

          try {
            const json = JSON.parse(data)
            if (json.error) {
              const err = json.error
              const msg =
                typeof err === 'string'
                  ? err
                  : err.message || err.code || JSON.stringify(err)
              messages.value[aiMessageIndex].content = msg
              scrollToBottom()
              continue
            }
            if (json.choices && json.choices[0] && json.choices[0].delta) {
              const delta = json.choices[0].delta
              // 魔搭 / Qwen3 等流式片段常在 reasoning_content，仅累加 content 会整段空白
              const parts = []
              if (typeof delta.content === 'string' && delta.content.length) {
                parts.push(delta.content)
              }
              if (
                typeof delta.reasoning_content === 'string' &&
                delta.reasoning_content.length
              ) {
                parts.push(delta.reasoning_content)
              }
              if (parts.length) {
                messages.value[aiMessageIndex].content += parts.join('')
                scrollToBottom()
              }
            }
          } catch (e) {
            if (data && data !== '[DONE]') {
              messages.value[aiMessageIndex].content += data
              scrollToBottom()
            }
          }
        }
      }
    }
  } catch (error) {
    messages.value[aiMessageIndex].content = '抱歉，发生了错误：' + error.message
  } finally {
    isLoading.value = false
    scrollToBottom()
  }
}

function handleKeydown(e) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}

function goBack() {
  router.push('/')
}

function clearChat() {
  messages.value = [
    {
      role: 'assistant',
      content: '你好！我是AI助手，有什么可以帮助你的吗？',
      time: new Date().toLocaleTimeString()
    }
  ]
}

onMounted(() => {
  scrollToBottom()
})
</script>

<template>
  <div class="ai-chat-container">
    <div class="chat-header">
      <button class="back-btn" @click="goBack">
        <span>←</span> 返回
      </button>
      <h2>AI 智能问答</h2>
      <button class="clear-btn" @click="clearChat">
        清空对话
      </button>
    </div>

    <div class="messages-container" ref="messagesContainer">
      <div
        v-for="(message, index) in messages"
        :key="index"
        :class="['message', message.role]"
      >
        <div class="message-avatar">
          {{ message.role === 'user' ? '👤' : '🤖' }}
        </div>
        <div class="message-content">
          <div class="message-text">
            <template v-for="(part, pIndex) in parseContent(message.content)" :key="pIndex">
              <div v-if="part.type === 'think'" class="think-block">
                <div class="think-header">
                  <span class="think-icon">💭</span>
                  <span class="think-title">思考过程</span>
                </div>
                <div class="think-content">{{ part.content }}</div>
              </div>
              <span v-else>{{ part.content }}</span>
            </template>
          </div>
          <div class="message-time">{{ message.time }}</div>
        </div>
      </div>
      <div v-if="isLoading && !messages[messages.length - 1]?.content" class="message assistant loading">
        <div class="message-avatar">🤖</div>
        <div class="message-content">
          <div class="typing-indicator">
            <span></span>
            <span></span>
            <span></span>
          </div>
        </div>
      </div>
    </div>

    <div class="input-container">
      <div class="input-wrapper">
        <textarea
          v-model="inputMessage"
          placeholder="请输入您的问题..."
          @keydown="handleKeydown"
          rows="1"
        ></textarea>
        <button
          class="send-btn"
          @click="sendMessage"
          :disabled="!inputMessage.trim() || isLoading"
        >
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M22 2L11 13M22 2l-7 20-4-9-9-4 20-7z"/>
          </svg>
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.ai-chat-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.1);
}

.chat-header h2 {
  margin: 0;
  color: #333;
  font-size: 20px;
  font-weight: 600;
}

.back-btn, .clear-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}

.back-btn {
  background: #f0f0f0;
  color: #333;
}

.back-btn:hover {
  background: #e0e0e0;
}

.clear-btn {
  background: #ff6b6b;
  color: white;
}

.clear-btn:hover {
  background: #ff5252;
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message {
  display: flex;
  gap: 12px;
  max-width: 80%;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message.assistant {
  align-self: flex-start;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  flex-shrink: 0;
}

.message-content {
  background: white;
  padding: 12px 16px;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  max-width: calc(100% - 60px);
}

.message.user .message-content {
  background: #667eea;
  color: white;
}

.message-text {
  font-size: 15px;
  line-height: 1.6;
  word-wrap: break-word;
  white-space: pre-wrap;
}

.think-block {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-left: 3px solid #6c5ce7;
  border-radius: 8px;
  padding: 12px 16px;
  margin: 8px 0;
  font-size: 14px;
}

.think-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  color: #6c5ce7;
  font-weight: 600;
}

.think-icon {
  font-size: 16px;
}

.think-title {
  font-size: 13px;
}

.think-content {
  color: #666;
  font-size: 13px;
  line-height: 1.5;
  white-space: pre-wrap;
}

.message-time {
  font-size: 11px;
  color: #999;
  margin-top: 6px;
  text-align: right;
}

.message.user .message-time {
  color: rgba(255, 255, 255, 0.7);
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 8px 4px;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  background: #999;
  border-radius: 50%;
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
  }
  30% {
    transform: translateY(-10px);
  }
}

.input-container {
  padding: 16px 24px 24px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

.input-wrapper {
  display: flex;
  gap: 12px;
  background: #f5f5f5;
  border-radius: 24px;
  padding: 8px 8px 8px 20px;
  align-items: flex-end;
}

.input-wrapper textarea {
  flex: 1;
  border: none;
  background: transparent;
  resize: none;
  font-size: 15px;
  line-height: 1.5;
  max-height: 120px;
  padding: 8px 0;
  outline: none;
  font-family: inherit;
}

.input-wrapper textarea::placeholder {
  color: #999;
}

.send-btn {
  width: 40px;
  height: 40px;
  border: none;
  border-radius: 50%;
  background: #667eea;
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.send-btn:hover:not(:disabled) {
  background: #5a67d8;
  transform: scale(1.05);
}

.send-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.send-btn svg {
  width: 18px;
  height: 18px;
}

.messages-container::-webkit-scrollbar {
  width: 6px;
}

.messages-container::-webkit-scrollbar-track {
  background: transparent;
}

.messages-container::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.3);
  border-radius: 3px;
}

.messages-container::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.5);
}
</style>
