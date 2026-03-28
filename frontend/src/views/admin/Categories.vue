<template>
  <div class="page-container">
    <div class="card">
      <div class="card-header">
        <h2 class="card-title">分类管理</h2>
        <el-button type="primary" size="small" @click="openDialog()">添加分类</el-button>
      </div>
      <el-table :data="categories" class="custom-table">
        <el-table-column prop="name" label="分类名称" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="sort" label="排序" width="100" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link size="small" class="edit-btn" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除该分类？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑分类' : '添加分类'" width="450px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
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
import { getCategories, addCategory, updateCategory, deleteCategory } from '../../api'

const categories = ref([])
const showDialog = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)
const form = ref({ name: '', description: '', sort: 0 })

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const loadData = async () => {
  const { data } = await getCategories()
  if (data.code === 200) categories.value = data.data
}

const openDialog = (row = null) => {
  isEdit.value = !!row
  editId.value = row?.id || null
  form.value = row 
    ? { name: row.name, description: row.description, sort: row.sort }
    : { name: '', description: '', sort: 0 }
  showDialog.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  const { data } = isEdit.value 
    ? await updateCategory(editId.value, form.value)
    : await addCategory(form.value)
  if (data.code === 200) {
    ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
    showDialog.value = false
    loadData()
  } else {
    ElMessage.error(data.msg)
  }
}

const handleDelete = async (id) => {
  const { data } = await deleteCategory(id)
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
.edit-btn { color: #e6a23c !important; }
</style>
