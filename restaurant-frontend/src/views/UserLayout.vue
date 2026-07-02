<template>
    <div class="user-layout">
      <el-container>
        <!-- 顶部导航 -->
        <el-header class="header">
          <div class="header-container">
            <!-- Logo -->
            <div class="logo" @click="$router.push('/user/home')">
              <span class="logo-icon">🍽️</span>
              <span class="logo-text">美食订餐</span>
            </div>
            
            <!-- 导航菜单 -->
            <el-menu
              mode="horizontal"
              :default-active="activeMenu"
              @select="handleMenuSelect"
              class="nav-menu"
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
                <el-badge :value="cartCount" :hidden="cartCount === 0" class="cart-badge">
                  <el-icon><ShoppingCart /></el-icon>
                </el-badge>
                <span>购物车</span>
              </el-menu-item>
              
              <el-menu-item index="/user/order">
                <el-icon><List /></el-icon>
                <span>我的订单</span>
              </el-menu-item>
            </el-menu>
            
            <!-- 用户信息 -->
            <div class="user-info">
              <el-dropdown trigger="click">
                <div class="user-avatar">
                  <el-avatar :size="36">
                    <el-icon :size="20"><User /></el-icon>
                  </el-avatar>
                  <span class="username">{{ userStore.userInfo?.realName }}</span>
                  <el-icon class="el-icon--right"><arrow-down /></el-icon>
                </div>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="toProfile">
                      <el-icon><User /></el-icon>
                      <span>个人中心</span>
                    </el-dropdown-item>
                    <el-dropdown-item divided @click="logout">
                      <el-icon><SwitchButton /></el-icon>
                      <span>退出登录</span>
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </el-header>
        
        <!-- 主内容 -->
        <el-main class="main">
          <router-view v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
  
        <!-- 底部 -->
        <el-footer class="footer">
          <div class="footer-content">
            <p>© 2024 美食订餐系统 · 让美食触手可及</p>
            <p class="footer-links">
              <span>关于我们</span>
              <span>·</span>
              <span>联系方式</span>
              <span>·</span>
              <span>服务条款</span>
            </p>
          </div>
        </el-footer>
      </el-container>
    </div>
  </template>
  
  <script setup>
  import { ref, computed, onMounted, watch } from 'vue'
  import { useRouter, useRoute } from 'vue-router'
  import { useUserStore } from '@/stores/user'
  import { getCartList } from '@/api/cart'
  import { 
    HomeFilled, 
    ShoppingCart, 
    List, 
    User, 
    ArrowDown,
    MagicStick,
    SwitchButton
  } from '@element-plus/icons-vue'
  
  const router = useRouter()
  const route = useRoute()
  const userStore = useUserStore()
  
  const activeMenu = computed(() => {
    const path = route.path
    if (path.startsWith('/user/home')) return '/user/home'
    if (path.startsWith('/user/recommend')) return '/user/recommend'
    if (path.startsWith('/user/cart')) return '/user/cart'
    if (path.startsWith('/user/order')) return '/user/order'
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
  
  const toProfile = () => {
    router.push('/user/profile')
  }
  
  const logout = () => {
    userStore.logout()
  }
  
  watch(() => route.path, (newPath) => {
    if (newPath.startsWith('/user/')) {
      loadCartCount()
    }
  })
  
  onMounted(() => {
    loadCartCount()
  })
  </script>
  
  <style scoped>
  .user-layout {
    width: 100%;
    min-height: 100vh;
    display: flex;
    flex-direction: column;
  }
  
  .el-container {
    min-height: 100vh;
    display: flex;
    flex-direction: column;
  }
  
  /* 头部 */
  .header {
    background: #fff;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    padding: 0 40px;
    position: sticky;
    top: 0;
    z-index: 1000;
  }
  
  .header-container {
    max-width: 1400px;
    margin: 0 auto;
    display: flex;
    align-items: center;
    height: 100%;
  }
  
  .logo {
    display: flex;
    align-items: center;
    gap: 10px;
    cursor: pointer;
    user-select: none;
    margin-right: 50px;
  }
  
  .logo-icon {
    font-size: 32px;
    animation: rotate 20s linear infinite;
  }
  
  @keyframes rotate {
    from {
      transform: rotate(0deg);
    }
    to {
      transform: rotate(360deg);
    }
  }
  
  .logo-text {
    font-size: 22px;
    font-weight: bold;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
  }
  
  .nav-menu {
    flex: 1;
    border-bottom: none;
  }
  
  .nav-menu :deep(.el-menu-item) {
    font-size: 15px;
    padding: 0 20px;
    height: 60px;
    line-height: 60px;
  }
  
  .nav-menu :deep(.el-menu-item.is-active) {
    color: #667eea;
    border-bottom-color: #667eea;
  }
  
  .cart-badge {
    display: inline-flex;
  }
  
  .user-info {
    margin-left: 20px;
  }
  
  .user-avatar {
    display: flex;
    align-items: center;
    gap: 10px;
    cursor: pointer;
    padding: 5px 10px;
    border-radius: 20px;
    transition: all 0.3s;
  }
  
  .user-avatar:hover {
    background: #f5f7fa;
  }
  
  .username {
    font-size: 14px;
    color: #606266;
    max-width: 100px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  
  /* 主内容 */
  .main {
    flex: 1;
    background: #f5f7fa;
    padding: 30px;
    min-height: calc(100vh - 60px - 80px);
  }
  
  /* 页面切换动画 */
  .fade-enter-active,
  .fade-leave-active {
    transition: opacity 0.3s, transform 0.3s;
  }
  
  .fade-enter-from {
    opacity: 0;
    transform: translateY(10px);
  }
  
  .fade-leave-to {
    opacity: 0;
    transform: translateY(-10px);
  }
  
  /* 底部 */
  .footer {
    background: #fff;
    border-top: 1px solid #ebeef5;
    padding: 20px 40px;
  }
  
  .footer-content {
    max-width: 1400px;
    margin: 0 auto;
    text-align: center;
    color: #909399;
    font-size: 14px;
  }
  
  .footer-content p {
    margin: 5px 0;
  }
  
  .footer-links span {
    margin: 0 8px;
    cursor: pointer;
    transition: color 0.3s;
  }
  
  .footer-links span:hover {
    color: #667eea;
  }
  
  /* 响应式 */
  @media (max-width: 768px) {
    .header {
      padding: 0 20px;
    }
    
    .logo-text {
      display: none;
    }
    
    .username {
      display: none;
    }
    
    .main {
      padding: 15px;
    }
  }
  </style>