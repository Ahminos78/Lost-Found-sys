<template>
  <div class="manage-page">
    <h3>用户管理</h3>
    <div class="search-row">
      <el-input v-model="keyword" placeholder="搜索用户名/姓名/学号" clearable style="width:280px" @clear="fetchData" />
      <el-button type="primary" @click="fetchData">搜索</el-button>
    </div>
    <el-table :data="list" stripe v-loading="loading" style="margin-top:16px">
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="nickname" label="姓名" width="100" />
      <el-table-column prop="studentNo" label="学号" width="120" />
      <el-table-column prop="academy" label="学院" min-width="150" show-overflow-tooltip />
      <el-table-column prop="mobile" label="手机号" width="130" />
      <el-table-column prop="roleType" label="角色" width="90">
        <template #default="{ row }">
          <el-tag :type="row.roleType === 'ADMIN' ? 'danger' : ''" size="small">
            {{ row.roleType === 'ADMIN' ? '管理员' : '用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="isActive" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.isActive === 1 ? 'success' : 'danger'" size="small">
            {{ row.isActive === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button v-if="row.roleType !== 'ADMIN'" :type="row.isActive === 1 ? 'danger' : 'success'"
                     size="small" @click="toggle(row)">{{ row.isActive === 1 ? '禁用' : '启用' }}</el-button>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import adminApi from '@/api/adminApi'

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const keyword = ref('')
const loading = ref(false)

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const res = await adminApi.getUsers({ keyword: keyword.value, page: page.value, size: size.value })
    list.value = res.data.records
    total.value = res.data.total
  } catch { }
  loading.value = false
}

async function toggle(row) {
  const action = row.isActive === 1 ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确定要${action}用户「${row.nickname || row.username}」吗？`, '确认操作')
    await adminApi.toggleUserStatus(row.id)
    ElMessage.success(`已${action}`)
    fetchData()
  } catch { }
}
</script>

<style scoped>
.manage-page h3 { margin-bottom: 8px; }
.search-row { display: flex; gap: 12px; }
.pager { text-align: center; margin-top: 20px; }
</style>
