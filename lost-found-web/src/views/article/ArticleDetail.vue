<template>
  <div class="detail-page" v-loading="loading">
    <template v-if="article">
      <!-- 物品基本信息 -->
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <h2>{{ article.title }}</h2>
            <div class="header-tags">
              <el-tag :type="article.articleType === 'LOST' ? 'danger' : 'success'" size="large">
                {{ article.articleType === 'LOST' ? '寻物启事' : '拾物招领' }}
              </el-tag>
              <el-tag :type="stateTag(article.articleState)" size="large">
                {{ stateLabel(article.articleState) }}
              </el-tag>
            </div>
          </div>
        </template>
        <!-- 物品图片 -->
        <div v-if="imageUrls.length > 0" class="image-gallery">
          <el-image
            v-for="(url, idx) in imageUrls" :key="idx"
            :src="url" :preview-src-list="imageUrls"
            :initial-index="idx"
            fit="cover" class="item-image"
          />
        </div>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="物品分类">{{ article.categoryName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="发布者">{{ article.publisherName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="发生地点">{{ article.locationInfo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="发生时间">{{ article.happenedAt || '-' }}</el-descriptions-item>
          <el-descriptions-item label="发布时间">{{ article.createTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="过期时间">{{ article.expiryTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="详细描述" :span="2">
            {{ article.description || '暂无详细描述' }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 联系方式 -->
      <el-card v-if="article.contactPerson || article.contactTel" class="contact-card">
        <template #header><h3>联系方式</h3></template>
        <div class="contact-grid">
          <div v-if="article.contactPerson"><strong>联系人：</strong>{{ article.contactPerson }}</div>
          <div v-if="article.contactTel"><strong>电话：</strong>{{ article.contactTel }}</div>
          <div v-if="article.contactQq"><strong>QQ：</strong>{{ article.contactQq }}</div>
          <div v-if="article.contactWx"><strong>微信：</strong>{{ article.contactWx }}</div>
        </div>
      </el-card>

      <!-- 操作按钮 -->
      <div class="action-bar">
        <el-button v-if="canClaim" type="primary" size="large" @click="openClaimDialog">
          申请认领
        </el-button>
        <el-button v-if="canEdit" @click="$router.push(`/article/edit/${article.id}`)">
          编辑
        </el-button>
        <el-button v-if="canDelete" type="danger" @click="handleDelete">
          删除
        </el-button>
        <el-tag v-if="!authStore.isLoggedIn" type="info">登录后可认领物品</el-tag>
      </div>
    </template>

    <!-- 认领申请对话框 -->
    <el-dialog v-model="dialogVisible" title="提交认领申请" width="520px">
      <el-form :model="claimForm" :rules="claimRules" ref="claimFormRef" label-width="0">
        <el-form-item prop="claimReason">
          <el-input v-model="claimForm.claimReason" type="textarea" :rows="4"
                    placeholder="请详细描述物品特征以证明您是失主（至少10个字符）"
                    maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="证明材料（选填）">
          <el-upload
            v-model:file-list="proofFiles"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :before-upload="beforeProofUpload"
            :on-success="onProofSuccess"
            :on-error="onProofError"
            :on-remove="onProofRemove"
            list-type="picture-card"
            accept="image/*"
            :limit="3"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">可上传购买凭证、照片等证明材料，最多3张</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitClaim">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/authStore'
import articleApi from '@/api/articleApi'
import applicationApi from '@/api/applicationApi'
import { ARTICLE_STATE, ARTICLE_STATE_TAG } from '@/utils/dictionary'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const article = ref(null)
const loading = ref(true)
const dialogVisible = ref(false)
const submitting = ref(false)
const claimForm = ref({ claimReason: '', proofMaterial: '' })
const claimFormRef = ref(null)
const claimRules = {
  claimReason: [
    { required: true, message: '请填写认领说明', trigger: 'blur' },
    { min: 10, message: '认领说明不少于10个字', trigger: 'blur' }
  ]
}

// ---- 物品图片展示 ----
const imageUrls = computed(() => {
  if (!article.value?.pictureUrls) return []
  try {
    return JSON.parse(article.value.pictureUrls)
  } catch { return [] }
})

// ---- 证明材料上传 ----
const proofFiles = ref([])
const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${authStore.token}` }))
const proofUrls = ref([])

function beforeProofUpload(file) {
  const isImage = file.type.startsWith('image/')
  if (!isImage) { ElMessage.error('只能上传图片文件'); return false }
  if (file.size / 1024 / 1024 > 5) { ElMessage.error('图片大小不能超过5MB'); return false }
  return true
}
function onProofSuccess(response) {
  if (response.code === 200 && response.data?.url) {
    proofUrls.value.push(response.data.url)
  }
}
function onProofError() { ElMessage.error('上传失败') }
function onProofRemove(file) {
  if (file.response?.data?.url) {
    const idx = proofUrls.value.indexOf(file.response.data.url)
    if (idx > -1) proofUrls.value.splice(idx, 1)
  }
}

function openClaimDialog() {
  proofFiles.value = []
  proofUrls.value = []
  claimForm.value.claimReason = ''
  dialogVisible.value = true
}

// 权限计算
const canClaim = computed(() => {
  if (!authStore.isLoggedIn || !article.value) return false
  return article.value.publisherId !== authStore.userInfo?.userId
         && article.value.articleState === 'PENDING'
})
const canEdit = computed(() => {
  if (!authStore.isLoggedIn || !article.value) return false
  return article.value.publisherId === authStore.userInfo?.userId
         || authStore.isAdmin
})
const canDelete = computed(() => canEdit.value)

onMounted(async () => {
  try {
    const res = await articleApi.getDetail(route.params.id)
    article.value = res.data
  } catch {
    ElMessage.error('物品不存在')
    router.push('/home')
  }
  loading.value = false
})

function stateLabel(s) { return ARTICLE_STATE[s] || s }
function stateTag(s) { return ARTICLE_STATE_TAG[s] || 'info' }

async function submitClaim() {
  const valid = await claimFormRef.value?.validate().catch(() => false)
  if (!valid) return
  claimForm.value.proofMaterial = proofUrls.value.length > 0 ? JSON.stringify(proofUrls.value) : ''
  submitting.value = true
  try {
    await applicationApi.apply({
      articleId: article.value.id,
      claimReason: claimForm.value.claimReason,
      proofMaterial: claimForm.value.proofMaterial
    })
    ElMessage.success('申请已提交')
    dialogVisible.value = false
  } catch { /* error handled by interceptor */ }
  submitting.value = false
}

async function handleDelete() {
  try {
    await ElMessageBox.confirm('确定要删除此物品吗？', '确认删除', { type: 'warning' })
    await articleApi.delete(article.value.id)
    ElMessage.success('已删除')
    router.push('/home')
  } catch { /* cancelled or error */ }
}
</script>

<style scoped>
.detail-page { max-width: 900px; margin: 0 auto; }
.info-card { margin-bottom: 16px; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.header-tags { display: flex; gap: 8px; }
.contact-card { margin-bottom: 16px; }
.contact-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; }
.action-bar { display: flex; gap: 12px; align-items: center; margin-top: 16px; }
.image-gallery { display: flex; gap: 8px; flex-wrap: wrap; margin-bottom: 16px; }
.item-image { width: 120px; height: 120px; border-radius: 8px; object-fit: cover; cursor: pointer; }
.upload-tip { font-size: 12px; color: #909399; margin-top: 4px; }
</style>
