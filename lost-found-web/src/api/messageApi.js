import http from './http'

export default {
  /** 消息列表 */
  getList(params) {
    return http.get('/messages', { params })
  },

  /** 未读数量 */
  getUnreadCount() {
    return http.get('/messages/unread-count')
  },

  /** 标记已读 */
  markRead(id) {
    return http.put(`/messages/${id}/read`)
  },

  /** 全部已读 */
  markAllRead() {
    return http.put('/messages/read-all')
  }
}
