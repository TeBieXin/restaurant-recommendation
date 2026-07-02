<template>
    <div class="admin-layout">
      <h1>管理员后台</h1>
      <p>欢迎，{{ userStore.userInfo?.realName }}</p>
      <el-button @click="logout">退出登录</el-button>
      <router-view />
    </div>
  </template>
  
  <script setup>
  import { useUserStore } from '@/stores/user'
  
  const userStore = useUserStore()
  
  const logout = () => {
    userStore.logout()
  }
  </script>
  
  <style scoped>
  .admin-layout {
    padding: 20px;
    text-align: center;
  }
  </style>