import axios from 'axios'

export interface ApiResponse<T> {
  success: boolean
  code: string
  message: string
  body: T
}

export interface PagedList<T> {
  items: T[]
  offset: number
  count: number
  totalElements: number
  totalPages: number
}

export interface Product {
  id: number
  productName: string
  productPrice: number
  productImageUrl?: string
  productCategory?: string
}

export interface CustomerSummary {
  customerId: string
  customerName: string
  customerPoint: number
  profileImageUrl?: string | null
}

export interface OrderItem {
  productId: number
  productName: string
  productPrice: number
  quantity: number
  productImageUrl?: string | null
  productCategory?: string | null
}

export interface OrderSummary {
  orderId: number
  orderNumber: string
  orderedAt: string
  status: string
  totalAmount: number
  totalQuantity: number
  items: OrderItem[]
}

export interface OrderList {
  customerId: string
  customerName: string
  customerPoint: number
  profileImageUrl?: string | null
  products: OrderItem[]
  orders: OrderSummary[]
}

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080',
  withCredentials: true
})

export function errorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data as Partial<ApiResponse<unknown>> | undefined
    return data?.message || data?.code || error.message
  }
  return '요청 처리 중 오류가 발생했습니다.'
}
