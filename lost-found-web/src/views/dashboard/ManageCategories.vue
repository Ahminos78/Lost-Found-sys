<template>
  <div class="manage-page">
    <div class="page-head">
      <h3>分类管理</h3>
      <el-button type="primary" @click="openAdd">新增分类</el-button>
    </div>
    <el-table :data="list" stripe v-loading="loading" style="margin-top:16px">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="categoryName" label="分类名称" width="150" />
      <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column prop="sortValue" label="排序" width="80" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-popconfirm title="确认删除？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button text type="danger" size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '新增分类'" width="420px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="categoryName">
          <el-input v-model="form.categoryName" maxlength="50" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" maxlength="255" />
        </el-form-item>
        <el-form-item label="排序值">
          <el-input-number v-model="form.sortValue" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import categoryApi from '@/api/categoryApi'
import adminApi from '@/api/adminApi'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const editId = ref(null)
const formRef = ref(null)
const form = reactive({ categoryName: '', description: '', sortValue: 0 })
const rules = { categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }] }

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try { const res = await categoryApi.getAll(); list.value = res.data } catch { }
  loading.value = false
}

function openAdd() {
  isEdit.value = false; editId.value = null
  form.categoryName = ''; form.description = ''; form.sortValue = 0
  dialogVisible.value = true
}

function openEdit(row) {
  isEdit.value = true; editId.value = row.id
  form.categoryName = row.categoryName; form.description = row.description; form.sortValue = row.sortValue
  dialogVisible.value = true
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value) {
      await adminApi.updateCategory(editId.value, form)
      ElMessage.success('已更新')
    } else {
      await adminApi.addCategory(form)
      ElMessage.success('已添加')
    }
    dialogVisible.value = false
    fetchData()
  } catch { }
  submitting.value = false
}

async function handleDelete(id) {
  try {
    await adminApi.deleteCategory(id)
    ElMessage.success('已删除')
    fetchData()
  } catch { }
}
</script>

<style scoped>
.manage-page h3 { margin-bottom: 8px; }
.page-head { display: flex; justify-content: space-between; align-items: center; }
</style>
