import { createRouter, createWebHistory } from 'vue-router'
import WelcomeView from '../views/WelcomeView.vue'
import AiChatView from '../views/AiChatView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import Layout from '../views/admin/Layout.vue'
import AdminHomeView from '../views/admin/AdminHomeView.vue'
import ClubView from '../views/admin/ClubView.vue'
import ClubDetailView from '../views/admin/ClubDetailView.vue'
import ActivityView from '../views/admin/ActivityView.vue'
import ApplyView from '../views/admin/ApplyView.vue'
import MessageView from '../views/admin/MessageView.vue'
import UserClubView from '../views/admin/UserClubView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'welcome', component: WelcomeView },
    { path: '/ai-chat', name: 'ai-chat', component: AiChatView },
    { path: '/login', name: 'login', component: LoginView },
    { path: '/register', name: 'register', component: RegisterView },
    { path: '/club/:id', name: 'club-detail', component: ClubDetailView },
    {
      path: '/admin',
      component: Layout,
      children: [
        { path: '', name: 'admin-home', component: AdminHomeView },
        { path: 'club', name: 'club', component: ClubView },
        { path: 'activity', name: 'activity', component: ActivityView },
        { path: 'apply', name: 'apply', component: ApplyView },
        { path: 'message', name: 'message', component: MessageView },
        { path: 'user', name: 'user-club', component: UserClubView },
      ]
    },
  ],
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('user')
  if (to.path.startsWith('/admin') && !token) {
    next('/login')
  } else {
    next()
  }
})

export { router }