<template>
  <div class="profile">
    <div class="page-header">
      <h2>个人中心</h2>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :md="8">
        <div class="page-card profile-sidebar">
          <div class="avatar-section">
            <el-avatar :size="80">
              <UserFilled style="width: 40px; height: 40px;" />
            </el-avatar>
            <h3>{{ userStore.userInfo?.realName || '同学' }}</h3>
            <p class="role-tag">
              <el-tag size="small" :type="userStore.isAdmin ? 'danger' : 'primary'">
                {{ userStore.isAdmin ? '管理员' : '学生' }}
              </el-tag>
            </p>
          </div>
          <div class="credit-display">
            <div class="credit-score" :class="creditClass">{{ userStore.creditScore }}</div>
            <div class="credit-label">信用分</div>
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :md="16">
        <div class="page-card">
          <h3 class="section-title">基本信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="学号" :span="2">
              {{ userStore.userInfo?.username || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="姓名">
              {{ userStore.userInfo?.realName || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="院系">
              {{ userStore.userInfo?.department || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="年级">
              {{ userStore.userInfo?.grade || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="手机号">
              {{ userStore.userInfo?.phone || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="信用分">
              <el-tag :type="creditTagType">{{ userStore.creditScore }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="注册时间" :span="2">
              {{ formatTime(userStore.userInfo?.createTime) || '-' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { UserFilled } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const userStore = useUserStore()

const creditClass = computed(() => {
  const score = userStore.creditScore
  if (score >= 90) return 'high'
  if (score >= 70) return 'medium'
  return 'low'
})

const creditTagType = computed(() => {
  const score = userStore.creditScore
  if (score >= 90) return 'success'
  if (score >= 70) return 'warning'
  return 'danger'
})

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}
</script>

<style lang="scss" scoped>
.profile {
  .profile-sidebar {
    text-align: center;

    .avatar-section {
      margin-bottom: 24px;

      h3 {
        margin: 16px 0 8px;
        font-size: 18px;
        color: #303133;
      }

      .role-tag {
        margin: 0;
      }
    }

    .credit-display {
      padding: 20px;
      background: #f5f7fa;
      border-radius: 8px;

      .credit-score {
        font-size: 48px;
        font-weight: 700;

        &.high { color: #67c23a; }
        &.medium { color: #e6a23c; }
        &.low { color: #f56c6c; }
      }

      .credit-label {
        font-size: 14px;
        color: #909399;
        margin-top: 4px;
      }
    }
  }

  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 16px 0;
  }
}
</style>
