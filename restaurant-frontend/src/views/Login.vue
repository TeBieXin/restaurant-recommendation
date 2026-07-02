<template>
    <div class="login-container">
      <!-- 背景动画 -->
      <div class="bg-animation">
        <div class="circle circle1"></div>
        <div class="circle circle2"></div>
        <div class="circle circle3"></div>
      </div>
  
      <div class="login-content">
        <!-- 左侧信息 -->
        <div class="login-left">
          <div class="brand">
            <div class="brand-icon">🍽️</div>
            <h1>网上订餐系统</h1>
            <p>智能推荐 · 便捷点餐 · 极速配送</p>
          </div>
          <div class="features">
            <div class="feature-item">
              <el-icon :size="30"><Star /></el-icon>
              <h3>智能推荐</h3>
              <p>基于您的口味偏好，为您推荐美食</p>
            </div>
            <div class="feature-item">
              <el-icon :size="30"><ShoppingCart /></el-icon>
              <h3>便捷点餐</h3>
              <p>简单操作，轻松下单，省时省心</p>
            </div>
            <div class="feature-item">
              <el-icon :size="30"><Van /></el-icon>
              <h3>极速配送</h3>
              <p>专业配送团队，快速送达您的身边</p>
            </div>
          </div>
        </div>
  
        <!-- 右侧登录表单 -->
        <div class="login-right">
          <el-card class="login-card" shadow="always">
            <div class="card-header">
              <h2>欢迎登录</h2>
              <p>Welcome Back</p>
            </div>
            
            <el-form :model="loginForm" :rules="rules" ref="formRef" class="login-form">
              <el-form-item prop="username">
                <el-input 
                  v-model="loginForm.username" 
                  placeholder="请输入用户名"
                  size="large"
                  clearable
                >
                  <template #prefix>
                    <el-icon><User /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
              
              <el-form-item prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  size="large"
                  show-password
                  @keyup.enter="handleLogin"
                >
                  <template #prefix>
                    <el-icon><Lock /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
              
              <el-form-item>
                <el-button 
                  type="primary" 
                  @click="handleLogin" 
                  :loading="loading" 
                  size="large"
                  class="login-btn"
                >
                  <span v-if="!loading">登 录</span>
                  <span v-else>登录中...</span>
                </el-button>
              </el-form-item>
  
              <div class="quick-login">
                <el-divider>快速登录</el-divider>
                <div class="quick-btns">
                  <el-button @click="quickLoginAdmin" size="small" type="danger" plain>
                    <el-icon><UserFilled /></el-icon>
                    管理员
                  </el-button>
                  <el-button @click="quickLoginUser" size="small" type="success" plain>
                    <el-icon><User /></el-icon>
                    普通用户
                  </el-button>
                </div>
              </div>
              
              <div class="form-footer">
                <span>还没有账号？</span>
                <el-link type="primary" @click="toRegister">立即注册</el-link>
              </div>
            </el-form>
  
            <div class="test-accounts">
              <el-alert
                title="测试账号"
                type="info"
                :closable="false"
              >
                <div class="account-list">
                  <div class="account-item">
                    <el-tag type="danger" size="small">管理员</el-tag>
                    <span>admin / admin123</span>
                  </div>
                  <div class="account-item">
                    <el-tag type="success" size="small">用户</el-tag>
                    <span>user1 / admin123</span>
                  </div>
                </div>
              </el-alert>
            </div>
          </el-card>
        </div>
      </div>
    </div>
  </template>
  
  <script setup>
  import { ref } from 'vue'
  import { useRouter } from 'vue-router'
  import { useUserStore } from '@/stores/user'
  import { ElMessage } from 'element-plus'
  import { User, Lock, Star, ShoppingCart, Van, UserFilled } from '@element-plus/icons-vue'
  
  const router = useRouter()
  const userStore = useUserStore()
  
  const formRef = ref()
  const loading = ref(false)
  
  const loginForm = ref({
    username: '',
    password: ''
  })
  
  const rules = {
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
  }
  
  const handleLogin = async () => {
    if (!loginForm.value.username || !loginForm.value.password) {
      ElMessage.error('请输入用户名和密码')
      return
    }
    
    loading.value = true
    try {
      await userStore.login(loginForm.value)
      ElMessage.success('登录成功')
    } catch (error) {
      console.error(error)
    } finally {
      loading.value = false
    }
  }
  
  const quickLoginAdmin = () => {
    loginForm.value.username = 'admin'
    loginForm.value.password = 'admin123'
    handleLogin()
  }
  
  const quickLoginUser = () => {
    loginForm.value.username = 'user1'
    loginForm.value.password = 'admin123'
    handleLogin()
  }
  
  const toRegister = () => {
    router.push('/register')
  }
  </script>
  
  <style scoped>
  /* 参考：深海军蓝底 + 石板灰卡片 + 青色强调 */
  .login-container {
    --login-bg: #0b0e14;
    --login-bg-soft: #12151c;
    --login-surface: #1a1d26;
    --login-surface-deep: #13161f;
    --login-accent: #22d3ee;
    --login-accent-bright: #00e5ff;
    --login-text: #f8fafc;
    /* 次要文案提亮，避免在深色底上发灰、发闷 */
    --login-text-muted: #d1dae6;
    --login-text-tagline: #e8edf5;
    --login-placeholder: #9fb0c4;
    --login-border: rgba(148, 163, 184, 0.12);

    width: 100%;
    height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    background: radial-gradient(ellipse 120% 80% at 50% -20%, rgba(34, 211, 238, 0.06), transparent 50%),
      linear-gradient(180deg, var(--login-bg-soft) 0%, var(--login-bg) 100%);
    position: relative;
    overflow: hidden;
  }
  
  /* 背景动画 */
  .bg-animation {
    position: absolute;
    width: 100%;
    height: 100%;
    overflow: hidden;
  }
  
  .circle {
    position: absolute;
    border-radius: 50%;
    background: rgba(34, 211, 238, 0.05);
    animation: float 20s infinite;
  }
  
  .circle1 {
    width: 300px;
    height: 300px;
    top: -100px;
    left: -100px;
    animation-delay: 0s;
  }
  
  .circle2 {
    width: 200px;
    height: 200px;
    bottom: -50px;
    right: -50px;
    animation-delay: 5s;
  }
  
  .circle3 {
    width: 150px;
    height: 150px;
    top: 50%;
    left: 50%;
    animation-delay: 10s;
  }
  
  @keyframes float {
    0%, 100% {
      transform: translate(0, 0) scale(1);
    }
    33% {
      transform: translate(30px, -50px) scale(1.1);
    }
    66% {
      transform: translate(-20px, 30px) scale(0.9);
    }
  }
  
  .login-content {
    position: relative;
    z-index: 1;
    display: flex;
    max-width: 1200px;
    width: 90%;
    gap: 60px;
    align-items: center;
  }
  
  /* 左侧信息 */
  .login-left {
    flex: 1;
    color: var(--login-text);
  }
  
  .brand {
    margin-bottom: 60px;
  }
  
  .brand-icon {
    font-size: 80px;
    margin-bottom: 20px;
    animation: bounce 2s infinite;
  }
  
  @keyframes bounce {
    0%, 100% {
      transform: translateY(0);
    }
    50% {
      transform: translateY(-20px);
    }
  }
  
  .brand h1 {
    font-size: 48px;
    margin-bottom: 10px;
    font-weight: bold;
    text-shadow: 0 2px 12px rgba(0, 0, 0, 0.35);
  }
  
  .brand p {
    font-size: 18px;
    color: var(--login-text-tagline);
    letter-spacing: 0.02em;
  }
  
  .features {
    display: grid;
    gap: 30px;
  }
  
  .feature-item {
    display: flex;
    align-items: center;
    gap: 20px;
    padding: 20px;
    background: var(--login-surface);
    border-radius: 12px;
    border: 1px solid var(--login-border);
    backdrop-filter: blur(10px);
    transition: all 0.3s;
  }
  
  .feature-item:hover {
    border-color: rgba(34, 211, 238, 0.25);
    transform: translateX(10px);
  }
  
  .feature-item .el-icon {
    color: var(--login-accent);
  }
  
  .feature-item h3 {
    font-size: 20px;
    margin-bottom: 5px;
  }
  
  .feature-item p {
    font-size: 14px;
    color: var(--login-text-muted);
  }
  
  /* 右侧登录卡片 */
  .login-right {
    width: 450px;
  }
  
  .login-card {
    --el-card-bg-color: var(--login-surface);
    border-radius: var(--app-radius-lg, 16px);
    overflow: hidden;
    border: 1px solid var(--login-border);
    background: var(--login-surface);
    box-shadow: 0 24px 48px -12px rgba(0, 0, 0, 0.55), 0 0 0 1px rgba(34, 211, 238, 0.06);
  }

  .login-card :deep(.el-card__body) {
    background: var(--login-surface-deep);
    padding: 32px 28px 28px;
  }
  
  .card-header {
    text-align: center;
    margin-bottom: 30px;
  }
  
  .card-header h2 {
    font-size: 28px;
    color: var(--login-text);
    margin-bottom: 5px;
  }
  
  .card-header p {
    color: var(--login-text-muted);
    font-size: 14px;
  }
  
  .login-form {
    margin-top: 30px;
  }
  
  .login-form :deep(.el-form-item) {
    margin-bottom: 24px;
  }
  
  .login-form :deep(.el-input__wrapper) {
    padding: 12px 15px;
    border-radius: 8px;
    background-color: var(--login-surface-deep);
    box-shadow: 0 0 0 1px var(--login-border) inset;
  }

  .login-form :deep(.el-input__wrapper:hover),
  .login-form :deep(.el-input__wrapper.is-focus) {
    box-shadow: 0 0 0 1px rgba(34, 211, 238, 0.35) inset;
  }

  .login-form :deep(.el-input__inner) {
    color: var(--login-text);
  }

  .login-form :deep(.el-input__inner::placeholder) {
    color: var(--login-placeholder);
  }

  .login-form :deep(.el-icon) {
    color: #b8c8dc;
  }
  
  .login-btn.el-button--primary {
    width: 100%;
    height: 48px;
    font-size: 16px;
    border-radius: 8px;
    font-weight: 600;
    color: #0b0e14 !important;
    border: none !important;
    background-color: transparent !important;
    background-image: linear-gradient(135deg, var(--login-accent) 0%, #06b6d4 100%) !important;
  }

  .login-btn.el-button--primary:hover,
  .login-btn.el-button--primary:focus {
    color: #0b0e14 !important;
    background-image: linear-gradient(135deg, var(--login-accent-bright) 0%, var(--login-accent) 100%) !important;
    filter: brightness(1.05);
    transform: translateY(-2px);
    box-shadow: 0 8px 28px rgba(34, 211, 238, 0.35);
  }
  
  .quick-login {
    margin: 20px 0;
  }

  .quick-login :deep(.el-divider__text) {
    background-color: var(--login-surface-deep);
    color: var(--login-text-muted);
  }

  .quick-login :deep(.el-divider) {
    border-color: var(--login-border);
  }

  .quick-btns :deep(.el-button) {
    border-color: rgba(34, 211, 238, 0.35);
    color: var(--login-accent);
    background: transparent;
  }

  .quick-btns :deep(.el-button:hover) {
    background: rgba(34, 211, 238, 0.12);
    border-color: var(--login-accent);
    color: var(--login-accent-bright);
  }
  
  .quick-btns {
    display: flex;
    gap: 10px;
    justify-content: center;
  }
  
  .form-footer {
    text-align: center;
    margin-top: 20px;
    color: var(--login-text-muted);
    font-size: 14px;
  }

  .form-footer :deep(.el-link) {
    color: var(--login-accent);
    font-weight: 500;
  }

  .form-footer :deep(.el-link:hover) {
    color: var(--login-accent-bright);
  }
  
  .form-footer span {
    margin-right: 5px;
  }
  
  .test-accounts {
    margin-top: 20px;
  }
  
  .account-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
  
  .account-item {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 13px;
    color: var(--login-text-muted);
  }

  .test-accounts :deep(.el-alert) {
    background: rgba(34, 211, 238, 0.06);
    border: 1px solid rgba(34, 211, 238, 0.15);
  }

  .test-accounts :deep(.el-alert__title) {
    color: var(--login-text);
  }
  
  /* 响应式 */
  @media (max-width: 992px) {
    .login-left {
      display: none;
    }
    
    .login-content {
      justify-content: center;
    }
  }
  </style>