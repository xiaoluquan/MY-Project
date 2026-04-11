<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { http } from '../../lib/http'

const route = useRoute()
const router = useRouter()
const club = ref({})
const activities = ref([])
const loading = ref(true)

async function fetchClubDetail() {
  loading.value = true
  try {
    const id = route.params.id
    const res = await http.get(`/welcome/club/${id}`)
    if (res.data && res.data.length > 0) {
      club.value = res.data[0]
    }
    const activityRes = await http.get(`/welcome/clubactivity/${id}`)
    activities.value = activityRes.data || []
  } finally {
    loading.value = false
  }
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

function getCategoryName(type) {
  const map = { 1: '体育竞技类', 2: '文化艺术类', 3: '兴趣拓展类', 4: '志愿服务类' }
  return map[type] || '其他'
}

function getStateName(state) {
  const map = { '-1': '已拒绝', '1': '进行中', '2': '待审核', '3': '已通过', '4': '已结束' }
  return map[state] || '未知'
}

function getStateType(state) {
  const map = { '-1': 'danger', '1': 'success', '2': 'warning', '3': 'success', '4': 'info' }
  return map[state] || 'info'
}

function goBack() {
  router.push('/')
}

onMounted(fetchClubDetail)
</script>

<template>
  <div class="club-detail-page">
    <header class="detail-header">
      <div class="header-content">
        <el-button text @click="goBack">
          <el-icon size="20"><Back /></el-icon>
          <span>返回首页</span>
        </el-button>
        <div class="header-title">社团详情</div>
        <div class="header-placeholder"></div>
      </div>
    </header>

    <main class="detail-main">
      <el-skeleton v-if="loading" :rows="8" animated />

      <template v-else-if="club.id">
        <el-card class="club-info-card">
          <div class="club-cover" :style="{ backgroundImage: `url(${club.img || '/img/club/1.webp'})` }">
            <div class="club-type-badge">
              <el-tag type="success">{{ getCategoryName(club.association_type) }}</el-tag>
            </div>
          </div>
          <div class="club-content">
            <h1 class="club-name">{{ club.association_name }}</h1>
            <p class="club-desc">{{ club.description || '暂无简介' }}</p>
            <div class="club-stats">
              <div class="stat-item">
                <el-icon size="20"><User /></el-icon>
                <span>{{ club.member_count || 0 }} 成员</span>
              </div>
              <div class="stat-item" v-if="club.createtime">
                <el-icon size="20"><Calendar /></el-icon>
                <span>创建于 {{ new Date(club.createtime).toLocaleDateString() }}</span>
              </div>
            </div>
          </div>
        </el-card>

        <el-card class="activity-card" v-if="activities.length > 0">
          <template #header>
            <span class="card-title">社团活动</span>
          </template>
          <el-table :data="activities" stripe>
            <el-table-column prop="activity_name" label="活动名称" show-overflow-tooltip />
            <el-table-column prop="activity_place" label="活动地点" show-overflow-tooltip />
            <el-table-column prop="activity_start_time" label="开始时间" width="120">
              <template #default="{ row }">
                {{ formatDate(row.activity_start_time) }}
              </template>
            </el-table-column>
            <el-table-column prop="activity_end_time" label="结束时间" width="120">
              <template #default="{ row }">
                {{ formatDate(row.activity_end_time) }}
              </template>
            </el-table-column>
            <el-table-column prop="activity_state" label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getStateType(row.activity_state)">{{ getStateName(row.activity_state) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="activity_number" label="参与人数" width="100" align="center" />
          </el-table>
        </el-card>

        <el-empty v-else description="暂无活动" />
      </template>

      <el-empty v-else description="社团不存在" />
    </main>
  </div>
</template>

<style scoped>
.club-detail-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.detail-header {
  background: #fff;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  position: sticky;
  top: 0;
  z-index: 10;
}

.header-content {
  max-width: 1000px;
  margin: 0 auto;
  padding: 12px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.header-placeholder {
  width: 100px;
}

.detail-main {
  max-width: 1000px;
  margin: 0 auto;
  padding: 24px;
}

.club-info-card {
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 20px;
}

.club-cover {
  height: 200px;
  background-size: cover;
  background-position: center;
  background-color: #f0f2f5;
  position: relative;
}

.club-type-badge {
  position: absolute;
  top: 16px;
  right: 16px;
}

.club-content {
  padding: 24px;
}

.club-name {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 12px;
}

.club-desc {
  font-size: 15px;
  color: #606266;
  line-height: 1.7;
  margin: 0 0 20px;
}

.club-stats {
  display: flex;
  gap: 32px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #909399;
  font-size: 14px;
}

.activity-card {
  border-radius: 12px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
}

@media (max-width: 768px) {
  .detail-main {
    padding: 16px;
  }

  .club-name {
    font-size: 22px;
  }

  .club-stats {
    flex-direction: column;
    gap: 12px;
  }

  .header-content {
    padding: 12px 16px;
  }
}
</style>