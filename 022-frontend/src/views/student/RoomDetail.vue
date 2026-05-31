<template>
  <div class="room-detail">
    <div class="page-header">
      <el-button icon="ArrowLeft" @click="router.back()">返回</el-button>
      <h2>{{ room?.roomName || '自习室' }}</h2>
      <div class="room-status">
        <span>空闲: {{ availableCount }}</span>
        <span>占用: {{ occupiedCount }}</span>
        <span>维修: {{ maintenanceCount }}</span>
        <span>总计: {{ seats.length }}</span>
      </div>
    </div>
    
    <div class="seat-selection">
      <div class="seat-filters">
        <el-radio-group v-model="filterType" @change="handleFilterChange">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="1">普通座位</el-radio-button>
          <el-radio-button label="2">电源座位</el-radio-button>
          <el-radio-button label="3">静音区</el-radio-button>
        </el-radio-group>
        
        <el-button type="primary" :disabled="!selectedSeat" @click="handleReserve">
          预约座位
        </el-button>
      </div>
      
      <div class="seat-map-container">
        <div class="seat-legend">
          <div class="legend-item">
            <div class="seat-icon available"></div>
            <span>空闲</span>
          </div>
          <div class="legend-item">
            <div class="seat-icon occupied"></div>
            <span>占用</span>
          </div>
          <div class="legend-item">
            <div class="seat-icon selected"></div>
            <span>已选</span>
          </div>
          <div class="legend-item">
            <div class="seat-icon maintenance"></div>
            <span>维修</span>
          </div>
        </div>
        
        <div v-loading="loading" class="seat-map">
          <div class="seats-grid">
            <div
              v-for="seat in filteredSeats"
              :key="seat.id"
              :class="[
                'seat',
                getSeatClass(seat),
                { selected: selectedSeat?.id === seat.id }
              ]"
              @click="selectSeat(seat)"
            >
              <div class="seat-number">{{ seat.seatNumber }}</div>
              <el-icon v-if="seat.seatType === 2"><Connection /></el-icon>
              <el-icon v-if="seat.seatType === 3"><Mute /></el-icon>
            </div>
          </div>
        </div>
      </div>
      
      <div v-if="selectedSeat" class="selected-info">
        <h3>已选座位信息</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="座位编号">
            {{ selectedSeat.seatNumber }}
          </el-descriptions-item>
          <el-descriptions-item label="座位类型">
            {{ getSeatTypeName(selectedSeat.seatType) }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </div>
    
    <!-- 评价部分 -->
    <div class="evaluation-section">
      <div class="section-header">
        <h3>自习室评价</h3>
        <div class="average-score">
          <span class="score">{{ averageScore.toFixed(1) }}</span>
          <div class="stars">
            <el-icon v-for="i in 5" :key="i" :class="{ active: i <= Math.round(averageScore) }">
              <Star />
            </el-icon>
          </div>
          <span class="count">({{ evaluations.length }}条评价)</span>
        </div>
        <el-button type="primary" @click="evaluationDialogVisible = true" :disabled="hasEvaluated">
          {{ hasEvaluated ? '已评价' : '我要评价' }}
        </el-button>
      </div>
      
      <div class="evaluation-list">
        <div v-for="evaluation in evaluations" :key="evaluation.id" class="evaluation-item">
          <div class="evaluation-header">
            <span class="username">{{ evaluation.user?.realName || '用户' }}</span>
            <div class="stars">
              <el-icon v-for="i in 5" :key="i" :class="{ active: i <= evaluation.score }">
                <Star />
              </el-icon>
            </div>
            <span class="time">{{ formatTime(evaluation.createTime) }}</span>
          </div>
          <div class="evaluation-content">{{ evaluation.content }}</div>
        </div>
        <div v-if="evaluations.length === 0" class="empty">
          <el-empty description="暂无评价" />
        </div>
      </div>
    </div>
    
    <!-- 反馈部分 -->
    <div class="feedback-section">
      <div class="section-header">
        <h3>问题反馈</h3>
        <el-button type="primary" @click="feedbackDialogVisible = true">
          我要反馈
        </el-button>
      </div>
      
      <div class="feedback-list">
        <div v-for="feedback in feedbacks" :key="feedback.id" class="feedback-item">
          <div class="feedback-header">
            <span class="type">{{ feedback.type }}</span>
            <span class="status" :class="feedback.status">{{ feedback.status }}</span>
            <span class="time">{{ formatTime(feedback.createTime) }}</span>
          </div>
          <div class="feedback-content">{{ feedback.content }}</div>
          <div v-if="feedback.handleResult" class="feedback-handle">
            <span class="handle-label">处理结果:</span>
            <span class="handle-result">{{ feedback.handleResult }}</span>
          </div>
        </div>
        <div v-if="feedbacks.length === 0" class="empty">
          <el-empty description="暂无反馈" />
        </div>
      </div>
    </div>
    
    <el-dialog v-model="reserveDialogVisible" title="预约座位" width="500px">
      <el-form ref="reserveForm" :model="reserveFormData" :rules="reserveRules" label-width="100px">
        <el-form-item label="座位编号">
          <el-input :value="selectedSeat?.seatNumber" disabled />
        </el-form-item>
        
        <el-form-item label="预约日期" prop="date">
          <el-date-picker
            v-model="reserveFormData.date"
            type="date"
            placeholder="选择日期"
            :disabled-date="disabledDate"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="开始时间" prop="startTime">
          <el-time-select
            v-model="reserveFormData.startTime"
            start="06:00"
            step="00:30"
            end="22:00"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="结束时间" prop="endTime">
          <el-time-select
            v-model="reserveFormData.endTime"
            start="06:00"
            step="00:30"
            end="22:00"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="reserveDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="reserving" @click="confirmReserve">
          确定预约
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 评价对话框 -->
    <el-dialog v-model="evaluationDialogVisible" title="评价自习室" width="500px">
      <el-form ref="evaluationForm" :model="evaluationFormData" :rules="evaluationRules" label-width="80px">
        <el-form-item label="评分" prop="score">
          <el-rate v-model="evaluationFormData.score" :max="5" show-score />
        </el-form-item>
        
        <el-form-item label="评价内容" prop="content">
          <el-input
            v-model="evaluationFormData.content"
            type="textarea"
            placeholder="请输入评价内容"
            rows="4"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="evaluationDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submittingEvaluation" @click="confirmEvaluation">
          提交评价
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 反馈对话框 -->
    <el-dialog v-model="feedbackDialogVisible" title="反馈问题" width="500px">
      <el-form ref="feedbackForm" :model="feedbackFormData" :rules="feedbackRules" label-width="80px">
        <el-form-item label="反馈类型" prop="type">
          <el-select v-model="feedbackFormData.type" placeholder="请选择反馈类型">
            <el-option label="设备损坏" value="设备损坏" />
            <el-option label="环境问题" value="环境问题" />
            <el-option label="服务问题" value="服务问题" />
            <el-option label="其他问题" value="其他问题" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="反馈内容" prop="content">
          <el-input
            v-model="feedbackFormData.content"
            type="textarea"
            placeholder="请输入反馈内容"
            rows="4"
          />
        </el-form-item>
        
        <el-form-item label="图片">
          <el-upload
            class="upload-demo"
            action="#"
            :auto-upload="false"
            :on-change="handleImageChange"
            :file-list="imageList"
          >
            <el-button type="primary">上传图片</el-button>
            <template #tip>
              <div class="el-upload__tip">
                请上传问题相关的图片（可选）
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="feedbackDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submittingFeedback" @click="confirmFeedback">
          提交反馈
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getRoomDetail } from '@/api/studyRoom'
import { getSeats } from '@/api/seat'
import { createReservation } from '@/api/reservation'
import { getEvaluationsByRoomId, getAverageScoreByRoomId, createEvaluation, checkEvaluation } from '@/api/evaluation'
import { getFeedbacksByRoomId, createFeedback } from '@/api/feedback'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { Star } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const roomId = route.params.id
const room = ref(null)
const seats = ref([])
const selectedSeat = ref(null)
const filterType = ref('')
const loading = ref(false)
const reserving = ref(false)
const reserveDialogVisible = ref(false)

// 评价相关
const evaluations = ref([])
const averageScore = ref(0)
const hasEvaluated = ref(false)
const evaluationDialogVisible = ref(false)
const evaluationForm = ref(null)
const submittingEvaluation = ref(false)

const evaluationFormData = ref({
  score: 5,
  content: ''
})

const evaluationRules = {
  score: [{ required: true, message: '请选择评分', trigger: 'change' }],
  content: [{ required: true, message: '请输入评价内容', trigger: 'blur' }]
}

// 反馈相关
const feedbacks = ref([])
const feedbackDialogVisible = ref(false)
const feedbackForm = ref(null)
const submittingFeedback = ref(false)
const imageList = ref([])

const feedbackFormData = ref({
  type: '',
  content: ''
})

const feedbackRules = {
  type: [{ required: true, message: '请选择反馈类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入反馈内容', trigger: 'blur' }]
}

const filteredSeats = computed(() => {
  if (!filterType.value) return seats.value
  return seats.value.filter(seat => seat.seatType == filterType.value)
})

const availableCount = computed(() => seats.value.filter(s => s.seatStatus === 1).length)
const occupiedCount = computed(() => seats.value.filter(s => s.seatStatus === 2).length)
const maintenanceCount = computed(() => seats.value.filter(s => s.seatStatus === 3).length)

const getSeatClass = (seat) => {
  switch (seat.seatStatus) {
    case 1: return 'available'
    case 2: return 'occupied'
    case 3: return 'maintenance'
    default: return ''
  }
}

const getSeatTypeName = (type) => {
  const types = {
    1: '普通座位',
    2: '电源座位',
    3: '静音区'
  }
  return types[type] || '未知'
}

const disabledDate = (date) => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const maxDate = new Date()
  maxDate.setDate(maxDate.getDate() + 2)
  return date < today || date > maxDate
}

const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const loadRoom = async () => {
  try {
    const res = await getRoomDetail(roomId)
    room.value = res.data
  } catch (error) {
    ElMessage.error('加载自习室信息失败')
  }
}

const loadSeats = async () => {
  loading.value = true
  try {
    const res = await getSeats({ roomId })
    seats.value = res.data
  } catch (error) {
    ElMessage.error('加载座位信息失败')
  } finally {
    loading.value = false
  }
}

const loadEvaluations = async () => {
  try {
    // 加载评价列表
    const res1 = await getEvaluationsByRoomId(roomId)
    evaluations.value = res1.data
    
    // 加载平均评分
    const res2 = await getAverageScoreByRoomId(roomId)
    averageScore.value = res2.data || 0
    
    // 检查是否已经评价过
    const res3 = await checkEvaluation(roomId)
    hasEvaluated.value = res3.data
  } catch (error) {
    console.error('加载评价信息失败:', error)
  }
}

const loadFeedbacks = async () => {
  try {
    const res = await getFeedbacksByRoomId(roomId)
    feedbacks.value = res.data
  } catch (error) {
    console.error('加载反馈信息失败:', error)
  }
}

const selectSeat = (seat) => {
  if (seat.seatStatus !== 1) {
    ElMessage.warning('该座位不可预约')
    return
  }
  selectedSeat.value = selectedSeat.value?.id === seat.id ? null : seat
}

const handleFilterChange = () => {
  selectedSeat.value = null
}

const handleReserve = () => {
  if (!selectedSeat.value) {
    ElMessage.warning('请先选择座位')
    return
  }
  
  reserveFormData.value = {
    date: dayjs().add(1, 'day').toDate(),
    startTime: '08:00',
    endTime: '12:00'
  }
  reserveDialogVisible.value = true
}

const confirmReserve = async () => {
  if (!reserveForm.value) {
    ElMessage.error('表单初始化失败，请刷新页面重试')
    return
  }

  try {
    const valid = await reserveForm.value.validate()
    if (!valid) return

    const { date, startTime, endTime } = reserveFormData.value

    if (startTime >= endTime) {
      ElMessage.error('结束时间必须晚于开始时间')
      return
    }

    const startParts = startTime.split(':')
    const endParts = endTime.split(':')
    const startMinutes = parseInt(startParts[0]) * 60 + parseInt(startParts[1])
    const endMinutes = parseInt(endParts[0]) * 60 + parseInt(endParts[1])
    const durationMinutes = endMinutes - startMinutes

    if (durationMinutes > 8 * 60) {
      ElMessage.error('单次预约最长8小时')
      return
    }

    const reserveDateTime = dayjs(`${dayjs(date).format('YYYY-MM-DD')} ${startTime}`)
    const now = dayjs()

    if (reserveDateTime.diff(now, 'hour') < 1) {
      ElMessage.error('请至少提前1小时预约')
      return
    }

    if (reserveDateTime.diff(now, 'day') > 2) {
      ElMessage.error('最多只能提前2天预约')
      return
    }

    reserving.value = true

    try {
      const dateStr = dayjs(date).format('YYYY-MM-DD')
      await createReservation({
        seatId: selectedSeat.value.id,
        startTime: `${dateStr} ${startTime}:00`,
        endTime: `${dateStr} ${endTime}:00`
      })

      ElMessage.success('预约成功')
      reserveDialogVisible.value = false
      router.push('/student/reservations')
    } catch (error) {
      ElMessage.error(error.message || '预约失败')
    } finally {
      reserving.value = false
    }
  } catch (error) {
    ElMessage.error('表单验证失败，请检查输入')
  }
}

const confirmEvaluation = async () => {
  if (!evaluationForm.value) {
    ElMessage.error('表单初始化失败，请刷新页面重试')
    return
  }
  
  try {
    const valid = await evaluationForm.value.validate()
    if (!valid) {
      return
    }
    
    submittingEvaluation.value = true
    
    try {
      await createEvaluation({
        roomId: roomId,
        score: evaluationFormData.value.score,
        content: evaluationFormData.value.content
      })
      
      ElMessage.success('评价成功')
      evaluationDialogVisible.value = false
      await loadEvaluations()
    } catch (error) {
      ElMessage.error(error.message || '评价失败')
    } finally {
      submittingEvaluation.value = false
    }
  } catch (error) {
    ElMessage.error('表单验证失败，请检查输入')
  }
}

const confirmFeedback = async () => {
  if (!feedbackForm.value) {
    ElMessage.error('表单初始化失败，请刷新页面重试')
    return
  }
  
  try {
    const valid = await feedbackForm.value.validate()
    if (!valid) {
      return
    }
    
    submittingFeedback.value = true
    
    try {
      await createFeedback({
        roomId: roomId,
        type: feedbackFormData.value.type,
        content: feedbackFormData.value.content
        // 图片上传功能可以后续添加
      })
      
      ElMessage.success('反馈成功')
      feedbackDialogVisible.value = false
      await loadFeedbacks()
    } catch (error) {
      ElMessage.error(error.message || '反馈失败')
    } finally {
      submittingFeedback.value = false
    }
  } catch (error) {
    ElMessage.error('表单验证失败，请检查输入')
  }
}

const handleImageChange = (file, fileList) => {
  imageList.value = fileList
  // 这里可以添加图片上传的逻辑
}

onMounted(() => {
  loadRoom()
  loadSeats()
  loadEvaluations()
  loadFeedbacks()
})
</script>

<style lang="scss" scoped>
.room-detail {
  .page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 20px;
    background: white;
    padding: 16px 20px;
    border-radius: 8px;
    
    h2 {
      margin: 0;
      font-size: 20px;
      color: #333;
    }
    
    .room-status {
      display: flex;
      gap: 20px;
      color: #666;
      font-size: 14px;
      
      span {
        &:first-child { color: #67c23a; }
        &:nth-child(2) { color: #e6a23c; }
      }
    }
  }
  
  .seat-selection {
    background: white;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 20px;
    
    .seat-filters {
      display: flex;
      justify-content: space-between;
      margin-bottom: 20px;
    }
    
    .seat-map-container {
      .seat-legend {
        display: flex;
        gap: 20px;
        justify-content: center;
        margin-bottom: 20px;
        
        .legend-item {
          display: flex;
          align-items: center;
          gap: 8px;
          
          .seat-icon {
            width: 24px;
            height: 24px;
            border-radius: 4px;
            
            &.available { background: #67c23a; }
            &.occupied { background: #e6a23c; }
            &.selected { background: #409eff; }
            &.maintenance { background: #909399; }
          }
        }
      }
      
      .seat-map {
        min-height: 400px;
        border: 1px solid #e6e6e6;
        border-radius: 8px;
        padding: 20px;
        background: #f9f9f9;
        
        .seats-grid {
          display: grid;
          grid-template-columns: repeat(auto-fill, minmax(60px, 1fr));
          gap: 10px;
          
          .seat {
            width: 60px;
            height: 60px;
            border-radius: 8px;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            cursor: pointer;
            transition: all 0.3s;
            border: 2px solid transparent;
            
            &.available {
              background: #67c23a;
              color: white;
              
              &:hover {
                transform: scale(1.1);
              }
            }
            
            &.occupied {
              background: #e6a23c;
              color: white;
              cursor: not-allowed;
            }
            
            &.maintenance {
              background: #909399;
              color: white;
              cursor: not-allowed;
            }
            
            &.selected {
              background: #409eff;
              border-color: #1976d2;
              transform: scale(1.1);
            }
            
            .seat-number {
              font-size: 12px;
              font-weight: bold;
            }
          }
        }
      }
    }
    
    .selected-info {
      margin-top: 20px;
      padding: 16px;
      background: #f5f7fa;
      border-radius: 8px;
      
      h3 {
        margin: 0 0 16px 0;
        font-size: 16px;
        color: #333;
      }
    }
  }
  
  .evaluation-section {
    background: white;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 20px;
    
    .section-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 20px;
      
      h3 {
        margin: 0;
        font-size: 18px;
        color: #333;
      }
      
      .average-score {
        display: flex;
        align-items: center;
        gap: 10px;
        
        .score {
          font-size: 24px;
          font-weight: bold;
          color: #e6a23c;
        }
        
        .stars {
          display: flex;
          gap: 2px;
          
          .el-icon {
            font-size: 16px;
            color: #e6a23c;
            
            &.active {
              color: #f56c6c;
            }
          }
        }
        
        .count {
          color: #666;
          font-size: 14px;
        }
      }
    }
    
    .evaluation-list {
      .evaluation-item {
        padding: 16px;
        border-bottom: 1px solid #e6e6e6;
        
        &:last-child {
          border-bottom: none;
        }
        
        .evaluation-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          margin-bottom: 8px;
          
          .username {
            font-weight: bold;
            color: #333;
          }
          
          .stars {
            display: flex;
            gap: 2px;
            
            .el-icon {
              font-size: 14px;
              color: #e6a23c;
              
              &.active {
                color: #f56c6c;
              }
            }
          }
          
          .time {
            color: #999;
            font-size: 12px;
          }
        }
        
        .evaluation-content {
          color: #666;
          line-height: 1.5;
        }
      }
      
      .empty {
        padding: 40px 0;
        text-align: center;
      }
    }
  }
  
  .feedback-section {
    background: white;
    padding: 20px;
    border-radius: 8px;
    
    .section-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 20px;
      
      h3 {
        margin: 0;
        font-size: 18px;
        color: #333;
      }
    }
    
    .feedback-list {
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
          
          .type {
            background: #f0f9eb;
            color: #67c23a;
            padding: 2px 8px;
            border-radius: 10px;
            font-size: 12px;
          }
          
          .status {
            padding: 2px 8px;
            border-radius: 10px;
            font-size: 12px;
            
            &.待处理 {
              background: #ecf5ff;
              color: #409eff;
            }
            
            &.处理中 {
              background: #fdf6ec;
              color: #e6a23c;
            }
            
            &.已处理 {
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
          margin-bottom: 8px;
        }
        
        .feedback-handle {
          background: #f5f7fa;
          padding: 12px;
          border-radius: 4px;
          
          .handle-label {
            font-weight: bold;
            color: #333;
            margin-right: 8px;
          }
          
          .handle-result {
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
}
</style>