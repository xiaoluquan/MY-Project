<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { http } from '../lib/http'

const router = useRouter()
const loginForm = ref({
  account: '',
  password: ''
})
const loading = ref(false)

async function handleLogin() {
  if (!loginForm.value.account || !loginForm.value.password) {
    return
  }
  loading.value = true
  try {
    const res = await http.post('/user/login', null, {
      params: loginForm.value
    })
    localStorage.setItem('user', JSON.stringify(res.data.user))
    localStorage.setItem('role', res.data.role)
    if (res.data.role === 'admin') {
      router.push('/admin')
    } else {
      router.push('/admin/user')
    }
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <h2>社团管理系统</h2>
      </template>
      <el-form :model="loginForm" @submit.prevent="handleLogin">
        <el-form-item>
          <el-input v-model="loginForm.account" placeholder="请输入学号" prefix-icon="User" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password @keyup.enter="handleLogin" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width: 100%" @click="handleLogin">登 录</el-button>
        </el-form-item>
      </el-form>
      <div class="register-link">
        <router-link to="/register">还没有账号？点此注册</router-link>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-card {
  width: 400px;
}
.register-link {
  text-align: center;
  margin-top: 16px;
}
</style>