import { computed, ref } from 'vue'
import type { Product } from './client'

export interface CartItem {
  productId: number
  productName: string
  productPrice: number
  productImageUrl?: string | null
  quantity: number
}

const CART_KEY = 'pointshop-cart'

const items = ref<CartItem[]>(loadCart())

export const cartItems = items
export const cartCount = computed(() => items.value.reduce((sum, item) => sum + item.quantity, 0))
export const cartTotal = computed(() => items.value.reduce((sum, item) => sum + item.productPrice * item.quantity, 0))

export function addCartItem(product: Product, quantity: number) {
  const safeQuantity = Math.max(1, Math.floor(quantity || 1))
  const existing = items.value.find((item) => item.productId === product.id)
  if (existing) {
    existing.quantity += safeQuantity
    existing.productImageUrl = product.productImageUrl ?? existing.productImageUrl ?? null
  } else {
    items.value.push({
      productId: product.id,
      productName: product.productName,
      productPrice: product.productPrice,
      productImageUrl: product.productImageUrl ?? null,
      quantity: safeQuantity
    })
  }
  persist()
}

export function updateCartItem(productId: number, quantity: number) {
  const nextQuantity = Math.max(1, Math.floor(quantity || 1))
  const existing = items.value.find((item) => item.productId === productId)
  if (existing) {
    existing.quantity = nextQuantity
    persist()
  }
}

export function removeCartItem(productId: number) {
  items.value = items.value.filter((item) => item.productId !== productId)
  persist()
}

export function clearCart() {
  items.value = []
  persist()
}

function loadCart(): CartItem[] {
  try {
    const stored = localStorage.getItem(CART_KEY)
    if (!stored) return []
    const parsed = JSON.parse(stored) as CartItem[]
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

function persist() {
  localStorage.setItem(CART_KEY, JSON.stringify(items.value))
}
