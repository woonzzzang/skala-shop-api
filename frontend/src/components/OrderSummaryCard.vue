<template>
  <article class="order-card">
    <div class="order-card-head">
      <div>
        <span>{{ order.orderNumber }}</span>
        <strong>{{ formatDate(order.orderedAt) }}</strong>
      </div>
      <span class="order-status" :class="{ canceled: order.status === 'CANCELED' }">
        {{ statusLabel }}
      </span>
    </div>

    <div class="order-card-items">
      <div v-for="item in order.items" :key="item.productId" class="order-card-item">
        <span class="mini-visual order-item-visual">
          <img v-if="item.productImageUrl" :src="item.productImageUrl" :alt="item.productName" />
          <span v-else>{{ item.productName.slice(0, 2) }}</span>
        </span>
        <div>
          <strong>{{ item.productName }}</strong>
          <span>{{ item.quantity }}개 · {{ formatPrice(item.productPrice * item.quantity) }} P</span>
        </div>
      </div>
    </div>

    <div class="order-card-foot">
      <span>총 {{ order.totalQuantity }}개</span>
      <strong>{{ formatPrice(order.totalAmount) }} P</strong>
      <button
        v-if="order.status === 'PAID'"
        type="button"
        @click="$emit('cancel', order.orderId)"
      >
        주문취소
      </button>
    </div>
  </article>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { OrderSummary } from '../api/client'

const props = defineProps<{
  order: OrderSummary
}>()

defineEmits<{
  cancel: [orderId: number]
}>()

const statusLabel = computed(() => props.order.status === 'CANCELED' ? '취소완료' : '결제완료')

function formatDate(value: string): string {
  return new Intl.DateTimeFormat('ko-KR', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  }).format(new Date(value))
}

function formatPrice(value: number): string {
  return new Intl.NumberFormat('ko-KR').format(value)
}
</script>
