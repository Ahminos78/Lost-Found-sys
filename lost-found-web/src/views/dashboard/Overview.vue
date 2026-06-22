<template>
  <div class="overview">
    <h3>数据概览</h3>
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="8">
        <el-card shadow="hover">
          <el-statistic title="物品总数" :value="stats.totalArticles" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <el-statistic title="待审核认领" :value="stats.pendingClaims">
            <template #suffix>
              <el-tag v-if="stats.pendingClaims > 0" type="warning" size="small">待处理</el-tag>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <el-statistic title="注册用户" :value="stats.totalUsers" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import adminApi from '@/api/adminApi'

const stats = ref({ totalArticles: 0, pendingClaims: 0, totalUsers: 0 })

onMounted(async () => {
  try {
    const res = await adminApi.getStats()
    stats.value = res.data
  } catch { }
})
</script>

<style scoped>
.overview h3 { margin-bottom: 8px; }
</style>
