<template>
  <div class="feedback">
    <div class="page-header">
      <h2>自习室反馈</h2>
      <el-button type="primary" @click="showAddDialog = true">添加反馈</el-button>
    </div>
    
    <div class="feedback-list">
      <div v-for="feedback in feedbacks" :key="feedback.id" class="feedback-item">
        <div class="feedback-header">
          <span class="room-name">{{ feedback.studyRoom?.roomName || '未知自习室' }}</span>
          <span class="type">{{ getTypeName(feedback.type) }}</span>
          <span class="status" :class="getStatusClass(feedback.status)">{{ getStatusName(feedback.status) }}</span>
          <span class="time">{{ formatTime(feedback.createTime) }}</span>
        </div>
        <div class="feedback-content">{{ feedback.content }}</div>
        <div v-if="feedback.handleResult" class="handle-result">
          <div class="handle-label">处理结果：</div>
          <div class="handle-content">{{ feedback.handleResult }}</div>
        </div>
      </div>
      <div v-if="feedbacks.length === 0" class="empty">
        <el-empty description="暂无反馈" />
      </div>
    </div>
    
    <!-- 添加反馈对话框 -->
    <el-dialog v-model="showAddDialog" title="添加反馈" width="500px">
      <el-form ref="feedbackFormRef" :model="feedbackForm" :rules="feedbackRules" label-width="100px">
        <el-form-item label="自习室" prop="roomId">
          <el-select v-model="feedbackForm.roomId" placeholder="选择自习室">
            <el-option v-for="room in rooms" :key="room.id" :label="room.roomName" :value="room.id" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="反馈类型" prop="type">
          <el-select v-model="feedbackForm.type" placeholder="选择反馈类型">
            <el-option label="设施故障" value="facility" />
            <el-option label="环境问题" value="environment" />
            <el-option label="服务问题" value="service" />
            <el-option label="其他问题" value="other" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="反馈内容" prop="content">
          <el-input
            v-model="feedbackForm.content"
            type="textarea"
            placeholder="请详细描述问题"
            rows="4"
          />
        </el-form-item>
        
        <el-form-item label="图片（可选）">
          <el-upload
            class="upload-demo"
            action=""
            :auto-upload="false"
            :on-change="handleImageChange"
            :file-list="fileList"
          >
            <el-button type="primary">选择图片</el-button>
            <template #tip>
              <div class="el-upload__tip">
                请上传问题相关的图片，最多上传1张
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveFeedback">提交反馈</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { getFeedbacksByUserId, createFeedback } from '@/api/feedback'
import { getStudyRooms } from '@/api/studyRoom'

const showAddDialog = ref(false)
const feedbackFormRef = ref(null)
const feedbacks = ref([])
const rooms = ref([])
const fileList = ref([])

const feedbackForm = ref({
  roomId: '',
  type: '',
  content: ''
})

const feedbackRules = {
  roomId: [{ required: true, message: '请选择自习室', trigger: 'change' }],
  type: [{ required: true, message: '请选择反馈类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入反馈内容', trigger: 'blur' }]
}

const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const getTypeName = (type) => {
  const typeMap = {
    'facility': '设施故障',
    'environment': '环境问题',
    'service': '服务问题',
    'other': '其他问题'
  }
  return typeMap[type] || type
}

const getStatusName = (status) => {
  const statusMap = {
    'pending': '待处理',
    'processing': '处理中',
    'completed': '已完成'
  }
  return statusMap[status] || status
}

const getStatusClass = (status) => {
  const classMap = {
    'pending': 'status-pending',
    'processing': 'status-processing',
    'completed': 'status-completed'
  }
  return classMap[status] || ''
}

const handleImageChange = (file, fileList) => {
  // 限制只能上传1张图片
  if (fileList.length > 1) {
    fileList.splice(0, fileList.length - 1)
  }
  return fileList
}

const saveFeedback = async () => {
  if (!feedbackFormRef.value) return
  
  try {
    await feedbackFormRef.value.validate()
    
    const feedbackData = {
      ...feedbackForm.value,
      imagePath: fileList.value.length > 0 ? fileList.value[0].name : ''
    }
    
    await createFeedback(feedbackData)
    ElMessage.success('反馈提交成功')
    
    // 重置表单
    showAddDialog.value = false
    feedbackForm.value = {
      roomId: '',
      type: '',
      content: ''
    }
    fileList.value = []
    
    // 重新加载反馈列表
    loadFeedbacks()
  } catch (error) {
    console.error('表单验证失败:', error)
    ElMessage.error('反馈提交失败，请检查表单')
  }
}

const loadFeedbacks = async () => {
  try {
    const response = await getFeedbacksByUserId()
    feedbacks.value = response.data
  } catch (error) {
    console.error('加载反馈列表失败:', error)
    ElMessage.error('加载反馈列表失败')
  }
}

const loadRooms = async () => {
  try {
    const response = await getStudyRooms()
    rooms.value = response.data
  } catch (error) {
    console.error('加载自习室列表失败:', error)
  }
}

onMounted(async () => {
  await loadRooms()
  await loadFeedbacks()
})
</script>

<style lang="scss" scoped>
.feedback {
  .page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 20px;
    
    h2 {
      margin: 0;
      font-size: 20px;
      color: #333;
    }
  }
  
  .feedback-list {
    background: white;
    border-radius: 8px;
    padding: 20px;
    
    .feedback-item {
      padding: 16px;
      border-bottom: 1px solid #e6e6e6;
      
      &:last-child {
        border-bottom: none;
      }
      
      .feedback-header {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 8px;
        flex-wrap: wrap;
        
        .room-name {
          font-weight: bold;
          color: #333;
        }
        
        .type {
          background: #f0f9eb;
          color: #67c23a;
          padding: 2px 8px;
          border-radius: 12px;
          font-size: 12px;
        }
        
        .status {
          padding: 2px 8px;
          border-radius: 12px;
          font-size: 12px;
          
          &.status-pending {
            background: #ecf5ff;
            color: #409eff;
          }
          
          &.status-processing {
            background: #fdf6ec;
            color: #e6a23c;
          }
          
          &.status-completed {
            background: #f0f9eb;
            color: #67c23a;
          }
        }
        
        .time {
          color: #999;
          font-size: 12px;
          margin-left: auto;
        }
      }
      
      .feedback-content {
        color: #666;
        line-height: 1.5;
        margin-bottom: 12px;
      }
      
      .handle-result {
        background: #f5f7fa;
        padding: 12px;
        border-radius: 4px;
        
        .handle-label {
          font-weight: bold;
          color: #333;
          margin-bottom: 4px;
        }
        
        .handle-content {
          color: #666;
          line-height: 1.5;
        }
      }
    }
    
    .empty {
      padding: 40px 0;
      text-align: center;
    }
  }
}
</style>