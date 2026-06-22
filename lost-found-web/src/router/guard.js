import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/authStore'

/**
 * 安装路由守卫
 * - 未登录用户访问需要认证的页面 → 跳转登录
 * - 普通用户访问管理后台 → 权限拒绝
 */
export function setupRouteGuard(router) {
  router.beforeEach((to, from, next) => {
    const authStore = useAuthStore()

    // 1. 公开页面直接放行
    if (to.meta.public) {
      // 已登录用户访问登录/注册页 → 去首页
      if (authStore.isLoggedIn && (to.path.includes('/auth/'))) {
        return next('/home')
      }
      return next()
    }

    // 2. 需要登录但未登录 → 跳转登录页
    if (!authStore.isLoggedIn) {
      ElMessage.warning('请先登录后再操作')
      return next({ path: '/auth/sign-in', query: { redirect: to.fullPath } })
    }

    // 3. 管理后台权限校验
    if (to.meta.adminOnly && !authStore.isAdmin) {
      ElMessage.error('权限不足，仅管理员可访问')
      return next('/home')
    }

    next()
  })
}
