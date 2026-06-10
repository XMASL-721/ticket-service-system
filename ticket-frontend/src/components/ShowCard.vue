<template>
  <div class="show-card card" @click="goDetail">
    <!-- 封面图 -->
    <div class="cover-wrapper">
      <img
        :src="show.coverImage || defaultCover"
        :alt="show.title"
        class="cover-image"
      />
      <div class="city-tag">{{ show.city || '全国' }}</div>
    </div>

    <!-- 信息区 -->
    <div class="show-info">
      <h3 class="show-title">{{ show.title }}</h3>
      <p class="show-venue">
        <el-icon><Location /></el-icon>
        {{ show.venueName }}
      </p>
      <p class="show-time">
        <el-icon><Calendar /></el-icon>
        {{ formatTime(show.startTime) }}
      </p>
      <div class="show-price">
        <span class="price">
          <span class="price-symbol">¥</span>
          <span class="price-value">{{ show.minPrice || '待定' }}</span>
        </span>
        <span class="price-label">起</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { Location, Calendar } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const props = defineProps({
  show: {
    type: Object,
    required: true
  }
})

const router = useRouter()

const defaultCover = 'data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 300 400"><rect fill="%23409eff" width="300" height="400"/><text fill="white" font-size="40" x="50%" y="50%" text-anchor="middle" dy=".3em">🎫</text></svg>'

function formatTime(time) {
  if (!time) return '待定'
  return dayjs(time).format('YYYY.MM.DD HH:mm')
}

function goDetail() {
  router.push(`/show/${props.show.id}`)
}
</script>

<style scoped>
.show-card {
  cursor: pointer;
  padding: 0;
  overflow: hidden;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.show-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.cover-wrapper {
  position: relative;
  width: 100%;
  padding-top: 133%; /* 3:4 比例 */
  overflow: hidden;
}

.cover-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.show-card:hover .cover-image {
  transform: scale(1.05);
}

.city-tag {
  position: absolute;
  top: 8px;
  left: 8px;
  background: rgba(0, 0, 0, 0.6);
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.show-info {
  padding: 12px 16px 16px;
}

.show-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

.show-venue,
.show-time {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #999;
  margin-bottom: 4px;
}

.show-price {
  margin-top: 8px;
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.price-label {
  font-size: 12px;
  color: #999;
}
</style>
