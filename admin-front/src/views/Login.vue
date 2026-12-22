<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2>社区服务管理系统</h2>
      <el-form :model="form" label-position="top" @submit.prevent="submit">
        <el-form-item label="管理员账号">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            size="large"
            @keyup.enter="submit"
          />
        </el-form-item>
        <el-form-item label="密码">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            placeholder="请输入密码"
            size="large"
            @keyup.enter="submit"
          />
        </el-form-item>
      </el-form>
      <el-button type="primary" size="large" :loading="loading" @click="submit">登录</el-button>
      <p class="hint">演示账号：admin / 123456</p>
      <p class="hint">
        居民端入口：<a :href="h5Url" target="_blank">点击打开 H5</a>
      </p>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api/user'
import { setCurrentUser } from '@/utils/auth'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const form = reactive({
  username: 'admin',
  password: '123456'
})

// 本地开发时居民端默认跑在 5174，部署后统一由 Nginx 提供 /h5/
const h5Url = import.meta.env.DEV ? 'http://localhost:5174/h5/' : '/h5/'

const submit = async () => {
  if (!form.username.trim() || !form.password.trim()) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const user = await login(form)
    if (!user) {
      ElMessage.error('用户名或密码错误')
      return
    }
    if (user.role !== 'ADMIN') {
      ElMessage.error('该账号不是管理员，请使用居民端登录')
      return
    }
    setCurrentUser(user)
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/userList')
  } catch (e) {
    ElMessage.error('登录失败，请确认后端服务已启动')
  } finally {
    loading.value = false
  }
}
</script>
