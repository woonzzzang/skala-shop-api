import { createRouter, createWebHistory } from 'vue-router'
import CartView from '../views/CartView.vue'
import CheckoutView from '../views/CheckoutView.vue'
import LoginView from '../views/LoginView.vue'
import MyPageView from '../views/MyPageView.vue'
import ProductListView from '../views/ProductListView.vue'
import SignupView from '../views/SignupView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/login' },
    { path: '/signup', component: SignupView },
    { path: '/login', component: LoginView },
    { path: '/products', component: ProductListView },
    { path: '/cart', component: CartView },
    { path: '/checkout', component: CheckoutView },
    { path: '/mypage', component: MyPageView }
  ]
})

router.beforeEach((to) => {
  const publicPages = ['/login', '/signup']
  const customerId = localStorage.getItem('customerId')
  if (!publicPages.includes(to.path) && !customerId) {
    return '/login'
  }
  return true
})

export default router
