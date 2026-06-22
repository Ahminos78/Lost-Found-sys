import http from './http'

export default {
  /** 获取个人资料 */
  getProfile() {
    return http.get('/user/profile')
  },

  /** 更新个人资料 */
  updateProfile(data) {
    return http.put('/user/profile', data)
  },

  /** 修改密码 */
  changePassword(data) {
    return http.put('/user/password', data)
  }
}
