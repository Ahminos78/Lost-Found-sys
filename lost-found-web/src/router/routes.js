import { createRouter, createWebHistory } from 'vue-router'

// 布局组件
import MainLayout from '@/layouts/MainLayout.vue'
import DashboardShell from '@/layouts/DashboardShell.vue'

// 公共页面
import LandingPage from '@/views/home/LandingPage.vue'
import SignIn from '@/views/auth/SignIn.vue'
import SignUp from '@/views/auth/SignUp.vue'
import ArticleDetail from '@/views/article/ArticleDetail.vue'

// 用户页面
import PostArticle from '@/views/article/PostArticle.vue'
import EditArticle from '@/views/article/EditArticle.vue'
import MyApplications from '@/views/application/MyApplications.vue'
import ClaimsToMe from '@/views/application/ClaimsToMe.vue'
import MyArticles from '@/views/profile/MyArticles.vue'
import AccountInfo from '@/views/profile/AccountInfo.vue'

// 管理后台页面
import Overview from '@/views/dashboard/Overview.vue'
import ReviewClaims from '@/views/dashboard/ReviewClaims.vue'
import ManageArticles from '@/views/dashboard/ManageArticles.vue'
import ManageCategories from '@/views/dashboard/ManageCategories.vue'
import ManageUsers from '@/views/dashboard/ManageUsers.vue'

const routes = [
  // ---- 不需要登录的独立页面 ----
  {
    path: '/auth/sign-in',
    name: 'SignIn',
    component: SignIn,
    meta: { public: true }
  },
  {
    path: '/auth/sign-up',
    name: 'SignUp',
    component: SignUp,
    meta: { public: true }
  },

  // ---- 主布局（用户端） ----
  {
    path: '/',
    component: MainLayout,
    children: [
      { path: '', redirect: '/home' },
      { path: 'home', name: 'Home', component: LandingPage, meta: { public: true } },
      { path: 'article/:id', name: 'ArticleDetail', component: ArticleDetail, meta: { public: true } },
      { path: 'article/post', name: 'PostArticle', component: PostArticle },
      { path: 'article/edit/:id', name: 'EditArticle', component: EditArticle },
      { path: 'applications', name: 'MyApplications', component: MyApplications },
      { path: 'claims-to-me', name: 'ClaimsToMe', component: ClaimsToMe },
      { path: 'my-articles', name: 'MyArticles', component: MyArticles },
      { path: 'account', name: 'AccountInfo', component: AccountInfo }
    ]
  },

  // ---- 管理后台布局 ----
  {
    path: '/dashboard',
    component: DashboardShell,
    meta: { adminOnly: true },
    children: [
      { path: '', redirect: '/dashboard/overview' },
      { path: 'overview', name: 'Overview', component: Overview },
      { path: 'review', name: 'ReviewClaims', component: ReviewClaims },
      { path: 'articles', name: 'ManageArticles', component: ManageArticles },
      { path: 'categories', name: 'ManageCategories', component: ManageCategories },
      { path: 'users', name: 'ManageUsers', component: ManageUsers }
    ]
  },

  // 404 重定向
  { path: '/:pathMatch(.*)*', redirect: '/home' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

export default router
