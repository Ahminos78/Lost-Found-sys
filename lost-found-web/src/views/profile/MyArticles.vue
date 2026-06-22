<template>
  <div class="list-page">
    <h2>我的发布</h2>
    <el-radio-group v-model="typeFilter" @change="fetchData" style="margin-bottom:16px">
      <el-radio-button value="">全部</el-radio-button>
      <el-radio-button value="LOST">寻物</el-radio-button>
      <el-radio-button value="FOUND">拾物</el-radio-button>
    </el-radio-group>
    <el-table :data="list" stripe v-loading="loading" empty-text="暂无发布记录">
      <el-table-column prop="title" label="标题" min-width="180">
        <template #default="{ row }">
          <router-link :to="`/article/${row.id}`" style="color:#409EFF">{{ row.title }}</router-link>
        </template>
      </el-table-column>
      <el-table-column prop="articleType" label="类型" width="80">
        <template #default="{ row }">
          <el-tag :type="row.articleType === 'LOST' ? 'danger' : 'success'" size="small">
            {{ row.articleType === 'LOST' ? '寻物' : '拾物' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="articleState" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="stateTag(row.articleState)" size="small">{{ stateLabel(row.articleState) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="发布时间" width="170" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="$router.push(`/article/edit/${row.id}`)"
                     :disabled="row.articleState !== 'PENDING'">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button text type="danger" size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <div v-if="total > 0" class="pager">
      <el-pagination v-model:current-page="page" :page-size="size" :total="total"
                     layout="prev, pager, next" @current-change="fetchData" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import articleApi from '@/api/articleApi'
import { ARTICLE_STATE, ARTICLE_STATE_TAG } from '@/utils/dictionary'

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)
const typeFilter = ref('')

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await articleApi.getMyArticles({ type: typeFilter.value, page: page.value, size: size.value })
    list.value = res.data.records
    total.value = res.data.total
  } catch { }
  loading.value = false
}

async function handleDelete(id) {
  try {
    await articleApi.delete(id)
    ElMessage.success('已删除')
    fetchData()
  } catch { }
}

function stateLabel(s) { return ARTICLE_STATE[s] || s }
function stateTag(s) { return ARTICLE_STATE_TAG[s] || 'info' }
</script>

<style scoped>
.list-page { max-width: 900px; margin: 0 auto; }
.list-page h2 { margin-bottom: 20px; }
.pager { text-align: center; margin-top: 20px; }
</style>
