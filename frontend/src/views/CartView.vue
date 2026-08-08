<template>
  <section class="content-layout cart-layout">
    <div class="section-title">
      <p>Shopping Bag</p>
      <h1>장바구니</h1>
    </div>

    <div v-if="cartItems.length" class="cart-page-grid">
      <div class="cart-lines">
        <article v-for="item in cartItems" :key="item.productId" class="cart-line">
          <div class="mini-visual cart-item-visual">
            <img v-if="item.productImageUrl" :src="item.productImageUrl" :alt="item.productName" />
            <span v-else>{{ item.productName.slice(0, 2) }}</span>
          </div>
          <div>
            <strong>{{ item.productName }}</strong>
            <span>{{ formatPrice(item.productPrice) }} P</span>
          </div>
          <input
            :value="item.quantity"
            type="number"
            min="1"
            max="99"
            @input="updateQuantity(item.productId, $event)"
          />
          <button class="text-danger-button" type="button" @click="removeCartItem(item.productId)">Remove</button>
        </article>
      </div>

      <aside class="checkout-summary">
        <span>결제 예정 포인트</span>
        <strong>{{ formatPrice(cartTotal) }} P</strong>
        <RouterLink class="primary-button link-button" to="/checkout">Checkout</RouterLink>
      </aside>
    </div>

    <div v-else class="empty-shop">
      <h2>장바구니가 비어 있습니다.</h2>
      <RouterLink class="primary-button link-button" to="/products">상품 보러가기</RouterLink>
    </div>
  </section>
</template>

<script setup lang="ts">
import { RouterLink } from 'vue-router'
import { cartItems, cartTotal, removeCartItem, updateCartItem } from '../api/cart'

function updateQuantity(productId: number, event: Event) {
  const target = event.target as HTMLInputElement
  updateCartItem(productId, Number(target.value))
}

function formatPrice(value: number): string {
  return new Intl.NumberFormat('ko-KR').format(value)
}
</script>
