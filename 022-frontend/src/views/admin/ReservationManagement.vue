<template>
  <div class="reservation-management">
    <div class="page-header">
      <h2>预约管理</h2>
    </div>
    
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="用户">
          <el-input v-model="searchForm.username" placeholder="用户名" />
        </el-form-item>
        <el-form-item label="自习室">
          <el-select v-model="searchForm.roomId" placeholder="选择自习室">
            <el-option label="全部" value="" />
            <el-option v-for="room in rooms" :key="room.id" :label="room.roomName" :value="room.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态">
            <el-option label="全部" value="" />
            <el-option label="已预约" value="1" />
            <el-option label="已签到" value="2" />
            <el-option label="已完成" value="3" />
            <el-option label="已取消" value="4" />
            <el-option label="违约" value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <el-table :data="reservations" stripe v-loading="loading">
      <el-table-column prop="id" label="预约ID" width="80" />
      <el-table-column prop="userName" label="用户" width="100" />
      <el-table-column prop="roomName" label="自习室" />
      <el-table-column prop="seatNumber" label="座位" width="80" />
      <el-table-column prop="startTime" label="开始时间" width="180" />
      <el-table-column prop="endTime" label="结束时间" width="180" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button size="small" @click="handleDetail(row)">详情</el-button>
          <el-button size="small" type="danger" v-if="row.status === 1" @click="handleCancel(row)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <el-dialog v-model="detailDialogVisible" title="预约详情" width="500px">
      <el-descriptions :column="1">
        <el-descriptions-item label="预约ID">{{ selectedReservation.id }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ selectedReservation.userName }}</el-descriptions-item>
        <el-descriptions-item label="自习室">{{ selectedReservation.roomName }}</el-descriptions-item>
        <el-descriptions-item label="座位">{{ selectedReservation.seatNumber }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ selectedReservation.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ selectedReservation.endTime }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusText(selectedReservation.status) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ selectedReservation.createTime }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getStudyRooms } from '@/api/studyRoom'
import { cancelReservation, getAllReservations } from '@/api/reservation'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const rooms = ref([])
const reservations = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchForm = reactive({
  username: '',
  roomId: '',
  status: ''
})

const detailDialogVisible = ref(false)
const selectedReservation = ref({})

const getStatusType = (status) => {
  const types = {
    1: 'warning',
    2: 'success',
    3: 'info',
    4: 'info',
    5: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    1: '已预约',
    2: '已签到',
    3: '已完成',
    4: '已取消',
    5: '违约'
  }
  return texts[status] || '未知'
}

const loadRooms = async () => {
  try {
    const res = await getStudyRooms()
    if (res.data && Array.isArray(res.data)) {
      rooms.value = res.data
        .filter(room => room.roomName)
        .map(room => ({ ...room, id: Number(room.id) }))
    } else {
      rooms.value = []
    }
  } catch (error) {
    console.error('加载自习室列表失败:', error)
    ElMessage.error('加载自习室列表失败')
    rooms.value = []
  }
}

const loadReservations = async () => {
  loading.value = true
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      username: searchForm.username
    }

    if (searchForm.status !== '' && searchForm.status !== null && searchForm.status !== undefined) {
      params.status = Number(searchForm.status)
    }

    if (searchForm.roomId !== '' && searchForm.roomId !== null && searchForm.roomId !== undefined) {
      const roomIdNum = Number(searchForm.roomId)
      if (!isNaN(roomIdNum)) params.roomId = roomIdNum
    }

    const res = await getAllReservations(params, { _silentError: true })

    if (res.data) {
      if (res.data.records) {
        reservations.value = res.data.records.map(item => ({
          id: item.id,
          userId: item.userId,
          userName: item.userName || '用户' + item.userId,
          roomId: item.roomId,
          roomName: item.roomName || '未知自习室',
          seatNumber: item.seatNumber || '未知座位',
          startTime: item.startTime,
          endTime: item.endTime,
          status: item.status,
          createTime: item.reservationTime
        }))
        total.value = res.data.total || 0
      } else if (Array.isArray(res.data)) {
        reservations.value = res.data.map(item => ({
          id: item.id,
          userId: item.userId,
          userName: item.userName || '用户' + item.userId,
          roomId: item.roomId,
          roomName: item.roomName || '未知自习室',
          seatNumber: item.seatNumber || '未知座位',
          startTime: item.startTime,
          endTime: item.endTime,
          status: item.status,
          createTime: item.reservationTime
        }))
        total.value = res.data.length
      } else {
        reservations.value = []
        total.value = 0
      }
    } else {
      reservations.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载预约列表失败:', error)
    reservations.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleSearch = async () => {
  console.log('Before search - searchForm:', searchForm)
  // 调用loadReservations，不传递参数，使用searchForm中的所有筛选条件
  await loadReservations()
}

const resetForm = () => {
  Object.assign(searchForm, {
    username: '',
    roomId: '',
    status: ''
  })
  loadReservations()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadReservations()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  loadReservations()
}

const handleDetail = (row) => {
  selectedReservation.value = row
  detailDialogVisible.value = true
}

const handleCancel = async (row) => {
  await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  
  try {
    await cancelReservation(row.id)
    ElMessage.success('取消成功')
    loadReservations()
  } catch (error) {
    ElMessage.error('取消失败')
  }
}

onMounted(() => {
  loadRooms()
  loadReservations()
})
</script>

<style lang="scss" scoped>
.reservation-management {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h2 {
      margin: 0;
      font-size: 20px;
      color: #333;
    }
  }
  
  .search-bar {
    margin-bottom: 20px;
  }
  
  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>