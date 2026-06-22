import http from './http'

export default {
  login(data) {
    return http.post('/auth/login', data)
  },

  register(data) {
    return http.post('/auth/register', data)
  },

  getInfo() {
    return http.get('/auth/info')
  }
}
