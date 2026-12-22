<template>
  <div>
    <div class="section-head">
      <span>{{ isEdit ? '编辑服务申请' : '提交服务申请' }}</span>
    </div>

    <div class="form-card">
      <label>标题 <em>*</em></label>
      <input v-model="form.title" placeholder="例如：帮忙代取快递" maxlength="100" />

      <label>内容</label>
      <textarea
        v-model="form.content"
        rows="4"
        placeholder="请描述具体需求，例如：11栋楼下取快递送到宿舍"
      />

      <label>地址</label>
      <input v-model="form.address" placeholder="例如：学校11栋" maxlength="100" />

      <div v-if="isEdit" class="status-line">
        当前状态：<span class="status" :class="statusClass(form.status)">{{ form.status }}</span>
      </div>

      <button class="primary-btn" :disabled="loading" @click="submit">
        {{ loading ? '提交中...' : (isEdit ? '保存修改' : '提交申请') }}
      </button>
      <p class="form-hint">提交后管理员会立即收到消息通知，管理员处理状态变化后你也会收到消息。</p>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { addService, getMyServices, updateService } from '@/api/service'
import { getCurrentUser } from '@/utils/auth'
import { toast } from '@/utils/toast'

const route = useRoute()
const router = useRouter()
const user = getCurrentUser()
const loading = ref(false)
const form = reactive({
  id: null,
  userId: user.id,
  title: '',
  content: '',
  address: '',
  status: '待处理'
})

const isEdit = computed(() => form.id !== null && form.id !== undefined)

const statusClass = (status) => {
  if (status === '待处理') return 'pending'
  if (status === '处理中') return 'progress'
  if (status === '已完成') return 'done'
  if (status === '已驳回') return 'rejected'
  return ''
}

onMounted(async () => {
  if (!route.query.id) return
  try {
    const res = await getMyServices(user.id)
    const item = (Array.isArray(res) ? res : []).find(
      (x) => String(x.id) === String(route.query.id)
    )
    if (!item) {
      toast('未找到这条服务申请', 'error')
      router.replace('/home')
      return
    }
    Object.assign(form, item)
  } catch (e) {
    toast('加载失败', 'error')
  }
})

const submit = async () => {
  if (!form.title.trim()) {
    toast('请填写标题', 'error')
    return
  }
  loading.value = true
  try {
    let ok
    if (isEdit.value) {
      ok = await updateService({ ...form })
    } else {
      ok = await addService({
        userId: user.id,
        title: form.title.trim(),
        content: form.content,
        address: form.address
      })
    }
    if (ok === false) {
      toast('提交失败', 'error')
      return
    }
    toast(isEdit.value ? '修改成功' : '提交成功，管理员已收到通知')
    router.replace('/home')
  } catch (e) {
    toast('提交失败，请确认后端服务已启动', 'error')
  } finally {
    loading.value = false
  }
}
</script>
