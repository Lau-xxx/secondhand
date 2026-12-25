import request from '@/utils/request'

/**
 * 上传图片，返回 { url: '/files/xxx.jpg' }。
 * 后端 /upload/image 已放开 ADMIN 和 USER 两种账号类型。
 *
 * @param {File} file 图片文件
 */
export const uploadImage = file => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
