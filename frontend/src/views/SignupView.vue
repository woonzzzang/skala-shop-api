<template>
  <section class="auth-layout">
    <form class="auth-panel" @submit.prevent="signup">
      <div class="section-title">
        <p>Join</p>
        <h1>회원가입</h1>
      </div>

      <label>
        아이디
        <input v-model.trim="customerId" required autocomplete="username" />
      </label>
      <label>
        이름
        <input v-model.trim="customerName" autocomplete="name" />
      </label>
      <label>
        비밀번호
        <input v-model="password" required type="password" autocomplete="new-password" />
      </label>
      <label>
        비밀번호 확인
        <input v-model="passwordConfirm" required type="password" autocomplete="new-password" />
      </label>

      <p v-if="message" class="message" :class="{ error: isError }">{{ message }}</p>

      <button class="primary-button" type="submit" :disabled="loading">
        {{ loading ? 'Creating...' : 'Create Account' }}
      </button>
      <RouterLink class="text-link" to="/login">Login</RouterLink>
    </form>
  </section>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { api, errorMessage, type ApiResponse, type CustomerSummary } from '../api/client'

const router = useRouter()
const customerId = ref('')
const customerName = ref('')
const password = ref('')
const passwordConfirm = ref('')
const loading = ref(false)
const message = ref('')
const isError = ref(false)

async function signup() {
  if (password.value !== passwordConfirm.value) {
    message.value = '비밀번호가 일치하지 않습니다.'
    isError.value = true
    return
  }

  loading.value = true
  message.value = ''
  try {
    await api.post<ApiResponse<CustomerSummary>>('/api/customers', {
      customerId: customerId.value,
      customerName: customerName.value,
      customerPassword: password.value
    })
    await router.push('/login')
  } catch (error) {
    message.value = errorMessage(error)
    isError.value = true
  } finally {
    loading.value = false
  }
}
</script>
