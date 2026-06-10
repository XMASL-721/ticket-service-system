<template>
  <div class="category-page page-container" v-loading="loading">
    <h1 class="page-title">{{ categoryName }}</h1>

    <!-- 节目列表 -->
    <div class="show-grid" v-if="shows.length">
      <ShowCard
        v-for="show in shows"
        :key="show.id"
        :show="show"
      />
    </div>

    <!-- 空状态 -->
    <div class="empty-state" v-if="!loading && !shows.length">
      <div class="icon">🎭</div>
      <p>该分类下暂无演出</p>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next, jumper"
        background
        @current-change="fetchShows"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getShowsByCategory } from '../api/content'
import ShowCard from '../components/ShowCard.vue'

const route = useRoute()

const loading = ref(false)
const shows = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const categoryName = ref('')

const categoryId = ref(route.params.id)

async function fetchShows() {
  loading.value = true
  try {
    const res = await getShowsByCategory(categoryId.value, {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    shows.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
    categoryName.value = res.data.categoryName || '演出列表'
  } catch (err) {
    // 错误已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

// 监听路由参数变化
watch(
  () => route.params.id,
  (newId) => {
    categoryId.value = newId
    pageNum.value = 1
    shows.value = []
    total.value = 0
    fetchShows()
  }
)

onMounted(() => {
  fetchShows()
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
  .page-title {
    font-size: 22px;
  }

  .show-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
}
</style>
