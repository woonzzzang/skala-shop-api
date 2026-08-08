<template>
  <section class="shop-page">
    <div v-if="isAllCategory && newArrivalHero && hachiwareHero" class="hero-gallery">
      <article class="fashion-hero hero-left" :style="heroStyle(newArrivalHero, 'new')">
        <div>
          <h1>오늘의 신상</h1>
          <span>{{ newArrivalHero.productName }}</span>
        </div>
      </article>
      <article class="fashion-hero hero-right" :style="heroStyle(hachiwareHero, 'hachiware')">
        <div>
          <h1>하치와레 추천 상품</h1>
          <span>{{ hachiwareHero.productName }}</span>
        </div>
      </article>
    </div>

    <p v-if="message" class="message" :class="{ error: isError }">{{ message }}</p>

    <div class="section-title product-section-title">
      <p>Shop Items</p>
      <h1>{{ selectedCategory }} 상품</h1>
    </div>

    <div class="product-grid">
      <ProductCard
        v-for="(product, index) in displayProducts"
        :key="product.id"
        :product="product"
        :index="index"
        @add-to-cart="handleAddToCart"
        @buy-now="handleBuyNow"
      />
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api, errorMessage, type ApiResponse, type PagedList, type Product } from '../api/client'
import { addCartItem } from '../api/cart'
import ProductCard from '../components/ProductCard.vue'

const router = useRouter()
const route = useRoute()
const products = ref<Product[]>([])
const newArrivalHero = ref<Product | null>(null)
const hachiwareHero = ref<Product | null>(null)
const message = ref('')
const isError = ref(false)
const displayProducts = products
const selectedCategory = computed(() => String(route.query.category || '전체'))
const isAllCategory = computed(() => !route.query.category)

onMounted(loadProducts)
watch(() => route.query.category, loadProducts)

async function loadProducts() {
  try {
    message.value = ''
    isError.value = false
    const params: Record<string, string | number> = { count: 100 }
    if (route.query.category) {
      params.category = String(route.query.category)
    }
    const response = await api.get<ApiResponse<PagedList<Product>>>('/api/products', { params })
    products.value = response.data.body.items
    setHeroProducts(response.data.body.items)
  } catch (error) {
    message.value = errorMessage(error)
    isError.value = true
  }
}

function setHeroProducts(items: Product[]) {
  if (!isAllCategory.value) {
    newArrivalHero.value = null
    hachiwareHero.value = null
    return
  }

  const productsWithImage = items.filter((product) => product.productImageUrl)
  const hachiwareProducts = productsWithImage.filter((product) => product.productCategory === '하치와레')
  newArrivalHero.value = randomProduct(productsWithImage)
  hachiwareHero.value = randomProduct(hachiwareProducts) ?? randomProduct(productsWithImage)
}

function randomProduct(items: Product[]): Product | null {
  if (items.length === 0) return null
  return items[Math.floor(Math.random() * items.length)]
}

function heroStyle(product: Product, tone: 'new' | 'hachiware') {
  const gradient = tone === 'new'
    ? 'linear-gradient(135deg, #fff8f0 0%, #f8e6df 48%, #f3c9c0 100%)'
    : 'linear-gradient(135deg, #f3f9ff 0%, #dbefff 48%, #b8d8f5 100%)'

  return {
    '--hero-image': `url("${product.productImageUrl}")`,
    '--hero-bg': gradient
  }
}

function handleAddToCart(product: Product, quantity: number) {
  message.value = ''
  isError.value = false
  addCartItem(product, quantity)
  message.value = `${product.productName} ${quantity}개를 장바구니에 담았습니다.`
}

async function handleBuyNow(product: Product, quantity: number) {
  addCartItem(product, quantity)
  await router.push('/checkout')
}
</script>
