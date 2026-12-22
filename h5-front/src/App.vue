<template>
  <router-view v-if="isPublic" />

  <div v-else class="mobile-shell">
    <header class="mobile-header">
      <div>
        <div class="brand">社区服务</div>
        <div class="sub">居民服务申请与通知</div>
      </div>
      <div class="header-right">
        <span class="user-name">{{ user?.username }}</span>
        <button class="logout-btn" @click="logout">退出</button>
      </div>
    </header>

    <main class="mobile-main">
      <router-view />
    </main>

    <nav class="tabbar">
      <router-link to="/home">
        <span class="tab-icon">🏠</span>
        <span>首页</span>
      </router-link>
      <router-link to="/apply">
        <span class="tab-icon">＋</span>
        <span>提交申请</span>
      </router-link>
      <router-link to="/messages">
        <span class="tab-icon">🔔</span>
        <span>消息</span>
      </router-link>
    </nav>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { clearCurrentUser, getCurrentUser } from '@/utils/auth'

const route = useRoute()
const router = useRouter()
const user = ref(getCurrentUser())
const isPublic = computed(() => Boolean(route.meta.public))

watch(
  () => route.fullPath,
  () => {
    user.value = getCurrentUser()
  }
)

const logout = () => {
  if (!window.confirm('确定退出登录吗？')) return
  clearCurrentUser()
  router.replace('/login')
}
</script>
