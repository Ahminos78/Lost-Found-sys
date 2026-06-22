import http from './http'

export default {
  /** 提交认领申请 */
  apply(data) {
    return http.post('/applications', data)
  },

  /** 我的认领记录 */
  getMyApplications(params) {
    return http.get('/applications/my', { params })
  }
}
