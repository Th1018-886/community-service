import { createRouter, createWebHistory } from 'vue-router'
import { getCurrentUser } from '@/utils/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    redirect: '/userList'
  },
  {
    path: '/userList',
    name: 'UserList',
    component: () => import('@/views/UserList.vue')
  },
  {
    path: '/apply',
    name: 'ServiceApply',
    component: () => import('@/views/apply.vue')
  },
  {
    path: '/message',
    name: 'MessageList',
    component: () => import('@/views/message.vue')
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/userList'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 管理员端路由守卫：未登录或不是管理员时只能停留在登录页
router.beforeEach((to) => {
  const user = getCurrentUser()
  if (!to.meta.public && (!user || user.role !== 'ADMIN')) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.path === '/login' && user && user.role === 'ADMIN') {
    return '/userList'
  }
  return true
})

export default router
