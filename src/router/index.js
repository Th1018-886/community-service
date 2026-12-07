import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/user',
    name: 'UserList',
    component: () => import('../views/user/UserList.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
