<template>
  <div class="list-page">
    <h2>收到的认领申请</h2>
    <p class="tip">处理您发布物品的认领申请 — 核实后可直接批准或驳回</p>
    <el-table :data="list" stripe v-loading="loading" empty-text="暂无认领申请" style="margin-top:16px">
      <el-table-column prop="articleTitle" label="物品" min-width="150" />
      <el-table-column prop="applicantName" label="申请人" width="100" />
      <el-table-column prop="claimReason" label="认领说明" min-width="200" show-overflow-tooltip />
      <el-table-column prop="applyState" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="appTag(row.applyState)" size="small">{{ appLabel(row.applyState) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="时间" width="170" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <template v-if="row.applyState === 'PENDING'">
            <el-button type="success" size="small" @click="handleApprove(row)">确认归还</el-button>
            <el-button type="danger" size="small" @click="handleReject(row)">拒绝</el-button>
          </template>
          <span v-else style="color:#c0c4cc">已处理</span>
        </template>
      </el-table-column>
    </el-table>
    <div v-if="total > 0" class="pager">
      <el-pagination v-model:current-page="page" :page-size="size" :total="total"
                     layout="prev, pager, next" @current-change="fetchData" />
    </div>

    <!-- 拒绝原因对话框 -->
    <el-dialog v-model="rejectVisible" title="拒绝认领" width="400px">
      <el-input v-model="rejectComment" type="textarea" :rows="3" placeholder="可选：填写拒绝原因" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" :loading="submitting" @click="submitReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '@/api/http'
import { APPLICATION_STATE, APPLICATION_STATE_TAG } from '@/utils/dictionary'

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)
const submitting = ref(false)
const rejectVisible = ref(false)
const rejectComment = ref('')
const currentClaim = ref(null)

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await http.get('/applications/to-me', { params: { page: page.value, size: size.value } })
    list.value = res.data.records
    total.value = res.data.total
  } catch { }
  loading.value = false
}

async function handleApprove(row) {
  try {
    await ElMessageBox.confirm(`确认「${row.applicantName}」是「${row.articleTitle}」的失主吗？确认后物品将标记为"已认领"。`, '确认归还', { type: 'warning' })
    await http.put(`/applications/${row.id}/owner-approve`)
    ElMessage.success('已确认归还，物品状态已更新')
    fetchData()
  } catch { }
}

function handleReject(row) {
  currentClaim.value = row
  rejectComment.value = ''
  rejectVisible.value = true
}

async function submitReject() {
  submitting.value = true
  try {
    await http.put(`/applications/${currentClaim.value.id}/owner-reject`, null, {
      params: { comment: rejectComment.value }
    })
    ElMessage.success('已拒绝')
    rejectVisible.value = false
    fetchData()
  } catch { }
  submitting.value = false
}

function appLabel(s) { return APPLICATION_STATE[s] || s }
function appTag(s) { return APPLICATION_STATE_TAG[s] || 'info' }
</script>

<style scoped>
.list-page { max-width: 1000px; margin: 0 auto; }
.list-page h2 { margin-bottom: 4px; }
.tip { color: #909399; font-size: 13px; margin-bottom: 4px; }
.pager { text-align: center; margin-top: 20px; }
</style>
