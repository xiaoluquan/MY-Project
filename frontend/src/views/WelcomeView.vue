<script setup>
import { computed, onMounted, ref } from 'vue'
import axios from 'axios'

const bgUrl = '/modular/system/welcome/bg.png'
const hduUrl = '/modular/system/welcome/HDU.png'
const fontUrl = '/modular/system/welcome/font.png'
const bannerUrl = '/modular/system/welcome/pcbanner.png'
const searchIconUrl = '/modular/system/welcome/searchicon.png'

const condition = ref('')
const categoryId = ref(0)
const mode = ref('clubs')

const loading = ref(false)
const error = ref('')
const clubs = ref([])
const notices = ref([])

const isClubsMode = computed(() => mode.value === 'clubs')

async function fetchClubs() {
  loading.value = true
  error.value = ''
  mode.value = 'clubs'
  try {
    if (categoryId.value === 0) {
      const { data } = await axios.post('/welcome/clublist', null, {
        params: { condition: condition.value || undefined },
      })
      clubs.value = Array.isArray(data) ? data : []
    } else {
      const { data } = await axios.get(`/welcome/clublist/category/${categoryId.value}`, {
        params: { condition: condition.value || undefined },
      })
      clubs.value = Array.isArray(data) ? data : []
    }
  } catch (e) {
    error.value = e?.response?.status ? `请求失败：HTTP ${e.response.status}` : `请求失败：${e?.message || 'unknown'}`
    clubs.value = []
  } finally {
    loading.value = false
  }
}

async function fetchNotice() {
  loading.value = true
  error.value = ''
  mode.value = 'notice'
  try {
    const { data } = await axios.get('/welcome/list')
    notices.value = Array.isArray(data) ? data : []
  } catch (e) {
    error.value = e?.response?.status ? `请求失败：HTTP ${e.response.status}` : `请求失败：${e?.message || 'unknown'}`
    notices.value = []
  } finally {
    loading.value = false
  }
}

function setCategory(id) {
  categoryId.value = id
  fetchClubs()
}

function onSearchKeydown(e) {
  if (e.key === 'Enter') fetchClubs()
}

onMounted(() => {
  fetchClubs()
})
</script>

<template>
  <div class="vue-wrap">
    <img class="vue-bg" :src="bgUrl" />
    <div class="vue-main">
      <div class="header">
        <div class="headerTitle clearfix">
          <div class="PageTitle"><img :src="hduUrl" /></div>
          <div class="logo"><img style="width: 200px" :src="fontUrl" /></div>
        </div>
        <img class="headerPost" :src="bannerUrl" />
      </div>

      <div class="MVArea">
        <div class="MVAreaNav">
          <ul class="SlectList">
            <li @click="setCategory(0)">全部社团</li>
            <li @click="setCategory(1)">体育竞技类</li>
            <li @click="setCategory(2)">文化艺术类</li>
            <li @click="setCategory(3)">兴趣拓展类</li>
            <li @click="setCategory(4)">志愿服务类</li>
            <li>|</li>
            <li @click="fetchNotice">公告</li>
            <li>|</li>
            <li><a href="/ai-chat" style="color: white">AI问答</a></li>
            <li>|</li>
            <li><a href="/mgr/login" style="color: white">登录</a></li>
            <li><a href="/mgr/register" style="color: white">注册</a></li>
          </ul>
          <div class="search">
            <input v-model="condition" placeholder="搜索" type="text" @keydown="onSearchKeydown" />
            <button type="button" @click="fetchClubs"><img :src="searchIconUrl" /></button>
          </div>
        </div>

        <div class="container clearfix">
          <p v-if="error" style="color: #b00020; margin: 10px">{{ error }}</p>
          <p v-if="loading" style="margin: 10px; color: #666">加载中…</p>

          <div v-if="isClubsMode" class="club-grid">
            <div v-if="clubs.length === 0 && !loading" style="text-align: center; color: #666">暂未找到社团</div>
            <div v-for="c in clubs" :key="c.id" class="club-card">
              <a class="aui" :href="`/welcome/clubdetil/${c.id}`" target="_blank">
                <div class="club-title">{{ c.association_name }}</div>
              </a>
            </div>
          </div>

          <div v-else>
            <div v-if="notices.length === 0 && !loading" class="container-fluid">
              <div class="row">
                <div class="col-sm-12">
                  <div class="alert alert-info alert-dismissable">
                    <span>暂无公告信息</span>
                    <button class="close" type="button">×</button>
                  </div>
                </div>
              </div>
            </div>
            <div v-for="n in notices" :key="`${n.createtime}-${n.content}`" class="container-fluid">
              <div class="row">
                <div class="col-sm-12">
                  <div class="alert alert-success alert-dismissable">
                    <span><strong>{{ n.createtime }}</strong></span> {{ n.content }}
                    <button class="close" type="button">×</button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 背景和容器 */
.vue-wrap {
  width: 100%;
  height: auto;
  min-width: 320px;
}

.vue-bg {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  object-fit: cover;
  z-index: 0;
}

.vue-main {
  width: 60%;
  height: auto;
  position: relative;
  left: 20%;
  z-index: 50;
}

@media (max-width: 1038px) {
  .vue-main {
    width: 783.25px;
    left: 50%;
    margin-left: -391.625px;
  }
}

@media (max-width: 580px) {
  .vue-main {
    width: 100%;
    left: 0;
    margin-left: 0;
  }
}

/* 头部 */
.header {
  width: 100%;
  height: auto;
}

.headerTitle {
  width: 100%;
  height: auto;
}

.PageTitle {
  width: auto;
  height: 76px;
  float: left;
  padding: 20px 0 20px 7px;
  box-sizing: border-box;
}

.PageTitle img {
  height: 36px;
  float: left;
}

.logo {
  width: auto;
  height: 76px;
  float: right;
  padding: 20px 0;
  box-sizing: border-box;
}

.headerPost {
  width: 100%;
  height: auto;
}

/* 导航区域 */
.MVArea {
  width: 100%;
  height: auto;
  padding: 20px 14px;
  margin-top: 13px;
  background-color: rgba(255, 255, 255, 0.3);
  box-sizing: border-box;
}

.MVAreaNav {
  width: 100%;
  height: 36px;
  display: flex;
  align-items: center;
}

.SlectList {
  width: auto;
  height: 100%;
  display: flex;
  align-items: center;
  list-style: none;
  margin: 0;
  padding: 0;
  float: left;
}

.SlectList li {
  float: left;
  font-size: 16px;
  padding: 10px;
  box-sizing: border-box;
  line-height: 16px;
  border-radius: 5px;
  cursor: pointer;
  color: #4e4e4e;
}

@media (max-width: 580px) {
  .SlectList li {
    font-size: 14px;
    color: #fff;
  }
  .MVAreaNav {
    height: 55px;
    background-color: #4e4e4e;
  }
  .MVArea {
    padding: 0;
    margin-top: 0;
    background-color: #fff;
  }
}

/* 搜索框 */
.search {
  width: 154px;
  height: 100%;
  float: right;
  display: flex;
}

.search input {
  width: 115px;
  height: 100%;
  padding: 0 16px;
  box-sizing: border-box;
  border-radius: 18px 0 0 18px;
  outline: none;
  color: #999;
  border: none;
}

.search button {
  width: 37px;
  height: 100%;
  background-color: #fff;
  border: none;
  border-radius: 0 18px 18px 0;
  padding: 0;
  outline: none;
}

.search button img {
  vertical-align: middle;
}

@media (max-width: 580px) {
  .search {
    display: none;
  }
}

/* 内容区域 */
.container {
  width: 100%;
  height: auto;
  padding: 20px 0 0 0;
  position: relative;
}

/* 社团卡片网格 */
.club-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.club-card {
  width: calc(25% - 20px);
  min-width: 190px;
  background-color: rgba(25, 25, 25, 0.3);
  border-radius: 2px;
  padding: 15px 20px;
  box-sizing: border-box;
  transition: all 0.3s ease-in-out;
}

.club-card:hover {
  background-color: rgba(25, 25, 25, 0.5);
}

.club-card a {
  display: block;
  color: #000;
}

.club-title {
  font-size: 16px;
  font-weight: bold;
  text-overflow: ellipsis;
  overflow: hidden;
  white-space: nowrap;
}

/* 8色循环渐变 */
.club-card:nth-child(8n + 1) { background: linear-gradient(135deg, #667eea, #764ba2); color: #fff; }
.club-card:nth-child(8n + 2) { background: linear-gradient(135deg, #f093fb, #f5576c); color: #fff; }
.club-card:nth-child(8n + 3) { background: linear-gradient(135deg, #4facfe, #00f2fe); color: #fff; }
.club-card:nth-child(8n + 4) { background: linear-gradient(135deg, #43e97b, #38f9d7); color: #fff; }
.club-card:nth-child(8n + 5) { background: linear-gradient(135deg, #fa709a, #fee140); color: #fff; }
.club-card:nth-child(8n + 6) { background: linear-gradient(135deg, #a18cd1, #fbc2eb); color: #fff; }
.club-card:nth-child(8n + 7) { background: linear-gradient(135deg, #30cfd0, #330867); color: #fff; }
.club-card:nth-child(8n + 8) { background: linear-gradient(135deg, #f83600, #f9d423); color: #fff; }

.club-card a { color: rgba(255,255,255,0.95); }
.club-title { color: rgba(255,255,255,0.95); text-shadow: 0 1px 4px rgba(0,0,0,0.3); }

/* Bootstrap 样式兼容 */
.container-fluid {
  width: 100%;
  padding-right: 15px;
  padding-left: 15px;
  margin-right: auto;
  margin-left: auto;
}

.row {
  display: flex;
  flex-wrap: wrap;
  margin-right: -15px;
  margin-left: -15px;
}

.col-sm-12 {
  flex: 0 0 100%;
  max-width: 100%;
  padding-right: 15px;
  padding-left: 15px;
  box-sizing: border-box;
}

.alert {
  padding: 15px;
  margin-bottom: 20px;
  border: 1px solid transparent;
  border-radius: 4px;
}

.alert-info {
  background-color: #d9edf7;
  border-color: #bce8f1;
  color: #31708f;
}

.alert-success {
  background-color: #dff0d8;
  border-color: #d6e9c6;
  color: #3c763d;
}

.close {
  float: right;
  font-size: 21px;
  font-weight: bold;
  line-height: 1;
  color: #000;
  text-shadow: 0 1px 0 #fff;
  background: none;
  border: none;
  cursor: pointer;
  opacity: 0.2;
}
</style>