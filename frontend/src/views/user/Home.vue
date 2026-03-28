<template>
  <div v-loading="loading">
    <div v-if="announcements.length" class="announcements">
      <el-carousel height="60px" direction="vertical" :autoplay="true">
        <el-carousel-item v-for="a in announcements" :key="a.id">
          <div class="ann"><span class="title">📢 {{ a.title }}</span><span class="content">{{ a.content }}</span></div>
        </el-carousel-item>
      </el-carousel>
    </div>
    <div class="filter">
      <el-input v-model="keyword" placeholder="搜索商品" clearable @keyup.enter="loadProducts" />
      <el-select v-model="categoryId" placeholder="分类" clearable>
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-button type="primary" :loading="loading" @click="loadProducts">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>
    <div v-if="products.length" class="products">
      <div v-for="product in products" :key="product.id" class="product" @click="$router.push(`/user/product/${product.id}`)">
        <div class="img"><el-image :src="product.image" fit="cover" /></div>
        <div class="info">
          <h3>{{ product.name }}</h3>
          <p>{{ product.categoryName }}</p>
          <div class="row">
            <span class="price">¥{{ product.price }}</span>
            <div v-if="cartQuantity[product.id]" class="qty-control" @click.stop>
              <el-button size="small" :icon="Minus" circle @click="changeQty(product, -1)" />
              <span class="qty">{{ cartQuantity[product.id] }}</span>
              <el-button size="small" :icon="Plus" circle type="primary" @click="changeQty(product, 1)" />
            </div>
            <el-button v-else size="small" type="primary" :loading="cartLoading[product.id]" @click.stop="addToCart(product)">加入购物车</el-button>
          </div>
        </div>
      </div>
    </div>
    <el-empty v-else description="暂无商品" />
    <el-pagination v-if="products.length" v-model:current-page="page" :page-size="12" :total="total" @current-change="loadProducts" layout="prev, pager, next" class="pager" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Minus } from '@element-plus/icons-vue'
import { getProducts, getCategories, getAnnouncements, addToCart as addCart, getCart, updateCart, deleteCart } from '../../api'
import { storage } from '../../utils/storage'

const products = ref([]), categories = ref([]), announcements = ref([])
const page = ref(1), total = ref(0), keyword = ref(''), categoryId = ref(null)
const loading = ref(false), cartLoading = reactive({})
const cartQuantity = reactive({}) // 商品在购物车中的数量
const cartIdMap = reactive({}) // 商品ID到购物车ID的映射

const loadProducts = async () => {
  loading.value = true
  try {
    const { data } = await getProducts({ page: page.value, size: 12, keyword: keyword.value, categoryId: categoryId.value })
    if (data.code === 200) { products.value = data.data.records; total.value = data.data.total }
  } finally { loading.value = false }
}
const loadCategories = async () => { const { data } = await getCategories(); if (data.code === 200) categories.value = data.data }
const loadAnnouncements = async () => { const { data } = await getAnnouncements(); if (data.code === 200) announcements.value = data.data }

// 加载购物车数据
const loadCartData = async () => {
  const user = storage.getUser()
  if (!user) return
  const { data } = await getCart(user.id)
  if (data.code === 200) {
    data.data.forEach(item => {
      cartQuantity[item.productId] = item.quantity
      cartIdMap[item.productId] = item.id
    })
  }
}

const addToCart = async (p) => {
  const user = storage.getUser()
  cartLoading[p.id] = true
  try {
    const { data } = await addCart({ userId: user?.id, productId: p.id, quantity: 1 })
    if (data.code === 200) {
      cartQuantity[p.id] = 1
      cartIdMap[p.id] = data.data?.id || Date.now()
      ElMessage.success('已添加')
      loadCartData() // 刷新购物车数据获取正确的cartId
    }
  } finally { cartLoading[p.id] = false }
}

const changeQty = async (p, delta) => {
  const newQty = (cartQuantity[p.id] || 0) + delta
  const cartId = cartIdMap[p.id]
  if (newQty <= 0) {
    // 删除购物车项
    await deleteCart(cartId)
    delete cartQuantity[p.id]
    delete cartIdMap[p.id]
    ElMessage.success('已移除')
  } else {
    // 更新数量
    await updateCart(cartId, newQty)
    cartQuantity[p.id] = newQty
  }
}

const handleReset = () => { keyword.value = ''; categoryId.value = null; page.value = 1; loadProducts() }
onMounted(() => { loadProducts(); loadCategories(); loadAnnouncements(); loadCartData() })
</script>

<style scoped>
.announcements {
  background: linear-gradient(135deg, #fff5f5, #fff);
  border-radius: 12px;
  padding: 0 24px;
  margin-bottom: 24px;
  border: 1px solid #ffe0e0;
  box-shadow: 0 2px 8px rgba(233, 69, 96, 0.08);
}
.ann {
  display: flex;
  align-items: center;
  gap: 16px;
  height: 60px;
}
.ann .title {
  color: #e94560;
  font-weight: 600;
  white-space: nowrap;
  font-size: 14px;
}
.ann .content {
  color: #666;
  font-size: 13px;
}
.filter {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  align-items: center;
}
.filter :deep(.el-input),
.filter :deep(.el-select) {
  width: 200px;
}
.products {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}
.product {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #e0e0e0;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}
.product:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(233, 69, 96, 0.15);
  border-color: #e94560;
}
.img {
  height: 200px;
  overflow: hidden;
  background: #f5f5f5;
}
.img .el-image {
  width: 100%;
  height: 100%;
  transition: transform 0.3s;
}
.product:hover .img .el-image {
  transform: scale(1.05);
}
.info {
  padding: 16px;
}
.info h3 {
  font-size: 16px;
  margin-bottom: 8px;
  color: #333;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.info p {
  color: #999;
  font-size: 13px;
  margin-bottom: 12px;
}
.row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.price {
  font-size: 20px;
  font-weight: 700;
  color: #e94560;
}
.qty-control {
  display: flex;
  align-items: center;
  gap: 8px;
}
.qty-control .qty {
  min-width: 24px;
  text-align: center;
  font-weight: 600;
  color: #333;
}
.pager {
  margin-top: 32px;
  justify-content: center;
}
</style>
