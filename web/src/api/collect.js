import request from '@/utils/request'

/** 收藏商品 */
export const addCollect = goodsId => request.post(`/collect/${goodsId}`)

/** 取消收藏 */
export const cancelCollect = goodsId => request.delete(`/collect/${goodsId}`)

/** 查询是否已收藏指定商品 */
export const checkCollect = goodsId => request.get(`/collect/check/${goodsId}`)

/** 我的收藏分页 */
export const pageMyCollects = params => request.get('/collect/page', { params })
