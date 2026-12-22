<template>
  <div>
    <section class="welcome-card">
      <div>
        <div class="welcome-hi">你好，{{ user?.username }}</div>
        <div class="welcome-sub">这里可以查看你提交的全部服务申请</div>
      </div>
      <router-link class="round-add" to="/apply">＋</router-link>
    </section>

    <div class="section-head">
      <span>我的服务申请</span>
      <button class="link-btn" @click="load">刷新</button>
    </div>

    <div v-if="loading" class="empty-state">加载中...</div>

    <template v-else>
      <article v-for="item in list" :key="item.id" class="service-card">
        <div class="card-head">
          <h3>{{ item.title || '未填写标题' }}</h3>
          <span class="status" :class="statusClass(item.status)">{{ item.status }}</span>
        </div>
        <p v-if="item.content" class="service-content">{{ item.content }}</p>
        <p class="service-meta">地址：{{ item.address || '未填写' }}</p>
        <p class="service-meta">申请人：{{ userName(item.userId) }}</p>
        <div class="card-actions">
          <button
            v-if="item.status === '待处理'"
            class="mini-btn"
            @click="goEdit(item.id)"
          >
            编辑
          </button>
          <button class="mini-btn danger" @click="remove(item)">删除</button>
        </div>
      </article>

      <div v-if="list.length === 0" class="empty-state">
        还没有服务申请，点击右上角“＋”提交一条吧
      </div>
    </template>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { deleteService, getMyServices } from '@/api/service'
import { getCurrentUser } from '@/utils/auth'
import { toast } from '@/utils/toast'

const router = useRouter()
const user = getCurrentUser()
const list = ref([])
const loading = ref(false)

const statusClass = (status) => {
  if (status === '待处理') return 'pending'
  if (status === '处理中') return 'progress'
  if (status === '已完成') return 'done'
  if (status === '已驳回') return 'rejected'
  return ''
}

const userName = (id) => (id === user.id ? user.username : `用户${id ?? '-'}`)

const load = async () => {
  loading.value = true
  try {
    const res = await getMyServices(user.id)
    list.value = Array.isArray(res) ? res : []
  } catch (e) {
    toast('服务申请加载失败', 'error')
  } finally {
    loading.value = false
  }
}

const goEdit = (id) => {
  router.push({ path: '/apply', query: { id } })
}

const remove = async (item) => {
  if (!window.confirm(`确定删除“${item.title || '这条申请'}”吗？`)) return
  try {
    const ok = await deleteService(item.id)
    if (ok === false) {
      toast('删除失败', 'error')
      return
    }
    toast('已删除')
    await load()
  } catch (e) {
    toast('删除失败', 'error')
  }
}

onMounted(load)
</script>
