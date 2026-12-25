import request from '@/utils/request'

/** 轮播图列表（游客可访问） */
export const listBanners = () => request.get('/banner/list')

/** 商品分类列表（游客可访问） */
export const listTypes = () => request.get('/type/list')

/** 已发布公告列表（不分页） */
export const listPublishedNotices = () => request.get('/notice/list')

/** 公告详情 */
export const getNoticeDetail = id => request.get(`/notice/${id}`)
