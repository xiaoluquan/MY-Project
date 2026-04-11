<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const messages = ref([
  {
    role: 'assistant',
    content: '你好！我是社团管理系统的AI助手，有什么关于社团活动的问题可以问我吗？',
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

function formatTime(date) {
  return new Date(date).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

async function sendMessage() {
  const content = inputMessage.value.trim()
  if (!content || isLoading.value) return

  messages.value.push({
    role: 'user',
    content: content,
    time: formatTime(new Date())
  })

  inputMessage.value = ''
  isLoading.value = true
  scrollToBottom()

  const aiMessageIndex = messages.value.length
  messages.value.push({
    role: 'assistant',
    content: '',
    time: formatTime(new Date())
  })

  try {
    const response = await fetch('/api/ai/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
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
      throw new Error('请求失败')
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
              messages.value[aiMessageIndex].content = '抱歉，服务出现问题，请稍后再试。'
              scrollToBottom()
              continue
            }
            if (json.choices && json.choices[0] && json.choices[0].delta) {
              const delta = json.choices[0].delta
              const parts = []
              if (typeof delta.content === 'string' && delta.content.length) {
                parts.push(delta.content)
              }
              if (typeof delta.reasoning_content === 'string' && delta.reasoning_content.length) {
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
    messages.value[aiMessageIndex].content = '抱歉，连接失败，请检查后端服务是否启动。'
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
      content: '对话已清空，有什么可以帮你的吗？',
      time: formatTime(new Date())
    }
  ]
}

onMounted(() => {
  scrollToBottom()
})
</script>

<template>
  <div class="ai-chat-page">
    <header class="chat-header">
      <div class="header-left">
        <el-button text @click="goBack">
          <el-icon size="20"><Back /></el-icon>
        </el-button>
      </div>
      <div class="header-center">
        <div class="ai-avatar">
          <el-icon size="24"><ChatDotRound /></el-icon>
        </div>
        <div class="ai-info">
          <h1>AI 智能助手</h1>
          <span class="status">在线</span>
        </div>
      </div>
      <div class="header-right">
        <el-button text @click="clearChat" title="清空对话">
          <el-icon size="20"><Delete /></el-icon>
        </el-button>
      </div>
    </header>

    <main class="chat-main">
      <div class="messages-wrapper" ref="messagesContainer">
        <div
          v-for="(message, index) in messages"
          :key="index"
          :class="['message', message.role]"
        >
          <div class="message-avatar">
            <el-icon v-if="message.role === 'user'" size="20"><User /></el-icon>
            <el-icon v-else size="20"><ChatDotRound /></el-icon>
          </div>
          <div class="message-bubble">
            <div class="message-content" v-html="message.content.replace(/\n/g, '<br>')"></div>
            <div class="message-time">{{ message.time }}</div>
          </div>
        </div>

        <div v-if="isLoading" class="message assistant">
          <div class="message-avatar">
            <el-icon size="20"><ChatDotRound /></el-icon>
          </div>
          <div class="message-bubble loading">
            <div class="loading-dots">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>
      </div>
    </main>

    <footer class="chat-footer">
      <div class="input-wrapper">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="1"
          resize="none"
          placeholder="输入你的问题，按 Enter 发送..."
          @keydown.enter.prevent="handleKeydown"
          :disabled="isLoading"
        />
        <el-button
          type="primary"
          :disabled="!inputMessage.trim() || isLoading"
          @click="sendMessage"
          circle
        >
          <el-icon><Promotion /></el-icon>
        </el-button>
      </div>
      <p class="footer-tip">AI 助手可能会产生不准确的信息，请谨慎参考</p>
    </footer>
  </div>
</template>

<style scoped>
.ai-chat-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: linear-gradient(180deg, #f8fafc 0%, #e2e8f0 100%);
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 20px;
  background: #fff;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  z-index: 10;
}

.header-left,
.header-right {
  width: 80px;
}

.header-right {
  display: flex;
  justify-content: flex-end;
}

.header-center {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ai-avatar {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.ai-info h1 {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin: 0;
}

.status {
  font-size: 12px;
  color: #10b981;
}

.chat-main {
  flex: 1;
  overflow: hidden;
  padding: 20px;
}

.messages-wrapper {
  height: 100%;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 20px;
  max-width: 800px;
  margin: 0 auto;
  padding: 10px 0;
}

.message {
  display: flex;
  gap: 12px;
  max-width: 85%;
}

.message.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message.assistant {
  align-self: flex-start;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.message.user .message-avatar {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
}

.message.assistant .message-avatar {
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: #fff;
}

.message-bubble {
  background: #fff;
  border-radius: 16px;
  padding: 14px 18px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  border-top-left-radius: 4px;
}

.message.user .message-bubble {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  border-top-left-radius: 16px;
  border-top-right-radius: 4px;
}

.message-content {
  font-size: 15px;
  line-height: 1.7;
  word-break: break-word;
}

.message-time {
  font-size: 11px;
  opacity: 0.6;
  margin-top: 6px;
  text-align: right;
}

.message-bubble.loading {
  padding: 16px 24px;
}

.loading-dots {
  display: flex;
  gap: 6px;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  background: #9ca3af;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out;
}

.loading-dots span:nth-child(1) { animation-delay: 0s; }
.loading-dots span:nth-child(2) { animation-delay: 0.2s; }
.loading-dots span:nth-child(3) { animation-delay: 0.4s; }

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0.6); opacity: 0.5; }
  40% { transform: scale(1); opacity: 1; }
}

.chat-footer {
  padding: 12px 20px 20px;
  background: #fff;
  box-shadow: 0 -1px 3px rgba(0,0,0,0.05);
}

.input-wrapper {
  display: flex;
  gap: 12px;
  align-items: flex-end;
  max-width: 800px;
  margin: 0 auto;
}

.input-wrapper .el-textarea {
  flex: 1;
}

.input-wrapper .el-button {
  width: 44px;
  height: 44px;
  flex-shrink: 0;
}

.footer-tip {
  text-align: center;
  font-size: 12px;
  color: #9ca3af;
  margin: 10px auto 0;
  max-width: 800px;
}

@media (max-width: 768px) {
  .message {
    max-width: 90%;
  }

  .header-left,
  .header-right {
    width: 60px;
  }

  .ai-info h1 {
    font-size: 14px;
  }

  .chat-main {
    padding: 12px;
  }
}
</style>