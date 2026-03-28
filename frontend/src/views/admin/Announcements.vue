<template>
  <div class="page-container">
    <div class="card">
      <div class="card-header">
        <h2 class="card-title">公告管理</h2>
        <el-button type="primary" size="small" @click="openDialog()">发布公告</el-button>
      </div>
      <el-table :data="announcements" class="custom-table">
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="content" label="内容" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ row.createTime?.replace('T', ' ') }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link size="small" class="edit-btn" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除该公告？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑公告' : '发布公告'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">草稿</el-radio>
            <el-radio :label="1">发布</el-radio>
          </el-radio-group>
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
import { getAllAnnouncements, addAnnouncement, updateAnnouncement, deleteAnnouncement } from '../../api'

const announcements = ref([])
const showDialog = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)
const form = ref({ title: '', content: '', status: 1 })

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const loadData = async () => {
  const { data } = await getAllAnnouncements()
  if (data.code === 200) announcements.value = data.data
}

const openDialog = (row = null) => {
  isEdit.value = !!row
  editId.value = row?.id || null
  form.value = row 
    ? { title: row.title, content: row.content, status: row.status }
    : { title: '', content: '', status: 1 }
  showDialog.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  const { data } = isEdit.value 
    ? await updateAnnouncement(editId.value, form.value)
    : await addAnnouncement(form.value)
  if (data.code === 200) {
    ElMessage.success(isEdit.value ? '修改成功' : '发布成功')
    showDialog.value = false
    loadData()
  } else {
    ElMessage.error(data.msg)
  }
}

const handleDelete = async (id) => {
  const { data } = await deleteAnnouncement(id)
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
