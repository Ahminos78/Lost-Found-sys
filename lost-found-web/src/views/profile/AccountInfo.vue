<template>
  <div class="profile-page">
    <h2>个人中心</h2>

    <!-- 个人资料 -->
    <el-card class="section-card">
      <template #header><h3>基本资料</h3></template>
      <el-form ref="profileRef" :model="profile" :rules="profileRules" label-width="80px" v-loading="loading">
        <el-form-item label="用户名">
          <el-input v-model="profile.username" disabled />
        </el-form-item>
        <el-form-item label="角色">
          <el-tag>{{ profile.roleType === 'ADMIN' ? '管理员' : '普通用户' }}</el-tag>
        </el-form-item>
        <el-form-item label="信誉分">
          <el-tag :type="profile.reputation >= 80 ? 'success' : profile.reputation >= 60 ? 'warning' : 'danger'" size="large">
            {{ profile.reputation || 60 }}
          </el-tag>
          <span style="margin-left:8px;font-size:12px;color:#909399">初始60分，认领成功+5，被认可+2，被举报-5</span>
        </el-form-item>
        <el-form-item label="姓名" prop="nickname">
          <el-input v-model="profile.nickname" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="profile.mobile" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="profile.email" />
        </el-form-item>
        <el-form-item label="学号">
          <el-input v-model="profile.studentNo" />
        </el-form-item>
        <el-form-item label="学院">
          <el-input v-model="profile.academy" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="saveProfile">保存资料</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 修改密码 -->
    <el-card class="section-card">
      <template #header><h3>修改密码</h3></template>
      <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="100px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPwd">
          <el-input v-model="pwdForm.confirmPwd" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="warning" :loading="changingPwd" @click="changePassword">修改密码</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/authStore'
import userApi from '@/api/userApi'

const authStore = useAuthStore()
const loading = ref(true)
const saving = ref(false)
const changingPwd = ref(false)

const profile = reactive({ username: '', roleType: '', nickname: '', mobile: '', email: '', studentNo: '', academy: '' })
const profileRules = { nickname: [{ required: true, message: '请输入姓名', trigger: 'blur' }] }
const profileRef = ref(null)

const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPwd: '' })
const pwdRef = ref(null)
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 4, message: '密码至少4位', trigger: 'blur' }
  ],
  confirmPwd: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: (r, v, cb) => v !== pwdForm.newPassword ? cb(new Error('两次输入不一致')) : cb(), trigger: 'blur' }
  ]
}

onMounted(async () => {
  try {
    const res = await userApi.getProfile()
    Object.assign(profile, res.data)
  } catch { }
  loading.value = false
})

async function saveProfile() {
  const valid = await profileRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    await userApi.updateProfile(profile)
    await authStore.restoreSession()
    ElMessage.success('资料已更新')
  } catch { }
  saving.value = false
}

async function changePassword() {
  const valid = await pwdRef.value?.validate().catch(() => false)
  if (!valid) return
  changingPwd.value = true
  try {
    await userApi.changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码已修改')
    pwdForm.oldPassword = pwdForm.newPassword = pwdForm.confirmPwd = ''
  } catch { }
  changingPwd.value = false
}
</script>

<style scoped>
.profile-page { max-width: 600px; margin: 0 auto; }
.profile-page h2 { margin-bottom: 20px; }
.section-card { margin-bottom: 20px; }
</style>
