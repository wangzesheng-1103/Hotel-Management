import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layout/Layout.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '营收看板', icon: 'DataAnalysis', requiresAuth: true }
      },
      {
        path: 'room-types',
        name: 'RoomTypes',
        component: () => import('@/views/RoomTypes.vue'),
        meta: { title: '房型管理', icon: 'House', requiresAuth: true }
      },
      {
        path: 'rooms',
        name: 'Rooms',
        component: () => import('@/views/Rooms.vue'),
        meta: { title: '客房管理', icon: 'Key', requiresAuth: true }
      },
      {
        path: 'bookings',
        name: 'Bookings',
        component: () => import('@/views/Bookings.vue'),
        meta: { title: '预订管理', icon: 'Document', requiresAuth: true }
      },
      {
        path: 'check-in-out',
        name: 'CheckInOut',
        component: () => import('@/views/CheckInOut.vue'),
        meta: { title: '入住退房', icon: 'UserFilled', requiresAuth: true }
      },
      {
        path: 'customers',
        name: 'Customers',
        component: () => import('@/views/Customers.vue'),
        meta: { title: '客户管理', icon: 'User', requiresAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth) {
    // 需要登录的页面
    if (!token) {
      next('/login')
    } else {
      next()
    }
  } else {
    // 不需要登录的页面
    if (to.path === '/login' && token) {
      // 已登录用户访问登录页，跳转到首页
      next('/')
    } else {
      next()
    }
  }
})

export default router
