<template>
  <div class="seat-management">
    <div class="page-header">
      <h2>座位管理</h2>
      <div class="header-actions">
        <el-select v-model="selectedRoomId" placeholder="选择自习室" @change="loadSeats">
          <el-option v-for="room in rooms" :key="room.id" :label="room.roomName" :value="room.id" />
        </el-select>
        <el-button type="primary" @click="handleAdd" :disabled="!selectedRoomId">新增座位</el-button>
      </div>
    </div>
    
    <el-table :data="seats" stripe v-loading="loading">
      <el-table-column prop="seatNumber" label="座位编号" />
      <el-table-column prop="seatStatus" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.seatStatus === 1 ? 'success' : row.seatStatus === 2 ? 'warning' : 'info'">
            {{ row.seatStatus === 1 ? '可用' : row.seatStatus === 2 ? '占用' : '维修' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="400px">
      <el-form ref="seatForm" :model="formData" :rules="rules" label-width="80px">
        <el-form-item label="座位编号" prop="seatNumber">
          <el-input v-model="formData.seatNumber" />
        </el-form-item>
        <el-form-item label="座位类型" prop="seatType">
          <el-select v-model="formData.seatType" placeholder="选择座位类型">
            <el-option label="普通座位" :value="1" />
            <el-option label="带插座" :value="2" />
            <el-option label="VIP座位" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="seatStatus">
          <el-select v-model="formData.seatStatus" placeholder="选择状态">
            <el-option label="可用" :value="1" />
            <el-option label="占用" :value="2" />
            <el-option label="维修" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getStudyRooms } from '@/api/studyRoom'
import { getSeats, createSeat, updateSeat, deleteSeat } from '@/api/seat'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const rooms = ref([])
const seats = ref([])
const selectedRoomId = ref('')
const dialogVisible = ref(false)
const dialogTitle = ref('')
const seatForm = ref()
const formData = reactive({
  seatNumber: '',
  seatType: '1',
  seatStatus: '1'
})

const rules = {
  seatNumber: [{ required: true, message: '请输入座位编号', trigger: 'blur' }],
  seatType: [{ required: true, message: '请选择座位类型', trigger: 'change' }],
  seatStatus: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const loadRooms = async () => {
  try {
    const res = await getStudyRooms()
    if (res && Array.isArray(res.data)) {
      rooms.value = res.data
    } else {
      rooms.value = []
    }
  } catch (error) {
    console.error('加载自习室列表失败:', error)
    ElMessage.error('加载自习室列表失败')
    rooms.value = []
  }
}

const loadSeats = async () => {
    if (!selectedRoomId.value) return

    loading.value = true
    seats.value = []

    try {
      const res = await getSeats({ roomId: selectedRoomId.value })

      let dataArray = []

      if (res && res.data) {
        if (Array.isArray(res.data)) {
          dataArray = res.data
        } else if (res.data.data && Array.isArray(res.data.data)) {
          dataArray = res.data.data
        }

        const seen = new Set()
        seats.value = dataArray
          .map(item => ({
            id: item.id || '',
            seatNumber: item.seatNumber || '',
            seatType: item.seatType || 1,
            seatStatus: item.seatStatus || 1,
            roomId: item.roomId || selectedRoomId.value
          }))
          .filter(seat => {
            if (seen.has(seat.id)) return false
            seen.add(seat.id)
            return true
          })
      } else {
        seats.value = []
      }
    } catch (error) {
      console.error('加载座位列表失败:', error)
      ElMessage.error('加载座位列表失败')
      seats.value = []
    } finally {
      loading.value = false
    }
  }

const handleAdd = () => {
  dialogTitle.value = '新增座位'
  Object.assign(formData, {
    seatNumber: '',
    seatType: '1',
    seatStatus: '1'
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑座位'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!seatForm.value) {
    console.error('seatForm ref is not available')
    return
  }
  
  try {
    await seatForm.value.validate()
    
    const submitData = {
      ...formData,
      seatType: parseInt(formData.seatType),
      seatStatus: parseInt(formData.seatStatus)
    }
    
    if (formData.id) {
      await updateSeat(formData.id, submitData)
      ElMessage.success('更新成功')
    } else {
      await createSeat({ ...submitData, roomId: selectedRoomId.value })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadSeats()
  } catch (error) {
    console.error('Submit error:', error)
    ElMessage.error(error.message || '操作失败')
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该座位吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  
  try {
    await deleteSeat(row.id)
    ElMessage.success('删除成功')
    loadSeats()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  loadRooms()
})
</script>

<style lang="scss" scoped>
.seat-management {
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
    
    .header-actions {
      display: flex;
      gap: 10px;
      align-items: center;
    }
  }
}
</style>