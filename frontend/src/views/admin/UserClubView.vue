<script setup>
import { ref, onMounted } from 'vue'
import { http } from '../../lib/http'

const myClubs = ref([])
const loading = ref(false)

function getUserId() {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    const user = JSON.parse(userStr)
    return user.id
  }
  return null
}

async function fetchMyClubs() {
  loading.value = true
  try {
    const userId = getUserId()
    if (!userId) {
      myClubs.value = []
      return
    }
    const res = await http.get('/welcome/myclubs', { params: { userId } })
    myClubs.value = res.data || []
  } finally {
    loading.value = false
  }
}

onMounted(fetchMyClubs)
</script>

<template>
  <div class="user-club-page">
    <el-card>
      <template #header>
        <span>我的社团</span>
      </template>
      <el-table :data="myClubs" v-loading="loading" stripe>
        <el-table-column prop="association_name" label="社团名称" />
        <el-table-column prop="association_type" label="社团类型">
          <template #default="{ row }">
            <el-tag v-if="row.association_type === 1">体育竞技类</el-tag>
            <el-tag v-else-if="row.association_type === 2">文化艺术类</el-tag>
            <el-tag v-else-if="row.association_type === 3">兴趣拓展类</el-tag>
            <el-tag v-else-if="row.association_type === 4">志愿服务类</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="create_time" label="加入时间" />
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.user-club-page {
  max-width: 1400px;
}
</style>