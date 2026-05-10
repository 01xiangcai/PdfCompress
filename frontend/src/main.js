import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './assets/base.css'
import App from './App.vue'

/**
 * 初始化 Vue 应用并挂载到页面。
 *
 * @returns {void}
 */
function bootstrap() {
  createApp(App).use(ElementPlus).mount('#app')
}

bootstrap()
