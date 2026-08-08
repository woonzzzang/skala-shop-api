<template>
  <article class="order-row">
    <div>
      <strong>{{ item.productName }}</strong>
      <span>{{ formatPrice(item.productPrice) }} P · 합계 {{ formatPrice(item.productPrice * item.quantity) }} P</span>
    </div>
    <span class="quantity-pill">{{ item.quantity }}개</span>
    <div class="cancel-controls">
      <input v-model.number="quantity" type="number" min="1" :max="item.quantity" />
      <button type="button" @click="$emit('cancel', item.productId, quantity)">주문취소</button>
    </div>
  </article>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { OrderItem } from '../api/client'

defineProps<{
  item: OrderItem
}>()

defineEmits<{
  cancel: [productId: number, quantity: number]
}>()

const quantity = ref(1)

function formatPrice(value: number): string {
  return new Intl.NumberFormat('ko-KR').format(value)
}
</script>
