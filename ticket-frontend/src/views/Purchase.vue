<template>
  <div class="purchase-page page-container" v-loading="loading">
    <h1 class="page-title">确认订单</h1>

    <div class="purchase-content" v-if="orderInfo">
      <!-- 订单摘要 -->
      <div class="order-summary card">
        <h2 class="card-title">演出信息</h2>
        <div class="summary-row">
          <span class="label">演出名称</span>
          <span class="value">{{ orderInfo.showName }}</span>
        </div>
        <div class="summary-row">
          <span class="label">演出场次</span>
          <span class="value">{{ orderInfo.sessionName }}</span>
        </div>
        <div class="summary-row">
          <span class="label">票档</span>
          <span class="value">{{ orderInfo.ticketLevelName }}</span>
        </div>
        <div class="summary-row">
          <span class="label">单价</span>
          <span class="value price">
            <span class="price-symbol">¥</span>
            <span class="price-value">{{ orderInfo.price }}</span>
          </span>
        </div>
      </div>

      <!-- 数量选择 -->
      <div class="quantity-section card">
        <h2 class="card-title">购票数量</h2>
        <div class="quantity-row">
          <span class="label">数量</span>
          <el-input-number
            v-model="quantity"
            :min="1"
            :max="4"
            size="large"
          />
          <span class="hint">每人限购4张</span>
        </div>
      </div>

      <!-- 合计 -->
      <div class="total-section card">
        <div class="total-row">
          <span class="total-label">合计金额</span>
          <span class="total-amount price">
            <span class="price-symbol">¥</span>
            <span class="total-value">{{ totalAmount }}</span>
          </span>
        </div>
        <el-button
          type="primary"
          size="large"
          class="submit-btn"
          :loading="submitting"
          @click="handlePurchase"
        >
          确认购票
        </el-button>
      </div>

      <!-- 支付倒计时 -->
      <div class="countdown-section card" v-if="countdown > 0">
        <el-icon class="countdown-icon"><Timer /></el-icon>
        <span>请在</span>
        <span class="countdown-time">{{ formatCountdown(countdown) }}</span>
        <span>内完成支付，超时订单将自动取消</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getShowDetail } from '../api/content'
import { purchase } from '../api/purchase'
import { ElMessage } from 'element-plus'
import { Timer } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const orderInfo = ref(null)
const quantity = ref(1)
const countdown = ref(0)
let countdownTimer = null

const totalAmount = computed(() => {
  if (!orderInfo.value) return '0.00'
  return (orderInfo.value.price * quantity.value).toFixed(2)
})

function generateUUID() {
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, c => {
    const r = (Math.random() * 16) | 0
    const v = c === 'x' ? r : (r & 0x3) | 0x8
    return v.toString(16)
  })
}

function formatCountdown(seconds) {
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

function startCountdown(totalSeconds) {
  countdown.value = totalSeconds
  countdownTimer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(countdownTimer)
      countdownTimer = null
    }
  }, 1000)
}

async function handlePurchase() {
  submitting.value = true
  try {
    const res = await purchase({
      showId: route.params.showId,
      sessionId: route.query.sessionId,
      ticketLevelId: route.query.ticketLevelId,
      quantity: quantity.value,
      idempotentToken: generateUUID()
    })

    // 开始支付倒计时（15分钟）
    startCountdown(15 * 60)
    ElMessage.success('下单成功，请尽快完成支付')
    router.push(`/order/${res.data.orderNo}`)
  } catch (err) {
    // 错误已由请求拦截器统一处理
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getShowDetail(route.params.showId)
    const showData = res.data

    // 从详情中查找对应的场次和票档信息
    const sessions = showData.sessions || []
    const session = sessions.find(s => String(s.id) === String(route.query.sessionId))
    const levels = session?.ticketLevels || session?.levels || []
    const level = levels.find(l => String(l.id) === String(route.query.ticketLevelId))

    orderInfo.value = {
      showName: showData.title,
      sessionName: session?.name || session?.sessionName || '',
      ticketLevelName: level?.name || level?.levelName || '',
      price: level?.price || 0
    }
  } catch (err) {
    // 错误已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
})

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
})
</script>

<style scoped>
.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 24px;
  padding-left: 12px;
  border-left: 4px solid #409eff;
}

.purchase-content {
  max-width: 640px;
  margin: 0 auto;
}

.order-summary .card-title,
.quantity-section .card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.order-summary {
  margin-bottom: 16px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #fafafa;
}

.summary-row:last-child {
  border-bottom: none;
}

.summary-row .label {
  font-size: 14px;
  color: #999;
}

.summary-row .value {
  font-size: 15px;
  color: #333;
  font-weight: 500;
}

.quantity-section {
  margin-bottom: 16px;
}

.quantity-row {
  display: flex;
  align-items: center;
  gap: 16px;
}

.quantity-row .label {
  font-size: 14px;
  color: #999;
}

.quantity-row .hint {
  font-size: 13px;
  color: #bbb;
}

.total-section {
  text-align: center;
  margin-bottom: 16px;
}

.total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.total-label {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
}

.total-value {
  font-size: 32px;
  font-weight: 700;
}

.submit-btn {
  width: 100%;
  font-size: 18px;
  padding: 14px 0;
}

.countdown-section {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.countdown-icon {
  color: #fa8c16;
  font-size: 18px;
}

.countdown-time {
  font-weight: 700;
  color: #fa8c16;
  font-size: 16px;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 22px;
  }

  .total-value {
    font-size: 26px;
  }
}
</style>
