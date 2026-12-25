import request from '@/utils/request'

/** 我的收货地址列表 */
export const listAddresses = () => request.get('/address/list')

/** 新增收货地址 */
export const createAddress = data => request.post('/address', data)

/** 修改收货地址 */
export const updateAddress = (id, data) => request.put(`/address/${id}`, data)

/** 设为默认地址 */
export const setDefaultAddress = id => request.put(`/address/${id}/default`)

/** 删除收货地址 */
export const deleteAddress = id => request.delete(`/address/${id}`)
