<template>
  <header class="site-header">
    <div class="utility-bar">
      <nav class="utility-links">
        <RouterLink v-if="!isLoggedIn" to="/login">로그인</RouterLink>
        <RouterLink v-if="!isLoggedIn" to="/signup">회원가입</RouterLink>
        <RouterLink v-if="isLoggedIn" to="/mypage">마이페이지</RouterLink>
        <RouterLink v-if="isLoggedIn" to="/cart">장바구니 {{ cartCount }}</RouterLink>
        <button v-if="isLoggedIn" type="button" @click="logout">로그아웃</button>
      </nav>
    </div>

    <div class="brand-row">
      <RouterLink class="brand" :to="isLoggedIn ? '/products' : '/login'">
        <span class="brand-main">SKALA</span>
        <span class="brand-sub">Point Shop</span>
      </RouterLink>

      <div class="search-box">
        <input aria-label="상품 검색" placeholder="상품 검색" />
        <span>⌕</span>
      </div>

      <RouterLink v-if="isLoggedIn" class="profile-pill" to="/mypage">
        <span class="profile-avatar">
          <img v-if="profileImageUrl" :src="profileImageUrl" :alt="`${customerId} 프로필`" />
          <span v-else>{{ profileInitial }}</span>
        </span>
        <span class="profile-copy">
          <strong>{{ customerId }}</strong>
          <small>{{ formattedPoint }} P</small>
        </span>
      </RouterLink>
    </div>

    <nav class="category-row">
      <RouterLink
        v-for="category in categories"
        :key="category"
        :class="{ 'is-active': selectedCategory === category }"
        :to="categoryLink(category)"
      >
        {{ category }}
      </RouterLink>
    </nav>
  </header>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { api, type ApiResponse, type OrderList } from '../api/client'
import { cartCount, clearCart } from '../api/cart'

const router = useRouter()
const route = useRoute()
const customerId = ref('')
const point = ref<number | null>(null)
const profileImageUrl = ref('')
const checked = ref(false)
const categories = ['전체메뉴', '치이카와', '하치와레', '우사기', '모몽가', '기타']

const isLoggedIn = computed(() => checked.value && customerId.value.length > 0)
const formattedPoint = computed(() => new Intl.NumberFormat('ko-KR').format(point.value ?? 0))
const profileInitial = computed(() => customerId.value.slice(0, 1).toUpperCase() || 'S')
const selectedCategory = computed(() => String(route.query.category || '전체메뉴'))

onMounted(() => {
  loadProfile()
  window.addEventListener('auth-changed', loadProfile)
  window.addEventListener('profile-changed', loadProfile)
})

onUnmounted(() => {
  window.removeEventListener('auth-changed', loadProfile)
  window.removeEventListener('profile-changed', loadProfile)
})

watch(() => route.fullPath, loadProfile)

async function logout() {
  try {
    await api.post('/api/customers/logout')
  } finally {
    localStorage.removeItem('customerId')
    clearCart()
    customerId.value = ''
    point.value = null
    profileImageUrl.value = ''
    window.dispatchEvent(new Event('auth-changed'))
    await router.push('/login')
  }
}

function categoryLink(category: string) {
  if (!isLoggedIn.value) {
    return '/login'
  }
  return category === '전체메뉴'
    ? { path: '/products' }
    : { path: '/products', query: { category } }
}

async function loadProfile() {
  const storedCustomerId = localStorage.getItem('customerId') ?? ''
  if (!storedCustomerId) {
    checked.value = true
    customerId.value = ''
    point.value = null
    profileImageUrl.value = ''
    return
  }

  try {
    const response = await api.get<ApiResponse<OrderList>>(`/api/customers/${storedCustomerId}`)
    customerId.value = response.data.body.customerId
    point.value = response.data.body.customerPoint
    profileImageUrl.value = response.data.body.profileImageUrl ?? ''
  } catch {
    localStorage.removeItem('customerId')
    clearCart()
    customerId.value = ''
    point.value = null
    profileImageUrl.value = ''
    if (!['/login', '/signup'].includes(route.path)) {
      await router.push('/login')
    }
  } finally {
    checked.value = true
  }
}
</script>
