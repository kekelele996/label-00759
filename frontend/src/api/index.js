import axios from 'axios'
import { ElMessage } from 'element-plus'
import { storage } from '../utils/storage'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器 - 添加用户认证信息
api.interceptors.request.use(
  config => {
    const user = storage.getUser()
    if (user) {
      config.headers['X-User-Id'] = user.id
      config.headers['X-User-Role'] = user.role === 2 ? 'admin' : user.role === 1 ? 'merchant' : 'user'
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器 - 统一错误处理
api.interceptors.response.use(
  response => {
    const { data } = response
    if (data.code !== 200) {
      ElMessage.error(data.msg || '请求失败')
    }
    return response
  },
  error => {
    if (error.response?.status === 401) {
      ElMessage.error('请先登录')
      storage.removeUser()
      window.location.href = '/login'
    } else if (error.response?.status === 403) {
      ElMessage.error('无权限访问')
    } else {
      ElMessage.error(error.message || '网络错误')
    }
    return Promise.reject(error)
  }
)

// 用户相关
export const login = (data) => api.post('/user/login', data)
export const register = (data) => api.post('/user/register', data)
export const getMerchants = (page, size) => api.get('/user/merchants', { params: { page, size } })
export const addMerchant = (data) => api.post('/user/merchant', data)
export const updateMerchant = (id, data) => api.put(`/user/merchant/${id}`, data)
export const deleteMerchant = (id) => api.delete(`/user/merchant/${id}`)

// 分类相关
export const getCategories = () => api.get('/category/list')
export const addCategory = (data) => api.post('/category', data)
export const updateCategory = (id, data) => api.put(`/category/${id}`, data)
export const deleteCategory = (id) => api.delete(`/category/${id}`)

// 商品相关
export const getProducts = (params) => api.get('/product/list', { params })
export const getMerchantProducts = (merchantId, page, size) => api.get(`/product/merchant/${merchantId}`, { params: { page, size } })
export const getProduct = (id) => api.get(`/product/${id}`)
export const addProduct = (data) => api.post('/product', data)
export const deleteProduct = (id) => api.delete(`/product/${id}`)

// 订单相关
export const createOrder = (data) => api.post('/order', data)
export const createOrderFromCart = (data) => api.post('/order/cart', data)
export const getUserOrders = (userId, page, size) => api.get(`/order/user/${userId}`, { params: { page, size } })
export const getMerchantOrders = (merchantId, page, size) => api.get(`/order/merchant/${merchantId}`, { params: { page, size } })
export const setOrderRemark = (id, remark) => api.put(`/order/${id}/remark`, { remark })
export const shipOrder = (id) => api.put(`/order/${id}/ship`)
export const payOrder = (id) => api.put(`/order/${id}/pay`)
export const confirmOrder = (id) => api.put(`/order/${id}/confirm`)

// 购物车相关
export const getCart = (userId) => api.get(`/cart/user/${userId}`)
export const addToCart = (data) => api.post('/cart', data)
export const updateCart = (id, quantity) => api.put(`/cart/${id}`, { quantity })
export const deleteCart = (id) => api.delete(`/cart/${id}`)

// 收藏相关
export const getFavorites = (userId) => api.get(`/favorite/user/${userId}`)
export const addFavorite = (data) => api.post('/favorite', data)
export const deleteFavorite = (userId, productId) => api.delete('/favorite', { params: { userId, productId } })
export const checkFavorite = (userId, productId) => api.get('/favorite/check', { params: { userId, productId } })

// 评价相关
export const getReviews = (productId) => api.get(`/review/product/${productId}`)
export const addReview = (data) => api.post('/review', data)

// 公告相关
export const getAnnouncements = () => api.get('/announcement/list')
export const getAllAnnouncements = () => api.get('/announcement/all')
export const addAnnouncement = (data) => api.post('/announcement', data)
export const updateAnnouncement = (id, data) => api.put(`/announcement/${id}`, data)
export const deleteAnnouncement = (id) => api.delete(`/announcement/${id}`)
