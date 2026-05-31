<template>
  <div class="reservation-detail">
    <div class="page-header">
      <h2>预约详情</h2>
      <el-button @click="router.back()">返回</el-button>
    </div>

    <div v-loading="loading" class="page-card">
      <div v-if="reservation">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="自习室">
            {{ reservation.roomName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="座位编号">
            {{ reservation.seatNumber || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="预约开始时间">
            {{ formatTime(reservation.startTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="预约结束时间">
            {{ formatTime(reservation.endTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(reservation.status)">
              {{ getStatusText(reservation.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="签到时间">
            {{ formatTime(reservation.checkInTime) || '未签到' }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">
            {{ formatTime(reservation.createTime) }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="action-buttons">
          <el-button
            v-if="reservation.status === 1"
            type="primary"
            @click="handleCheckIn"
          >
            签到
          </el-button>
          <el-button
            v-if="reservation.status === 2"
            type="success"
            @click="handleEnd"
          >
            结束使用
          </el-button>
          <el-button
            v-if="reservation.status === 1"
            type="danger"
            @click="handleCancel"
          >
            取消预约
          </el-button>
        </div>
      </div>
      <el-empty v-else-if="!loading" description="预约信息不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getReservationDetail, checkIn, endReservation, cancelReservation } from '@/api/reservation'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const reservation = ref(null)
const loading = ref(false)

const getStatusType = (status) => {
  const types = { 1: 'warning', 2: 'success', 3: 'info', 4: 'info', 5: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 1: '已预约', 2: '已签到', 3: '已完成', 4: '已取消', 5: '违约' }
  return texts[status] || '未知'
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const loadReservation = async () => {
  loading.value = true
  try {
    const res = await getReservationDetail(route.params.id)
    reservation.value = res.data
  } catch (error) {
    console.error('加载预约详情失败:', error)
  } finally {
    loading.value = false
  }
}

const handleCheckIn = async () => {
  try {
    await checkIn(reservation.value.id)
    ElMessage.success('签到成功')
    await userStore.fetchUserInfo()
    loadReservation()
  } catch (error) {}
}

const handleEnd = async () => {
  await ElMessageBox.confirm('确定要结束使用吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  try {
    await endReservation(reservation.value.id)
    ElMessage.success('已结束使用')
    await userStore.fetchUserInfo()
    loadReservation()
  } catch (error) {}
}

const handleCancel = async () => {
  await ElMessageBox.confirm('确定要取消预约吗？取消可能会扣除信用分', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  try {
    await cancelReservation(reservation.value.id)
    ElMessage.success('已取消预约')
    await userStore.fetchUserInfo()
    loadReservation()
  } catch (error) {}
}

onMounted(() => loadReservation())
</script>

<style lang="scss" scoped>
.reservation-detail {
  .action-buttons {
    margin-top: 24px;
    display: flex;
    gap: 12px;
    justify-content: center;
  }
}
</style>
