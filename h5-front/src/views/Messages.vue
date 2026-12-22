<template>
  <div>
    <div class="section-head">
      <span>我的消息</span>
      <button class="link-btn" @click="load">刷新</button>
    </div>

    <div v-if="loading" class="empty-state">加载中...</div>

    <template v-else>
      <article v-for="item in list" :key="item.id" class="message-card">
        <div class="message-icon">🔔</div>
        <div class="message-body">
          <p>{{ item.content }}</p>
          <span>{{ item.createTime }}</span>
        </div>
      </article>

      <div v-if="list.length === 0" class="empty-state">
        暂无消息。管理员把申请状态改为“处理中/已完成/已驳回”后，这里会收到通知。
      </div>
    </template>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getMyMessages } from '@/api/service'
import { getCurrentUser } from '@/utils/auth'
import { toast } from '@/utils/toast'

const user = getCurrentUser()
const list = ref([])
const loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    const res = await getMyMessages(user.id)
    list.value = Array.isArray(res) ? res : []
  } catch (e) {
    toast('消息加载失败', 'error')
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>
