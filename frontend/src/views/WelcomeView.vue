<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { http } from '../lib/http'

const router = useRouter()
const condition = ref('')
const categoryId = ref(0)
const mode = ref('clubs')

const loading = ref(false)
const error = ref('')
const clubs = ref([])
const notices = ref([])

const isClubsMode = computed(() => mode.value === 'clubs')

const categories = [
  { id: 0, name: '全部社团' },
  { id: 1, name: '体育竞技类' },
  { id: 2, name: '文化艺术类' },
  { id: 3, name: '兴趣拓展类' },
  { id: 4, name: '志愿服务类' },
]

const currentUser = computed(() => {
  const userStr = localStorage.getItem('user')
  return userStr ? JSON.parse(userStr) : null
})

const isLoggedIn = computed(() => !!localStorage.getItem('user'))

async function fetchClubs() {
  loading.value = true
  error.value = ''
  mode.value = 'clubs'
  try {
    if (categoryId.value === 0) {
      const res = await http.get('/welcome/clublist', { params: { condition: condition.value || undefined } })
      clubs.value = Array.isArray(res.data) ? res.data : []
    } else {
      const res = await http.get(`/welcome/clublist/category/${categoryId.value}`, { params: { condition: condition.value || undefined } })
      clubs.value = Array.isArray(res.data) ? res.data : []
    }
  } catch (e) {
    clubs.value = []
  } finally {
    loading.value = false
  }
}

function setCategory(id) {
  categoryId.value = id
  fetchClubs()
}

function goToLogin() {
  router.push('/login')
}

function goToRegister() {
  router.push('/register')
}

function goToAiChat() {
  router.push('/ai-chat')
}

function goToClubDetail(id) {
  router.push(`/club/${id}`)
}

function goToAdmin() {
  router.push('/admin')
}

function goToMyClubs() {
  const user = localStorage.getItem('user')
  if (user) {
    router.push('/admin/user')
  } else {
    router.push('/login')
  }
}

function handleLogout() {
  localStorage.removeItem('user')
  localStorage.removeItem('role')
  window.location.reload()
}

onMounted(() => {
  fetchClubs()
})
</script>

<template>
  <div class="home-page">
    <header class="header">
      <div class="header-content">
        <div class="logo-area">
          <h1 class="logo">社团管理系统</h1>
          <p class="subtitle">杭州电子科技大学</p>
        </div>
        <nav class="nav-links">
          <el-button text @click="goToAiChat">AI问答</el-button>
          <el-button text @click="goToMyClubs">我的社团</el-button>
          <template v-if="isLoggedIn">
            <el-dropdown trigger="click">
              <el-button text>
                {{ currentUser?.account || currentUser?.username || '用户' }}
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="goToAdmin">管理后台</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" @click="goToLogin">登录</el-button>
            <el-button @click="goToRegister">注册</el-button>
          </template>
        </nav>
      </div>
    </header>

    <section class="hero">
      <div class="hero-content">
        <h2 class="hero-title">发现精彩社团</h2>
        <p class="hero-desc">在这里，你可以找到志同道合的伙伴，参与丰富的社团活动</p>
        <div class="search-box">
          <el-input v-model="condition" placeholder="搜索社团名称..." size="large" @keyup.enter="fetchClubs" clearable>
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-button type="primary" size="large" @click="fetchClubs">搜索</el-button>
        </div>
      </div>
    </section>

    <main class="main-content">
      <div class="category-tabs">
        <el-tabs v-model="categoryId" @tab-click="({ props }) => { setCategory(Number(props.name)) }">
          <el-tab-pane v-for="cat in categories" :key="cat.id" :label="cat.name" :name="cat.id" />
        </el-tabs>
      </div>

      <div class="content-wrapper">
        <el-skeleton v-if="loading" :rows="5" animated />
        <div v-else-if="clubs.length === 0" class="empty-state">
          <el-empty description="暂未找到社团" />
        </div>
        <div v-else class="club-grid">
          <el-card v-for="c in clubs" :key="c.id" class="club-card" shadow="hover" @click="goToClubDetail(c.id)">
            <div class="club-cover" :style="{ backgroundImage: `url(${c.img || '/img/club/1.webp'})` }">
              <el-tag class="club-type" v-if="c.association_type === 1" type="success">体育竞技类</el-tag>
              <el-tag class="club-type" v-else-if="c.association_type === 2" type="warning">文化艺术类</el-tag>
              <el-tag class="club-type" v-else-if="c.association_type === 3" type="info">兴趣拓展类</el-tag>
              <el-tag class="club-type" v-else-if="c.association_type === 4" type="danger">志愿服务类</el-tag>
              <el-tag class="club-type" v-else>其他</el-tag>
            </div>
            <div class="club-info">
              <h3 class="club-name">{{ c.association_name }}</h3>
              <p class="club-time">{{ c.create_time }}</p>
            </div>
          </el-card>
        </div>
      </div>
    </main>

    <footer class="footer">
      <p>© 2024 杭州电子科技大学社团管理系统</p>
    </footer>
  </div>
</template>

<style scoped>
.home-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ed 100%);
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 16px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo-area {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.logo {
  font-size: 24px;
  font-weight: 700;
  color: #409eff;
  margin: 0;
}

.subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.nav-links {
  display: flex;
  gap: 8px;
}

.hero {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  padding: 60px 24px;
  color: #fff;
}

.hero-content {
  max-width: 800px;
  margin: 0 auto;
  text-align: center;
}

.hero-title {
  font-size: 42px;
  font-weight: 700;
  margin: 0 0 16px;
}

.hero-desc {
  font-size: 18px;
  margin: 0 0 32px;
  opacity: 0.9;
}

.search-box {
  display: flex;
  gap: 12px;
  max-width: 600px;
  margin: 0 auto;
}

.search-box .el-input {
  flex: 1;
}

.main-content {
  flex: 1;
  max-width: 1200px;
  margin: 0 auto;
  padding: 32px 24px;
  width: 100%;
  box-sizing: border-box;
}

.category-tabs {
  margin-bottom: 24px;
}

.content-wrapper {
  min-height: 400px;
}

.empty-state {
  display: flex;
  justify-content: center;
  padding: 60px 0;
}

.club-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.club-card {
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  border-radius: 12px;
  overflow: hidden;
  padding: 0;
}

.club-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(0,0,0,0.12);
}

.club-cover {
  height: 140px;
  background-size: cover;
  background-position: center;
  background-color: #f0f2f5;
  position: relative;
}

.club-type {
  position: absolute;
  top: 12px;
  right: 12px;
}

.club-info {
  padding: 16px;
}

.club-name {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 8px;
  color: #303133;
}

.club-time {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.footer {
  background: #fff;
  padding: 24px;
  text-align: center;
  color: #909399;
  font-size: 14px;
}

@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    gap: 16px;
  }

  .hero {
    padding: 40px 16px;
  }

  .hero-title {
    font-size: 28px;
  }

  .hero-desc {
    font-size: 16px;
  }

  .search-box {
    flex-direction: column;
  }

  .club-grid {
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    gap: 16px;
  }

  .main-content {
    padding: 16px;
  }
}
</style>