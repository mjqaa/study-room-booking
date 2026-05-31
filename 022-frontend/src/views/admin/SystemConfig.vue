<template>
  <div class="system-config">
    <div class="page-header">
      <h2>系统配置</h2>
    </div>
    
    <el-tabs v-model="activeTab">
      <el-tab-pane label="基本信息" name="basic">
        <el-form ref="basicForm" :model="basicConfig" label-width="120px" style="max-width: 600px;">
          <el-form-item label="系统名称" prop="systemName">
            <el-input v-model="basicConfig.systemName" />
          </el-form-item>
          <el-form-item label="系统版本" prop="systemVersion">
            <el-input v-model="basicConfig.systemVersion" disabled />
          </el-form-item>
          <el-form-item label="系统描述">
            <el-input v-model="basicConfig.systemDescription" type="textarea" rows="3" />
          </el-form-item>
          <el-form-item label="联系邮箱" prop="contactEmail">
            <el-input v-model="basicConfig.contactEmail" />
          </el-form-item>
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input v-model="basicConfig.contactPhone" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveBasicConfig">保存配置</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
      
      <el-tab-pane label="预约规则" name="reservation">
        <el-form ref="reservationForm" :model="reservationConfig" label-width="150px" style="max-width: 600px;">
          <el-form-item label="每日预约上限" prop="dailyReservationLimit">
            <el-input-number v-model="reservationConfig.dailyReservationLimit" :min="1" :max="50" />
          </el-form-item>
          <el-form-item label="单次预约时长(小时)" prop="maxReservationHours">
            <el-input-number v-model="reservationConfig.maxReservationHours" :min="1" :max="12" />
          </el-form-item>
          <el-form-item label="预约提前天数" prop="advanceDays">
            <el-input-number v-model="reservationConfig.advanceDays" :min="1" :max="7" />
          </el-form-item>
          <el-form-item label="签到超时时间(分钟)" prop="checkinTimeout">
            <el-input-number v-model="reservationConfig.checkinTimeout" :min="5" :max="60" />
          </el-form-item>
          <el-form-item label="违约扣分" prop="violationDeduction">
            <el-input-number v-model="reservationConfig.violationDeduction" :min="1" :max="10" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveReservationConfig">保存配置</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
      
      <el-tab-pane label="通知设置" name="notification">
        <el-form ref="notificationForm" :model="notificationConfig" label-width="120px" style="max-width: 600px;">
          <el-form-item label="邮件通知">
            <el-switch v-model="notificationConfig.emailNotification" />
          </el-form-item>
          <el-form-item label="短信通知">
            <el-switch v-model="notificationConfig.smsNotification" />
          </el-form-item>
          <el-form-item label="系统通知">
            <el-switch v-model="notificationConfig.systemNotification" />
          </el-form-item>
          <el-form-item label="预约提醒">
            <el-switch v-model="notificationConfig.reservationReminder" />
          </el-form-item>
          <el-form-item label="违约提醒">
            <el-switch v-model="notificationConfig.violationReminder" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveNotificationConfig">保存配置</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
      
      <el-tab-pane label="数据备份" name="backup">
        <div class="backup-section">
          <h3>自动备份设置</h3>
          <el-form :inline="true" :model="backupConfig" class="demo-form-inline">
            <el-form-item label="备份频率">
              <el-select v-model="backupConfig.frequency" placeholder="选择备份频率">
                <el-option label="每天" value="daily" />
                <el-option label="每周" value="weekly" />
                <el-option label="每月" value="monthly" />
              </el-select>
            </el-form-item>
            <el-form-item label="备份时间">
              <el-time-select v-model="backupConfig.time" start="00:00" step="01:00" end="23:00" placeholder="选择备份时间" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveBackupConfig">保存设置</el-button>
            </el-form-item>
          </el-form>
          
          <div class="backup-actions" style="margin-top: 20px;">
            <el-button type="primary" @click="manualBackup">手动备份</el-button>
            <el-button @click="restoreBackup">恢复备份</el-button>
            <el-button type="danger" @click="clearBackup">清理备份</el-button>
          </div>
          
          <div class="backup-history" style="margin-top: 20px;">
            <h4>备份历史</h4>
            <el-table :data="backupHistory" stripe>
              <el-table-column prop="id" label="备份ID" width="80" />
              <el-table-column prop="fileName" label="备份文件名" />
              <el-table-column prop="backupTime" label="备份时间" width="180" />
              <el-table-column prop="size" label="大小" width="100" />
              <el-table-column label="操作" width="150">
                <template #default="{ row }">
                  <el-button size="small" @click="downloadBackup(row.id)">下载</el-button>
                  <el-button size="small" type="danger" @click="deleteBackup(row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const activeTab = ref('basic')

// 基本配置
const basicConfig = reactive({
  systemName: '校园自习室管理系统',
  systemVersion: '1.0.0',
  systemDescription: '校园自习室座位预约与管理系统',
  contactEmail: 'admin@example.com',
  contactPhone: '13800138000'
})

// 预约规则配置
const reservationConfig = reactive({
  dailyReservationLimit: 3,
  maxReservationHours: 4,
  advanceDays: 3,
  checkinTimeout: 15,
  violationDeduction: 5
})

// 通知设置
const notificationConfig = reactive({
  emailNotification: true,
  smsNotification: false,
  systemNotification: true,
  reservationReminder: true,
  violationReminder: true
})

// 备份配置
const backupConfig = reactive({
  frequency: 'daily',
  time: '02:00'
})

// 备份历史
const backupHistory = ref([
  {
    id: 1,
    fileName: 'backup_20260319.sql',
    backupTime: '2026-03-19 02:00:00',
    size: '2.5 MB'
  },
  {
    id: 2,
    fileName: 'backup_20260318.sql',
    backupTime: '2026-03-18 02:00:00',
    size: '2.4 MB'
  },
  {
    id: 3,
    fileName: 'backup_20260317.sql',
    backupTime: '2026-03-17 02:00:00',
    size: '2.3 MB'
  }
])

const saveBasicConfig = () => {
  ElMessage.success('基本信息保存成功')
}

const saveReservationConfig = () => {
  ElMessage.success('预约规则保存成功')
}

const saveNotificationConfig = () => {
  ElMessage.success('通知设置保存成功')
}

const saveBackupConfig = () => {
  ElMessage.success('备份设置保存成功')
}

const manualBackup = async () => {
  await ElMessageBox.confirm('确定要手动备份数据吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  
  ElMessage.success('数据备份中，请稍候...')
  // 模拟备份过程
  setTimeout(() => {
    ElMessage.success('数据备份成功')
  }, 1000)
}

const restoreBackup = async () => {
  await ElMessageBox.confirm('确定要恢复备份吗？这将覆盖当前数据！', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'danger'
  })
  
  ElMessage.success('数据恢复中，请稍候...')
  // 模拟恢复过程
  setTimeout(() => {
    ElMessage.success('数据恢复成功')
  }, 1000)
}

const clearBackup = async () => {
  await ElMessageBox.confirm('确定要清理所有备份吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'danger'
  })
  
  ElMessage.success('备份清理成功')
  backupHistory.value = []
}

const downloadBackup = (id) => {
  ElMessage.success('备份文件下载中...')
}

const deleteBackup = async (id) => {
  await ElMessageBox.confirm('确定要删除该备份吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  
  ElMessage.success('备份删除成功')
  backupHistory.value = backupHistory.value.filter(item => item.id !== id)
}

onMounted(() => {
  // 加载配置
})
</script>

<style lang="scss" scoped>
.system-config {
  .page-header {
    margin-bottom: 20px;
    
    h2 {
      margin: 0;
      font-size: 20px;
      color: #333;
    }
  }
  
  .backup-section {
    background: white;
    border-radius: 8px;
    padding: 20px;
    
    h3 {
      margin: 0 0 20px 0;
      font-size: 16px;
      color: #333;
    }
    
    h4 {
      margin: 0 0 10px 0;
      font-size: 14px;
      color: #666;
    }
    
    .backup-actions {
      display: flex;
      gap: 10px;
    }
  }
}
</style>