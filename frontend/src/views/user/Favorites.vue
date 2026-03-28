<template>
  <div>
    <div v-if="favorites.length" class="grid">
      <div v-for="item in favorites" :key="item.id" class="card" @click="$router.push(`/user/product/${item.productId}`)">
        <div class="image-wrapper">
          <el-image :src="item.image" fit="cover" style="width:100%;height:160px" />
        </div>
        <div class="info">
          <h3>{{ item.productName }}</h3>
          <div class="row"><span class="price">¥{{ item.price }}</span><el-button size="small" type="danger" @click.stop="handleRemove(item)">取消</el-button></div>
        </div>
      </div>
    </div>
    <el-empty v-else description="暂无收藏" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getFavorites, deleteFavorite } from '../../api'
import { storage } from '../../utils/storage'

const user = computed(() => storage.getUser() || {})
const favorites = ref([]), loading = ref(false)
const loadData = async () => { 
  loading.value = true
  try {
    const { data } = await getFavorites(user.value.id)
    if (data.code === 200) favorites.value = data.data 
  } finally { loading.value = false }
}
const handleRemove = async (item) => { await deleteFavorite(user.value.id, item.productId); ElMessage.success('已取消'); loadData() }
onMounted(loadData)
</script>

<style scoped>
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 24px;
}
.card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #e0e0e0;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}
.card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(233, 69, 96, 0.15);
  border-color: #e94560;
}
.image-wrapper {
  width: 100%;
  height: 160px;
  overflow: hidden;
  background: #f5f5f5;
}
.image-wrapper .el-image {
  width: 100%;
  height: 100%;
  display: block;
}
.info {
  padding: 16px;
}
.info h3 {
  font-size: 15px;
  margin-bottom: 12px;
  color: #333;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.price {
  font-size: 18px;
  font-weight: 700;
  color: #e94560;
}
</style>
