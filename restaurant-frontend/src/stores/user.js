import { defineStore } from 'pinia'
import { login, register, getUserInfo } from '@/api/auth'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { getTokenByPath, saveTokenByRole, removeTokenByRole } from '@/constants/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getTokenByPath(router.currentRoute.value?.path || ''),
    userInfo: null
  }),
  
  actions: {
    async login(loginForm) {
      try {
        const res = await login(loginForm)
        const role = res.data.user?.role || 'USER'
        this.token = res.data.token
        this.userInfo = res.data.user
        saveTokenByRole(role, res.data.token)
        
        console.log('登录成功 - 用户信息:', this.userInfo)
        console.log('登录成功 - 用户角色:', this.userInfo.role)
        
        // 延迟跳转，确保状态已更新
        await new Promise(resolve => setTimeout(resolve, 300))
        
        if (this.userInfo.role === 'ADMIN') {
          console.log('跳转到管理后台')
          await router.push('/admin/dashboard')
        } else {
          console.log('跳转到用户首页')
          await router.push('/user/home')
        }
        
      } catch (error) {
        console.error('登录失败:', error)
        ElMessage.error(error.response?.data?.message || '登录失败')
        throw error
      }
    },
    
    async register(registerForm) {
      try {
        await register(registerForm)
        await router.push('/login')
      } catch (error) {
        console.error('注册失败:', error)
        ElMessage.error(error.response?.data?.message || '注册失败')
        throw error
      }
    },
    
    async loadUserInfo() {
      try {
        const res = await getUserInfo()
        this.userInfo = res.data
      } catch (error) {
        console.error('获取用户信息失败:', error)
        this.logout()
      }
    },
    
    logout() {
      const currentPath = router.currentRoute.value?.path || ''
      const roleToLogout = currentPath.startsWith('/admin')
        ? 'ADMIN'
        : currentPath.startsWith('/user')
          ? 'USER'
          : (this.userInfo?.role || 'USER')

      this.token = ''
      this.userInfo = null
      removeTokenByRole(roleToLogout)
      router.push('/login')
    }
  }
})