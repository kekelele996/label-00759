<template>
  <div v-if="product" class="product-detail">
    <div class="product-main">
      <div class="product-image"><el-image :src="product.image" fit="cover" /></div>
      <div class="product-info">
        <h1>{{ product.name }}</h1>
        <p class="meta">{{ product.categoryName }} · {{ product.merchantName }}</p>
        <p class="price">¥{{ product.price }}</p>
        <p class="desc">{{ product.description }}</p>
        <p class="stock">库存: {{ product.stock }}</p>
        <div class="qty"><span>数量</span><el-input-number v-model="quantity" :min="1" :max="product.stock" /></div>
        <div class="actions">
          <el-button type="primary" size="large" @click="handleAddCart">加入购物车</el-button>
          <el-button size="large" @click="showBuy = true">立即购买</el-button>
          <el-button :type="isFav ? 'danger' : 'default'" size="large" @click="toggleFavorite">{{ isFav ? '❤️ 已收藏' : '🤍 收藏' }}</el-button>
        </div>
      </div>
    </div>
    <div class="reviews">
      <h2>商品评价</h2>
      <div v-if="reviews.length">
        <div v-for="r in reviews" :key="r.id" class="review">
          <div class="review-head"><span>{{ r.userName }}</span><el-rate v-model="r.rating" disabled /></div>
          <p>{{ r.content }}</p>
        </div>
      </div>
      <el-empty v-else description="暂无评价" />
    </div>
    <el-dialog v-model="showBuy" title="确认订单" width="400px">
      <p>{{ product.name }} x {{ quantity }}，金额：¥{{ (product.price * quantity).toFixed(2) }}</p>
      <el-input v-model="address" type="textarea" placeholder="请输入收货地址" style="margin-top:16px" />
      <template #footer>
        <el-button @click="showBuy = false">取消</el-button>
        <el-button type="primary" @click="confirmBuy">确认下单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProduct, getReviews, addToCart, checkFavorite, addFavorite, deleteFavorite, createOrder } from '../../api'
import { storage } from '../../utils/storage'

const route = useRoute(), router = useRouter()
const user = computed(() => storage.getUser() || {})
const product = ref(null), reviews = ref([]), quantity = ref(1), isFav = ref(false), showBuy = ref(false), address = ref(''), loading = ref(false)

const loadProduct = async () => { const { data } = await getProduct(route.params.id); if (data.code === 200) product.value = data.data }
const loadReviews = async () => { const { data } = await getReviews(route.params.id); if (data.code === 200) reviews.value = data.data }
const checkFav = async () => { const { data } = await checkFavorite(user.value.id, route.params.id); if (data.code === 200) isFav.value = data.data }
const handleAddCart = async () => { 
  loading.value = true
  try {
    const { data } = await addToCart({ userId: user.value.id, productId: product.value.id, quantity: quantity.value })
    if (data.code === 200) ElMessage.success('已添加到购物车') 
  } finally { loading.value = false }
}
const toggleFavorite = async () => {
  if (isFav.value) { await deleteFavorite(user.value.id, product.value.id); isFav.value = false; ElMessage.success('已取消收藏') }
  else { await addFavorite({ userId: user.value.id, productId: product.value.id }); isFav.value = true; ElMessage.success('已收藏') }
}
const confirmBuy = async () => {
  if (!address.value) { ElMessage.warning('请输入收货地址'); return }
  const { data } = await createOrder({ userId: user.value.id, productIds: [product.value.id], quantities: [quantity.value], address: address.value })
  if (data.code === 200) { ElMessage.success('下单成功'); showBuy.value = false; router.push('/user/orders') }
}
onMounted(() => { loadProduct(); loadReviews(); checkFav() })
</script>

<style scoped>
.product-detail { max-width: 1200px; margin: 0 auto; }
.product-main {
  display: flex;
  gap: 40px;
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  border: 1px solid #e0e0e0;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  margin-bottom: 24px;
}
.product-image {
  width: 450px;
  height: 450px;
  border-radius: 12px;
  overflow: hidden;
  background: #f5f5f5;
  flex-shrink: 0;
}
.product-image .el-image {
  width: 100%;
  height: 100%;
}
.product-info {
  flex: 1;
}
.product-info h1 {
  font-size: 24px;
  margin-bottom: 12px;
  color: #333;
  font-weight: 600;
}
.meta {
  color: #999;
  margin-bottom: 20px;
  font-size: 14px;
}
.price {
  font-size: 32px;
  font-weight: 700;
  color: #e94560;
  margin-bottom: 20px;
}
.desc {
  color: #666;
  margin-bottom: 16px;
  line-height: 1.6;
  font-size: 14px;
}
.stock {
  color: #666;
  margin-bottom: 24px;
  font-size: 14px;
}
.qty {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 32px;
}
.qty span {
  color: #666;
  font-size: 14px;
}
.actions {
  display: flex;
  gap: 16px;
}
.reviews {
  margin-top: 24px;
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  border: 1px solid #e0e0e0;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}
.reviews h2 {
  margin-bottom: 24px;
  color: #333;
  font-size: 18px;
  font-weight: 600;
}
.review {
  padding: 20px 0;
  border-bottom: 1px solid #f0f0f0;
}
.review:last-child {
  border-bottom: none;
}
.review-head {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}
.review-head span {
  color: #333;
  font-weight: 500;
  font-size: 14px;
}
.review p {
  color: #666;
  line-height: 1.6;
  font-size: 14px;
}
</style>
