import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: () => import('../views/Login.vue') },
  { path: '/register', component: () => import('../views/Register.vue') },
  { 
    path: '/admin', 
    component: () => import('../views/admin/Layout.vue'),
    children: [
      { path: '', redirect: '/admin/merchants' },
      { path: 'merchants', component: () => import('../views/admin/Merchants.vue') },
      { path: 'categories', component: () => import('../views/admin/Categories.vue') },
      { path: 'announcements', component: () => import('../views/admin/Announcements.vue') }
    ]
  },
  { 
    path: '/merchant', 
    component: () => import('../views/merchant/Layout.vue'),
    children: [
      { path: '', redirect: '/merchant/products' },
      { path: 'products', component: () => import('../views/merchant/Products.vue') },
      { path: 'orders', component: () => import('../views/merchant/Orders.vue') }
    ]
  },
  { 
    path: '/user', 
    component: () => import('../views/user/Layout.vue'),
    children: [
      { path: '', redirect: '/user/home' },
      { path: 'home', component: () => import('../views/user/Home.vue') },
      { path: 'product/:id', component: () => import('../views/user/ProductDetail.vue') },
      { path: 'cart', component: () => import('../views/user/Cart.vue') },
      { path: 'favorites', component: () => import('../views/user/Favorites.vue') },
      { path: 'orders', component: () => import('../views/user/Orders.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const user = localStorage.getItem('user')
  if (to.path !== '/login' && to.path !== '/register' && !user) {
    next('/login')
  } else {
    next()
  }
})

export default router
