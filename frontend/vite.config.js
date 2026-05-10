import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

/**
 * Vite 前端构建配置。
 *
 * @returns {import('vite').UserConfig} Vite 配置对象
 */
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
