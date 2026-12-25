import request from '@/utils/request'

/** 创建订单：{ goodsId, addressId, remark? }，返回订单详情 */
export const createOrder = data => request.post('/order', data)

/** 我买到的订单分页（支持 status 筛选） */
export const pageBuyOrders = params => request.get('/order/my/buy/page', { params })

/** 我卖出的订单分页（支持 status 筛选） */
export const pageSellOrders = params => request.get('/order/my/sell/page', { params })

/** 订单详情 */
export const getOrderDetail = id => request.get(`/order/${id}`)

/** 模拟支付（待付款 → 待发货） */
export const payOrder = id => request.put(`/order/${id}/pay`)

/** 取消订单（仅待付款） */
export const cancelOrder = id => request.put(`/order/${id}/cancel`)

/** 卖家发货（待发货 → 待收货） */
export const shipOrder = id => request.put(`/order/${id}/ship`)

/** 买家确认收货（待收货 → 已完成） */
export const confirmReceipt = id => request.put(`/order/${id}/confirm-receipt`)
