<template>
  <div class="page-container">
    <div class="card">
      <div class="card-header">
        <h2 class="card-title">商家管理</h2>
        <el-button type="primary" size="small" @click="openDialog()">添加商家</el-button>
      </div>
      <el-table :data="merchants" class="custom-table">
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="商家名称" />
        <el-table-column prop="phone" label="联系电话" />
        <el-table-column prop="createTime" label="创建时间">
          <template #default="{ row }">
            {{ row.createTime?.replace('T', ' ') }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link size="small" class="edit-btn" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除该商家？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="table-footer">
        <span class="total">共 {{ total }} 条</span>
        <el-pagination v-model:current-page="page" :page-size="10" :total="total" @current-change="loadData" layout="prev, pager, next" small />
      </div>
    </div>
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑商家' : '添加商家'" width="450px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="密码" :prop="isEdit ? '' : 'password'">
          <el-input v-model="form.password" type="password" :placeholder="isEdit ? '不修改请留空' : '请输入密码'" />
        </el-form-item>
        <el-form-item label="商家名称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入商家名称" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMerchants, addMerchant, updateMerchant, deleteMerchant } from '../../api'

const merchants = ref([])
const page = ref(1)
const total = ref(0)
const showDialog = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)
const form = ref({ username: '', password: '', nickname: '', phone: '' })

const validatePhone = (_, value, callback) => {
  if (!value) {
    callback(new Error('请输入联系电话'))
  } else if (!/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入正确的手机号码'))
  } else {
    callback()
  }
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入商家名称', trigger: 'blur' }],
  phone: [{ required: true, validator: validatePhone, trigger: 'blur' }]
}

const loadData = async () => {
  const { data } = await getMerchants(page.value, 10)
  if (data.code === 200) {
    merchants.value = data.data.records
    total.value = data.data.total
  }
}

const openDialog = (row = null) => {
  isEdit.value = !!row
  editId.value = row?.id || null
  form.value = row 
    ? { username: row.username, password: '', nickname: row.nickname, phone: row.phone }
    : { username: '', password: '', nickname: '', phone: '' }
  showDialog.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  const { data } = isEdit.value 
    ? await updateMerchant(editId.value, form.value)
    : await addMerchant(form.value)
  if (data.code === 200) {
    ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
    showDialog.value = false
    loadData()
  } else {
    ElMessage.error(data.msg)
  }
}

const handleDelete = async (id) => {
  const { data } = await deleteMerchant(id)
  if (data.code === 200) {
    ElMessage.success('删除成功')
    loadData()
  }
}

onMounted(loadData)
</script>

<style scoped>
.page-container { padding: 0; }
.card { background: #fff; border-radius: 4px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); }
.card-header { display: flex; justify-content: space-between; align-items: center; padding: 16px 20px; border-bottom: 1px solid #f0f0f0; }
.card-title { font-size: 16px; font-weight: 500; color: #333; padding-left: 12px; border-left: 3px solid #e94560; margin: 0; }
.custom-table { --el-table-border-color: #f0f0f0; --el-table-header-bg-color: #fafafa; --el-table-header-text-color: #666; --el-table-text-color: #333; --el-table-row-hover-bg-color: #fafafa; margin: 0 20px; width: calc(100% - 40px); }
.custom-table :deep(th) { font-weight: 500; font-size: 13px; }
.custom-table :deep(td) { font-size: 13px; }
.table-footer { display: flex; justify-content: flex-end; align-items: center; padding: 12px 20px; gap: 16px; border-top: 1px solid #f0f0f0; }
.total { font-size: 13px; color: #999; }
.edit-btn { color: #e6a23c !important; }
</style>
