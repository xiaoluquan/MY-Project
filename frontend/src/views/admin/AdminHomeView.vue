<script setup>
import { ref, onMounted } from 'vue'
import { http } from '../../lib/http'

const stats = ref({
  totalClubs: 0,
  totalActivities: 0,
  totalUsers: 0,
  totalApplies: 0,
})
const recentActivities = ref([])
const loading = ref(true)

async function fetchData() {
  loading.value = true
  try {
    const res = await http.get('/welcome/stats')
    if (res.data) {
      stats.value.totalClubs = res.data.totalClubs || 0
      stats.value.totalActivities = res.data.totalActivities || 0
      stats.value.totalUsers = res.data.totalUsers || 0
      stats.value.totalApplies = res.data.totalApplies || 0
    }
  } finally {
    loading.value = false
  }
}

async function fetchRecentActivities() {
  try {
    const res = await http.get('/activity/list')
    recentActivities.value = Array.isArray(res.data) ? res.data.slice(0, 5) : []
  } catch (e) {
    console.error(e)
  }
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

onMounted(() => {
  fetchData()
  fetchRecentActivities()
})
</script>

<template>
  <div class="admin-home">
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <el-icon class="stat-icon" color="#409eff"><OfficeBuilding /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ stats.totalClubs }}</p>
              <p class="stat-label">社团数量</p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <el-icon class="stat-icon" color="#67c23a"><Calendar /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ stats.totalActivities }}</p>
              <p class="stat-label">活动数量</p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <el-icon class="stat-icon" color="#f56c6c"><User /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ stats.totalUsers }}</p>
              <p class="stat-label">用户数量</p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <el-icon class="stat-icon" color="#e6a23c"><DocumentCopy /></el-icon>
            <div class="stat-info">
              <p class="stat-value">{{ stats.totalApplies }}</p>
              <p class="stat-label">申请数量</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="recent-card" v-loading="loading">
      <template #header>
        <span class="card-title">最近活动</span>
      </template>
      <el-table :data="recentActivities" stripe>
        <el-table-column prop="activity_name" label="活动名称" show-overflow-tooltip />
        <el-table-column prop="activity_place" label="活动地点" show-overflow-tooltip />
        <el-table-column prop="activity_start_time" label="开始时间" width="120">
          <template #default="{ row }">
            {{ formatDate(row.activity_start_time) }}
          </template>
        </el-table-column>
        <el-table-column prop="activity_state" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.activity_state === -1" type="danger">已拒绝</el-tag>
            <el-tag v-else-if="row.activity_state === 1" type="success">进行中</el-tag>
            <el-tag v-else-if="row.activity_state === 2" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.activity_state === 3" type="success">已通过</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="recentActivities.length === 0 && !loading" description="暂无活动" />
    </el-card>
  </div>
</template>

<style scoped>
.admin-home {
  max-width: 1400px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 8px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  font-size: 48px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  margin: 0;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin: 4px 0 0;
}

.recent-card {
  border-radius: 8px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
}

@media (max-width: 768px) {
  .stat-icon {
    font-size: 36px;
  }

  .stat-value {
    font-size: 24px;
  }
}
</style>