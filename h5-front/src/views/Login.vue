<template>
  <div class="auth-page">
    <div class="auth-hero">
      <div class="hero-badge">社区服务</div>
      <h1>居民服务申请</h1>
      <p>提交需求 · 查看进度 · 接收通知</p>
    </div>

    <div class="auth-card">
      <h2>居民登录</h2>
      <label>用户名</label>
      <input
        v-model="form.username"
        placeholder="请输入用户名"
        autocomplete="username"
        @keyup.enter="submit"
      />
      <label>密码</label>
      <input
        v-model="form.password"
        type="password"
        placeholder="请输入密码"
        autocomplete="current-password"
        @keyup.enter="submit"
      />
      <button class="primary-btn" :disabled="loading" @click="submit">
        {{ loading ? '登录中...' : '登录' }}
      </button>
      <div class="auth-foot">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </div>
      <div class="demo-accounts">演示居民账号：zhangsan / 123456</div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { login } from '@/api/user'
import { setCurrentUser } from '@/utils/auth'
import { toast } from '@/utils/toast'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const form = reactive({
  username: 'zhangsan',
  password: '123456'
})

const submit = async () => {
  if (!form.username.trim() || !form.password.trim()) {
    toast('请输入用户名和密码', 'error')
    return
  }
  loading.value = true
  try {
    const user = await login(form)
    if (!user) {
      toast('用户名或密码错误', 'error')
      return
    }
    setCurrentUser(user)
    toast('登录成功')
    router.replace(route.query.redirect || '/home')
  } catch (e) {
    toast('登录失败，请确认后端服务已启动', 'error')
  } finally {
    loading.value = false
  }
}
</script>
