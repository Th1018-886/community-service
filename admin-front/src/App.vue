<template>
  <router-view v-if="isPublic" />

  <div v-else class="admin-shell">
    <header class="topbar">
      <div class="brand">社区服务管理系统</div>
      <el-menu
        mode="horizontal"
        :default-active="route.path"
        router
        :ellipsis="false"
        class="nav-menu"
      >
        <el-menu-item index="/userList">用户管理</el-menu-item>
        <el-menu-item index="/apply">服务申请</el-menu-item>
        <el-menu-item index="/message">消息管理</el-menu-item>
      </el-menu>
      <div class="account">
        <span>当前管理员：{{ currentUser?.username }}</span>
        <el-button link type="primary" @click="logout">退出登录</el-button>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { clearCurrentUser, getCurrentUser } from '@/utils/auth'

const route = useRoute()
const router = useRouter()

const currentUser = ref(getCurrentUser())
const isPublic = computed(() => Boolean(route.meta.public))

// 登录/退出后路由会变化，这里重新读取一次本地登录信息
watch(
  () => route.fullPath,
  () => {
    currentUser.value = getCurrentUser()
  }
)

const logout = async () => {
  await ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
  clearCurrentUser()
  router.push('/login')
}
</script>
