<template>
  <div class="profile-page page-container" v-loading="loading">
    <h1 class="page-title">个人中心</h1>

    <div class="profile-layout">
      <!-- 用户信息卡 -->
      <div class="avatar-card card">
        <el-avatar :size="100" :src="userInfo.avatar" class="user-avatar">
          {{ userInfo.username?.charAt(0)?.toUpperCase() }}
        </el-avatar>
        <h2 class="user-name">{{ userInfo.username }}</h2>
        <el-tag v-if="userInfo.role" size="small" type="info">
          {{ userInfo.role === 'ADMIN' ? '管理员' : '普通用户' }}
        </el-tag>
      </div>

      <!-- 编辑表单 -->
      <div class="edit-card card">
        <h3 class="card-title">基本信息</h3>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          label-width="100px"
          size="large"
        >
          <el-form-item label="用户名">
            <el-input :model-value="userInfo.username" disabled />
          </el-form-item>

          <el-form-item label="邮箱" prop="email">
            <el-input
              v-model="form.email"
              placeholder="请输入邮箱"
              clearable
            />
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input
              v-model="form.phone"
              placeholder="请输入手机号"
              clearable
            />
          </el-form-item>

          <el-form-item label="真实姓名" prop="realName">
            <el-input
              v-model="form.realName"
              placeholder="请输入真实姓名"
              clearable
            />
          </el-form-item>

          <el-form-item label="头像URL" prop="avatar">
            <el-input
              v-model="form.avatar"
              placeholder="请输入头像图片地址"
              clearable
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              :loading="saving"
              @click="handleSave"
            >
              保存修改
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserInfo, updateUserInfo } from '../api/auth'
import { useUserStore } from '../store'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const saving = ref(false)
const userInfo = ref({})

const form = reactive({
  email: '',
  phone: '',
  realName: '',
  avatar: ''
})

const rules = {
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

async function fetchUserInfo() {
  loading.value = true
  try {
    const res = await getUserInfo()
    userInfo.value = res.data
    form.email = res.data.email || ''
    form.phone = res.data.phone || ''
    form.realName = res.data.realName || ''
    form.avatar = res.data.avatar || ''
  } catch (err) {
    // 错误已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    await updateUserInfo({
      email: form.email,
      phone: form.phone,
      realName: form.realName,
      avatar: form.avatar
    })
    ElMessage.success('保存成功')
    // 更新 store 中的用户信息
    userStore.fetchUserInfo()
  } catch (err) {
    // 错误已由请求拦截器统一处理
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 24px;
  padding-left: 12px;
  border-left: 4px solid #409eff;
}

.profile-layout {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

.avatar-card {
  flex-shrink: 0;
  width: 280px;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 24px;
  text-align: center;
}

.user-avatar {
  margin-bottom: 16px;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.user-name {
  font-size: 20px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 8px;
}

.edit-card {
  flex: 1;
  min-width: 0;
  padding: 24px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 24px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #333;
}

@media (max-width: 768px) {
  .profile-layout {
    flex-direction: column;
  }

  .avatar-card {
    width: 100%;
  }

  .page-title {
    font-size: 22px;
  }
}
</style>
