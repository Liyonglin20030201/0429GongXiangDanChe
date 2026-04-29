import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/layout/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'DashboardIndex',
        component: () => import('@/views/dashboard/Index.vue'),
        meta: { title: '首页', requiresAuth: true }
      }
    ]
  },
  {
    path: '/rental',
    name: 'Rental',
    component: () => import('@/views/layout/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'RentalIndex',
        component: () => import('@/views/rental/Index.vue'),
        meta: { title: '借还车', requiresAuth: true }
      }
    ]
  },
  {
    path: '/orders',
    name: 'Orders',
    component: () => import('@/views/layout/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'OrdersIndex',
        component: () => import('@/views/orders/Index.vue'),
        meta: { title: '我的订单', requiresAuth: true }
      }
    ]
  },
  {
    path: '/stations',
    name: 'Stations',
    component: () => import('@/views/layout/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'StationsIndex',
        component: () => import('@/views/stations/Index.vue'),
        meta: { title: '站点管理', requiresAuth: true }
      }
    ]
  },
  {
    path: '/bikes',
    name: 'Bikes',
    component: () => import('@/views/layout/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'BikesIndex',
        component: () => import('@/views/bikes/Index.vue'),
        meta: { title: '车辆管理', requiresAuth: true }
      }
    ]
  },
  {
    path: '/users',
    name: 'Users',
    component: () => import('@/views/layout/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'UsersIndex',
        component: () => import('@/views/users/Index.vue'),
        meta: { title: '用户管理', requiresAuth: true }
      }
    ]
  },
  {
    path: '/analysis',
    name: 'Analysis',
    component: () => import('@/views/layout/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'AnalysisIndex',
        component: () => import('@/views/analysis/Index.vue'),
        meta: { title: '数据分析', requiresAuth: true }
      }
    ]
  },
  {
    path: '/abnormal',
    name: 'Abnormal',
    component: () => import('@/views/layout/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'AbnormalIndex',
        component: () => import('@/views/abnormal/Index.vue'),
        meta: { title: '异常管理', requiresAuth: true }
      }
    ]
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/layout/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'ProfileIndex',
        component: () => import('@/views/profile/Index.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title || '高校共享单车管理系统'
  
  const userStore = useUserStore()
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !token && !userStore.isLoggedIn) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && token) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
