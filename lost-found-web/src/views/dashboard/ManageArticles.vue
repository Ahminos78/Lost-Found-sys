<template>
  <div class="manage-page">
    <h3>物品管理</h3>
    <div class="search-row">
      <el-input v-model="query.keyword" placeholder="搜索标题" clearable style="width:200px" />
      <el-select v-model="query.type" placeholder="类型" clearable style="width:120px">
        <el-option label="寻物" value="LOST" />
        <el-option label="拾物" value="FOUND" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width:120px">
        <el-option label="待认领" value="PENDING" />
        <el-option label="已认领" value="CLAIMED" />
        <el-option label="已过期" value="EXPIRED" />
      </el-select>
      <el-button type="primary" @click="fetchData">查询</el-button>
    </div>
    <el-table :data="list" stripe v-loading="loading" style="margin-top:16px">
      <el-table-column prop="title" label="标题" min-width="180" />
      <el-table-column prop="articleType" label="类型" width="80">
        <template #default="{ row }">
          <el-tag :type="row.articleType === 'LOST' ? 'danger' : 'success'" size="small">
            {{ row.articleType === 'LOST' ? '寻物' : '拾物' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="articleState" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="stateTag(row.articleState)" size="small">{{ stateLabel(row.articleState) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="publisherName" label="发布者" width="100" />
      <el-table-column prop="createTime" label="发布时间" width="170" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button v-if="row.articleState === 'PENDING'" text type="warning" size="small"
                     @click="handleExpire(row)">下架</el-button>
          <span v-else style="color:#c0c4cc">-</span>
        </template>
      </el-table-column>
    </el-table>
    <div v-if="total > 0" class="pager">
      <el-pagination v-model:current-page="query.page" :page-size="query.size" :total="total"
                     layout="prev, pager, next" @current-change="fetchData" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import adminApi from '@/api/adminApi'
import { ARTICLE_STATE, ARTICLE_STATE_TAG } from '@/utils/dictionary'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ keyword: '', type: '', status: '', page: 1, size: 10 })

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await adminApi.getArticles(query)
    list.value = res.data.records
    total.value = res.data.total
  } catch { }
  loading.value = false
}

async function handleExpire(row) {
  try {
    await ElMessageBox.confirm(`确定要下架「${row.title}」吗？`, '确认操作', { type: 'warning' })
    await adminApi.expireArticle(row.id)
    ElMessage.success('已下架')
    fetchData()
  } catch { }
}

function stateLabel(s) { return ARTICLE_STATE[s] || s }
function stateTag(s) { return ARTICLE_STATE_TAG[s] || 'info' }
</script>

<style scoped>
.manage-page h3 { margin-bottom: 8px; }
.search-row { display: flex; gap: 12px; align-items: center; }
.pager { text-align: center; margin-top: 20px; }
</style>
