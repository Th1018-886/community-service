<template>
  <div class="auth-page">
    <div class="auth-hero">
      <div class="hero-badge">社区服务</div>
      <h1>居民注册</h1>
      <p>注册后即可提交社区服务申请</p>
    </div>

    <div class="auth-card">
      <h2>创建居民账号</h2>
      <label>用户名</label>
      <input v-model="form.username" placeholder="用于登录，不能重复" />
      <label>密码</label>
      <input v-model="form.password" type="password" placeholder="请设置密码" />
      <label>确认密码</label>
      <input v-model="form.confirmPassword" type="password" placeholder="再次输入密码" />
      <label>手机号</label>
      <input v-model="form.phone" placeholder="选填" inputmode="tel" />
      <label>身份证号</label>
      <input v-model="form.idCard" placeholder="选填" />
      <button class="primary-btn" :disabled="loading" @click="submit">
        {{ loading ? '注册中...' : '注册' }}
      </button>
      <div class="auth-foot">已有账号？<router-link to="/login">返回登录</router-link></div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api/user'
import { toast } from '@/utils/toast'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  idCard: ''
})

const submit = async () => {
  if (!form.username.trim()) {
    toast('请输入用户名', 'error')
    return
  }
  if (!form.password.trim()) {
    toast('请输入密码', 'error')
    return
  }
  if (form.password !== form.confirmPassword) {
    toast('两次输入的密码不一致', 'error')
    return
  }
  loading.value = true
  try {
    const ok = await register({
      username: form.username.trim(),
      password: form.password,
      phone: form.phone,
      idCard: form.idCard,
      role: 'USER'
    })
    if (ok === false) {
      toast('注册失败：用户名可能已存在', 'error')
      return
    }
    toast('注册成功，请登录')
    router.replace('/login')
  } catch (e) {
    toast('注册失败，请确认后端服务已启动', 'error')
  } finally {
    loading.value = false
  }
}
</script>
