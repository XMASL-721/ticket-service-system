import request from '../utils/request'

/** 创建订单 */
export function createOrder(data) {
  return request.post('/order/create', data)
}

/** 获取订单详情 */
export function getOrderDetail(orderNo) {
  return request.get(`/order/${orderNo}`)
}

/** 获取用户订单列表 */
export function getUserOrders(params) {
  return request.get('/order/list', { params })
}

/** 取消订单 */
export function cancelOrder(orderNo) {
  return request.post(`/order/${orderNo}/cancel`)
}
