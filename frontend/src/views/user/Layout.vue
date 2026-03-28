<template>
  <div class="user-layout">
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/user/home')">
          <span class="logo-icon">🛒</span>
          <span class="logo-text">商品选购系统</span>
        </div>
        <nav class="nav">
          <router-link to="/user/home">首页</router-link>
          <router-link to="/user/cart">购物车</router-link>
          <router-link to="/user/favorites">收藏夹</router-link>
          <router-link to="/user/orders">我的订单</router-link>
        </nav>
        <el-dropdown trigger="click">
          <div class="dropdown-trigger">
            <div class="avatar">{{ user?.nickname?.charAt(0) }}</div>
            <span class="username">{{ user?.nickname }}</span>
            <el-icon><arrow-down /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'
import { storage } from '../../utils/storage'

const router = useRouter()
const user = computed(() => storage.getUser() || {})

const logout = () => {
  storage.removeUser()
  router.push('/login')
}
</script>

<style scoped>
.user-layout { min-height: 100vh; background: #f5f5f5; }
.header {
  background: #ffffff;
  border-bottom: 1px solid #e0e0e0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  position: sticky;
  top: 0;
  z-index: 100;
}
.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 30px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-weight: 700;
}
.logo-icon {
  font-size: 1.5rem;
}
.logo-text {
  font-size: 1.2rem;
  color: #e94560;
}
.nav {
  display: flex;
  gap: 8px;
  flex: 1;
  justify-content: center;
}
.nav a {
  color: #666;
  text-decoration: none;
  padding: 8px 20px;
  border-radius: 6px;
  transition: all 0.2s;
  font-size: 14px;
}
.nav a:hover {
  color: #e94560;
  background: #fef0f0;
}
.nav a.router-link-active {
  color: #e94560;
  background: #fef0f0;
  font-weight: 500;
}
.dropdown-trigger {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 6px;
  transition: background 0.2s;
}
.dropdown-trigger:hover {
  background: #f5f5f5;
}
.avatar {
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, #e94560, #ff6b6b);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 500;
  font-size: 14px;
}
.username {
  color: #333;
  font-size: 14px;
}
.dropdown-trigger .el-icon {
  color: #999;
  font-size: 12px;
}
.main {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
  min-height: calc(100vh - 64px);
}
:deep(.el-dropdown-menu__item) {
  background: #fff !important;
  color: #333 !important;
}
:deep(.el-dropdown-menu__item:hover),
:deep(.el-dropdown-menu__item:focus),
:deep(.el-dropdown-menu__item:not(.is-disabled):focus),
:deep(.el-dropdown-menu__item:not(.is-disabled):hover) {
  background: #fef0f0 !important;
  color: #e94560 !important;
}
:deep(.el-dropdown-menu__item:not(:hover):not(:focus)) {
  background: #fff !important;
  color: #333 !important;
}
</style>
