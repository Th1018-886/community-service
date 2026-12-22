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
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/apply',
    name: 'Apply',
    component: () => import('@/views/Apply.vue')
  },
  {
    path: '/messages',
    name: 'Messages',
    component: () => import('@/views/Messages.vue')
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/home'
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

router.beforeEach((to) => {
  const user = getCurrentUser()
  if (!to.meta.public && !user) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.public && user) {
    return '/home'
  }
  return true
})

export default router
