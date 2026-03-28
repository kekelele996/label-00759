<template>
  <div class="page-container">
    <div class="card">
      <div class="card-header">
        <h2 class="card-title">订单管理</h2>
      </div>
      <el-table :data="orders" class="custom-table">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="userName" label="买家" width="100" />
        <el-table-column label="商品" min-width="200">
          <template #default="{ row }">
            <div v-for="item in row.items" :key="item.id" class="order-item">
              {{ item.productName }} x {{ item.quantity }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="金额" width="100">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTypes[row.status]" size="small">{{ statusTexts[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" width="120" show-overflow-tooltip />
        <el-table-column prop="address" label="收货地址" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button link size="small" class="edit-btn" @click="openRemark(row)">备注</el-button>
            <el-button v-if="row.status === 1" link size="small" class="ship-btn" @click="handleShip(row.id)">发货</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="table-footer">
        <span class="total">共 {{ total }} 条</span>
        <el-pagination v-model:current-page="page" :page-size="10" :total="total" @current-change="loadData" layout="prev, pager, next" small />
      </div>
    </div>
    
    <el-dialog v-model="showRemark" title="设置备注" width="400px">
      <el-input v-model="remarkText" type="textarea" :rows="3" placeholder="请输入备注" />
      <template #footer>
        <el-button @click="showRemark = false">取消</el-button>
        <el-button type="primary" @click="handleRemark">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getMerchantOrders, setOrderRemark, shipOrder } from '../../api'
import { storage } from '../../utils/storage'

const user = computed(() => storage.getUser() || {})
const orders = ref([])
const page = ref(1)
const total = ref(0)
const showRemark = ref(false)
const remarkText = ref('')
const currentOrder = ref(null)
const loading = ref(false)

const statusTexts = ['待付款', '待发货', '已发货', '已完成', '已取消']
const statusTypes = ['warning', 'primary', 'success', 'info', 'danger']

const loadData = async () => {
  const { data } = await getMerchantOrders(user.value.id, page.value, 10)
  if (data.code === 200) {
    orders.value = data.data.records
    total.value = data.data.total
  }
}

const openRemark = (order) => {
  currentOrder.value = order
  remarkText.value = order.remark || ''
  showRemark.value = true
}

const handleRemark = async () => {
  const { data } = await setOrderRemark(currentOrder.value.id, remarkText.value)
  if (data.code === 200) {
    ElMessage.success('备注已保存')
    showRemark.value = false
    loadData()
  }
}

const handleShip = async (id) => {
  const { data } = await shipOrder(id)
  if (data.code === 200) {
    ElMessage.success('已标记发货')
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
.order-item { font-size: 13px; color: #666; }
.edit-btn { color: #e6a23c !important; }
.ship-btn { color: #67c23a !important; }
</style>
