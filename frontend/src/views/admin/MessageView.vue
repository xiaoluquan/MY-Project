<script setup>
import { ref, onMounted } from 'vue'
import { http } from '../../lib/http'

const messages = ref([])
const loading = ref(false)

async function fetchMessages() {
  loading.value = true
  try {
    const res = await http.get('/message/list')
    messages.value = res.data || []
  } finally {
    loading.value = false
  }
}

onMounted(fetchMessages)
</script>

<template>
  <div class="message-page">
    <el-card>
      <template #header>
        <span>消息中心</span>
      </template>
      <el-table :data="messages" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="content" label="内容" show-overflow-tooltip />
        <el-table-column prop="createtime" label="时间" width="180" />
        <el-table-column prop="sendUser" label="发送者" width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.message-page {
  max-width: 1400px;
}
</style>