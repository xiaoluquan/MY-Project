import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '/welcome': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '/dept': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '/activity': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '/apply': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '/message': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '/css': { target: 'http://localhost:8080', changeOrigin: true },
      '/js': { target: 'http://localhost:8080', changeOrigin: true },
      '/img': { target: 'http://localhost:8080', changeOrigin: true },
      '/fonts': { target: 'http://localhost:8080', changeOrigin: true },
      '/modular': { target: 'http://localhost:8080', changeOrigin: true },
      '/favicon.ico': { target: 'http://localhost:8080', changeOrigin: true },
    },
  },
})