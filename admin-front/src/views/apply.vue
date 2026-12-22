<template>
  <div class="page-card">
    <div class="page-toolbar">
      <div class="title">服务申请管理</div>
      <el-button @click="loadList">刷新</el-button>
      <el-button type="primary" @click="openAdd">新增服务申请</el-button>
    </div>

    <el-table :data="tableData" border stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="140" />
      <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
      <el-table-column prop="address" label="地址" min-width="140" />
      <el-table-column label="申请人" width="110">
        <template #default="scope">
          {{ userName(scope.row.userId) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="scope">
          <el-tag :type="statusType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="310" fixed="right">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === '待处理'"
            size="small"
            type="primary"
            @click="changeStatus(scope.row, '处理中')"
          >
            接单
          </el-button>
          <el-button
            v-if="scope.row.status === '处理中'"
            size="small"
            type="success"
            @click="changeStatus(scope.row, '已完成')"
          >
            完成
          </el-button>
          <el-button
            v-if="scope.row.status === '待处理' || scope.row.status === '处理中'"
            size="small"
            type="warning"
            @click="changeStatus(scope.row, '已驳回')"
          >
            驳回
          </el-button>
          <el-button size="small" @click="openEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑服务申请' : '新增服务申请'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="申请人">
          <el-select v-model="form.userId" placeholder="请选择居民" style="width: 100%">
            <el-option
              v-for="user in residents"
              :key="user.id"
              :label="`${user.username}（ID:${user.id}）`"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="例如：帮忙代取快递" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="3" placeholder="服务内容描述" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" placeholder="服务地址" />
        </el-form-item>
        <el-form-item label="状态">
          <el-tag :type="statusType(form.status || '待处理')">{{ form.status || '待处理' }}</el-tag>
          <span style="margin-left: 10px; color: #909399; font-size: 12px">
            状态请通过列表中的“接单 / 完成 / 驳回”按钮修改
          </span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  addServiceApply,
  deleteServiceApply,
  getServiceList,
  updateServiceApply
} from '@/api/service'
import { getUserList } from '@/api/user'

const tableData = ref([])
const users = ref([])
const dialogVisible = ref(false)
const emptyForm = () => ({
  id: null,
  title: '',
  content: '',
  address: '',
  status: '待处理',
  userId: null
})
const form = ref(emptyForm())

const residents = computed(() => users.value.filter((u) => u.role === 'USER'))

const statusType = (status) => {
  if (status === '待处理') return 'warning'
  if (status === '处理中') return 'primary'
  if (status === '已完成') return 'success'
  if (status === '已驳回') return 'danger'
  return 'info'
}

const userName = (id) => {
  const user = users.value.find((u) => u.id === id)
  return user ? user.username : (id ?? '-')
}

const loadUsers = async () => {
  try {
    const res = await getUserList()
    users.value = Array.isArray(res) ? res : []
  } catch (e) {
    users.value = []
  }
}

const loadList = async () => {
  try {
    const res = await getServiceList()
    tableData.value = Array.isArray(res) ? res : []
  } catch (e) {
    ElMessage.error('服务申请加载失败')
  }
}

const openAdd = () => {
  form.value = emptyForm()
  if (residents.value.length > 0) {
    form.value.userId = residents.value[0].id
  }
  dialogVisible.value = true
}

const openEdit = (row) => {
  form.value = { ...emptyForm(), ...row }
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!form.value.title || !form.value.title.trim()) {
    ElMessage.warning('请填写标题')
    return
  }
  if (form.value.userId === null || form.value.userId === undefined) {
    ElMessage.warning('请选择申请人')
    return
  }
  try {
    const ok = form.value.id
      ? await updateServiceApply(form.value)
      : await addServiceApply(form.value)
    if (ok === false) {
      ElMessage.error('保存失败')
      return
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    await loadList()
  } catch (e) {
    ElMessage.error('保存失败，请确认后端服务已启动')
  }
}

const changeStatus = async (row, status) => {
  try {
    await ElMessageBox.confirm(
      `确定把“${row.title}”的状态修改为“${status}”吗？系统会通知申请人。`,
      '状态流转',
      { type: 'warning' }
    )
    const ok = await updateServiceApply({ ...row, status })
    if (ok === false) {
      ElMessage.error('状态修改失败')
      return
    }
    ElMessage.success(`已更新为“${status}”，申请人会收到消息通知`)
    await loadList()
  } catch (e) {
    // 取消操作
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除服务申请“${row.title || row.id}”吗？`, '提示', {
      type: 'warning'
    })
    const ok = await deleteServiceApply(row.id)
    if (ok === false) {
      ElMessage.error('删除失败')
      return
    }
    ElMessage.success('删除成功')
    await loadList()
  } catch (e) {
    // 取消操作
  }
}

onMounted(async () => {
  await loadUsers()
  await loadList()
})
</script>
