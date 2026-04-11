<script setup>
import { ref, onMounted } from 'vue'
import { http } from '../../lib/http'
import { ElMessage } from 'element-plus'

const activities = ref([])
const loading = ref(false)

async function fetchActivities() {
  loading.value = true
  try {
    const res = await http.get('/activity/list')
    activities.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function handleJoin(activityId) {
  try {
    await http.post('/activity/join', null, { params: { activityId } })
    ElMessage.success('报名成功')
  } catch (e) {
  }
}

onMounted(fetchActivities)
</script>

<template>
  <div class="activity-page">
    <el-card>
      <template #header>
        <span>活动列表</span>
      </template>
      <el-table :data="activities" v-loading="loading" stripe>
        <el-table-column prop="activity_name" label="活动名称" />
        <el-table-column prop="activity_place" label="活动地点" />
        <el-table-column prop="activity_start_time" label="开始时间" />
        <el-table-column prop="activity_end_time" label="结束时间" />
        <el-table-column prop="deptName" label="所属社团" />
        <el-table-column prop="activity_state" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.activity_state === -1" type="danger">已拒绝</el-tag>
            <el-tag v-else-if="row.activity_state === 1" type="success">进行中</el-tag>
            <el-tag v-else-if="row.activity_state === 2" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.activity_state === 3" type="success">已通过</el-tag>
            <el-tag v-else>未知</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleJoin(row.id)">报名</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.activity-page {
  max-width: 1400px;
}
</style>