<template>
    <div class="register-container">
      <!-- 背景动画 -->
      <div class="bg-animation">
        <div class="circle circle1"></div>
        <div class="circle circle2"></div>
        <div class="circle circle3"></div>
      </div>
  
      <div class="register-content">
        <el-card class="register-card" shadow="always">
          <div class="card-header">
            <div class="logo">🍽️</div>
            <h2>创建账号</h2>
            <p>Join us and enjoy delicious food</p>
          </div>
          
          <el-form :model="registerForm" :rules="rules" ref="formRef" class="register-form">
            <el-form-item prop="username">
              <el-input 
                v-model="registerForm.username" 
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
                v-model="registerForm.password"
                type="password"
                placeholder="请输入密码（至少6位）"
                size="large"
                show-password
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="请再次输入密码"
                size="large"
                show-password
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item prop="realName">
              <el-input 
                v-model="registerForm.realName" 
                placeholder="请输入真实姓名"
                size="large"
              >
                <template #prefix>
                  <el-icon><UserFilled /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item prop="phone">
              <el-input 
                v-model="registerForm.phone" 
                placeholder="请输入手机号"
                size="large"
              >
                <template #prefix>
                  <el-icon><Phone /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item>
              <el-button 
                type="primary" 
                @click="handleRegister" 
                :loading="loading" 
                size="large"
                class="register-btn"
              >
                <span v-if="!loading">注 册</span>
                <span v-else>注册中...</span>
              </el-button>
            </el-form-item>
            
            <div class="form-footer">
              <span>已有账号？</span>
              <el-link type="primary" @click="toLogin">立即登录</el-link>
            </div>
          </el-form>
        </el-card>
      </div>
    </div>
  </template>
  
  <script setup>
  import { ref } from 'vue'
  import { useRouter } from 'vue-router'
  import { useUserStore } from '@/stores/user'
  import { ElMessage } from 'element-plus'
  import { User, Lock, UserFilled, Phone } from '@element-plus/icons-vue'
  
  const router = useRouter()
  const userStore = useUserStore()
  
  const formRef = ref()
  const loading = ref(false)
  
  const registerForm = ref({
    username: '',
    password: '',
    confirmPassword: '',
    realName: '',
    phone: ''
  })
  
  const validateConfirmPassword = (rule, value, callback) => {
    if (value === '') {
      callback(new Error('请再次输入密码'))
    } else if (value !== registerForm.value.password) {
      callback(new Error('两次输入密码不一致'))
    } else {
      callback()
    }
  }
  
  const rules = {
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
    ],
    confirmPassword: [
      { required: true, validator: validateConfirmPassword, trigger: 'blur' }
    ],
    realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
    phone: [
      { required: true, message: '请输入手机号', trigger: 'blur' },
      { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
    ]
  }
  
  const handleRegister = async () => {
    await formRef.value.validate(async (valid) => {
      if (valid) {
        loading.value = true
        try {
          const { confirmPassword, ...data } = registerForm.value
          await userStore.register(data)
          ElMessage.success('注册成功，请登录')
        } catch (error) {
          console.error(error)
        } finally {
          loading.value = false
        }
      }
    })
  }
  
  const toLogin = () => {
    router.push('/login')
  }
  </script>
  
  <style scoped>
  .register-container {
    --login-bg: #0b0e14;
    --login-bg-soft: #12151c;
    --login-surface: #1a1d26;
    --login-surface-deep: #13161f;
    --login-accent: #22d3ee;
    --login-accent-bright: #00e5ff;
    --login-text: #f8fafc;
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
  
  .register-content {
    position: relative;
    z-index: 1;
    width: 90%;
    max-width: 500px;
  }
  
  .register-card {
    --el-card-bg-color: var(--login-surface);
    border-radius: var(--app-radius-lg, 16px);
    overflow: hidden;
    border: 1px solid var(--login-border);
    background: var(--login-surface);
    box-shadow: 0 24px 48px -12px rgba(0, 0, 0, 0.55), 0 0 0 1px rgba(34, 211, 238, 0.06);
  }

  .register-card :deep(.el-card__body) {
    background: var(--login-surface-deep);
    padding: 32px 28px 28px;
  }
  
  .card-header {
    text-align: center;
    margin-bottom: 30px;
  }
  
  .logo {
    font-size: 60px;
    margin-bottom: 15px;
    animation: bounce 2s infinite;
  }
  
  @keyframes bounce {
    0%, 100% {
      transform: translateY(0);
    }
    50% {
      transform: translateY(-10px);
    }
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
  
  .register-form :deep(.el-form-item) {
    margin-bottom: 20px;
  }
  
  .register-form :deep(.el-input__wrapper) {
    padding: 12px 15px;
    border-radius: 8px;
    background-color: var(--login-surface-deep);
    box-shadow: 0 0 0 1px var(--login-border) inset;
  }

  .register-form :deep(.el-input__wrapper:hover),
  .register-form :deep(.el-input__wrapper.is-focus) {
    box-shadow: 0 0 0 1px rgba(34, 211, 238, 0.35) inset;
  }

  .register-form :deep(.el-input__inner) {
    color: var(--login-text);
  }

  .register-form :deep(.el-input__inner::placeholder) {
    color: var(--login-placeholder);
  }

  .register-form :deep(.el-icon) {
    color: #b8c8dc;
  }
  
  .register-btn.el-button--primary {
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
  
  .register-btn.el-button--primary:hover,
  .register-btn.el-button--primary:focus {
    color: #0b0e14 !important;
    background-image: linear-gradient(135deg, var(--login-accent-bright) 0%, var(--login-accent) 100%) !important;
    filter: brightness(1.05);
    transform: translateY(-2px);
    box-shadow: 0 8px 28px rgba(34, 211, 238, 0.35);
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
  </style>