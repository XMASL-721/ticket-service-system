<template>
  <div class="order-detail-page page-container" v-loading="loading">
    <div v-if="order">
      <!-- 订单状态 -->
      <div class="status-banner" :class="statusClass(order.status)">
        <div class="status-main">
          <el-icon class="status-icon" :size="32">
            <component :is="statusIcon(order.status)" />
          </el-icon>
          <div>
            <h2 class="status-text">{{ statusText(order.status) }}</h2>
            <p class="status-hint">{{ statusHint(order.status) }}</p>
          </div>
        </div>
        <!-- 倒计时 -->
        <div class="countdown" v-if="order.status === 0 && countdown > 0">
          <el-icon><Timer /></el-icon>
          <span>剩余支付时间：</span>
          <span class="countdown-time">{{ formatCountdown(countdown) }}</span>
        </div>
      </div>

      <!-- 订单信息 -->
      <div class="info-card card">
        <h3 class="card-title">订单信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <span class="label">订单编号</span>
            <span class="value">{{ order.orderNo }}</span>
          </div>
          <div class="info-item">
            <span class="label">下单时间</span>
            <span class="value">{{ formatTime(order.createTime) }}</span>
          </div>
          <div class="info-item" v-if="order.expireTime">
            <span class="label">支付截止</span>
            <span class="value">{{ formatTime(order.expireTime) }}</span>
          </div>
          <div class="info-item">
            <span class="label">订单状态</span>
            <el-tag :type="statusTagType(order.status)" size="small">
              {{ statusText(order.status) }}
            </el-tag>
          </div>
        </div>
      </div>

      <!-- 演出信息 -->
      <div class="info-card card">
        <h3 class="card-title">演出信息</h3>
        <div class="info-grid">
          <div class="info-item full-width">
            <span class="label">演出名称</span>
            <span class="value show-name">{{ order.showTitle || order.showName }}</span>
          </div>
          <div class="info-item">
            <span class="label">演出场次</span>
            <span class="value">{{ order.sessionName }}</span>
          </div>
          <div class="info-item">
            <span class="label">票档</span>
            <span class="value">{{ order.ticketLevelName }}</span>
          </div>
          <div class="info-item">
            <span class="label">购买数量</span>
            <span class="value">{{ order.quantity }}张</span>
          </div>
        </div>
      </div>

      <!-- 票品信息 -->
      <div class="info-card card" v-if="order.tickets && order.tickets.length">
        <h3 class="card-title">票品信息</h3>
        <el-table :data="order.tickets" stripe>
          <el-table-column label="座位信息" prop="seatInfo" />
          <el-table-column label="票码" prop="ticketCode" />
          <el-table-column label="状态" prop="status">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '已出票' : '待出票' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 支付信息 -->
      <div class="info-card card" v-if="order.status >= 1">
        <h3 class="card-title">支付信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <span class="label">支付金额</span>
            <span class="value price">
              <span class="price-symbol">¥</span>
              <span class="price-value">{{ order.totalAmount }}</span>
            </span>
          </div>
          <div class="info-item" v-if="order.payChannel">
            <span class="label">支付方式</span>
            <span class="value">{{ order.payChannel }}</span>
          </div>
          <div class="info-item" v-if="order.payTime">
            <span class="label">支付时间</span>
            <span class="value">{{ formatTime(order.payTime) }}</span>
          </div>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="action-section" v-if="order.status === 0">
        <el-button type="primary" size="large" :loading="paying" @click="handlePay">
          模拟支付
        </el-button>
        <el-button size="large" @click="handleCancel">
          取消订单
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getOrderDetail, cancelOrder } from '../api/order'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Timer, CircleCheck, Clock, CircleClose, SuccessFilled, WarningFilled } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const paying = ref(false)
const order = ref(null)
const countdown = ref(0)
let countdownTimer = null

function formatTime(time) {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

function statusText(status) {
  const map = { 0: '待支付', 1: '已支付', 2: '已出票', 3: '已取消', 4: '已退款', 5: '已超时' }
  return map[status] || '未知'
}

function statusTagType(status) {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info', 4: 'danger', 5: 'info' }
  return map[status] || 'info'
}

function statusClass(status) {
  const map = { 0: 'status-warning', 1: 'status-success', 2: 'status-success', 3: 'status-grey', 4: 'status-danger', 5: 'status-grey' }
  return map[status] || ''
}

function statusIcon(status) {
  if (status === 0) return Clock
  if (status === 1 || status === 2) return CircleCheck
  if (status === 3 || status === 5) return CircleClose
  return WarningFilled
}

function statusHint(status) {
  if (status === 0) return '请尽快完成支付，超时订单将自动取消'
  if (status === 1) return '支付成功，等待出票'
  if (status === 2) return '出票成功，请凭票入场'
  if (status === 3) return '订单已取消'
  return ''
}

function formatCountdown(seconds) {
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

function startCountdown() {
  if (!order.value || order.value.status !== 0 || !order.value.expireTime) return

  const expireMs = dayjs(order.value.expireTime).valueOf()
  const nowMs = Date.now()
  const remainingSec = Math.max(0, Math.floor((expireMs - nowMs) / 1000))
  countdown.value = remainingSec

  countdownTimer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(countdownTimer)
      countdownTimer = null
      ElMessage.warning('订单已超时')
      fetchOrder()
    }
  }, 1000)
}

async function fetchOrder() {
  loading.value = true
  try {
    const res = await getOrderDetail(route.params.orderNo)
    order.value = res.data
    startCountdown()
  } catch (err) {
    // 错误已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

async function handlePay() {
  paying.value = true
  try {
    // 模拟支付：刷新订单详情（后端可对接支付接口）
    ElMessage.success('模拟支付成功')
    await fetchOrder()
  } catch (err) {
    // 错误已由请求拦截器统一处理
  } finally {
    paying.value = false
  }
}

async function handleCancel() {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelOrder(route.params.orderNo)
    ElMessage.success('订单已取消')
    fetchOrder()
  } catch (err) {
    // 用户取消或请求错误均已处理
  }
}

onMounted(() => {
  fetchOrder()
})

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
})
</script>

<style scoped>
.status-banner {
  padding: 24px;
  border-radius: 8px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.status-main {
  display: flex;
  align-items: center;
  gap: 16px;
}

.status-warning {
  background: linear-gradient(135deg, #fff7e6, #ffe7ba);
  color: #fa8c16;
}

.status-success {
  background: linear-gradient(135deg, #f6ffed, #d9f7be);
  color: #52c41a;
}

.status-grey {
  background: linear-gradient(135deg, #fafafa, #f0f0f0);
  color: #999;
}

.status-danger {
  background: linear-gradient(135deg, #fff1f0, #ffccc7);
  color: #ff4d4f;
}

.status-text {
  font-size: 22px;
  font-weight: 700;
}

.status-hint {
  font-size: 13px;
  opacity: 0.8;
  margin-top: 4px;
}

.countdown {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #fa8c16;
}

.countdown-time {
  font-weight: 700;
  font-size: 16px;
}

.info-card {
  margin-bottom: 16px;
  padding: 20px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.info-item .label {
  font-size: 13px;
  color: #999;
}

.info-item .value {
  font-size: 15px;
  color: #333;
  font-weight: 500;
}

.show-name {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.action-section {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 24px;
  padding-bottom: 40px;
}

.action-section .el-button {
  min-width: 140px;
}

@media (max-width: 768px) {
  .status-banner {
    flex-direction: column;
    align-items: flex-start;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .action-section {
    flex-direction: column;
    padding: 0 16px 40px;
  }

  .action-section .el-button {
    width: 100%;
  }
}
</style>
