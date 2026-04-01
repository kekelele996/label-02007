<template>
  <div class="settings-container">
    <div class="page-header">
      <h2>个人设置</h2>
      <p>管理您的账户信息和安全设置</p>
    </div>
    
    <el-row :gutter="24">
      <!-- 个人资料 -->
      <el-col :xs="24" :lg="12">
        <el-card class="settings-card profile-card">
          <template #header>
            <div class="card-header">
              <div class="header-icon profile-icon">
                <el-icon :size="20"><User /></el-icon>
              </div>
              <div class="header-text">
                <span class="title">个人资料</span>
                <span class="subtitle">更新您的基本信息</span>
              </div>
            </div>
          </template>
          
          <div class="avatar-preview">
            <el-avatar :size="80" :src="profileForm.avatar || undefined">
              <el-icon :size="32"><User /></el-icon>
            </el-avatar>
            <div class="avatar-info">
              <span class="name">{{ profileForm.nickname || userStore.userInfo.username }}</span>
              <span class="username">@{{ userStore.userInfo.username }}</span>
            </div>
          </div>
          
          <el-form :model="profileForm" label-position="top" class="settings-form">
            <el-form-item label="用户名">
              <el-input :value="userStore.userInfo.username" disabled prefix-icon="User" />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="profileForm.nickname" placeholder="请输入昵称" prefix-icon="EditPen" />
            </el-form-item>
            <el-form-item label="头像URL">
              <el-input v-model="profileForm.avatar" placeholder="输入图片链接（可选）" prefix-icon="Picture" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="updateProfile" :loading="profileLoading" class="submit-btn">
                <el-icon><Check /></el-icon>
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 修改密码 -->
      <el-col :xs="24" :lg="12">
        <el-card class="settings-card security-card">
          <template #header>
            <div class="card-header">
              <div class="header-icon security-icon">
                <el-icon :size="20"><Lock /></el-icon>
              </div>
              <div class="header-text">
                <span class="title">安全设置</span>
                <span class="subtitle">修改您的登录密码</span>
              </div>
            </div>
          </template>
          
          <div class="security-tips">
            <el-icon><InfoFilled /></el-icon>
            <span>建议使用包含字母、数字的组合密码</span>
          </div>
          
          <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-position="top" class="settings-form">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" prefix-icon="Key" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码（6-20位）" prefix-icon="Lock" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" prefix-icon="Lock" />
            </el-form-item>
            <el-form-item>
              <el-button type="warning" @click="changePassword" :loading="passwordLoading" class="submit-btn">
                <el-icon><Refresh /></el-icon>
                修改密码
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const userStore = useUserStore()
const passwordFormRef = ref()

const profileForm = reactive({
  nickname: '',
  avatar: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const profileLoading = ref(false)
const passwordLoading = ref(false)

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

onMounted(() => {
  profileForm.nickname = userStore.userInfo.nickname || ''
  profileForm.avatar = userStore.userInfo.avatar || ''
})

const updateProfile = async () => {
  profileLoading.value = true
  try {
    const res = await request.put('/auth/profile', {
      nickname: profileForm.nickname,
      avatar: profileForm.avatar
    })
    userStore.setUserInfo(res)
    ElMessage.success('资料更新成功')
  } catch (e) {
    // handled by interceptor
  } finally {
    profileLoading.value = false
  }
}

const changePassword = async () => {
  await passwordFormRef.value.validate()
  passwordLoading.value = true
  try {
    await request.put('/auth/password', {
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (e) {
    // handled by interceptor
  } finally {
    passwordLoading.value = false
  }
}
</script>

<style lang="scss" scoped>
.settings-container {
  max-width: 1100px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
  
  h2 {
    margin: 0 0 8px;
    font-size: 24px;
    font-weight: 600;
    color: #303133;
  }
  
  p {
    margin: 0;
    color: #909399;
    font-size: 14px;
  }
}

.settings-card {
  margin-bottom: 24px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  :deep(.el-card__header) {
    padding: 20px 24px;
    border-bottom: 1px solid #f0f0f0;
  }
  
  :deep(.el-card__body) {
    padding: 24px;
  }
  
  .card-header {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .header-icon {
      width: 40px;
      height: 40px;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
    }
    
    .profile-icon {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }
    
    .security-icon {
      background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    }
    
    .header-text {
      display: flex;
      flex-direction: column;
      
      .title {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
      }
      
      .subtitle {
        font-size: 12px;
        color: #909399;
        margin-top: 2px;
      }
    }
  }
}

.avatar-preview {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 12px;
  margin-bottom: 24px;
  
  .avatar-info {
    display: flex;
    flex-direction: column;
    
    .name {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
    }
    
    .username {
      font-size: 13px;
      color: #909399;
      margin-top: 4px;
    }
  }
}

.security-tips {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: #fdf6ec;
  border-radius: 8px;
  margin-bottom: 24px;
  color: #e6a23c;
  font-size: 13px;
}

.settings-form {
  :deep(.el-form-item__label) {
    font-weight: 500;
    color: #606266;
  }
  
  :deep(.el-input__wrapper) {
    border-radius: 8px;
  }
  
  .submit-btn {
    width: 100%;
    height: 42px;
    border-radius: 8px;
    font-size: 15px;
    
    .el-icon {
      margin-right: 6px;
    }
  }
}

@media (max-width: 992px) {
  .settings-card {
    margin-bottom: 16px;
  }
}
</style>
