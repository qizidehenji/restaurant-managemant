import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src')
    }
  },
  css: {
    preprocessorOptions: {
      scss: {
        api: 'modern-compiler'
      }
    }
  },
  server: {
    port: 3001,
    host: '0.0.0.0',
    cors: true,
    allowedHosts: [
      '.cpolar.cn',
      '.cpolar.top',
      '.cpolar.io',
      'localhost',
      '127.0.0.1',
      '0.0.0.0'
    ],
    hmr: {
      protocol: 'ws',
      host: 'localhost',
      port: 3001
    },
    proxy: {
      '/api': {
        target: process.env.VITE_DEV_API_TARGET || 'http://127.0.0.1:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
})
