import http from './http'

export default {
  /** 管理后台统计数据 */
  getStats() {
    return http.get('/admin/stats')
  },

  /** 待审核认领列表 */
  getPendingClaims(params) {
    return http.get('/admin/claims/pending', { params })
  },

  /** 审核认领 */
  reviewClaim(id, data) {
    return http.put(`/admin/claims/${id}/review`, data)
  },

  /** 全部认领列表 */
  getAllClaims(params) {
    return http.get('/admin/claims/all', { params })
  },

  /** 评价认领 */
  endorseClaim(id, endorsed) {
    return http.put(`/admin/claims/${id}/endorse`, null, { params: { endorsed } })
  },

  /** 举报列表 */
  getReports(params) {
    return http.get('/admin/reports', { params })
  },

  /** 处理举报 */
  handleReport(id, data) {
    return http.put(`/admin/reports/${id}/handle`, null, { params: data })
  },

  /** 全部物品分页 */
  getArticles(params) {
    return http.get('/admin/articles', { params })
  },

  /** 下架物品 */
  expireArticle(id) {
    return http.put(`/admin/articles/${id}/expire`)
  },

  /** 新增分类 */
  addCategory(data) {
    return http.post('/admin/categories', data)
  },

  /** 更新分类 */
  updateCategory(id, data) {
    return http.put(`/admin/categories/${id}`, data)
  },

  /** 删除分类 */
  deleteCategory(id) {
    return http.delete(`/admin/categories/${id}`)
  },

  /** 用户列表 */
  getUsers(params) {
    return http.get('/admin/users', { params })
  },

  /** 切换用户状态 */
  toggleUserStatus(id) {
    return http.put(`/admin/users/${id}/toggle-status`)
  }
}
