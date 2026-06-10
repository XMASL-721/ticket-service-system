import request from '../utils/request'

/** 获取首页数据 */
export function getHomeData() {
  return request.get('/content/home')
}

/** 获取分类列表 */
export function getCategoryList() {
  return request.get('/content/category/list')
}

/** 获取分类下的节目列表 */
export function getShowsByCategory(categoryId, params) {
  return request.get(`/content/category/${categoryId}/shows`, { params })
}

/** 获取热门节目 */
export function getHotShows() {
  return request.get('/content/show/hot')
}

/** 获取节目详情 */
export function getShowDetail(showId) {
  return request.get(`/content/show/${showId}`)
}
