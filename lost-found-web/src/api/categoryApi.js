import http from './http'

export default {
  /** 全部分类 */
  getAll() {
    return http.get('/categories')
  }
}
