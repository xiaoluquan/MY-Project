import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      // 后端 API（我们新加的 /api/**）
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      // 兼容旧页面的接口路径（先不改后端，Vue 直接复用现有 Controller）
      '/welcome': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '/mgr': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '/dept': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      // 兼容旧静态资源路径（css/js/img/fonts/modular）
      '/css': { target: 'http://localhost:8080', changeOrigin: true },
      '/js': { target: 'http://localhost:8080', changeOrigin: true },
      '/img': { target: 'http://localhost:8080', changeOrigin: true },
      '/fonts': { target: 'http://localhost:8080', changeOrigin: true },
      '/modular': { target: 'http://localhost:8080', changeOrigin: true },
      '/favicon.ico': { target: 'http://localhost:8080', changeOrigin: true },
    },
  },
})
