import request from '@/utils/request'

/** 前台在售商品分页（游客可访问）：typeId / keyword / priceMin / priceMax / conditionLevel / sort / page / size */
export const pageGoods = params => request.get('/goods/page', { params })

/** 商品详情（游客可访问，浏览量 +1） */
export const getGoodsDetail = id => request.get(`/goods/detail/${id}`)

/** 商品编辑回显（仅发布者本人，浏览量不变） */
export const getGoodsForEdit = id => request.get(`/goods/edit/${id}`)

/** 我发布的商品分页（支持 status 筛选） */
export const pageMyGoods = params => request.get('/goods/my/page', { params })

/** 发布商品 */
export const createGoods = data => request.post('/goods', data)

/** 修改商品（仅发布者本人） */
export const updateGoods = (id, data) => request.put(`/goods/${id}`, data)

/** 修改上下架状态：0 在售 / 2 已下架 */
export const updateGoodsStatus = (id, status) => request.put(`/goods/${id}/status`, { status })

/** 删除商品（在售 / 已下架可删） */
export const deleteGoods = id => request.delete(`/goods/delete/${id}`)
