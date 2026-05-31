<template>
  <div class="feedback-management">
    <div class="page-header">
      <h2>反馈管理</h2>
    </div>
    
    <div class="filter-section">
      <el-form :model="searchForm" inline>
        <el-form-item label="自习室">
          <el-select v-model="searchForm.roomId" placeholder="选择自习室">
            <el-option label="全部" value="" />
            <el-option v-for="room in rooms" :key="room.id" :label="room.roomName" :value="room.id" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态">
            <el-option label="全部" value="" />
            <el-option label="待处理" value="待处理" />
            <el-option label="处理中" value="处理中" />
            <el-option label="已处理" value="已处理" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="类型">
          <el-select v-model="searchForm.type" placeholder="选择类型">
            <el-option label="全部" value="" />
            <el-option label="设备损坏" value="设备损坏" />
            <el-option label="环境问题" value="环境问题" />
            <el-option label="服务问题" value="服务问题" />
            <el-option label="其他问题" value="其他问题" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="table-section">
      <el-table v-loading="loading" :data="feedbacks" style="width: 100%">
        <el-table-column prop="id" label="反馈ID" width="80" />
        <el-table-column prop="user.realName" label="用户" width="120">
          <template #default="scope">
            {{ scope.row.user?.realName || '未知用户' }}
          </template>
        </el-table-column>
        <el-table-column prop="studyRoom.roomName" label="自习室" width="180">
          <template #default="scope">
            {{ scope.row.studyRoom?.roomName || '未知自习室' }}
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="120" />
        <el-table-column prop="content" label="反馈内容" min-width="300" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="反馈时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleFeedback(scope.row)">
              处理
            </el-button>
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
    </div>
    
    <!-- 处理反馈对话框 -->
    <el-dialog v-model="handleDialogVisible" title="处理反馈" width="600px">
      <el-form ref="handleForm" :model="handleFormData" :rules="handleRules" label-width="100px">
        <el-form-item label="反馈类型">
          <el-input :value="currentFeedback?.type" disabled />
        </el-form-item>
        
        <el-form-item label="反馈内容">
          <el-input
            :value="currentFeedback?.content"
            type="textarea"
            rows="4"
            disabled
          />
        </el-form-item>
        
        <el-form-item label="处理状态" prop="status">
          <el-select v-model="handleFormData.status" placeholder="选择处理状态">
            <el-option label="待处理" value="待处理" />
            <el-option label="处理中" value="处理中" />
            <el-option label="已处理" value="已处理" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="处理结果" prop="handleResult">
          <el-input
            v-model="handleFormData.handleResult"
            type="textarea"
            placeholder="请输入处理结果"
            rows="4"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="confirmHandle">
          确认处理
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getFeedbackPage, handleFeedback as handleFeedbackApi } from '@/api/feedback'
import { getStudyRooms } from '@/api/studyRoom'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const submitting = ref(false)
const handleDialogVisible = ref(false)
const currentFeedback = ref(null)

const rooms = ref([])
const feedbacks = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const searchForm = ref({
  roomId: '',
  status: '',
  type: ''
})

const handleFormData = ref({
  status: '',
  handleResult: ''
})

const handleRules = {
  status: [{ required: true, message: '请选择处理状态', trigger: 'change' }],
  handleResult: [{ required: true, message: '请输入处理结果', trigger: 'blur' }]
}

const getStatusType = (status) => {
  switch (status) {
    case '待处理': return 'info'
    case '处理中': return 'warning'
    case '已处理': return 'success'
    default: return 'info'
  }
}

const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const loadRooms = async () => {
  try {
    const res = await getStudyRooms()
    rooms.value = res.data || []
  } catch (error) {
    ElMessage.error('加载自习室列表失败')
  }
}

const loadFeedbacks = async () => {
  loading.value = true
  try {
    const res = await getFeedbackPage({
      current: currentPage.value,
      size: pageSize.value,
      roomId: searchForm.value.roomId || undefined,
      status: searchForm.value.status || undefined,
      type: searchForm.value.type || undefined
    })
    feedbacks.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    ElMessage.error('加载反馈列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadFeedbacks()
}

const handleReset = () => {
  searchForm.value = {
    roomId: '',
    status: '',
    type: ''
  }
  currentPage.value = 1
  loadFeedbacks()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadFeedbacks()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  loadFeedbacks()
}

const handleFeedback = (feedback) => {
  currentFeedback.value = feedback
  handleFormData.value = {
    status: feedback.status || '待处理',
    handleResult: feedback.handleResult || ''
  }
  handleDialogVisible.value = true
}

const confirmHandle = async () => {
  if (!currentFeedback.value) {
    ElMessage.error('反馈信息不存在')
    return
  }
  
  try {
    submitting.value = true
    await handleFeedbackApi(currentFeedback.value.id, {
      status: handleFormData.value.status,
      handleResult: handleFormData.value.handleResult
    })
    ElMessage.success('处理成功')
    handleDialogVisible.value = false
    loadFeedbacks()
  } catch (error) {
    ElMessage.error(error.message || '处理失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadRooms()
  loadFeedbacks()
})
</script>

<style lang="scss" scoped>
.feedback-management {
  .page-header {
    margin-bottom: 20px;
    
    h2 {
      margin: 0;
      font-size: 20px;
      color: #333;
    }
  }
  
  .filter-section {
    background: white;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 20px;
  }
  
  .table-section {
    background: white;
    padding: 20px;
    border-radius: 8px;
    
    .pagination {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>