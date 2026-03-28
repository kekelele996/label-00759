<template>
  <div>
    <div v-if="orders.length" class="orders-list">
      <div v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <span class="order-no">订单号：{{ order.orderNo }}</span>
          <el-tag :type="statusTypes[order.status]">{{ statusTexts[order.status] }}</el-tag>
        </div>
        <div class="order-items">
          <div v-for="item in order.items" :key="item.id" class="order-item">
            <span>{{ item.productName }} x{{ item.quantity }}</span>
            <span>¥{{ item.subtotal }}</span>
          </div>
        </div>
        <div class="order-footer">
          <span>合计：<span class="amount">¥{{ order.totalAmount }}</span></span>
          <div>
            <el-button v-if="order.status === 0" type="primary" size="small" @click="handlePay(order.id)">支付</el-button>
            <el-button v-if="order.status === 2" type="success" size="small" @click="handleConfirm(order.id)">确认收货</el-button>
            <el-button v-if="order.status === 3" size="small" @click="openReview(order)">评价</el-button>
          </div>
        </div>
      </div>
    </div>
    <el-empty v-else description="暂无订单" />
    <el-pagination v-model:current-page="page" :page-size="10" :total="total" @current-change="loadOrders" layout="prev, pager, next" class="pagination" />
    <el-dialog v-model="showReview" title="评价商品" width="400px">
      <el-rate v-model="reviewForm.rating" style="margin-bottom:16px" />
      <el-input v-model="reviewForm.content" type="textarea" :rows="3" placeholder="分享您的购物体验" />
      <template #footer>
        <el-button @click="showReview = false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserOrders, payOrder, confirmOrder, addReview } from '../../api'
import { storage } from '../../utils/storage'

const user = computed(() => storage.getUser() || {})
const orders = ref([]), page = ref(1), total = ref(0), showReview = ref(false), currentOrder = ref(null), loading = ref(false)
const reviewForm = ref({ rating: 5, content: '' })
const statusTexts = ['待付款', '待发货', '已发货', '已完成', '已取消']
const statusTypes = ['warning', 'primary', 'success', 'info', 'danger']

const loadOrders = async () => {
  loading.value = true
  try {
    const { data } = await getUserOrders(user.value.id, page.value, 10)
    if (data.code === 200) { orders.value = data.data.records; total.value = data.data.total }
  } finally { loading.value = false }
}
const handlePay = async (id) => { const { data } = await payOrder(id); if (data.code === 200) { ElMessage.success('支付成功'); loadOrders() } }
const handleConfirm = async (id) => { const { data } = await confirmOrder(id); if (data.code === 200) { ElMessage.success('已确认收货'); loadOrders() } }
const openReview = (order) => { currentOrder.value = order; reviewForm.value = { rating: 5, content: '' }; showReview.value = true }
const submitReview = async () => {
  if (!reviewForm.value.content) { ElMessage.warning('请输入评价'); return }
  for (const item of currentOrder.value.items) {
    await addReview({ userId: user.value.id, productId: item.productId, orderId: currentOrder.value.id, ...reviewForm.value })
  }
  ElMessage.success('评价成功'); showReview.value = false
}
onMounted(loadOrders)
</script>

<style scoped>
.orders-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.order-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #e0e0e0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: all 0.2s;
}
.order-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 16px;
}
.order-no {
  color: #666;
  font-size: 14px;
}
.order-items {
  padding: 12px 0;
  margin-bottom: 16px;
}
.order-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  color: #666;
  font-size: 14px;
}
.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}
.amount {
  font-size: 20px;
  font-weight: 700;
  color: #e94560;
}
.pagination {
  margin-top: 32px;
  justify-content: center;
}
</style>
