<script setup>
import { ref, onMounted } from 'vue'
import { http } from '../../lib/http'

const clubs = ref([])
const loading = ref(false)
const condition = ref('')
const dialogVisible = ref(false)
const joinDialogVisible = ref(false)
const selectedClub = ref({})
const joinForm = ref({})

async function fetchClubs() {
  loading.value = true
  try {
    const res = await http.get('/dept/allclub', { params: { condition: condition.value } })
    clubs.value = res.data || []
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  fetchClubs()
}

function handleClear() {
  condition.value = ''
  fetchClubs()
}

function showJoinDialog(row) {
  selectedClub.value = row
  joinForm.value = {}
  joinDialogVisible.value = true
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

onMounted(fetchClubs)
</script>

<template>
  <div class="club-page">
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span class="title">社团一览</span>
          <div class="search-area">
            <el-input v-model="condition" placeholder="搜索社团名称" clearable @clear="handleClear" @keyup.enter="handleSearch" style="width: 200px" />
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </div>
        </div>
      </template>
      <el-table :data="clubs" v-loading="loading" stripe border>
        <el-table-column prop="simplename" label="社团名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="club_category" label="社团类型" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.club_category === '体育竞技类'" type="success">{{ row.club_category }}</el-tag>
            <el-tag v-else-if="row.club_category === '文化艺术类'" type="warning">{{ row.club_category }}</el-tag>
            <el-tag v-else-if="row.club_category === '兴趣拓展类'" type="info">{{ row.club_category }}</el-tag>
            <el-tag v-else-if="row.club_category === '志愿服务类'" type="danger">{{ row.club_category }}</el-tag>
            <el-tag v-else>{{ row.club_category || '其他' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="club_number" label="社团人数" width="100" align="center" />
        <el-table-column prop="culb_create_time" label="创建时间" width="140">
          <template #default="{ row }">
            {{ formatDate(row.culb_create_time) }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="简介" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="showJoinDialog(row)">申请加入</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="joinDialogVisible" title="申请加入社团" width="400px">
      <p>确定申请加入 <strong>{{ selectedClub.simplename }}</strong> 吗？</p>
      <template #footer>
        <el-button @click="joinDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleJoin">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.club-page {
  padding: 0;
  max-width: 1400px;
}

.table-card {
  border-radius: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.title {
  font-size: 18px;
  font-weight: 600;
}

.search-area {
  display: flex;
  gap: 8px;
  align-items: center;
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .search-area {
    width: 100%;
  }

  .search-area .el-input {
    flex: 1;
  }
}
</style>