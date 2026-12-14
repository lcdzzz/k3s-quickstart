<template>
  <div class="page">
    <header class="header">
      <div>
        <h1>k3s Shop 商品列表</h1>
        <p class="sub">数据来源：外部 MySQL 8.4.11（k3s_shop.product）</p>
      </div>
      <div class="actions">
        <span class="user">你好，{{ nickname }}</span>
        <button class="btn-outline" @click="loadProducts" :disabled="loading">刷新</button>
        <button class="btn-danger" @click="logout">退出登录</button>
      </div>
    </header>

    <main class="content">
      <p v-if="loading" class="status">正在加载商品...</p>
      <p v-else-if="errorMsg" class="error">{{ errorMsg }}</p>

      <div v-else class="grid">
        <article v-for="item in products" :key="item.id" class="card">
          <div class="card-top">
            <h2>{{ item.name }}</h2>
            <span class="price">¥{{ Number(item.price).toFixed(2) }}</span>
          </div>
          <p class="desc">{{ item.description }}</p>
          <div class="meta">
            <span>编号 #{{ item.id }}</span>
            <span>库存：{{ item.stock }}</span>
          </div>
        </article>
      </div>
    </main>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const nickname = ref(localStorage.getItem('nickname') || '用户')
const products = ref([])
const loading = ref(false)
const errorMsg = ref('')

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('nickname')
  router.push('/login')
}

async function loadProducts() {
  loading.value = true
  errorMsg.value = ''
  try {
    const token = localStorage.getItem('token')
    const res = await fetch('/api/products', {
      headers: {
        Authorization: `Bearer ${token}`
      }
    })
    if (res.status === 401) {
      logout()
      return
    }
    const data = await res.json().catch(() => ({}))
    if (!res.ok) {
      errorMsg.value = data.message || `加载失败（${res.status}）`
      return
    }
    products.value = Array.isArray(data.data) ? data.data : []
  } catch (err) {
    errorMsg.value = '网络异常，无法获取商品列表'
  } finally {
    loading.value = false
  }
}

onMounted(loadProducts)
</script>

<style scoped>
.page {
  max-width: 960px;
  margin: 0 auto;
  padding: 28px 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e5e7eb;
}

h1 {
  font-size: 22px;
}

.sub {
  font-size: 13px;
  color: #6b7280;
  margin-top: 4px;
}

.actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user {
  font-size: 14px;
  color: #374151;
}

button {
  padding: 7px 14px;
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
}

.btn-outline {
  background: #ffffff;
  border: 1px solid #d1d5db;
  color: #374151;
}

.btn-danger {
  background: #ef4444;
  border: none;
  color: #ffffff;
}

.status {
  color: #6b7280;
  padding: 24px 0;
}

.error {
  color: #dc2626;
  padding: 16px 0;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.card {
  background: #ffffff;
  border-radius: 10px;
  padding: 18px;
  box-shadow: 0 2px 10px rgba(15, 23, 42, 0.05);
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 12px;
}

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 10px;
}

.card h2 {
  font-size: 16px;
  line-height: 1.4;
}

.price {
  color: #dc2626;
  font-weight: 600;
  font-size: 16px;
  white-space: nowrap;
}

.desc {
  font-size: 13px;
  color: #4b5563;
  line-height: 1.5;
}

.meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #6b7280;
  padding-top: 8px;
  border-top: 1px solid #f3f4f6;
}
</style>
