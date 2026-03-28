import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import './style.css'

const app = createApp(App)
app.use(ElementPlus, { 
  locale: zhCn,
  // 配置Message居中显示
  message: {
    customClass: 'center-message'
  }
})
app.use(router)
app.mount('#app')
