<template>
    <div class="user-layout">
      <el-container>
        <el-header class="header">
          <div class="logo" @click="router.push('/user/home')">
            <span class="logo-mark" aria-hidden="true">🍽️</span>
            <span class="logo-text">网上订餐</span>
          </div>
          
          <el-menu
            mode="horizontal"
            :default-active="activeMenu"
            background-color="transparent"
            text-color="#52525b"
            active-text-color="#ea580c"
            @select="handleMenuSelect"
            class="menu"
          >
            <el-menu-item index="/user/home">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </el-menu-item>

            <el-menu-item index="/user/recommend">
            <el-icon><MagicStick /></el-icon>
            <span>智能推荐</span>
            </el-menu-item>

            <el-menu-item index="/user/cart">
              <el-badge :value="cartCount" :hidden="cartCount === 0">
                <el-icon><ShoppingCart /></el-icon>
              </el-badge>
              <span style="margin-left: 8px;">购物车</span>
            </el-menu-item>
            
            <el-menu-item index="/user/order">
              <el-icon><List /></el-icon>
              <span>我的订单</span>
            </el-menu-item>

            <el-menu-item index="/user/feedback">
              <el-icon><ChatDotRound /></el-icon>
              <span>我的反馈</span>
            </el-menu-item>

            <el-menu-item index="/user/wallet">
              <el-icon><Money /></el-icon>
              <span>我的钱包</span>
            </el-menu-item>
          </el-menu>
          
          <div class="user-info">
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
    </div>
  </template>
  
  <script setup>
  import { ref, computed, onMounted } from 'vue'
  import { useRouter, useRoute } from 'vue-router'
  import { useUserStore } from '@/stores/user'
  import { getCartList } from '@/api/cart'
  import { HomeFilled, ShoppingCart, List, User, ArrowDown, MagicStick, ChatDotRound, Money } from '@element-plus/icons-vue'  

  const router = useRouter()
  const route = useRoute()
  const userStore = useUserStore()
  
  const activeMenu = computed(() => {
    const path = route.path
    if (path.startsWith('/user/home')) return '/user/home'
    if (path.startsWith('/user/recommend')) return '/user/recommend'  // 添加这行
    if (path.startsWith('/user/cart')) return '/user/cart'
    if (path.startsWith('/user/order')) return '/user/order'
    if (path.startsWith('/user/feedback')) return '/user/feedback'
    if (path.startsWith('/user/wallet')) return '/user/wallet'
    return '/user/home'
  })
  
  const cartCount = ref(0)
  
  const loadCartCount = async () => {
    try {
      const res = await getCartList()
      cartCount.value = res.data.length
    } catch (error) {
      console.error('获取购物车失败:', error)
    }
  }
  
  const handleMenuSelect = (index) => {
    router.push(index)
  }
  
  const logout = () => {
    userStore.logout()
  }
  
  onMounted(() => {
    loadCartCount()
  })
  </script>
  
  <style scoped>
  .user-layout {
    width: 100%;
    height: 100vh;
  }
  
  .el-container {
    height: 100%;
  }
  
  .header {
    display: flex;
    align-items: center;
    height: 64px !important;
    padding: 0 28px;
    background: rgba(255, 255, 255, 0.78);
    backdrop-filter: blur(14px);
    -webkit-backdrop-filter: blur(14px);
    border-bottom: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
    box-shadow: 0 1px 0 rgba(255, 255, 255, 0.8) inset;
  }
  
  .logo {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-right: 40px;
    white-space: nowrap;
    cursor: pointer;
    user-select: none;
    transition: opacity 0.2s;
  }

  .logo:hover {
    opacity: 0.88;
  }

  .logo-mark {
    font-size: 26px;
    line-height: 1;
  }

  .logo-text {
    font-size: 18px;
    font-weight: 700;
    letter-spacing: -0.02em;
    background: var(--app-gradient, linear-gradient(135deg, #ea580c, #9a3412));
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
  }
  
  .menu {
    flex: 1;
    border-bottom: none;
    --el-menu-horizontal-height: 64px;
    background: transparent !important;
  }

  .menu.el-menu--horizontal {
    border-bottom: none !important;
  }

  .menu :deep(.el-menu-item) {
    border-radius: 10px;
    margin: 0 4px;
    font-weight: 500;
  }

  .menu :deep(.el-menu-item.is-active) {
    color: var(--el-color-primary) !important;
    background: var(--el-color-primary-light-9) !important;
  }
  
  .user-info {
    margin-left: 16px;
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
    background: rgba(255, 255, 255, 0.6);
    transition: border-color 0.2s, color 0.2s, box-shadow 0.2s;
  }
  
  .el-dropdown-link:hover {
    color: var(--el-color-primary);
    border-color: var(--el-color-primary-light-5);
    box-shadow: 0 4px 14px rgba(234, 88, 12, 0.12);
  }
  
  .main {
    background: transparent;
    padding: 24px 28px 32px;
    overflow-y: auto;
  }
  </style>