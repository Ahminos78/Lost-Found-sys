<template>
  <div class="form-page">
    <h2>编辑物品信息</h2>
    <el-card v-loading="loading">
      <el-form v-if="!loading" ref="formRef" :model="form" :rules="rules" label-width="100px" size="large">
        <el-form-item label="类型">
          <el-tag :type="form.articleType === 'LOST' ? 'danger' : 'success'">
            {{ form.articleType === 'LOST' ? '寻物启事' : '拾物招领' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="请选择分类" clearable style="width:240px">
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.categoryName" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="物品图片">
          <el-upload
            v-model:file-list="fileList"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :before-upload="beforeUpload"
            :on-success="onUploadSuccess"
            :on-error="onUploadError"
            :on-remove="onRemove"
            list-type="picture-card"
            accept="image/*"
            :limit="9"
            multiple
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="1000" show-word-limit />
        </el-form-item>
        <el-form-item label="地点" prop="locationInfo">
          <el-input v-model="form.locationInfo" maxlength="255" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleUpdate">保存修改</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import articleApi from '@/api/articleApi'
import categoryApi from '@/api/categoryApi'
import { useAuthStore } from '@/stores/authStore'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const formRef = ref(null)
const loading = ref(true)
const submitting = ref(false)
const categories = ref([])
const form = reactive({ articleType: '', title: '', description: '', categoryId: null, pictureUrls: '', locationInfo: '' })
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  locationInfo: [{ required: true, message: '请输入地点', trigger: 'blur' }]
}

// ---- 图片上传 ----
const fileList = ref([])
const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${authStore.token}` }))
const uploadedUrls = ref([])

function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  if (!isImage) { ElMessage.error('只能上传图片文件'); return false }
  if (file.size / 1024 / 1024 > 5) { ElMessage.error('图片大小不能超过5MB'); return false }
  return true
}
function onUploadSuccess(response) {
  if (response.code === 200 && response.data?.url) {
    uploadedUrls.value.push(response.data.url)
  }
}
function onUploadError() { ElMessage.error('图片上传失败') }
function onRemove(file) {
  if (file.response?.data?.url) {
    const idx = uploadedUrls.value.indexOf(file.response.data.url)
    if (idx > -1) uploadedUrls.value.splice(idx, 1)
  } else if (file.url) {
    const idx = uploadedUrls.value.indexOf(file.url)
    if (idx > -1) uploadedUrls.value.splice(idx, 1)
  }
}

onMounted(async () => {
  try {
    const [itemRes, catRes] = await Promise.all([
      articleApi.getDetail(route.params.id),
      categoryApi.getAll()
    ])
    Object.assign(form, itemRes.data)
    categories.value = catRes.data
    // 加载已有图片到预览列表
    if (itemRes.data.pictureUrls) {
      try {
        const urls = JSON.parse(itemRes.data.pictureUrls)
        uploadedUrls.value = [...urls]
        fileList.value = urls.map((url, i) => ({ name: `image-${i}`, url }))
      } catch { /* ignore invalid JSON */ }
    }
  } catch { ElMessage.error('加载失败'); router.back() }
  loading.value = false
})

async function handleUpdate() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  form.pictureUrls = uploadedUrls.value.length > 0 ? JSON.stringify(uploadedUrls.value) : ''
  submitting.value = true
  try {
    await articleApi.update(route.params.id, form)
    ElMessage.success('已更新')
    router.back()
  } catch { }
  submitting.value = false
}
</script>

<style scoped>
.form-page { max-width: 700px; margin: 0 auto; }
.form-page h2 { margin-bottom: 20px; }
</style>
