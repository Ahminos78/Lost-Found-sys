<template>
  <div class="form-page">
    <h2>发布物品信息</h2>
    <el-card>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="large">
        <el-form-item label="类型" prop="articleType">
          <el-radio-group v-model="form.articleType">
            <el-radio-button value="LOST">寻物启事</el-radio-button>
            <el-radio-button value="FOUND">拾物招领</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入物品名称" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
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
            <template #tip>
              <div class="upload-tip">支持 JPG/PNG/GIF/WebP，单张不超过5MB，最多9张</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请详细描述物品特征" maxlength="1000" show-word-limit />
        </el-form-item>
        <el-form-item label="地点" prop="locationInfo">
          <el-input v-model="form.locationInfo" placeholder="丢失或拾到的具体地点" maxlength="255" />
        </el-form-item>
        <el-form-item label="事发时间">
          <el-date-picker v-model="form.happenedAt" type="datetime" placeholder="选择时间" format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-divider content-position="left">联系方式（选填）</el-divider>
        <el-form-item label="联系人">
          <el-input v-model="form.contactPerson" placeholder="您的姓名" maxlength="50" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.contactTel" placeholder="手机号码" maxlength="20" />
        </el-form-item>
        <el-form-item label="QQ">
          <el-input v-model="form.contactQq" placeholder="QQ号码" maxlength="20" />
        </el-form-item>
        <el-form-item label="微信">
          <el-input v-model="form.contactWx" placeholder="微信号" maxlength="50" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handlePublish">发布</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import articleApi from '@/api/articleApi'
import categoryApi from '@/api/categoryApi'
import { useAuthStore } from '@/stores/authStore'

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref(null)
const submitting = ref(false)
const categories = ref([])

const form = reactive({
  articleType: 'LOST', title: '', description: '', categoryId: null,
  pictureUrls: '',
  locationInfo: '', happenedAt: null,
  contactPerson: '', contactTel: '', contactQq: '', contactWx: ''
})

const rules = {
  articleType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  locationInfo: [{ required: true, message: '请输入地点', trigger: 'blur' }]
}

// ---- 图片上传 ----
const fileList = ref([])
const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${authStore.token}`
}))
// 收集已上传成功的图片URL
const uploadedUrls = ref([])

function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB')
    return false
  }
  return true
}

function onUploadSuccess(response) {
  if (response.code === 200 && response.data?.url) {
    uploadedUrls.value.push(response.data.url)
  }
}

function onUploadError() {
  ElMessage.error('图片上传失败')
}

function onRemove(file) {
  // 从已上传列表中移除对应的URL
  if (file.response?.data?.url) {
    const idx = uploadedUrls.value.indexOf(file.response.data.url)
    if (idx > -1) uploadedUrls.value.splice(idx, 1)
  } else if (file.url) {
    const idx = uploadedUrls.value.indexOf(file.url)
    if (idx > -1) uploadedUrls.value.splice(idx, 1)
  }
}

onMounted(async () => {
  try { const res = await categoryApi.getAll(); categories.value = res.data } catch { }
})

async function handlePublish() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  // 将图片URL数组序列化为JSON字符串
  form.pictureUrls = uploadedUrls.value.length > 0 ? JSON.stringify(uploadedUrls.value) : ''
  submitting.value = true
  try {
    await articleApi.publish({ ...form, happenedAt: form.happenedAt?.toISOString() })
    ElMessage.success('发布成功')
    router.push('/home')
  } catch { }
  submitting.value = false
}
</script>

<style scoped>
.form-page { max-width: 700px; margin: 0 auto; }
.form-page h2 { margin-bottom: 20px; color: #303133; }
.upload-tip { font-size: 12px; color: #909399; margin-top: 4px; }
</style>
