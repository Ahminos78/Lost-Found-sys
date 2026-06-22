import http from './http'

export default {
  /** 上传单个图片 */
  upload(file) {
    const formData = new FormData()
    formData.append('file', file)
    // 不设置 Content-Type，让浏览器自动添加正确的 multipart/form-data; boundary=...
    return http.post('/files/upload', formData, {
      headers: { 'Content-Type': undefined }
    })
  },

  /** 批量上传图片（最多9张） */
  uploadBatch(files) {
    const formData = new FormData()
    files.forEach(f => formData.append('files', f))
    return http.post('/files/upload/batch', formData, {
      headers: { 'Content-Type': undefined }
    })
  }
}
