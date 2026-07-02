import { createRouter, createWebHistory } from 'vue-router'
import { getTokenByPath } from '@/constants/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue')
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/Register.vue')
    },
    {
      path: '/user',
      name: 'UserLayout',
      component: () => import('@/layouts/UserLayout.vue'),
      redirect: '/user/home',
      children: [
        {
          path: 'home',
          name: 'UserHome',
          component: () => import('@/views/user/Home.vue')
        },
        {
          path: 'cart',
          name: 'Cart',
          component: () => import('@/views/user/Cart.vue')
        },
        {
          path: 'order',
          name: 'OrderList',
          component: () => import('@/views/user/OrderList.vue')
        },
        {
          path: 'recommend',
          name: 'Recommend',
          component: () => import('@/views/user/Recommend.vue')
        },
        {
          path: 'feedback',
          name: 'UserFeedback',
          component: () => import('@/views/user/Feedback.vue')
        },
        {
          path: 'wallet',
          name: 'UserWallet',
          component: () => import('@/views/user/Wallet.vue')
        }
      ]
    },
    {
      path: '/admin',
      name: 'AdminLayout',
      component: () => import('@/layouts/AdminLayout.vue'),
      redirect: '/admin/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/views/admin/Dashboard.vue')
        },
        {
          path: 'category',
          name: 'CategoryManage',
          component: () => import('@/views/admin/CategoryManage.vue')
        },
        {
          path: 'dish',
          name: 'DishManage',
          component: () => import('@/views/admin/DishManage.vue')
        },
        {
          path: 'order',
          name: 'OrderManage',
          component: () => import('@/views/admin/OrderManage.vue')
        },
        {
          path: 'user',
          name: 'UserManage',
          component: () => import('@/views/admin/UserManage.vue')
        },
        {
          path: 'feedback',
          name: 'FeedbackManage',
          component: () => import('@/views/admin/FeedbackManage.vue')
        },
        {
          path: 'system',
          name: 'SystemSetting',
          component: () => import('@/views/admin/SystemSetting.vue')
        }
      ]
    },
    {
      path: '/',
      redirect: '/login'
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = getTokenByPath(to.path)
  
  console.log('路由守卫 - 目标路径:', to.path)
  console.log('路由守卫 - token:', token ? '存在' : '不存在')
  
  if (to.path === '/login' || to.path === '/register') {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router