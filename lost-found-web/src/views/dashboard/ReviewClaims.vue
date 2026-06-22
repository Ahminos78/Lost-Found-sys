<template>
  <div class="review-page">
    <h3>认领审核管理</h3>

    <!-- 状态筛选 -->
    <el-radio-group v-model="filterStatus" @change="fetchData" style="margin-bottom:16px">
      <el-radio-button value="">全部</el-radio-button>
      <el-radio-button value="PENDING">待审核</el-radio-button>
      <el-radio-button value="APPROVED">已批准</el-radio-button>
      <el-radio-button value="REJECTED">已驳回</el-radio-button>
    </el-radio-group>

    <el-table :data="list" stripe v-loading="loading" empty-text="暂无数据" border>
      <el-table-column prop="applicantName" label="申请人" width="100" />
      <el-table-column prop="articleTitle" label="物品" min-width="150" show-overflow-tooltip />
      <el-table-column prop="articleType" label="类型" width="70">
        <template #default="{ row }">
          <el-tag :type="row.articleType === 'LOST' ? 'danger' : 'success'" size="small">
            {{ row.articleType === 'LOST' ? '寻物' : '拾物' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="claimReason" label="认领说明" min-width="150" show-overflow-tooltip />
      <el-table-column prop="applyState" label="状态" width="85">
        <template #default="{ row }">
          <el-tag :type="appTag(row.applyState)" size="small">{{ appLabel(row.applyState) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="adminEndorsed" label="评价" width="75">
        <template #default="{ row }">
          <el-tag v-if="row.adminEndorsed === 1" type="success" size="small">已认可</el-tag>
          <el-tag v-else-if="row.adminEndorsed === 0" type="danger" size="small">不认可</el-tag>
          <span v-else style="color:#c0c4cc">未评价</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="时间" width="160" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <!-- PENDING: 批准/驳回 -->
          <template v-if="row.applyState === 'PENDING'">
            <el-button type="success" size="small" @click="review(row, 'APPROVED')">批准</el-button>
            <el-button type="danger" size="small" @click="review(row, 'REJECTED')">驳回</el-button>
          </template>
          <!-- 已处理：认可/不认可 -->
          <template v-else>
            <el-button v-if="row.adminEndorsed !== 1" type="success" size="small" plain @click="endorse(row, 1)">认可</el-button>
            <el-button v-if="row.adminEndorsed !== 0" type="danger" size="small" plain @click="endorse(row, 0)">不认可</el-button>
            <span v-if="row.adminEndorsed !== null" style="color:#c0c4cc;font-size:12px">已评</span>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <div v-if="total > 0" class="pager">
      <el-pagination v-model:current-page="page" :page-size="size" :total="total"
                     layout="prev, pager, next" @current-change="fetchData" />
    </div>

    <!-- 批准/驳回对话框 -->
    <el-dialog v-model="reviewVisible" title="审核操作" width="400px">
      <el-input v-model="reviewComment" type="textarea" :rows="3" placeholder="可选：审核备注" />
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button :type="reviewAction === 'APPROVED' ? 'success' : 'danger'" :loading="submitting" @click="submitReview">
          {{ reviewAction === 'APPROVED' ? '确认批准' : '确认驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import adminApi from '@/api/adminApi'
import { APPLICATION_STATE, APPLICATION_STATE_TAG } from '@/utils/dictionary'

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)
const filterStatus = ref('')

// Review dialog
const reviewVisible = ref(false)
const reviewAction = ref('')
const reviewComment = ref('')
const currentRow = ref(null)
const submitting = ref(false)

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await adminApi.getAllClaims({ status: filterStatus.value, page: page.value, size: size.value })
    list.value = res.data.records
    total.value = res.data.total
  } catch { }
  loading.value = false
}

// 审核（仅PENDING）
function review(row, action) {
  currentRow.value = row
  reviewAction.value = action
  reviewComment.value = ''
  reviewVisible.value = true
}

async function submitReview() {
  submitting.value = true
  try {
    await adminApi.reviewClaim(currentRow.value.id, { decision: reviewAction.value, comment: reviewComment.value })
    ElMessage.success(reviewAction.value === 'APPROVED' ? '已批准' : '已驳回')
    reviewVisible.value = false
    fetchData()
  } catch { }
  submitting.value = false
}

// 认可/不认可
async function endorse(row, endorsed) {
  const label = endorsed === 1 ? '认可' : '不认可'
  const msg = endorsed === 1
    ? `确认认可此申请？\n${row.applyState === 'REJECTED' ? '将扣除申请人5信誉分' : '将给物主加2信誉分'}`
    : `确认不认可此申请？\n${row.applyState === 'REJECTED' ? '将给申请人加5信誉分' : '将扣物主2信誉分'}`
  try {
    await ElMessageBox.confirm(msg, `确认${label}`, { type: 'warning' })
    await adminApi.endorseClaim(row.id, endorsed)
    ElMessage.success(`已${label}`)
    fetchData()
  } catch { }
}

function appLabel(s) { return APPLICATION_STATE[s] || s }
function appTag(s) { return APPLICATION_STATE_TAG[s] || 'info' }
</script>

<style scoped>
.review-page h3 { margin-bottom: 8px; }
.pager { text-align: center; margin-top: 20px; }
</style>
