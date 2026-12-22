<template>
  <div class="page-card">
    <div class="page-toolbar">
      <div class="title">用户管理</div>
      <el-button type="primary" @click="openAdd">新增用户</el-button>
    </div>

    <el-table :data="tableData" border stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="username" label="用户名" min-width="120" />
      <el-table-column label="角色" width="110">
        <template #default="scope">
          <el-tag :type="scope.row.role === 'ADMIN' ? 'danger' : 'primary'">
            {{ scope.row.role === 'ADMIN' ? '管理员' : '居民' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" min-width="140" />
      <el-table-column prop="idCard" label="身份证号" min-width="190" />
      <el-table-column label="操作" width="170" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="openEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑用户' : '新增用户'"
      width="520px"
    >
      <el-form :model="form" label-width="90px">
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" placeholder="例如 zhangsan" />
        </el-form-item>
        <el-form-item label="密码" :required="!form.id">
          <el-input v-model="form.password" placeholder="新增时必填，编辑时保留原密码" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width: 100%">
            <el-option label="居民（USER）" value="USER" />
            <el-option label="管理员（ADMIN）" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="联系电话" />
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="form.idCard" placeholder="居民身份证号" />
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
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addUser, delUser, getUserList, updateUser } from '@/api/user'
import { getCurrentUser } from '@/utils/auth'

const tableData = ref([])
const dialogVisible = ref(false)
const currentUser = getCurrentUser()
const emptyForm = () => ({
  id: null,
  username: '',
  password: '',
  phone: '',
  role: 'USER',
  idCard: ''
})
const form = ref(emptyForm())

const loadData = async () => {
  try {
    const res = await getUserList()
    tableData.value = Array.isArray(res) ? res : []
  } catch (e) {
    ElMessage.error('用户列表加载失败')
  }
}

const openAdd = () => {
  form.value = emptyForm()
  dialogVisible.value = true
}

const openEdit = (row) => {
  form.value = { ...emptyForm(), ...row }
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!form.value.username || !form.value.username.trim()) {
    ElMessage.warning('请填写用户名')
    return
  }
  if (!form.value.id && (!form.value.password || !form.value.password.trim())) {
    ElMessage.warning('新增用户时必须填写密码')
    return
  }
  try {
    if (form.value.id) {
      const ok = await updateUser(form.value)
      if (ok === false) {
        ElMessage.error('修改失败')
        return
      }
      ElMessage.success('修改成功')
    } else {
      const ok = await addUser(form.value)
      if (ok === false) {
        ElMessage.error('新增失败：用户名可能已存在，或数据不完整')
        return
      }
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    await loadData()
  } catch (e) {
    ElMessage.error('保存失败，请确认后端服务已启动')
  }
}

const handleDelete = async (row) => {
  if (currentUser && row.id === currentUser.id) {
    ElMessage.warning('不能删除当前登录的管理员账号')
    return
  }
  try {
    await ElMessageBox.confirm(`确定删除用户“${row.username}”吗？`, '提示', {
      type: 'warning'
    })
    const ok = await delUser(row.id)
    if (ok === false) {
      ElMessage.error('删除失败')
      return
    }
    ElMessage.success('删除成功')
    await loadData()
  } catch (e) {
    // 用户点击取消不需要提示
  }
}

onMounted(loadData)
</script>
