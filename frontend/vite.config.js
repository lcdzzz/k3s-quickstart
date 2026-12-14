import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      // 全程保留 /api 原始路径，不做 rewrite / StripPrefix
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
