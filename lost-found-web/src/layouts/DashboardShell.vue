<template>
  <div class="admin-shell">
    <!-- 侧边栏 -->
    <el-aside class="sidebar" width="220px">
      <div class="sidebar-brand" @click="$router.push('/home')">
        <el-icon :size="20"><Search /></el-icon>
        <span>失物招领管理</span>
      </div>
      <el-menu
        :default-active="route.path"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard/overview">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/dashboard/review">
          <el-icon><Checked /></el-icon>
          <span>认领审核</span>
        </el-menu-item>
        <el-menu-item index="/dashboard/articles">
          <el-icon><Box /></el-icon>
          <span>物品管理</span>
        </el-menu-item>
        <el-menu-item index="/dashboard/categories">
          <el-icon><Grid /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/dashboard/users">
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 右侧主体 -->
    <div class="right-area">
      <el-header class="admin-top">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/dashboard' }">管理后台</el-breadcrumb-item>
          <el-breadcrumb-item>{{ route.meta.title || route.name }}</el-breadcrumb-item>
        </el-breadcrumb>
        <div class="admin-top-right">
          <el-button size="small" @click="$router.push('/home')">返回前台</el-button>
          <el-dropdown trigger="click">
            <span class="user-trigger">{{ authStore.nickname }} <el-icon><ArrowDown /></el-icon></span>
            <template #dropdown>
              <el-dropdown-item @click="authStore.signOut()">退出登录</el-dropdown-item>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="admin-body">
        <router-view />
      </el-main>
    </div>
  </div>
</template>

<script setup>
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'

const route = useRoute()
const authStore = useAuthStore()
</script>

<style scoped>
.admin-shell { display: flex; min-height: 100vh; }
.sidebar { background: #304156; overflow-y: auto; }
.sidebar-brand { display: flex; align-items: center; gap: 8px; color: #fff; padding: 16px; font-size: 15px; font-weight: 600; cursor: pointer; border-bottom: 1px solid #4a5a6a; }
.right-area { flex: 1; display: flex; flex-direction: column; background: #f0f2f5; }
.admin-top { height: 50px; background: #fff; display: flex; align-items: center; justify-content: space-between; padding: 0 20px; box-shadow: 0 1px 3px rgba(0,0,0,.06); }
.admin-top-right { display: flex; align-items: center; gap: 12px; }
.user-trigger { cursor: pointer; }
.admin-body { padding: 20px; }
</style>
