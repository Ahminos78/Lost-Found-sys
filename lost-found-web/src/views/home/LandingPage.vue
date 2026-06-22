<template>
  <div class="landing">
    <!-- Banner -->
    <div class="banner">
      <h1>校园失物招领平台</h1>
      <p>丢了东西别着急 · 捡到物品来这里 · 互帮互助一家人</p>
      <el-button type="primary" size="large" @click="$router.push(authStore.isLoggedIn ? '/article/post' : '/auth/sign-in')">
        发布信息
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="搜索物品名称" clearable size="large" style="width:240px" />
      <el-select v-model="query.categoryId" placeholder="物品分类" clearable size="large" style="width:160px">
        <el-option v-for="cat in categories" :key="cat.id" :label="cat.categoryName" :value="cat.id" />
      </el-select>
      <el-input v-model="query.location" placeholder="地点" clearable size="large" style="width:180px" />
      <el-button type="primary" size="large" @click="doSearch">搜索</el-button>
    </div>

    <!-- Tab 切换 -->
    <el-tabs v-model="query.type" @tab-change="doSearch" class="content-tabs">
      <el-tab-pane label="全部物品" name="" />
      <el-tab-pane label="寻物启事" name="LOST" />
      <el-tab-pane label="拾物招领" name="FOUND" />
    </el-tabs>

    <!-- 加载中 -->
    <div v-if="loading" class="skeleton-grid">
      <el-skeleton v-for="n in 6" :key="n" animated>
        <template #template>
          <el-skeleton-item variant="image" style="height:180px" />
          <el-skeleton-item variant="text" style="width:60%" />
          <el-skeleton-item variant="text" />
        </template>
      </el-skeleton>
    </div>

    <!-- 空状态 -->
    <el-empty v-else-if="list.length === 0" description="暂无物品信息" />

    <!-- 卡片网格 -->
    <div v-else class="card-grid">
      <el-card v-for="item in list" :key="item.id" class="item-card" shadow="hover" @click="$router.push(`/article/${item.id}`)">
        <div class="card-tags">
          <el-tag :type="item.articleType === 'LOST' ? 'danger' : 'success'" size="small">
            {{ item.articleType === 'LOST' ? '寻物' : '拾物' }}
          </el-tag>
          <el-tag type="warning" size="small">{{ articleStateLabel(item.articleState) }}</el-tag>
        </div>
        <h3 class="card-title">{{ item.title }}</h3>
        <p class="card-desc">{{ truncate(item.description, 80) }}</p>
        <div class="card-meta">
          <span><el-icon><Location /></el-icon> {{ item.locationInfo || '未知' }}</span>
          <span>{{ formatDate(item.createTime) }}</span>
        </div>
      </el-card>
    </div>

    <!-- 分页 -->
    <div v-if="total > 0" class="pager">
      <el-pagination
        v-model:current-page="query.page"
        :page-size="query.size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="doSearch"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import articleApi from '@/api/articleApi'
import categoryApi from '@/api/categoryApi'
import { ARTICLE_STATE } from '@/utils/dictionary'

const authStore = useAuthStore()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const categories = ref([])

const query = reactive({
  type: '', categoryId: null, keyword: '', location: '', page: 1, size: 12
})

onMounted(async () => {
  try {
    const res = await categoryApi.getAll()
    categories.value = res.data
  } catch { /* ignore */ }
  doSearch()
})

async function doSearch() {
  loading.value = true
  try {
    const res = await articleApi.getList(query)
    list.value = res.data.records
    total.value = res.data.total
  } catch { /* ignore */ }
  loading.value = false
}

function articleStateLabel(s) { return ARTICLE_STATE[s] || s }
function truncate(text, len) {
  if (!text) return '暂无描述'
  return text.length > len ? text.slice(0, len) + '...' : text
}
function formatDate(d) { return d ? d.slice(0, 10) : '' }
</script>

<style scoped>
.banner { text-align: center; padding: 48px 20px; background: linear-gradient(135deg, #409EFF, #764ba2); color: #fff; border-radius: 12px; margin-bottom: 20px; }
.banner h1 { font-size: 32px; margin-bottom: 8px; }
.banner p { font-size: 15px; margin-bottom: 20px; opacity: .9; }
.search-bar { display: flex; gap: 12px; margin-bottom: 12px; flex-wrap: wrap; }
.content-tabs { margin-bottom: 16px; }
.skeleton-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }
.card-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(340px, 1fr)); gap: 20px; }
.item-card { cursor: pointer; border-radius: 10px; transition: transform .2s; }
.item-card:hover { transform: translateY(-3px); }
.card-tags { display: flex; gap: 8px; margin-bottom: 10px; }
.card-title { font-size: 17px; margin-bottom: 8px; color: #303133; }
.card-desc { font-size: 13px; color: #909399; margin-bottom: 12px; line-height: 1.5; }
.card-meta { display: flex; justify-content: space-between; font-size: 12px; color: #c0c4cc; }
.pager { text-align: center; margin-top: 24px; }
</style>
