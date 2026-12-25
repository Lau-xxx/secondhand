import request from '@/utils/request'

/* ---------------- 公告管理 ---------------- */

/** 公告分页查询：keyword / status / page / size */
export const pageAdminNotices = params => request.get('/admin/notice/page', { params })

/** 新增公告：{ title, content, isTop, status } */
export const createNotice = data => request.post('/admin/notice', data)

/** 修改公告 */
export const updateNotice = (id, data) => request.put(`/admin/notice/${id}`, data)

/** 删除单条公告 */
export const deleteNotice = id => request.delete(`/admin/notice/${id}`)

/** 批量删除公告：ids 数组 */
export const batchDeleteNotices = ids => request.delete('/admin/notice/batch', { data: { ids } })

/** 切换公告发布状态（草稿 ↔ 已发布） */
export const toggleNoticePublish = id => request.put(`/admin/notice/${id}/publish`)

/** 修改公告置顶状态：isTop 0否 1是 */
export const updateNoticeTop = (id, isTop) =>
  request.put(`/admin/notice/${id}/top`, null, { params: { isTop } })

/* ---------------- 轮播图管理 ---------------- */

/** 轮播图分页查询：keyword / page / size */
export const pageAdminBanners = params => request.get('/admin/banner/page', { params })

/** 新增轮播图：{ name, image } */
export const createBanner = data => request.post('/admin/banner', data)

/** 修改轮播图 */
export const updateBanner = (id, data) => request.put(`/admin/banner/${id}`, data)

/** 删除单条轮播图 */
export const deleteBanner = id => request.delete(`/admin/banner/${id}`)

/** 批量删除轮播图 */
export const batchDeleteBanners = ids => request.delete('/admin/banner/batch', { data: { ids } })

/* ---------------- 分类管理 ---------------- */

/** 分类分页查询：keyword / status / page / size */
export const pageAdminTypes = params => request.get('/admin/type/page', { params })

/** 新增分类：{ name, icon?, sort, status } */
export const createType = data => request.post('/admin/type', data)

/** 修改分类 */
export const updateType = (id, data) => request.put(`/admin/type/${id}`, data)

/** 批量逻辑删除分类（删一条时 ids 只传一个） */
export const batchDeleteTypes = ids => request.delete('/admin/type/batch', { data: { ids } })

/** 修改分类显示状态：0 显示 / 1 隐藏 */
export const updateTypeStatus = (id, status) =>
  request.put(`/admin/type/${id}/status`, null, { params: { status } })

/* ---------------- 商品管理 ---------------- */

/** 商品分页查询（全量状态）：keyword / typeId / userId / status / offShelfSource / priceMin / priceMax / conditionLevel / sort / page / size */
export const pageAdminGoods = params => request.get('/admin/goods/page', { params })

/** 管理员强制下架商品 */
export const offShelfGoods = id => request.put(`/admin/goods/${id}/off-shelf`)

/* ---------------- 普通用户管理（所有管理员） ---------------- */

/** 用户分页查询：keyword / status / createTimeStart / createTimeEnd / page / size */
export const pageAdminUsers = params => request.get('/admin/user/page', { params })

/** 用户详情 */
export const getAdminUser = id => request.get(`/admin/user/${id}`)

/** 修改用户资料：{ nickname?, avatar?, phone?, email?, gender? } */
export const updateUser = (id, data) => request.put(`/admin/user/${id}`, data)

/** 修改用户状态：0正常 1禁用（禁用后其登录会话被清除） */
export const updateUserStatus = (id, status) => request.put(`/admin/user/${id}/status`, { status })

/** 重置用户密码：{ newPassword, confirmPassword }（重置后其会话全部失效） */
export const resetUserPassword = (id, data) => request.put(`/admin/user/${id}/reset-password`, data)

/** 逻辑删除用户 */
export const deleteUser = id => request.delete(`/admin/user/${id}`)

/* ---------------- 管理员管理（仅超级管理员） ---------------- */

/** 管理员分页查询：keyword / role / status / createTimeStart / createTimeEnd / page / size */
export const pageAdminAdmins = params => request.get('/admin/admin/page', { params })

/** 管理员详情 */
export const getAdminAdmin = id => request.get(`/admin/admin/${id}`)

/** 新增管理员：{ username, password, confirmPassword, nickname?, role } */
export const createAdmin = data => request.post('/admin/admin', data)

/** 修改管理员资料：{ nickname?, avatar? } */
export const updateAdmin = (id, data) => request.put(`/admin/admin/${id}`, data)

/** 修改管理员角色：admin / super_admin（改后其会话立即失效） */
export const updateAdminRole = (id, role) => request.put(`/admin/admin/${id}/role`, { role })

/** 修改管理员状态：0正常 1禁用（禁用后其会话立即失效） */
export const updateAdminStatus = (id, status) => request.put(`/admin/admin/${id}/status`, { status })

/** 重置管理员密码：{ newPassword, confirmPassword }（重置后其会话立即失效） */
export const resetAdminPassword = (id, data) => request.put(`/admin/admin/${id}/reset-password`, data)

/** 逻辑删除管理员（不能删自己，不能删最后一个正常超管） */
export const deleteAdmin = id => request.delete(`/admin/admin/${id}`)

/* ---------------- 数据统计 ---------------- */

/** 数据统计看板：days 统计天数（7~30，默认7，含今天） */
export const getStatisticsDashboard = params => request.get('/admin/statistics/dashboard', { params })
