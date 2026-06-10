<template>
  <div class="home-page" v-loading="loading">
    <!-- Hero Banner -->
    <section class="hero-banner">
      <div class="hero-content">
        <h1 class="hero-title">发现精彩演出，开启美好时光</h1>
        <p class="hero-desc">演唱会、话剧、体育赛事，海量优质票务等你来选</p>
      </div>
    </section>

    <div class="page-container">
      <!-- 分类导航 -->
      <section class="category-section" v-if="categories.length">
        <h2 class="section-title">演出分类</h2>
        <div class="category-chips">
          <el-tag
            v-for="cat in categories"
            :key="cat.id"
            size="large"
            effect="plain"
            class="category-chip"
            @click="$router.push(`/category/${cat.id}`)"
          >
            {{ cat.name }}
          </el-tag>
        </div>
      </section>

      <!-- 热门推荐 -->
      <section class="hot-section" v-if="hotShows.length">
        <h2 class="section-title">热门推荐</h2>
        <div class="show-grid">
          <ShowCard
            v-for="show in hotShows"
            :key="show.id"
            :show="show"
          />
        </div>
      </section>

      <!-- 空状态 -->
      <div class="empty-state" v-if="!loading && !hotShows.length">
        <div class="icon">🎭</div>
        <p>暂无演出信息，敬请期待</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getHomeData } from '../api/content'
import ShowCard from '../components/ShowCard.vue'

const loading = ref(false)
const categories = ref([])
const hotShows = ref([])

onMounted(async () => {
  loading.value = true
  try {
    const res = await getHomeData()
    categories.value = res.data.categories || []
    hotShows.value = res.data.hotShows || []
  } catch (err) {
    // 错误已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.hero-banner {
  background: linear-gradient(135deg, #409eff 0%, #7c3aed 50%, #ec4899 100%);
  padding: 80px 20px;
  text-align: center;
  color: #fff;
}

.hero-title {
  font-size: 36px;
  font-weight: 700;
  margin-bottom: 16px;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.hero-desc {
  font-size: 18px;
  opacity: 0.9;
  max-width: 600px;
  margin: 0 auto;
}

.category-section {
  margin-top: 32px;
}

.category-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.category-chip {
  cursor: pointer;
  font-size: 14px;
  padding: 8px 20px;
  border-radius: 20px;
  transition: all 0.3s;
}

.category-chip:hover {
  color: #fff;
  background: #409eff;
  border-color: #409eff;
}

.hot-section {
  margin-top: 40px;
  margin-bottom: 40px;
}

.show-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

@media (max-width: 1024px) {
  .show-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .hero-banner {
    padding: 50px 16px;
  }

  .hero-title {
    font-size: 24px;
  }

  .hero-desc {
    font-size: 15px;
  }

  .show-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .category-chips {
    flex-wrap: nowrap;
    overflow-x: auto;
    padding-bottom: 8px;
    -webkit-overflow-scrolling: touch;
  }

  .category-chip {
    flex-shrink: 0;
  }
}
</style>
