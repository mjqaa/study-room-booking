<template>
  <div class="dashboard">
    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalRooms }}</div>
              <div class="stat-label">自习室总数</div>
            </div>
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <House style="width: 24px; height: 24px; color: white;" />
            </div>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalSeats }}</div>
              <div class="stat-label">座位总数</div>
            </div>
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
              <Position style="width: 24px; height: 24px; color: white;" />
            </div>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-content">
              <div class="stat-value">{{ stats.todayReservations }}</div>
              <div class="stat-label">今日预约</div>
            </div>
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <Calendar style="width: 24px; height: 24px; color: white;" />
            </div>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalUsers }}</div>
              <div class="stat-label">注册用户</div>
            </div>
            <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">
              <UserFilled style="width: 24px; height: 24px; color: white;" />
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="16">
        <div class="chart-card">
          <div class="card-header">
            <h3>预约趋势</h3>
            <el-radio-group v-model="chartPeriod" size="small" @change="loadChartData">
              <el-radio-button label="week">最近一周</el-radio-button>
              <el-radio-button label="month">最近一月</el-radio-button>
            </el-radio-group>
          </div>
          <div ref="trendChart" class="chart-container"></div>
        </div>
      </el-col>
      
      <el-col :span="8">
        <div class="chart-card">
          <div class="card-header">
            <h3>座位使用率</h3>
          </div>
          <div ref="usageChart" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="table-card">
          <div class="card-header">
            <h3>热门自习室</h3>
          </div>
          <el-table :data="popularRooms" stripe>
            <el-table-column prop="roomName" label="自习室名称" />
            <el-table-column prop="reservationCount" label="预约次数" width="100" />
            <el-table-column prop="usageRate" label="使用率" width="100">
              <template #default="{ row }">
                <el-progress :percentage="row.usageRate" :stroke-width="6" />
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      
      <el-col :span="12">
        <div class="table-card">
          <div class="card-header">
            <h3>最近预约</h3>
          </div>
          <el-table :data="recentReservations" stripe>
            <el-table-column prop="userName" label="用户" width="100" />
            <el-table-column prop="roomName" label="自习室" />
            <el-table-column prop="seatNumber" label="座位" width="80" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { getTodayStatistics, getTrendData, getPopularSeats } from '@/api/statistics'
import { getAllReservations, getMyReservations } from '@/api/reservation'
import { getUserList } from '@/api/user'
import { getStudyRooms } from '@/api/studyRoom'
import { getSeats } from '@/api/seat'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'

const stats = reactive({
  totalRooms: 0,
  totalSeats: 0,
  todayReservations: 0,
  totalUsers: 0
})

const chartPeriod = ref('week')
const popularRooms = ref([])
const recentReservations = ref([])
const trendChart = ref()
const usageChart = ref()
let trendChartInstance = null
let usageChartInstance = null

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

const seatStatusCount = reactive({
  available: 0,
  occupied: 0,
  reserved: 0,
  maintenance: 0
})

const loadStatistics = async () => {
  try {
    // 加载自习室数据
    let roomsRes
    try {
      roomsRes = await getStudyRooms()
      if (roomsRes.data && Array.isArray(roomsRes.data)) {
        stats.totalRooms = roomsRes.data.length
      } else {
        stats.totalRooms = 0
      }
    } catch (error) {
      console.error('Failed to load study rooms:', error)
      stats.totalRooms = 0
    }
    
    // 加载用户数据
    try {
      const usersRes = await getUserList({ current: 1, size: 1 })
      if (usersRes.data && usersRes.data.total) {
        stats.totalUsers = usersRes.data.total
      } else if (usersRes.data && Array.isArray(usersRes.data)) {
        stats.totalUsers = usersRes.data.length
      } else {
        stats.totalUsers = 0
      }
    } catch (error) {
      console.error('Failed to load users:', error)
      stats.totalUsers = 0
    }
    
    // 加载今日统计数据
    try {
      const todayRes = await getTodayStatistics()
      if (todayRes.data && todayRes.data.today && todayRes.data.today.totalReservations) {
        stats.todayReservations = todayRes.data.today.totalReservations
      } else {
        stats.todayReservations = 0
      }
    } catch (error) {
      console.error('Failed to load today statistics:', error)
      stats.todayReservations = 0
    }
    
    // 计算座位总数和状态
    let seatCount = 0
    let availableCount = 0
    let occupiedCount = 0
    let maintenanceCount = 0
    
    if (roomsRes && roomsRes.data && Array.isArray(roomsRes.data)) {
      for (const room of roomsRes.data) {
        try {
          const seatsRes = await getSeats({ roomId: room.id })
          if (seatsRes.data && Array.isArray(seatsRes.data)) {
            seatCount += seatsRes.data.length
            
            // 统计座位状态
            for (const seat of seatsRes.data) {
              switch (seat.seatStatus) {
                case 1:
                  availableCount++
                  break
                case 2:
                  occupiedCount++
                  break
                case 3:
                  maintenanceCount++
                  break
              }
            }
          }
        } catch (error) {
          console.error('Failed to load seats for room:', error)
        }
      }
    }
    
    stats.totalSeats = seatCount
    seatStatusCount.available = availableCount
    seatStatusCount.occupied = occupiedCount
    seatStatusCount.maintenance = maintenanceCount
    seatStatusCount.reserved = seatCount - availableCount - occupiedCount - maintenanceCount
    
    // 更新座位使用率图表
    updateUsageChart()
    
    // 加载热门自习室
    if (roomsRes && roomsRes.data && Array.isArray(roomsRes.data)) {
      // 基于实际座位数量和状态计算使用率
      const roomPromises = roomsRes.data.slice(0, 5).map(async room => {
        try {
          const seatsRes = await getSeats({ roomId: room.id });
          const seats = seatsRes.data || [];
          const totalSeats = seats.length;
          const occupiedSeats = seats.filter(s => s.seatStatus === 2).length;
          const usageRate = totalSeats > 0 ? Math.round((occupiedSeats / totalSeats) * 100) : 0;
          return {
            ...room,
            reservationCount: usageRate * 2, // 基于使用率估算预约次数
            usageRate
          };
        } catch (error) {
          return {
            ...room,
            reservationCount: 0,
            usageRate: 0
          };
        }
      });
      
      // 等待所有房间的使用率计算完成
      popularRooms.value = await Promise.all(roomPromises);
      // 按使用率排序
      popularRooms.value.sort((a, b) => b.usageRate - a.usageRate);
    } else {
      popularRooms.value = [];
    }
    
    // 加载最近预约（尝试获取真实数据）
    try {
      // 尝试获取当前用户的预约记录
      const reservationsRes = await getMyReservations({ current: 1, size: 5 }, { _silentError: true });
      if (reservationsRes.data && reservationsRes.data.records) {
        recentReservations.value = reservationsRes.data.records.map(reservation => ({
          id: reservation.id,
          userName: '用户' + reservation.userId,
          roomName: reservation.roomName || '未知自习室',
          seatNumber: reservation.seatNumber || '未知座位',
          status: reservation.status
        }));
      } else {
        recentReservations.value = [];
      }
    } catch (error) {
      console.error('Failed to load reservations:', error);
      recentReservations.value = [];
    }
  } catch (error) {
    console.error('Failed to load statistics:', error)
    // 重置统计数据，避免界面显示异常
    stats.totalRooms = 0
    stats.totalSeats = 0
    stats.todayReservations = 0
    stats.totalUsers = 0
    seatStatusCount.available = 0
    seatStatusCount.occupied = 0
    seatStatusCount.reserved = 0
    seatStatusCount.maintenance = 0
    popularRooms.value = []
    recentReservations.value = []
  }
}

const initCharts = () => {
  // 初始化趋势图
  trendChartInstance = echarts.init(trendChart.value)
  // 初始时使用空数据，后续通过loadChartData加载实际数据
  const trendOption = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: []
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '预约数',
        type: 'line',
        smooth: true,
        data: [],
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
          ])
        }
      }
    ]
  }
  trendChartInstance.setOption(trendOption)
  
  // 初始化使用率图
  usageChartInstance = echarts.init(usageChart.value)
  updateUsageChart()
  
  // 加载初始图表数据
  loadChartData()
}

const updateUsageChart = () => {
  if (!usageChartInstance) return
  
  const usageOption = {
    tooltip: {
      trigger: 'item'
    },
    series: [
      {
        name: '座位状态',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 20,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: seatStatusCount.available, name: '空闲', itemStyle: { color: '#67c23a' } },
          { value: seatStatusCount.occupied, name: '占用', itemStyle: { color: '#e6a23c' } },
          { value: seatStatusCount.reserved, name: '预约', itemStyle: { color: '#409eff' } },
          { value: seatStatusCount.maintenance, name: '维修', itemStyle: { color: '#909399' } }
        ]
      }
    ]
  }
  usageChartInstance.setOption(usageOption)
}

const loadChartData = async () => {
  try {
    // 计算日期范围
    const today = new Date();
    let startDate;
    let labels;
    
    if (chartPeriod.value === 'week') {
      // 最近7天
      startDate = new Date(today);
      startDate.setDate(today.getDate() - 6);
      labels = ['周一', '周二', '周三', '周四', '周五', '周六', '周日'];
    } else {
      // 最近30天
      startDate = new Date(today);
      startDate.setDate(today.getDate() - 29);
      labels = [];
      for (let i = 0; i < 30; i++) {
        const date = new Date(startDate);
        date.setDate(startDate.getDate() + i);
        labels.push(`${date.getMonth() + 1}/${date.getDate()}`);
      }
    }
    
    // 格式化为YYYY-MM-DD
    const formatDate = (date) => {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    };
    
    const startDateStr = formatDate(startDate);
    const endDateStr = formatDate(today);
    
    // 调用API获取趋势数据
    const res = await getTrendData({ startDate: startDateStr, endDate: endDateStr });
    
    if (res.data && Array.isArray(res.data)) {
      // 处理数据，按日期汇总所有房间的预约数
      const dataMap = new Map();
      res.data.forEach(item => {
        const dateStr = item.statDate || item.statisticsDate;
        const count = item.totalReservations || item.reservationCount || 0;
        // 累加该日期所有房间的预约数
        dataMap.set(dateStr, (dataMap.get(dateStr) || 0) + count);
      });
      
      // 生成完整的数据数组
      const data = [];
      if (chartPeriod.value === 'week') {
        // 对于周视图，使用固定的7天标签
        const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
        for (let i = 0; i < 7; i++) {
          const date = new Date(today);
          date.setDate(today.getDate() - (6 - i));
          const dateStr = formatDate(date);
          data.push(dataMap.get(dateStr) || 0);
        }
      } else {
        // 对于月视图，使用实际日期
        for (let i = 0; i < 30; i++) {
          const date = new Date(startDate);
          date.setDate(startDate.getDate() + i);
          const dateStr = formatDate(date);
          data.push(dataMap.get(dateStr) || 0);
        }
      }
      
      // 更新图表
      if (trendChartInstance) {
        trendChartInstance.setOption({
          xAxis: {
            data: chartPeriod.value === 'week' ? ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] : labels
          },
          series: [
            {
              data: data
            }
          ]
        });
      }
    } else {
      // 如果没有数据，显示空数据
      if (trendChartInstance) {
        trendChartInstance.setOption({
          xAxis: {
            data: chartPeriod.value === 'week' ? ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] : labels
          },
          series: [
            {
              data: chartPeriod.value === 'week' ? [0, 0, 0, 0, 0, 0, 0] : Array(30).fill(0)
            }
          ]
        });
      }
    }
  } catch (error) {
    console.error('Failed to load chart data:', error);
    // 加载失败时显示默认数据
    if (trendChartInstance) {
      trendChartInstance.setOption({
        xAxis: {
          data: chartPeriod.value === 'week' ? ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] : Array(30).fill('')
        },
        series: [
          {
            data: chartPeriod.value === 'week' ? [0, 0, 0, 0, 0, 0, 0] : Array(30).fill(0)
          }
        ]
      });
    }
  }
}

const handleResize = () => {
  trendChartInstance?.resize()
  usageChartInstance?.resize()
}

onMounted(async () => {
  loadStatistics()
  await nextTick()
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChartInstance?.dispose()
  usageChartInstance?.dispose()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stats-cards {
    margin-bottom: 20px;
    
    .stat-card {
      background: white;
      border-radius: 8px;
      padding: 20px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .stat-content {
        .stat-value {
          font-size: 28px;
          font-weight: bold;
          color: #333;
          margin-bottom: 8px;
        }
        
        .stat-label {
          font-size: 14px;
          color: #999;
        }
      }
      
      .stat-icon {
        width: 56px;
        height: 56px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
      }
    }
  }
  
  .chart-card, .table-card {
    background: white;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
      
      h3 {
        margin: 0;
        font-size: 16px;
        color: #333;
      }
    }
    
    .chart-container {
      height: 300px;
    }
  }
}
</style>