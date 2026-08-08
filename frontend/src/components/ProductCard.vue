<template>
  <article class="product-card">
    <div class="product-visual">
      <img v-if="product.productImageUrl" :src="product.productImageUrl" :alt="product.productName" />
      <span v-else>{{ initials }}</span>
    </div>
    <div class="product-info">
      <span class="product-tag">{{ product.productCategory || tag }}</span>
      <h2>{{ product.productName }}</h2>
      <p>{{ formatPrice(product.productPrice) }} P</p>
    </div>
    <div class="quantity-row">
      <label :for="`quantity-${product.id}`">수량</label>
      <input
        :id="`quantity-${product.id}`"
        v-model.number="quantity"
        type="number"
        min="1"
        max="99"
      />
    </div>
    <div class="product-actions">
      <button class="cart-button" type="button" @click="$emit('addToCart', product, quantity)">장바구니</button>
      <button class="buy-now-button" type="button" @click="$emit('buyNow', product, quantity)">바로구매</button>
    </div>
  </article>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import type { Product } from '../api/client'

const props = defineProps<{
  product: Product
  index: number
}>()

defineEmits<{
  addToCart: [product: Product, quantity: number]
  buyNow: [product: Product, quantity: number]
}>()

const quantity = ref(1)
const tags = ['Editor pick', 'Daily gear', 'Desk setup', 'New arrival', 'Best value', 'Fast charge']

const initials = computed(() => props.product.productName.slice(0, 2))
const tag = computed(() => tags[props.index % tags.length])

function formatPrice(value: number): string {
  return new Intl.NumberFormat('ko-KR').format(value)
}
</script>
