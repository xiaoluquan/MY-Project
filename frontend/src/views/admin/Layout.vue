<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()
const user = computed(() => JSON.parse(localStorage.getItem('user') || '{}'))
const role = computed(() => localStorage.getItem('role'))

const isCollapse = ref(false)
const activeMenu = ref(route.path)
const isMobile = ref(window.innerWidth < 768)
const drawerVisible = ref(false)

const menuItems = computed(() => {
  if (role.value === 'admin') {
    return [
      { path: '/admin', name: '首页', icon: 'HomeFilled' },
      { path: '/admin/club', name: '社团管理', icon: 'OfficeBuilding' },
      { path: '/admin/activity', name: '活动管理', icon: 'Calendar' },
      { path: '/admin/apply', name: '申请管理', icon: 'DocumentCopy' },
      { path: '/admin/message', name: '消息中心', icon: 'Message' },
      { path: '/admin/user', name: '我的社团', icon: 'User' },
    ]
  }
  return [
    { path: '/admin', name: '首页', icon: 'HomeFilled' },
    { path: '/admin/user', name: '我的社团', icon: 'User' },
    { path: '/admin/apply', name: '申请记录', icon: 'DocumentCopy' },
    { path: '/admin/message', name: '消息中心', icon: 'Message' },
  ]
})

function handleMenuSelect(path) {
  router.push(path)
  drawerVisible.value = false
}

function handleLogout() {
  localStorage.removeItem('user')
  localStorage.removeItem('role')
  router.push('/login')
}

function goHome() {
  router.push('/')
}

window.addEventListener('resize', () => {
  isMobile.value = window.innerWidth < 768
})
</script>

<template>
  <div class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" :class="{ 'mobile-aside': isMobile }" v-show="!isMobile || drawerVisible">
      <div class="logo-area">
        <h1 v-show="!isCollapse">社团管理</h1>
        <h1 v-show="isCollapse">社</h1>
      </div>
      <el-menu :default-active="activeMenu" :collapse="isCollapse" :collapse-transition="false" @select="handleMenuSelect">
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.name }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <div class="main-container">
      <el-header class="header">
        <div class="header-left">
          <el-button v-if="isMobile" text @click="drawerVisible = true">
            <el-icon size="24"><Fold /></el-icon>
          </el-button>
          <el-button text @click="goHome">
            <el-icon><Back /></el-icon>
            返回首页
          </el-button>
        </div>
        <div class="header-right">
          <div class="user-info">
            <span class="username">{{ user.account || user.name || '用户' }}</span>
            <el-tag v-if="role === 'admin'" type="danger" size="small">管理员</el-tag>
            <el-tag v-else size="small">用户</el-tag>
          </div>
          <el-button type="danger" plain size="small" @click="handleLogout">退出</el-button>
        </div>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </div>

    <el-drawer v-model="drawerVisible" direction="ltr" size="220px" v-if="isMobile">
      <template #title>
        <h3>社团管理</h3>
      </template>
      <el-menu :default-active="activeMenu" @select="handleMenuSelect">
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.name }}</template>
        </el-menu-item>
      </el-menu>
    </el-drawer>
  </div>
</template>

<style scoped>
.layout-container {
  display: flex;
  min-height: 100vh;
  background: #f0f2f5;
}

.el-aside {
  background: #fff;
  box-shadow: 2px 0 8px rgba(0,0,0,0.05);
  transition: width 0.3s;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
  overflow-x: hidden;
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid #eee;
}

.logo-area h1 {
  font-size: 18px;
  font-weight: 700;
  color: #409eff;
  margin: 0;
  white-space: nowrap;
}

.main-container {
  flex: 1;
  margin-left: 220px;
  transition: margin-left 0.3s;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  min-width: 0;
}

.el-aside:not(.mobile-aside) + .main-container {
  margin-left: 220px;
}

.is-collapse + .main-container {
  margin-left: 64px;
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 50;
}

.header-left,
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.username {
  font-weight: 500;
  color: #303133;
}

.main {
  padding: 20px;
  background: #f0f2f5;
}

@media (max-width: 768px) {
  .el-aside {
    position: fixed;
    transform: translateX(-100%);
  }

  .el-aside.mobile-aside {
    transform: none;
  }

  .main-container {
    margin-left: 0 !important;
  }

  .header {
    padding: 0 16px;
  }

  .main {
    padding: 16px;
  }
}
</style>