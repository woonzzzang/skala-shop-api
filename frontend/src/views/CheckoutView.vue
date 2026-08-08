<template>
  <section class="content-layout checkout-layout">
    <div class="section-title">
      <p>Checkout</p>
      <h1>포인트 결제</h1>
    </div>

    <p v-if="message" class="message" :class="{ error: isError }">{{ message }}</p>

    <div v-if="cartItems.length" class="checkout-grid">
      <div class="payment-panel">
        <h2>주문 상품</h2>
        <article v-for="item in cartItems" :key="item.productId" class="payment-line">
          <span>{{ item.productName }} x {{ item.quantity }}</span>
          <strong>{{ formatPrice(item.productPrice * item.quantity) }} P</strong>
        </article>
      </div>

      <aside class="payment-card">
        <span>보유 포인트</span>
        <strong>{{ formatPrice(customerPoint) }} P</strong>
        <span>결제 포인트</span>
        <strong>{{ formatPrice(cartTotal) }} P</strong>
        <span>결제 후 예상 잔액</span>
        <strong :class="{ danger: remainingPoint < 0 }">{{ formatPrice(remainingPoint) }} P</strong>
        <button class="primary-button" type="button" :disabled="loading || remainingPoint < 0" @click="payWithPoint">
          {{ loading ? '결제 처리 중' : '포인트로 결제' }}
        </button>
      </aside>
    </div>

    <div v-else class="empty-shop">
      <h2>결제할 상품이 없습니다.</h2>
      <RouterLink class="primary-button link-button" to="/products">상품 보러가기</RouterLink>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { api, errorMessage, type ApiResponse, type OrderList } from '../api/client'
import { cartItems, cartTotal, clearCart } from '../api/cart'

const router = useRouter()
const customerPoint = ref(0)
const loading = ref(false)
const message = ref('')
const isError = ref(false)

const remainingPoint = computed(() => customerPoint.value - cartTotal.value)

onMounted(loadCustomerPoint)

async function loadCustomerPoint() {
  const customerId = localStorage.getItem('customerId')
  if (!customerId) {
    await router.push('/login')
    return
  }

  try {
    const response = await api.get<ApiResponse<OrderList>>(`/api/customers/${customerId}`)
    customerPoint.value = response.data.body.customerPoint
  } catch (error) {
    message.value = errorMessage(error)
    isError.value = true
  }
}

async function payWithPoint() {
  if (remainingPoint.value < 0) {
    message.value = '보유 포인트가 부족합니다.'
    isError.value = true
    return
  }

  loading.value = true
  message.value = ''
  isError.value = false

  try {
    const response = await api.post<ApiResponse<OrderList>>('/api/customers/orders', {
      items: cartItems.value.map((item) => ({
        productId: item.productId,
        quantity: item.quantity
      }))
    })
    clearCart()
    customerPoint.value = response.data.body.customerPoint
    window.dispatchEvent(new Event('profile-changed'))
    message.value = '결제가 완료되었습니다. 마이페이지에서 주문 내역을 확인하세요.'
    setTimeout(() => router.push('/mypage'), 700)
  } catch (error) {
    message.value = errorMessage(error)
    isError.value = true
  } finally {
    loading.value = false
  }
}

function formatPrice(value: number): string {
  return new Intl.NumberFormat('ko-KR').format(value)
}
</script>
