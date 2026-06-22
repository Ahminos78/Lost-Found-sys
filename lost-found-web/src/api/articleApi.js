import http from './http'

export default {
  /** 首页物品列表 */
  getList(params) {
    return http.get('/articles', { params })
  },

  /** 物品详情 */
  getDetail(id) {
    return http.get(`/articles/${id}`)
  },

  /** 发布物品 */
  publish(data) {
    return http.post('/articles', data)
  },

  /** 编辑物品 */
  update(id, data) {
    return http.put(`/articles/${id}`, data)
  },

  /** 删除物品 */
  delete(id) {
    return http.delete(`/articles/${id}`)
  },

  /** 我的发布 */
  getMyArticles(params) {
    return http.get('/articles/my', { params })
  }
}
