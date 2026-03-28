<template>
  <div class="page-container">
    <div class="card">
      <div class="card-header">
        <h2 class="card-title">商品管理</h2>
        <el-button type="primary" size="small" @click="openDialog()">添加商品</el-button>
      </div>
      <el-table :data="products" class="custom-table">
        <el-table-column label="图片" width="80">
          <template #default="{ row }">
            <el-image :src="row.image" style="width: 50px; height: 50px; border-radius: 4px;" fit="cover" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link size="small" class="edit-btn" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除该商品？" @confirm="handleDelete(row.id)">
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
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑商品' : '添加商品'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" />
        </el-form-item>
        <el-form-item label="图片" prop="image">
          <el-upload
            class="image-uploader"
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            accept="image/*"
          >
            <el-image v-if="form.image" :src="form.image" class="upload-preview" fit="cover" />
            <div v-else class="upload-placeholder">
              <el-icon><Plus /></el-icon>
              <span>上传图片</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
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
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getMerchantProducts, addProduct, deleteProduct, getCategories } from '../../api'
import { storage } from '../../utils/storage'

const user = computed(() => storage.getUser() || {})
const products = ref([])
const categories = ref([])
const page = ref(1)
const total = ref(0)
const showDialog = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)
const form = ref({ name: '', categoryId: null, price: 0, stock: 0, image: '', description: '' })
const loading = ref(false)

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
  image: [{ required: true, message: '请上传图片', trigger: 'change' }]
}

const loadData = async () => {
  const { data } = await getMerchantProducts(user.value.id, page.value, 10)
  if (data.code === 200) {
    products.value = data.data.records
    total.value = data.data.total
  }
}

const loadCategories = async () => {
  const { data } = await getCategories()
  if (data.code === 200) categories.value = data.data
}

const openDialog = (row = null) => {
  isEdit.value = !!row
  editId.value = row?.id || null
  form.value = row 
    ? { name: row.name, categoryId: row.categoryId, price: row.price, stock: row.stock, image: row.image, description: row.description }
    : { name: '', categoryId: null, price: 0, stock: 0, image: '', description: '' }
  showDialog.value = true
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.value.image = response.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  if (!form.value.image) {
    ElMessage.warning('请上传图片')
    return
  }
  const { data } = await addProduct({ ...form.value, merchantId: user.value.id, id: editId.value })
  if (data.code === 200) {
    ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
    showDialog.value = false
    loadData()
  } else {
    ElMessage.error(data.msg)
  }
}

const handleDelete = async (id) => {
  const { data } = await deleteProduct(id)
  if (data.code === 200) {
    ElMessage.success('删除成功')
    loadData()
  }
}

onMounted(() => { loadData(); loadCategories() })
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
.image-uploader {
  width: 120px;
  height: 120px;
}
.image-uploader :deep(.el-upload) {
  width: 120px;
  height: 120px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  overflow: hidden;
  transition: border-color 0.2s;
}
.image-uploader :deep(.el-upload:hover) {
  border-color: #e94560;
}
.upload-preview {
  width: 120px;
  height: 120px;
}
.upload-placeholder {
  width: 120px;
  height: 120px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 12px;
  gap: 8px;
}
.upload-placeholder .el-icon {
  font-size: 24px;
}
</style>
