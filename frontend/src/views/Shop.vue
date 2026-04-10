<template>
  <div class="shop-container">
    <el-header class="main-header">
      <div class="header-content container">
        <div class="logo-section">
            <h1 @click="router.push('/')" style="cursor: pointer;">学习打卡系统</h1>
        </div>
        <div class="header-actions">
            <div class="user-info" v-if="userStore.user">
                <span class="points-badge">
                    <el-icon><Coin /></el-icon>
                    {{ formatPoints(userStore.user.points) }}
                </span>
            </div>
            <el-button @click="router.push('/')">返回仪表盘</el-button>
        </div>
      </div>
    </el-header>

    <el-main class="container main-content">
      <div class="page-header mb-4 flex-between">
          <h2>积分商城</h2>
          <div class="header-controls">
              <el-input
                  v-model="searchQuery"
                  placeholder="搜索商品..."
                  :prefix-icon="Search"
                  class="search-input mr-2"
                  clearable
              />
              <el-button type="info" @click="showHistory">
                  <el-icon class="el-icon--left"><List /></el-icon>兑换记录
              </el-button>
          </div>
      </div>

      <!-- Custom Scrollable Tabs -->
      <ScrollableTabs 
        v-model="activeTab" 
        :items="tabItems" 
        class="mb-4"
      />

      <!-- 补卡券购买区域 -->
      <div v-if="activeTab === 'RECHECKIN_COUPON'" class="recheckin-coupon-section">
        <el-card class="coupon-card">
          <div class="coupon-header">
            <el-icon class="coupon-icon"><Calendar /></el-icon>
            <div class="coupon-info">
              <h3>补卡券</h3>
              <p class="coupon-desc">购买后可额外补卡，不受每月2次限制</p>
            </div>
          </div>
          <div class="coupon-price">100 积分 / 张</div>
          <div class="coupon-buy">
            <el-input-number 
              v-model="couponQuantity" 
              :min="1" 
              :max="10" 
              :step="1"
              size="large"
            />
            <el-button 
              type="primary" 
              size="large" 
              @click="buyRecheckinCoupon"
              :disabled="!userStore.user || userStore.user.points < 100 * couponQuantity"
            >
              购买 ({{ 100 * couponQuantity }} 积分)
            </el-button>
          </div>
          <div class="coupon-balance" v-if="userStore.user">
            您当前拥有: <strong>{{ userStore.user.recheckinCoupons || 0 }}</strong> 张补卡券
          </div>
        </el-card>
      </div>

      <!-- Product Grid with Swipe Detection -->
      <div 
        class="product-grid-container" 
        @touchstart="handleTouchStart"
        @touchend="handleTouchEnd"
      >
        <div class="product-grid" v-if="filteredProducts.length > 0">
            <div 
                v-for="product in filteredProducts" 
                :key="product.id" 
                class="product-card"
                @click="openPreview(product)"
            >
                <div class="card-image">
                    <LazyImage :src="product.imageUrl" :alt="product.name" />
                    
                    <!-- Rarity Tag for Avatar Frames -->
                    <div class="rarity-tag" v-if="product.type === 'AVATAR_FRAME'" :class="getRarityClass(product.price)">
                        {{ getRarityText(product.price) }}
                    </div>

                    <div class="product-type-tag" v-if="product.stock <= 0">
                        <div class="sold-out-mask">
                            <el-icon><SoldOut /></el-icon>
                        </div>
                    </div>
                </div>
                <div class="card-info">
                    <div class="product-title">{{ product.name }}</div>
                    <div class="flex justify-between items-center mt-1">
                        <div class="product-price">{{ product.price }} 积分</div>
                        <div class="text-xs text-gray-500">剩余: {{ product.stock }}</div>
                    </div>
                </div>
                <!-- Stock Badge or Tag? Requirement says "Sold out UI: semi-transparent mask + SVG icon" -->
            </div>
        </div>
        
        <el-empty v-else description="暂无相关商品" />
      </div>

      <!-- History Dialog -->
      <el-dialog v-model="historyVisible" title="兑换记录" width="700px">
          <el-table :data="exchangeHistory" style="width: 100%" stripe empty-text="暂无兑换记录">
              <el-table-column label="商品名称">
                  <template #default="scope">
                      {{ getProductName(scope.row.productId) }}
                  </template>
              </el-table-column>
              <el-table-column prop="price" label="消耗积分" width="100">
                  <template #default="scope">
                      <span class="text-danger">-{{ scope.row.price }}</span>
                  </template>
              </el-table-column>
              <el-table-column prop="createTime" label="兑换时间" width="160">
                   <template #default="scope">
                       {{ formatTime(scope.row.createTime) }}
                   </template>
              </el-table-column>
              <el-table-column label="状态" width="100">
                <template #default="scope">
                    <el-tag :type="scope.row.status === 1 ? 'info' : 'success'">
                        {{ scope.row.status === 1 ? '已退款' : '成功' }}
                    </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80">
                <template #default="scope">
                    <el-button 
                        v-if="scope.row.status !== 1" 
                        type="danger" 
                        size="small" 
                        link 
                        @click="handleRefund(scope.row)"
                    >
                        退款
                    </el-button>
                </template>
            </el-table-column>
          </el-table>
      </el-dialog>
    </el-main>

    <!-- Product Preview Modal -->
    <ProductPreview 
        v-model:visible="previewVisible"
        :product="currentPreviewProduct"
        :user-points="userStore.user?.points || 0"
        @purchase="handleExchange"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { getProducts, exchangeProduct, getExchangeHistory, refundProduct } from '../api/shop'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Coin, Search, List, CircleClose as SoldOut, Calendar } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import ScrollableTabs from '../components/ScrollableTabs.vue'
import LazyImage from '../components/LazyImage.vue'
import ProductPreview from '../components/ProductPreview.vue'

const router = useRouter()
const userStore = useUserStore()
const products = ref<any[]>([])
const searchQuery = ref('')
const activeTab = ref('AVATAR_FRAME')
const historyVisible = ref(false)
const exchangeHistory = ref<any[]>([])
// const gridContainer = ref<HTMLElement | null>(null)

// Preview State
const previewVisible = ref(false)
const currentPreviewProduct = ref<any>(null)

// 补卡券购买
const couponQuantity = ref(1)

// Tabs Configuration
const tabItems = [
    { label: '头像框', value: 'AVATAR_FRAME' },
    { label: '静态背景', value: 'STATIC_BG' }, // Maps to SKIN
    { label: '动态背景', value: 'DYNAMIC_BG' },
    { label: '称号', value: 'TITLE' },
    { label: '实物周边', value: 'PHYSICAL' },
    { label: '优惠券', value: 'COUPON' },
    { label: '补卡券', value: 'RECHECKIN_COUPON' }
]

// Map existing types to new requirements for demo purposes
// In real app, backend should support these. 
// I will map 'SKIN' to 'STATIC_BG' and 'DYNAMIC_BG' randomly or by some logic if needed.
// For now, I'll stick to the type strings.

const loadProducts = async () => {
    try {
        const res: any = await getProducts()
        products.value = res.data
    } catch (error) {
        console.error(error)
    }
}

const filteredProducts = computed(() => {
    let result = products.value
    // Filtering logic
    // For demo, I might need to map the types if the backend data doesn't match new tabs
    // Let's assume strict matching first.
    if (activeTab.value !== 'ALL') {
         // Special handling for mapping old data to new tabs if needed
         if (activeTab.value === 'STATIC_BG') {
             result = result.filter(p => p.type === 'SKIN' || p.type === 'STATIC_BG')
         } else {
             result = result.filter(p => p.type === activeTab.value)
         }
    }
    if (searchQuery.value) {
        result = result.filter(p => p.name.toLowerCase().includes(searchQuery.value.toLowerCase()))
    }
    return result
})

// Swipe Logic
const touchStart = ref({ x: 0, t: 0 })

const handleTouchStart = (e: TouchEvent) => {
    touchStart.value = { x: e.touches[0]!.clientX, t: Date.now() }
}

const handleTouchEnd = (e: TouchEvent) => {
    const dx = e.changedTouches[0]!.clientX - touchStart.value.x
    const dt = Date.now() - touchStart.value.t
    const width = window.innerWidth
    
    // Threshold 30% of screen width (approx)
    // Or Velocity check (dx/dt)
    const velocity = Math.abs(dx / dt)
    
    // Condition: >30% width OR (>50px AND velocity > 0.5)
    if (Math.abs(dx) > width * 0.3 || (Math.abs(dx) > 50 && velocity > 0.5)) {
        if (dx > 0) {
            // Swipe Right -> Prev Tab
            switchTab(-1)
        } else {
            // Swipe Left -> Next Tab
            switchTab(1)
        }
    }
}

const switchTab = (direction: number) => {
    const currentIndex = tabItems.findIndex(item => item.value === activeTab.value)
    if (currentIndex === -1) return
    
    let newIndex = currentIndex + direction
    if (newIndex < 0) newIndex = 0
    if (newIndex >= tabItems.length) newIndex = tabItems.length - 1
    
    if (tabItems[newIndex]) {
        activeTab.value = tabItems[newIndex]!.value
    }
}

// Helpers
const formatPoints = (points: number) => {
    // "1,000.00"
    return points ? points.toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ",") : '0.00'
}

const formatTime = (time: string) => {
    return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

const getProductName = (id: number) => {
    const p = products.value.find(x => x.id === id)
    return p ? p.name : '未知商品'
}

const showHistory = async () => {
    if (!userStore.user) return
    try {
        const res: any = await getExchangeHistory(userStore.user.id)
        exchangeHistory.value = res.data
        historyVisible.value = true
    } catch (error) {
        console.error(error)
    }
}

const handleRefund = async (record: any) => {
    try {
        await ElMessageBox.confirm('确定要申请退款吗？', '提示', { type: 'warning' })
        await refundProduct(record.id)
        ElMessage.success('退款成功')
        showHistory()
        loadProducts() // Update stock/points
        // Update user points
        await userStore.fetchUser()
    } catch (error) {
        if (error !== 'cancel') console.error(error)
    }
}

const openPreview = (product: any) => {
    currentPreviewProduct.value = product
    previewVisible.value = true
}

const getRarityClass = (price: number) => {
    if (price >= 4000) return 'rarity-legendary'
    if (price >= 1000) return 'rarity-rare'
    return 'rarity-common'
}

const getRarityText = (price: number) => {
    if (price >= 4000) return '传说'
    if (price >= 1000) return '稀有'
    return '普通'
}

const handleExchange = async (product: any, shippingInfo?: any) => {
    if (!userStore.user) {
        ElMessage.warning('请先登录')
        return
    }
    if (userStore.user.points < product.price) {
        ElMessage.error('积分不足')
        return
    }
    
    try {
        // Pass shippingInfo if available
        const payload = shippingInfo ? { ...shippingInfo } : undefined
        await exchangeProduct(userStore.user.id, product.id, payload)
        
        ElMessage.success('兑换成功')
        await loadProducts()
        // Refresh user points
        await userStore.fetchUser() 
        showHistory()
    } catch (error: any) {
        console.error(error)
        ElMessage.error(error.message || '兑换失败')
    }
}

// 购买补卡券
const buyRecheckinCoupon = async () => {
    if (!userStore.user) {
        ElMessage.warning('请先登录')
        return
    }
    
    const totalPrice = 100 * couponQuantity.value
    if (userStore.user.points < totalPrice) {
        ElMessage.error('积分不足')
        return
    }
    
    try {
        await ElMessageBox.confirm(
            `确定要购买 ${couponQuantity.value} 张补卡券吗？将消耗 ${totalPrice} 积分`,
            '确认购买',
            { type: 'warning' }
        )
        
        // 调用购买API
        const { buyRecheckinCoupon: buyCouponApi } = await import('../api/shop')
        await buyCouponApi(userStore.user.id, couponQuantity.value)
        
        ElMessage.success(`购买成功！获得 ${couponQuantity.value} 张补卡券`)
        await userStore.fetchUser() // 刷新用户数据
    } catch (error: any) {
        if (error !== 'cancel') {
            console.error(error)
            ElMessage.error(error.message || '购买失败')
        }
    }
}

onMounted(() => {
    loadProducts()
})
</script>

<style scoped>
.shop-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #F5F7FA 0%, #E8ECF1 100%);
}

.main-header {
  background: var(--bg-color-white) !important;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  padding: 0;
  height: 64px;
  line-height: 64px;
  transition: all var(--transition-base);
  position: sticky;
  top: 0;
  z-index: var(--z-sticky);
  backdrop-filter: blur(10px);
  background: rgba(255, 255, 255, 0.95) !important;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

.logo-section h1 {
  margin: 0;
  font-size: var(--font-xl);
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  cursor: pointer;
  transition: all var(--transition-base);
}

.logo-section h1:hover {
  transform: scale(1.05);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  background: linear-gradient(135deg, #FFD26F 0%, #FF8C00 100%);
  border-radius: var(--radius-circle);
  box-shadow: 0 4px 16px rgba(255, 140, 0, 0.3);
  transition: all var(--transition-base);
}

.user-info:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 140, 0, 0.4);
}

.points-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-md);
  font-weight: 700;
  color: white;
}

.main-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  margin-bottom: 24px;
  padding: 24px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  border-radius: var(--radius-lg);
  border: 1px solid rgba(102, 126, 234, 0.1);
  animation: fadeInDown 0.5s ease-out;
}

.page-header h2 {
  margin: 0;
  font-size: var(--font-2xl);
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-controls {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-input {
  width: 280px;
}

.product-grid-container {
  animation: fadeInUp 0.5s ease-out;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
  padding-bottom: 32px;
}

.product-card {
  background: white;
  border-radius: var(--radius-lg);
  overflow: hidden;
  cursor: pointer;
  transition: all var(--transition-base);
  border: 2px solid var(--border-color-lighter);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  height: 320px;
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.15);
  border-color: var(--primary-color-light);
}

.product-card:active {
  transform: translateY(-4px);
}

.card-image {
  width: 100%;
  height: 200px;
  position: relative;
  background: linear-gradient(135deg, #F5F7FA 0%, #E8ECF1 100%);
  overflow: hidden;
}

.card-image :deep(img) {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: all var(--transition-base);
}

.product-card:hover .card-image :deep(img) {
  transform: scale(1.1);
}

.sold-out-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48px;
  color: var(--text-placeholder);
  z-index: 2;
}

.rarity-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 12px;
  border-radius: var(--radius-circle);
  font-size: var(--font-xs);
  color: white;
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  z-index: 1;
  backdrop-filter: blur(4px);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.rarity-common {
  background: linear-gradient(135deg, #909399 0%, #6B6E73 100%);
}

.rarity-rare {
  background: linear-gradient(135deg, #409EFF 0%, #337ecc 100%);
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.5);
}

.rarity-legendary {
  background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
  box-shadow: 0 2px 12px rgba(255, 215, 0, 0.6), 0 0 20px rgba(255, 215, 0, 0.3);
  animation: glow 2s ease-in-out infinite;
}

@keyframes glow {
  0%, 100% {
    box-shadow: 0 2px 12px rgba(255, 215, 0, 0.6), 0 0 20px rgba(255, 215, 0, 0.3);
  }
  50% {
    box-shadow: 0 2px 16px rgba(255, 215, 0, 0.8), 0 0 30px rgba(255, 215, 0, 0.5);
  }
}

.card-info {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  background: white;
}

.product-title {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 12px;
}

.product-price {
  font-size: var(--font-lg);
  font-weight: 700;
  background: linear-gradient(135deg, #FF5722 0%, #FF8A65 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.flex {
  display: flex;
}

.justify-between {
  justify-content: space-between;
}

.items-center {
  align-items: center;
}

.text-xs {
  font-size: var(--font-xs);
}

.text-gray-500 {
  color: var(--text-secondary);
}

/* Responsive Design */
@media (max-width: 1200px) {
  .product-grid {
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    gap: 20px;
  }
}

@media (max-width: 768px) {
  .main-content {
    padding: 16px;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
    padding: 20px;
  }
  
  .header-controls {
    width: 100%;
    flex-direction: column;
  }
  
  .search-input {
    width: 100%;
  }
  
  .product-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 16px;
  }
  
  .product-card {
    height: 260px;
  }
  
  .card-image {
    height: 160px;
  }
  
  .card-info {
    padding: 12px;
  }
  
  .product-title {
    font-size: var(--font-sm);
  }
  
  .product-price {
    font-size: var(--font-base);
  }
}

@media (max-width: 480px) {
  .product-grid {
    grid-template-columns: 1fr;
  }
  
  .product-card {
    height: 280px;
  }
  
  .card-image {
    height: 180px;
  }
}

/* 补卡券样式 */
.recheckin-coupon-section {
  margin-bottom: 24px;
}

.coupon-card {
  max-width: 600px;
  margin: 0 auto;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
}

.coupon-card :deep(.el-card__body) {
  padding: 32px;
}

.coupon-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 24px;
}

.coupon-icon {
  font-size: 48px;
  color: #FFD700;
}

.coupon-info h3 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 700;
}

.coupon-desc {
  margin: 0;
  font-size: 14px;
  opacity: 0.9;
}

.coupon-price {
  font-size: 32px;
  font-weight: 700;
  text-align: center;
  margin: 24px 0;
  color: #FFD700;
}

.coupon-buy {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.coupon-balance {
  text-align: center;
  font-size: 16px;
  opacity: 0.9;
}

.coupon-balance strong {
  color: #FFD700;
  font-size: 20px;
}
</style>
