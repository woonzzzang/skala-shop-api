<template>
  <section class="content-layout">
    <div class="account-dashboard">
      <div class="account-card profile-overview-card">
        <div class="large-avatar">
          <img v-if="customer?.profileImageUrl" :src="customer.profileImageUrl" alt="프로필 이미지" />
          <span v-else>{{ customer?.customerId.slice(0, 1).toUpperCase() }}</span>
        </div>
        <div>
          <span>MY ACCOUNT</span>
          <h1>{{ customer?.customerName || customer?.customerId }}</h1>
          <p>{{ customer?.customerId }}</p>
        </div>
      </div>
      <div class="point-box">
        <span>현재 포인트</span>
        <strong>{{ formatPrice(customer?.customerPoint ?? 0) }} P</strong>
      </div>
      <div class="point-box warm">
        <span>완료 주문</span>
        <strong>{{ paidOrderCount }}건</strong>
      </div>
    </div>

    <p v-if="message" class="message" :class="{ error: isError }">{{ message }}</p>

    <section class="order-history-panel">
      <div class="section-title compact-title">
        <p>Orders</p>
        <h1>주문 내역</h1>
      </div>

      <div class="order-list">
        <OrderSummaryCard
          v-for="order in customer?.orders"
          :key="order.orderId"
          :order="order"
          @cancel="cancelOrder"
        />
        <p v-if="customer && customer.orders.length === 0" class="empty-state">주문 내역이 없습니다.</p>
      </div>
    </section>
  </section>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { api, errorMessage, type ApiResponse, type OrderList } from '../api/client'
import OrderSummaryCard from '../components/OrderSummaryCard.vue'

const router = useRouter()
const customer = ref<OrderList | null>(null)
const message = ref('')
const isError = ref(false)
const paidOrderCount = computed(() => customer.value?.orders.filter((order) => order.status === 'PAID').length ?? 0)

onMounted(loadCustomer)

async function loadCustomer() {
  const customerId = localStorage.getItem('customerId')
  if (!customerId) {
    await router.push('/login')
    return
  }

  try {
    const response = await api.get<ApiResponse<OrderList>>(`/api/customers/${customerId}`)
    setCustomer(response.data.body)
  } catch (error) {
    message.value = errorMessage(error)
    isError.value = true
  }
}

async function cancelOrder(orderId: number) {
  message.value = ''
  isError.value = false
  try {
    const response = await api.post<ApiResponse<OrderList>>(`/api/customers/orders/${orderId}/cancel`)
    setCustomer(response.data.body)
    window.dispatchEvent(new Event('profile-changed'))
    const point = formatPrice(response.data.body.customerPoint)
    message.value = `주문이 취소되었습니다. 남은 포인트: ${point}`
  } catch (error) {
    message.value = errorMessage(error)
    isError.value = true
  }
}

function formatPrice(value: number): string {
  return new Intl.NumberFormat('ko-KR').format(value)
}

function setCustomer(nextCustomer: OrderList) {
  customer.value = nextCustomer
}
</script>
