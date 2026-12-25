/**
 * 前后端状态码字典（与 docs/DESIGN.md 4.2 节保持一致）与通用格式化工具。
 */

/** 商品状态：0在售 1已售出 2已下架 */
export const GOODS_STATUS = { 0: '在售', 1: '已售出', 2: '已下架' }
export const GOODS_STATUS_TAG = { 0: 'success', 1: 'info', 2: 'warning' }

/** 商品下架来源：0无下架 1用户下架 2管理员下架 */
export const OFF_SHELF_SOURCE = { 0: '无', 1: '用户下架', 2: '管理员下架' }

/** 商品成色：1全新 2九成新 3八成新 4其他 */
export const CONDITION_LEVEL = { 1: '全新', 2: '九成新', 3: '八成新', 4: '其他' }

/** 订单状态：0待付款 1待发货 2待收货 3已完成 4已取消 */
export const ORDER_STATUS = { 0: '待付款', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消' }
export const ORDER_STATUS_TAG = { 0: 'warning', 1: 'primary', 2: 'primary', 3: 'success', 4: 'info' }

/** 公告状态：0草稿 1已发布 */
export const NOTICE_STATUS = { 0: '草稿', 1: '已发布' }
export const NOTICE_STATUS_TAG = { 0: 'info', 1: 'success' }

/** 分类显示状态：0显示 1隐藏 */
export const TYPE_STATUS = { 0: '显示', 1: '隐藏' }
export const TYPE_STATUS_TAG = { 0: 'success', 1: 'info' }

/** 账号状态（普通用户/管理员通用）：0正常 1禁用 */
export const ACCOUNT_STATUS = { 0: '正常', 1: '禁用' }
export const ACCOUNT_STATUS_TAG = { 0: 'success', 1: 'danger' }

/** 性别：0未知 1男 2女 */
export const GENDER = { 0: '未知', 1: '男', 2: '女' }

/** 管理员角色：admin 普通管理员 / super_admin 超级管理员 */
export const ADMIN_ROLE = { admin: '管理员', super_admin: '超级管理员' }
export const ADMIN_ROLE_TAG = { admin: 'primary', super_admin: 'danger' }

/**
 * 格式化后端 LocalDateTime。
 * Jackson 序列化结果可能是 "2026-09-14T10:28:45" 字符串，也可能是 [2026,9,14,10,28,45] 数组，两种都兼容。
 *
 * @param {string|Array<number>} t 后端时间字段
 * @returns {string} "2026-09-14 10:28:45" 格式，空值返回 "-"
 */
export function formatTime(t) {
  if (!t) return '-'
  if (Array.isArray(t)) {
    const [y, m, d, hh = 0, mm = 0, ss = 0] = t
    const p = n => String(n).padStart(2, '0')
    return `${y}-${p(m)}-${p(d)} ${p(hh)}:${p(mm)}:${p(ss)}`
  }
  return String(t).replace('T', ' ').substring(0, 19)
}

/**
 * 聊天场景时间显示：今天只显示 HH:mm，今年显示 MM-dd HH:mm，更早显示 YYYY-MM-dd HH:mm。
 * 兼容后端 LocalDateTime 的字符串和数组两种序列化格式。
 */
export function formatChatTime(t) {
  if (!t) return ''
  let d
  if (Array.isArray(t)) {
    const [y, m, day, hh = 0, mm = 0] = t
    d = new Date(y, m - 1, day, hh, mm)
  } else {
    // 把横杠换成斜杠，避免部分浏览器把 "yyyy-MM-dd HH:mm:ss" 解析成 UTC
    d = new Date(String(t).replace('T', ' ').replace(/-/g, '/'))
  }
  if (isNaN(d.getTime())) return ''
  const p = n => String(n).padStart(2, '0')
  const time = `${p(d.getHours())}:${p(d.getMinutes())}`
  const now = new Date()
  if (d.toDateString() === now.toDateString()) return time
  if (d.getFullYear() === now.getFullYear()) return `${p(d.getMonth() + 1)}-${p(d.getDate())} ${time}`
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${time}`
}

/**
 * 去掉对象里的空值参数（null / undefined / 空字符串），避免把空条件传给后端。
 *
 * @param {Object} obj 查询参数对象
 * @returns {Object} 过滤后的参数对象
 */
export function cleanParams(obj) {
  const out = {}
  for (const [k, v] of Object.entries(obj)) {
    if (v !== null && v !== undefined && v !== '') out[k] = v
  }
  return out
}
