<script setup>
import { ref, onMounted } from 'vue'
import { http } from '../../lib/http'
import { ElMessage, ElMessageBox } from 'element-plus'

const applies = ref([])
const loading = ref(false)
const role = ref(localStorage.getItem('role'))

async function fetchApplies() {
  loading.value = true
  try {
    const res = await http.get('/apply/club_apply')
    applies.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function handleAgree(applyId) {
  try {
    await ElMessageBox.confirm('确定同意该申请吗？', '提示', { type: 'warning' })
    await http.put('/apply/agree', null, { params: { applyId } })
    ElMessage.success('操作成功')
    fetchApplies()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

async function handleDisagree(applyId) {
  try {
    await ElMessageBox.confirm('确定拒绝该申请吗？', '提示', { type: 'warning' })
    await http.put('/apply/disagree', null, { params: { applyId } })
    ElMessage.success('操作成功')
    fetchApplies()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

async function handleAgreeAll() {
  try {
    await ElMessageBox.confirm('确定同意所有申请吗？', '提示', { type: 'warning' })
    await http.put('/apply/agree_all')
    ElMessage.success('操作成功')
    fetchApplies()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(fetchApplies)
</script>

<template>
  <div class="apply-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>申请管理</span>
          <el-button v-if="role === 'admin'" type="success" size="small" @click="handleAgreeAll">一键同意</el-button>
        </div>
      </template>
      <el-table :data="applies" v-loading="loading" stripe>
        <el-table-column prop="username" label="申请人" />
        <el-table-column prop="association_name" label="申请社团" />
        <el-table-column prop="apply_time" label="申请时间" />
        <el-table-column prop="state" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.state === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.state === 1" type="success">已同意</el-tag>
            <el-tag v-else-if="row.state === 2" type="danger">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" v-if="role === 'admin'">
          <template #default="{ row }">
            <el-button v-if="row.state === 0" type="success" size="small" @click="handleAgree(row.id)">同意</el-button>
            <el-button v-if="row.state === 0" type="danger" size="small" @click="handleDisagree(row.id)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.apply-page {
  max-width: 1400px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>