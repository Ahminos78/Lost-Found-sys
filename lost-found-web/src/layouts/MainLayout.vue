<template>
  <div class="main-shell">
    <!-- 顶部导航栏 -->
    <el-header class="top-bar">
      <div class="top-bar-inner">
        <router-link to="/home" class="brand">
          <el-icon :size="22"><Search /></el-icon>
          <span>校园失物招领</span>
        </router-link>

        <div class="nav-right">
          <template v-if="authStore.isLoggedIn">
            <!-- 消息通知 -->
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
              <el-button :icon="Bell" circle @click="showMessages = true" />
            </el-badge>
            <!-- 用户菜单 -->
            <el-dropdown trigger="click">
              <span class="user-trigger">
                {{ authStore.nickname }}
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="$router.push('/my-articles')">
                    <el-icon><Document /></el-icon> 我的发布
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/claims-to-me')">
                    <el-icon><Notification /></el-icon> 收到的认领
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/applications')">
                    <el-icon><Tickets /></el-icon> 我的认领
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/account')">
                    <el-icon><User /></el-icon> 个人中心
                  </el-dropdown-item>
                  <el-dropdown-item v-if="authStore.isAdmin" divided @click="$router.push('/dashboard')">
                    <el-icon><Setting /></el-icon> 管理后台
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" size="small" @click="$router.push('/auth/sign-in')">登录</el-button>
            <el-button size="small" @click="$router.push('/auth/sign-up')">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>

    <!-- 主内容区 -->
    <el-main class="main-content">
      <router-view />
    </el-main>

    <!-- 底部 -->
    <el-footer class="page-footer">
      <span>© 2026 武汉理工大学 · 校园失物招领管理系统</span>
    </el-footer>

    <!-- 消息抽屉 -->
    <el-drawer v-model="showMessages" title="系统消息" direction="rtl" size="360px">
      <div v-if="messages.length === 0" style="text-align:center;padding:60px 0">
        <el-empty description="暂无消息" />
      </div>
      <div v-for="msg in messages" :key="msg.id" class="msg-card" :class="{ unread: msg.isRead === 0 }" @click="readMessage(msg)">
        <div class="msg-title">{{ msg.msgTitle }}</div>
        <div class="msg-body">{{ msg.msgBody }}</div>
        <div class="msg-time">{{ msg.createTime }}</div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import messageApi from '@/api/messageApi'

const authStore = useAuthStore()
const showMessages = ref(false)
const unreadCount = ref(0)
const messages = ref([])

onMounted(() => {
  if (authStore.isLoggedIn) {
    refreshUnread()
  }
})

// 打开消息抽屉时自动加载
watch(showMessages, async (open) => {
  if (open) {
    try {
      const res = await messageApi.getList({ page: 1, size: 50 })
      messages.value = res.data.records
    } catch { }
  }
})

async function refreshUnread() {
  try {
    const res = await messageApi.getUnreadCount()
    unreadCount.value = res.data
  } catch { }
}

async function readMessage(msg) {
  if (msg.isRead === 0) {
    try {
      await messageApi.markRead(msg.id)
      msg.isRead = 1
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    } catch { }
  }
}

async function handleLogout() {
  authStore.signOut()
}
</script>

<style scoped>
.main-shell { min-height: 100vh; display: flex; flex-direction: column; }
.top-bar { position: sticky; top: 0; z-index: 100; background: #fff; box-shadow: 0 1px 4px rgba(0,0,0,.08); height: 60px; }
.top-bar-inner { max-width: 1200px; margin: 0 auto; display: flex; align-items: center; justify-content: space-between; height: 100%; padding: 0 20px; }
.brand { display: flex; align-items: center; gap: 8px; font-size: 18px; font-weight: 700; color: #409EFF; }
.nav-right { display: flex; align-items: center; gap: 12px; }
.user-trigger { cursor: pointer; display: flex; align-items: center; gap: 4px; color: #606266; }
.main-content { flex: 1; max-width: 1200px; width: 100%; margin: 20px auto; padding: 0 20px; }
.page-footer { text-align: center; color: #909399; font-size: 13px; padding: 16px 0; border-top: 1px solid #ebeef5; }
.msg-card { padding: 12px; border-bottom: 1px solid #ebeef5; cursor: pointer; }
.msg-card.unread { background: #ecf5ff; }
.msg-title { font-weight: 600; margin-bottom: 4px; }
.msg-body { font-size: 13px; color: #606266; }
.msg-time { font-size: 12px; color: #c0c4cc; margin-top: 6px; }
</style>
