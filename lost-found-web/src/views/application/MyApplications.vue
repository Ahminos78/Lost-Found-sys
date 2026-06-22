<template>
  <div class="list-page">
    <h2>我的认领记录</h2>
    <el-table :data="list" stripe v-loading="loading" empty-text="暂无认领记录">
      <el-table-column prop="articleTitle" label="物品标题" min-width="180" />
      <el-table-column prop="articleType" label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="row.articleType === 'LOST' ? 'danger' : 'success'" size="small">
            {{ row.articleType === 'LOST' ? '寻物' : '拾物' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="applyState" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="appTag(row.applyState)" size="small">{{ appLabel(row.applyState) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="reviewComment" label="审核备注" min-width="150" show-overflow-tooltip />
      <el-table-column prop="createTime" label="申请时间" width="170" />
    </el-table>
    <div v-if="total > 0" class="pager">
      <el-pagination v-model:current-page="page" :page-size="size" :total="total"
                     layout="prev, pager, next" @current-change="fetchData" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import applicationApi from '@/api/applicationApi'
import { APPLICATION_STATE, APPLICATION_STATE_TAG } from '@/utils/dictionary'

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await applicationApi.getMyApplications({ page: page.value, size: size.value })
    list.value = res.data.records
    total.value = res.data.total
  } catch { }
  loading.value = false
}

function appLabel(s) { return APPLICATION_STATE[s] || s }
function appTag(s) { return APPLICATION_STATE_TAG[s] || 'info' }
</script>

<style scoped>
.list-page { max-width: 900px; margin: 0 auto; }
.list-page h2 { margin-bottom: 20px; }
.pager { text-align: center; margin-top: 20px; }
</style>
