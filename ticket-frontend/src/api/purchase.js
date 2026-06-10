import request from '../utils/request'

/** 购票 */
export function purchase(data) {
  return request.post('/purchase/buy', data)
}

/** 回滚库存（内部接口） */
export function rollbackStock(data) {
  return request.post('/purchase/rollback', data)
}
