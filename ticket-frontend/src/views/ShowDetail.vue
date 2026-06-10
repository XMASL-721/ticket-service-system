<template>
  <div class="detail-page" v-loading="loading">
    <div class="page-container" v-if="show">
      <!-- 基本信息 -->
      <div class="detail-header card">
        <div class="detail-cover">
          <img :src="show.coverImage || defaultCover" :alt="show.title" class="cover-img" />
        </div>
        <div class="detail-info">
          <h1 class="show-title">{{ show.title }}</h1>
          <div class="info-list">
            <div class="info-item">
              <el-icon><Location /></el-icon>
              <span class="info-label">场馆：</span>
              <span>{{ show.venueName || '待定' }}</span>
            </div>
            <div class="info-item">
              <el-icon><Calendar /></el-icon>
              <span class="info-label">时间：</span>
              <span>{{ formatTime(show.startTime) }} - {{ formatTime(show.endTime) }}</span>
            </div>
            <div class="info-item">
              <el-icon><OfficeBuilding /></el-icon>
              <span class="info-label">城市：</span>
              <span>{{ show.city || '全国' }}</span>
            </div>
            <div class="info-item price-item">
              <el-icon><PriceTag /></el-icon>
              <span class="info-label">票价：</span>
              <span class="price">
                <span class="price-symbol">¥</span>
                <span class="price-value">{{ show.minPrice || '待定' }}</span>
              </span>
              <span class="price-suffix">起</span>
            </div>
          </div>
          <div class="show-desc">
            <h3>演出简介</h3>
            <p>{{ show.description || '暂无描述' }}</p>
          </div>
        </div>
      </div>

      <!-- 场次选择 -->
      <div class="sessions-section card" v-if="show.sessions && show.sessions.length">
        <h2 class="section-title">选择场次</h2>
        <div class="session-list">
          <div
            v-for="session in show.sessions"
            :key="session.id"
            class="session-item"
            :class="{ active: selectedSession?.id === session.id }"
            @click="selectSession(session)"
          >
            <div class="session-name">{{ session.name || session.sessionName }}</div>
            <div class="session-time">{{ formatTime(session.startTime) }}</div>
            <el-tag :type="session.status === 1 ? 'success' : 'info'" size="small">
              {{ session.status === 1 ? '售票中' : '未开售' }}
            </el-tag>
          </div>
        </div>
      </div>

      <!-- 票档选择 -->
      <div class="levels-section card" v-if="selectedSession && ticketLevels.length">
        <h2 class="section-title">选择票档</h2>
        <div class="level-list">
          <div
            v-for="level in ticketLevels"
            :key="level.id"
            class="level-item"
            :class="{
              active: selectedLevel?.id === level.id,
              disabled: level.remaining <= 0
            }"
            @click="selectLevel(level)"
          >
            <div class="level-name">{{ level.name || level.levelName }}</div>
            <div class="level-price price">
              <span class="price-symbol">¥</span>
              <span class="price-value">{{ level.price }}</span>
            </div>
            <div class="level-stock">
              <template v-if="level.remaining > 0">
                余票：<strong>{{ level.remaining }}</strong>
              </template>
              <template v-else>
                <el-tag type="danger" size="small">已售罄</el-tag>
              </template>
            </div>
          </div>
        </div>

        <!-- 购票按钮 -->
        <div class="purchase-action">
          <el-button
            type="primary"
            size="large"
            :disabled="!selectedLevel || selectedLevel.remaining <= 0"
            @click="handlePurchase"
          >
            立即购票
          </el-button>
        </div>
      </div>

      <div class="empty-state" v-if="selectedSession && !ticketLevels.length">
        <p>暂无可用票档</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store'
import { getShowDetail } from '../api/content'
import { ElMessage } from 'element-plus'
import { Location, Calendar, OfficeBuilding, PriceTag } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const show = ref(null)
const selectedSession = ref(null)
const selectedLevel = ref(null)
const ticketLevels = ref([])

const defaultCover = 'data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 300 400"><rect fill="%23409eff" width="300" height="400"/><text fill="white" font-size="40" x="50%" y="50%" text-anchor="middle" dy=".3em">🎫</text></svg>'

function formatTime(time) {
  if (!time) return '待定'
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

function selectSession(session) {
  selectedSession.value = session
  selectedLevel.value = null
  ticketLevels.value = session.ticketLevels || session.levels || []
}

function selectLevel(level) {
  if (level.remaining <= 0) return
  selectedLevel.value = level
}

function handlePurchase() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push(`/login?redirect=${encodeURIComponent(route.fullPath)}`)
    return
  }
  if (!selectedSession.value || !selectedLevel.value) {
    ElMessage.warning('请选择场次和票档')
    return
  }
  router.push({
    path: `/purchase/${route.params.id}`,
    query: {
      sessionId: selectedSession.value.id,
      ticketLevelId: selectedLevel.value.id
    }
  })
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getShowDetail(route.params.id)
    show.value = res.data

    // 默认选中第一个场次
    const sessions = show.value.sessions || []
    if (sessions.length) {
      selectSession(sessions[0])
    }
  } catch (err) {
    // 错误已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.detail-header {
  display: flex;
  gap: 32px;
  padding: 24px;
}

.detail-cover {
  flex-shrink: 0;
  width: 320px;
}

.cover-img {
  width: 100%;
  border-radius: 8px;
  object-fit: cover;
  aspect-ratio: 3/4;
}

.detail-info {
  flex: 1;
  min-width: 0;
}

.show-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 20px;
  line-height: 1.3;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 24px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  color: #666;
}

.info-item .el-icon {
  color: #409eff;
  font-size: 16px;
}

.info-label {
  color: #999;
  flex-shrink: 0;
}

.price-item {
  font-size: 16px;
}

.price-suffix {
  font-size: 13px;
  color: #999;
  margin-left: 4px;
}

.show-desc {
  border-top: 1px solid #f0f0f0;
  padding-top: 20px;
}

.show-desc h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 10px;
}

.show-desc p {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
}

/* 场次 */
.sessions-section,
.levels-section {
  margin-top: 20px;
}

.session-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.session-item {
  padding: 16px 20px;
  border: 2px solid #e8e8e8;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  min-width: 180px;
  text-align: center;
}

.session-item:hover {
  border-color: #409eff;
}

.session-item.active {
  border-color: #409eff;
  background: #ecf5ff;
}

.session-name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 6px;
}

.session-time {
  font-size: 13px;
  color: #999;
  margin-bottom: 8px;
}

/* 票档 */
.level-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.level-item {
  padding: 16px 24px;
  border: 2px solid #e8e8e8;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  min-width: 160px;
  text-align: center;
}

.level-item:hover:not(.disabled) {
  border-color: #409eff;
}

.level-item.active {
  border-color: #409eff;
  background: #ecf5ff;
}

.level-item.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.level-name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.level-price {
  margin-bottom: 6px;
}

.level-stock {
  font-size: 13px;
  color: #999;
}

.level-stock strong {
  color: #409eff;
}

.purchase-action {
  margin-top: 24px;
  text-align: center;
}

.purchase-action .el-button {
  min-width: 200px;
  font-size: 16px;
  padding: 14px 40px;
}

@media (max-width: 768px) {
  .detail-header {
    flex-direction: column;
    padding: 16px;
  }

  .detail-cover {
    width: 100%;
  }

  .show-title {
    font-size: 22px;
  }

  .session-list,
  .level-list {
    flex-direction: column;
  }

  .session-item,
  .level-item {
    min-width: 100%;
  }
}
</style>
