<template>
  <div>
    <div v-if="cartItems.length" class="cart-content">
      <el-table :data="cartItems" @selection-change="s => selected = s">
        <el-table-column type="selection" width="55" />
        <el-table-column label="商品" min-width="250">
          <template #default="{ row }">
            <div style="display:flex;align-items:center;gap:12px">
              <el-image :src="row.image" style="width:60px;height:60px;border-radius:6px" fit="cover" />
              <span>{{ row.productName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="单价" width="100"><template #default="{ row }">¥{{ row.price }}</template></el-table-column>
        <el-table-column label="数量" width="180">
          <template #default="{ row }"><el-input-number v-model="row.quantity" :min="1" size="small" @change="updateCart(row.id, row.quantity)" /></template>
        </el-table-column>
        <el-table-column label="小计" width="100"><template #default="{ row }"><span style="color:#e94560;font-weight:600">¥{{ (row.price * row.quantity).toFixed(2) }}</span></template></el-table-column>
        <el-table-column label="操作" width="80"><template #default="{ row }"><el-button type="danger" link @click="handleDelete(row.id)">删除</el-button></template></el-table-column>
      </el-table>
      <div class="cart-footer">
        <span>已选 <b style="color:#e94560">{{ selected.length }}</b> 件，合计：<span class="amount">¥{{ totalAmount.toFixed(2) }}</span></span>
        <el-button type="primary" size="large" :disabled="!selected.length" @click="showCheckout = true">结算</el-button>
      </div>
    </div>
    <el-empty v-else description="购物车是空的" />
    <el-dialog v-model="showCheckout" title="确认订单" width="400px">
      <p style="margin-bottom:16px">{{ selected.length }} 件商品，合计：¥{{ totalAmount.toFixed(2) }}</p>
      <el-input v-model="address" type="textarea" placeholder="请输入收货地址" />
      <template #footer>
        <el-button @click="showCheckout = false">取消</el-button>
        <el-button type="primary" @click="confirmOrder">确认下单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCart, updateCart, deleteCart, createOrderFromCart } from '../../api'
import { storage } from '../../utils/storage'

const router = useRouter()
const user = computed(() => storage.getUser() || {})
const cartItems = ref([]), selected = ref([]), showCheckout = ref(false), address = ref(''), loading = ref(false)
const totalAmount = computed(() => selected.value.reduce((sum, item) => sum + item.price * item.quantity, 0))

const loadCart = async () => { 
  loading.value = true
  try {
    const { data } = await getCart(user.value.id)
    if (data.code === 200) cartItems.value = data.data 
  } finally { loading.value = false }
}
const handleDelete = async (id) => { await deleteCart(id); ElMessage.success('已删除'); loadCart() }
const confirmOrder = async () => {
  if (!address.value) { ElMessage.warning('请输入收货地址'); return }
  const { data } = await createOrderFromCart({ userId: user.value.id, cartIds: selected.value.map(i => i.id), address: address.value })
  if (data.code === 200) { ElMessage.success('下单成功'); showCheckout.value = false; router.push('/user/orders') }
}
onMounted(loadCart)
</script>

<style scoped>
.cart-content {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  border: 1px solid #e0e0e0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}
.cart-footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 24px;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #e0e0e0;
  font-size: 14px;
  color: #666;
}
.amount {
  font-size: 24px;
  font-weight: 700;
  color: #e94560;
}
</style>
