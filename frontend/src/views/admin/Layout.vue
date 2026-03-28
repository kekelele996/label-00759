<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="logo">
        <svg class="logo-icon" viewBox="0 0 24 24" fill="none" stroke="#e94560" stroke-width="2">
          <rect x="3" y="3" width="18" height="18" rx="3" />
          <path d="M9 9h6v6H9z" />
        </svg>
        <span>管理后台</span>
      </div>
      <el-menu :default-active="$route.path" router>
        <el-menu-item index="/admin/merchants">
          <span>商家管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/categories">
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/announcements">
          <span>公告管理</span>
        </el-menu-item>
      </el-menu>
    </aside>
    <div class="main-wrapper">
      <header class="top-header">
        <div class="breadcrumb">
          <span>首页</span>
          <span class="separator">/</span>
          <span>{{ currentPage }}</span>
        </div>
        <el-dropdown trigger="click">
          <div class="dropdown-trigger">
            <div class="avatar">{{ user?.nickname?.charAt(0) }}</div>
            <div class="user-detail">
              <span class="nickname">{{ user?.nickname }}</span>
            </div>
            <el-icon><arrow-down /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </header>
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'
import { storage } from '../../utils/storage'

const router = useRouter()
const route = useRoute()
const user = computed(() => storage.getUser() || {})

const pageMap = {
  '/admin/merchants': '商家管理',
  '/admin/categories': '分类管理',
  '/admin/announcements': '公告管理'
}
const currentPage = computed(() => pageMap[route.path] || '仪表盘')

const logout = () => {
  storage.removeUser()
  router.push('/login')
}
</script>

<style scoped>
.layout { display: flex; min-height: 100vh; }
.sidebar {
  width: 200px;
  background: #1a1a2e;
  display: flex;
  flex-direction: column;
}
.logo {
  padding: 20px;
  font-size: 1.2rem;
  font-weight: 700;
  color: #fff;
  border-bottom: 1px solid #2d2d44;
  display: flex;
  align-items: center;
  gap: 10px;
}
.logo-icon {
  width: 28px;
  height: 28px;
}
.main-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.top-header {
  height: 60px;
  background: #fff;
  border-bottom: 1px solid #e0e0e0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}
.breadcrumb {
  color: #666;
  font-size: 14px;
}
.breadcrumb .separator {
  margin: 0 8px;
  color: #999;
}
.avatar {
  width: 36px;
  height: 36px;
  background: #e94560;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 500;
}
.user-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.nickname {
  font-size: 14px;
  color: #333;
}
.dropdown-trigger {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 6px;
  transition: background 0.2s;
}
.dropdown-trigger:hover {
  background: #f5f5f5;
}
.dropdown-trigger .el-icon {
  color: #666;
}
.main-content {
  flex: 1;
  padding: 24px;
  background: #f5f5f5;
  overflow-y: auto;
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
