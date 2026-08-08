<template>
  <section class="auth-layout">
    <form class="auth-panel" @submit.prevent="login">
      <div class="section-title">
        <p>Welcome</p>
        <h1>로그인</h1>
      </div>

      <label>
        아이디
        <input v-model.trim="customerId" required autocomplete="username" />
      </label>
      <label>
        비밀번호
        <input v-model="password" required type="password" autocomplete="current-password" />
      </label>

      <p v-if="message" class="message error">{{ message }}</p>

      <button class="primary-button" type="submit" :disabled="loading">
        {{ loading ? 'Signing in...' : 'Login' }}
      </button>
      <RouterLink class="text-link" to="/signup">Sign up</RouterLink>
    </form>
  </section>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { api, errorMessage, type ApiResponse, type CustomerSummary } from '../api/client'

const router = useRouter()
const customerId = ref('')
const password = ref('')
const loading = ref(false)
const message = ref('')

async function login() {
  loading.value = true
  message.value = ''
  try {
    const response = await api.post<ApiResponse<CustomerSummary>>('/api/customers/login', {
      customerId: customerId.value,
      customerPassword: password.value
    })
    localStorage.setItem('customerId', response.data.body.customerId)
    window.dispatchEvent(new Event('auth-changed'))
    await router.push('/products')
  } catch (error) {
    message.value = errorMessage(error)
  } finally {
    loading.value = false
  }
}
</script>
