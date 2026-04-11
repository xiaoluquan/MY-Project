<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { http } from '../lib/http'

const router = useRouter()
const registerForm = ref({
  account: '',
  password: '',
  username: '',
  email: '',
  phone: ''
})
const loading = ref(false)

async function handleRegister() {
  if (!registerForm.value.account || !registerForm.value.password || !registerForm.value.username) {
    return
  }
  loading.value = true
  try {
    await http.post('/user/register', null, {
      params: registerForm.value
    })
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="register-container">
    <el-card class="register-card">
      <template #header>
        <h2>用户注册</h2>
      </template>
      <el-form :model="registerForm" @submit.prevent="handleRegister">
        <el-form-item>
          <el-input v-model="registerForm.account" placeholder="请输入学号" prefix-icon="User" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="registerForm.username" placeholder="请输入姓名" prefix-icon="UserFilled" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item>
          <el-input v-model="registerForm.email" placeholder="请输入邮箱" prefix-icon="Message" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="registerForm.phone" placeholder="请输入手机号" prefix-icon="Phone" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width: 100%" @click="handleRegister">注 册</el-button>
        </el-form-item>
      </el-form>
      <div class="login-link">
        <router-link to="/login">已有账号？立即登录</router-link>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.register-card {
  width: 400px;
}
.login-link {
  text-align: center;
  margin-top: 16px;
}
</style>