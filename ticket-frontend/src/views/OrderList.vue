<template>
  <div class="order-list-page page-container" v-loading="loading">
    <h1 class="page-title">我的订单</h1>

    <!-- 状态筛选 -->
    <div class="filter-tabs">
      <el-radio-group v-model="activeStatus" @change="handleTabChange">
        <el-radio-button :value="-1">全部</el-radio-button>
        <el-radio-button :value="0">待支付</el-radio-button>
        <el-radio-button :value="1">已支付</el-radio-button>
        <el-radio-button :value="2">已出票</el-radio-button>
        <el-radio-button :value="3">已取消</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 订单列表 -->
    <div class="order-list" v-if="orders.length">
      <div class="order-card card" v-for="order in orders" :key="order.orderNo">
        <!-- 订单头 -->
        <div class="order-header">
          <span class="order-no">订单号：{{ order.orderNo }}</span>
          <el-tag :type="statusType(order.status)" size="small">
            {{ statusText(order.status) }}
          </el-tag>
        </div>

        <!-- 订单内容 -->
        <div class="order-body">
          <div class="order-info">
            <h3 class="order-show-title">{{ order.showTitle || order.showName }}</h3>
            <p class="order-detail-line">
              <span class="label">场次：</span>
              <span>{{ order.sessionName }}</span>
            </p>
            <p class="order-detail-line">
              <span class="label">票档：</span>
              <span>{{ order.ticketLevelName }}</span>
            </p>
            <p class="order-detail-line">
              <span class="label">数量：</span>
              <span>{{ order.quantity }}张</span>
            </p>
          </div>
          <div class="order-amount">
            <span class="amount-label">合计</span>
            <span class="price">
              <span class="price-symbol">¥</span>
              <span class="price-value">{{ order.totalAmount }}</span>
            </span>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="order-actions">
          <!-- 待支付：支付 / 取消 -->
          <template v-if="order.status === 0">
            <el-button type="primary" size="small" @click="handlePay(order)">
              去支付
            </el-button>
            <el-button size="small" @click="handleCancel(order)">
              取消订单
            </el-button>
          </template>
          <!-- 已支付：查看详情 -->
          <template v-else-if="order.status === 1">
            <el-button type="primary" size="small" plain @click="goDetail(order)">
              查看详情
            </el-button>
          </template>
          <!-- 已出票：查看详情 -->
          <template v-else-if="order.status === 2">
            <el-button type="primary" size="small" plain @click="goDetail(order)">
              查看详情
            </el-button>
          </template>
          <!-- 已取消 -->
          <template v-else-if="order.status === 3">
            <el-button size="small" disabled>已取消</el-button>
          </template>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div class="empty-state" v-if="!loading && !orders.length">
      <div class="icon">📋</div>
      <p>{{ activeStatus === -1 ? '暂无订单' : '该状态下暂无订单' }}</p>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next, jumper"
        background
        @current-change="fetchOrders"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getUserOrders, cancelOrder } from '../api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const loading = ref(false)
const orders = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const activeStatus = ref(-1)

function statusText(status) {
  const map = { 0: '待支付', 1: '已支付', 2: '已出票', 3: '已取消', 4: '已退款', 5: '已超时' }
  return map[status] || '未知'
}

function statusType(status) {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info', 4: 'danger', 5: 'info' }
  return map[status] || 'info'
}

function handleTabChange() {
  pageNum.value = 1
  orders.value = []
  fetchOrders()
}

async function fetchOrders() {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    // 全部状态时不传 status 参数
    if (activeStatus.value !== -1) {
      params.status = activeStatus.value
    }
    const res = await getUserOrders(params)
    orders.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    // 错误已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

function goDetail(order) {
  router.push(`/order/${order.orderNo}`)
}

function handlePay(order) {
  router.push(`/order/${order.orderNo}`)
}

async function handleCancel(order) {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelOrder(order.orderNo)
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch (err) {
    // 用户取消或请求错误均已处理
  }
}

onMounted(() => {
  fetchOrders()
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

.filter-tabs {
  margin-bottom: 24px;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  padding: 20px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.order-no {
  font-size: 13px;
  color: #999;
}

.order-body {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
}

.order-info {
  flex: 1;
}

.order-show-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 8px;
}

.order-detail-line {
  font-size: 13px;
  color: #999;
  margin-bottom: 4px;
}

.order-detail-line .label {
  color: #bbb;
}

.order-amount {
  text-align: right;
  flex-shrink: 0;
}

.amount-label {
  display: block;
  font-size: 13px;
  color: #999;
  margin-bottom: 4px;
}

.order-amount .price-value {
  font-size: 22px;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 22px;
  }

  .order-body {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .order-amount {
    text-align: left;
  }

  .filter-tabs :deep(.el-radio-group) {
    flex-wrap: wrap;
    gap: 8px;
  }
}
</style>
