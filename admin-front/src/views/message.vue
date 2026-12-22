<template>
  <div class="page-card">
    <div class="page-toolbar">
      <div class="title">消息通知</div>
      <el-button @click="loadList">刷新</el-button>
    </div>

    <p class="form-tip">
      居民在 H5 端提交服务申请后，这里会自动收到通知；管理员修改申请状态后，居民端也会收到通知。
    </p>

    <el-table :data="tableData" border stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="content" label="消息内容" min-width="320" />
      <el-table-column prop="createTime" label="时间" width="190" />
    </el-table>

    <el-empty v-if="tableData.length === 0" description="暂无消息" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getMessageList } from '@/api/message'
import { getCurrentUser } from '@/utils/auth'

const tableData = ref([])
const currentUser = getCurrentUser()

const loadList = async () => {
  if (!currentUser) return
  try {
    const res = await getMessageList(currentUser.id)
    tableData.value = Array.isArray(res) ? res : []
  } catch (e) {
    ElMessage.error('消息加载失败')
  }
}

onMounted(loadList)
</script>
