<template>
  <div class="container">
    <el-button type="primary" @click="addDialog = true">新增用户</el-button>
    <el-table :data="userList" border style="margin-top:10px">
      <el-table-column label="id" prop="id" />
      <el-table-column label="用户名" prop="username" />
      <el-table-column label="手机号" prop="phone" />
      <el-table-column label="角色" prop="role" />
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button size="small" @click="openEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="delUser(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增弹窗 -->
    <el-dialog v-model="addDialog" title="新增用户">
      <el-form :model="addForm">
        <el-form-item label="用户名">
          <el-input v-model="addForm.username" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="addForm.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAdd">确定</el-button>
      </template>
    </el-dialog>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="editDialog" title="编辑用户">
      <el-form :model="editForm">
        <el-form-item label="用户名">
          <el-input v-model="editForm.username" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialog = false">取消</el-button>
        <el-button type="primary" @click="saveEdit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const userList = ref([])
const addDialog = ref(false)
const editDialog = ref(false)

const addForm = ref({
  username: '',
  phone: ''
})
const editForm = ref({
  id: '',
  username: '',
  phone: ''
})

// 获取列表：地址是 /user/list
const getUserList = async () => {
  const res = await axios.get('/user/list')
  userList.value = res.data
}

// 新增：POST /user
const saveAdd = async () => {
  await axios.post('/user', addForm.value)
  addDialog.value = false
  getUserList()
}

// 打开编辑
const openEdit = (row) => {
  editForm.value = { ...row }
  editDialog.value = true
}

// 保存修改：PUT /user/{id}
const saveEdit = async () => {
  await axios.put(`/user/${editForm.value.id}`, editForm.value)
  editDialog.value = false
  getUserList()
}

// 删除：DELETE /user/{id}
const delUser = async (id) => {
  await axios.delete(`/user/${id}`)
  getUserList()
}

onMounted(() => {
  getUserList()
})
</script>

<style scoped>
.container {
  padding: 20px;
}
</style>
