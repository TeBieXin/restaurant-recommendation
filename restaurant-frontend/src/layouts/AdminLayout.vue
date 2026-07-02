<template>
    <div class="admin-layout">
      <el-container>
        <el-aside width="232px" class="aside">
          <div class="logo">
            <span class="logo-emoji" aria-hidden="true">📊</span>
            <span class="logo-title">管理后台</span>
          </div>
          
          <el-menu
            :default-active="activeMenu"
            background-color="transparent"
            text-color="#94a3b8"
            active-text-color="#ffedd5"
            @select="handleMenuSelect"
            class="menu"
          >
            <el-menu-item index="/admin/dashboard">
              <el-icon><DataAnalysis /></el-icon>
              <span>数据统计</span>
            </el-menu-item>
            
            <el-menu-item index="/admin/category">
              <el-icon><Folder /></el-icon>
              <span>分类管理</span>
            </el-menu-item>
            
            <el-menu-item index="/admin/dish">
              <el-icon><Food /></el-icon>
              <span>菜品管理</span>
            </el-menu-item>
            
            <el-menu-item index="/admin/order">
              <el-icon><List /></el-icon>
              <span>订单管理</span>
            </el-menu-item>

            <el-menu-item index="/admin/user">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </el-menu-item>

            <el-menu-item index="/admin/feedback">
              <el-icon><ChatDotRound /></el-icon>
              <span>反馈管理</span>
            </el-menu-item>

            <el-menu-item index="/admin/system">
              <el-icon><Setting /></el-icon>
              <span>系统设置</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        
        <el-container>
          <el-header class="header">
            <div class="header-title">{{ getPageTitle() }}</div>
            <div class="header-right">
              <el-dropdown>
                <span class="el-dropdown-link">
                  <el-icon><User /></el-icon>
                  {{ userStore.userInfo?.realName }}
                  <el-icon class="el-icon--right"><arrow-down /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </el-header>
          
          <el-main class="main">
            <router-view />
          </el-main>
        </el-container>
      </el-container>
    </div>
  </template>
  
  <script setup>
  import { computed } from 'vue'
  import { useRouter, useRoute } from 'vue-router'
  import { useUserStore } from '@/stores/user'
  import { DataAnalysis, User, Folder, Food, List, ArrowDown, ChatDotRound, Setting } from '@element-plus/icons-vue'
  
  const router = useRouter()
  const route = useRoute()
  const userStore = useUserStore()
  
  const activeMenu = computed(() => route.path)
  
  const handleMenuSelect = (index) => {
    router.push(index)
  }
  
  const logout = () => {
    userStore.logout()
  }
  
  const getPageTitle = () => {
    const titleMap = {
      '/admin/dashboard': '数据统计',
      '/admin/category': '分类管理',
      '/admin/dish': '菜品管理',
      '/admin/order': '订单管理',
      '/admin/user': '用户管理',
      '/admin/feedback': '反馈管理',
      '/admin/system': '系统设置'
    }
    return titleMap[route.path] || '管理后台'
  }
  </script>
  
  <style scoped>
  .admin-layout {
    width: 100%;
    height: 100vh;
  }
  
  .el-container {
    height: 100%;
  }
  
  .aside {
    background: linear-gradient(180deg, #0f172a 0%, #1e293b 55%, #0f172a 100%);
    color: #fff;
    border-right: 1px solid rgba(255, 255, 255, 0.06);
  }
  
  .logo {
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: flex-start;
    gap: 10px;
    padding: 0 22px;
    font-size: 16px;
    font-weight: 700;
    color: #f8fafc;
    letter-spacing: -0.02em;
    border-bottom: 1px solid rgba(255, 255, 255, 0.08);
    background: rgba(0, 0, 0, 0.2);
  }

  .logo-emoji {
    font-size: 22px;
    line-height: 1;
  }

  .logo-title {
    background: linear-gradient(90deg, #fdba74, #fb923c);
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
  }
  
  .menu {
    border-right: none;
    background: transparent !important;
    padding: 12px 10px;
  }
  
  :deep(.el-menu-item) {
    color: #94a3b8;
    border-radius: 12px;
    margin-bottom: 4px;
    height: 48px;
    font-weight: 500;
  }
  
  :deep(.el-menu-item:hover) {
    background: rgba(255, 255, 255, 0.06) !important;
    color: #f1f5f9;
  }
  
  :deep(.el-menu-item.is-active) {
    background: linear-gradient(90deg, rgba(234, 88, 12, 0.35), rgba(234, 88, 12, 0.12)) !important;
    color: #ffedd5 !important;
    box-shadow: 0 0 0 1px rgba(251, 146, 60, 0.35);
  }
  
  .header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    height: 64px !important;
    padding: 0 28px;
    background: rgba(255, 255, 255, 0.82);
    backdrop-filter: blur(12px);
    -webkit-backdrop-filter: blur(12px);
    border-bottom: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
  }
  
  .header-title {
    font-size: 17px;
    font-weight: 700;
    color: var(--app-text, #18181b);
    letter-spacing: -0.02em;
  }
  
  .el-dropdown-link {
    cursor: pointer;
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 14px;
    border-radius: 999px;
    color: var(--app-text-secondary, #52525b);
    font-weight: 500;
    font-size: 14px;
    border: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
    transition: border-color 0.2s, color 0.2s;
  }
  
  .el-dropdown-link:hover {
    color: var(--el-color-primary);
    border-color: var(--el-color-primary-light-5);
  }
  
  .main {
    background: transparent;
    padding: 24px 28px 32px;
    overflow-y: auto;
  }
  </style>