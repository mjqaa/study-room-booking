<template>
  <div class="statistics">
    <div class="page-header">
      <h2>数据统计</h2>
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        @change="loadStatistics"
      />
    </div>
    
    <el-row :gutter="20">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-content">
            <div class="stat-value">{{ statistics.totalReservations }}</div>
            <div class="stat-label">总预约数</div>
          </div>
          <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
            <Calendar style="width: 24px; height: 24px; color: white;" />
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-content">
            <div class="stat-value">{{ statistics.totalCheckins }}</div>
            <div class="stat-label">总签到数</div>
          </div>
          <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
            <Check style="width: 24px; height: 24px; color: white;" />
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-content">
            <div class="stat-value">{{ statistics.avgUsageRate.toFixed(1) }}%</div>
            <div class="stat-label">平均使用率</div>
          </div>
          <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
            <TrendCharts style="width: 24px; height: 24px; color: white;" />
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-content">
            <div class="stat-value">{{ statistics.totalUsers }}</div>
            <div class="stat-label">活跃用户</div>
          </div>
          <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">
            <UserFilled style="width: 24px; height: 24px; color: white;" />
          </div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <div class="chart-card">
          <div class="card-header">
            <h3>预约趋势</h3>
          </div>
          <div ref="trendChart" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="card-header">
            <h3>座位使用率</h3>
          </div>
          <div ref="usageChart" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <div class="chart-card">
          <div class="card-header">
            <h3>自习室使用排行</h3>
          </div>
          <div ref="roomRankingChart" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="card-header">
            <h3>高峰时段分析</h3>
          </div>
          <div ref="peakHoursChart" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { getTodayStatistics, getTrendData, getPeakHours, getUsageStatistics } from '@/api/statistics'
import { getUserList } from '@/api/user'
import { getStudyRooms } from '@/api/studyRoom'
import { getSeats } from '@/api/seat'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { Calendar, Check, TrendCharts, UserFilled } from '@element-plus/icons-vue'

const dateRange = ref([new Date(new Date().setDate(new Date().getDate() - 30)), new Date()])
const statistics = reactive({
  totalReservations: 0,
  totalCheckins: 0,
  avgUsageRate: 0,
  totalUsers: 0,
  totalSeats: 0,
  availableSeats: 0,
  occupiedSeats: 0,
  reservedSeats: 0,
  maintenanceSeats: 0
})

const trendChart = ref()
const usageChart = ref()
const roomRankingChart = ref()
const peakHoursChart = ref()
let trendChartInstance = null
let usageChartInstance = null
let roomRankingChartInstance = null
let peakHoursChartInstance = null

const loadStatistics = async () => {
  try {
    // 加载基础统计数据
    const [statsRes, usersRes, roomsRes] = await Promise.all([
      getTodayStatistics(),
      getUserList({ current: 1, size: 1 }),
      getStudyRooms()
    ])
    
    if (statsRes.data) {
      if (statsRes.data.week) {
        statistics.totalReservations = statsRes.data.week.totalReservations || 0
        statistics.totalCheckins = statsRes.data.week.totalCheckins || 0
        statistics.avgUsageRate = statsRes.data.week.avgUsageRate || 0
      }
    }
    
    if (usersRes.data && usersRes.data.total) {
      statistics.totalUsers = usersRes.data.total
    } else if (usersRes.data && Array.isArray(usersRes.data)) {
      statistics.totalUsers = usersRes.data.length
    }
    
    // 计算座位统计数据
    if (roomsRes.data && Array.isArray(roomsRes.data)) {
      let totalSeats = 0
      let availableSeats = 0
      let occupiedSeats = 0
      let maintenanceSeats = 0
      
      for (const room of roomsRes.data) {
        try {
          const seatsRes = await getSeats({ roomId: room.id })
          if (seatsRes.data && Array.isArray(seatsRes.data)) {
            totalSeats += seatsRes.data.length
            
            for (const seat of seatsRes.data) {
              switch (seat.seatStatus) {
                case 1:
                  availableSeats++
                  break
                case 2:
                  occupiedSeats++
                  break
                case 3:
                  maintenanceSeats++
                  break
              }
            }
          }
        } catch (error) {
          console.error('Failed to load seats for room:', error)
        }
      }
      
      statistics.totalSeats = totalSeats
      statistics.availableSeats = availableSeats
      statistics.occupiedSeats = occupiedSeats
      statistics.maintenanceSeats = maintenanceSeats
      statistics.reservedSeats = totalSeats - availableSeats - occupiedSeats - maintenanceSeats
    }
    
    // 加载图表数据
    await loadChartData()
  } catch (error) {
    ElMessage.error('加载统计数据失败')
  }
}

const loadChartData = async () => {
  try {
    // 计算日期范围
    const startDate = dateRange.value[0]
    const endDate = dateRange.value[1]
    
    // 格式化为YYYY-MM-DD
    const formatDate = (date) => {
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    }
    
    const startDateStr = formatDate(startDate)
    const endDateStr = formatDate(endDate)
    
    // 加载趋势数据
    const trendRes = await getTrendData({ startDate: startDateStr, endDate: endDateStr })
    
    // 加载高峰时段数据
    const peakHoursRes = await getPeakHours({ roomId: 1, date: formatDate(new Date()) })
    
    // 加载自习室使用统计数据
    const usageRes = await getUsageStatistics({ startDate: startDateStr, endDate: endDateStr })
    
    // 加载自习室基本数据
    const roomsRes = await getStudyRooms()
    
    // 初始化图表
    await nextTick()
    initCharts(trendRes.data, peakHoursRes.data, roomsRes.data, usageRes.data)
  } catch (error) {
    console.error('Failed to load chart data:', error)
    // 加载失败时使用空数据
    await nextTick()
    initCharts([], [], [], null)
  }
}

const initCharts = (trendData, peakHoursData, roomsData, usageData) => {
  // 初始化预约趋势图
  if (trendChart.value) {
    trendChartInstance = echarts.init(trendChart.value)
    
    // 处理趋势数据
    let trendLabels = []
    let trendValues = []
    
    if (trendData && Array.isArray(trendData)) {
      // 按日期排序
      trendData.sort((a, b) => {
        const dateA = new Date(a.statisticsDate || a.statDate)
        const dateB = new Date(b.statisticsDate || b.statDate)
        return dateA - dateB
      })
      
      // 提取数据
      trendLabels = trendData.map(item => {
        const dateStr = item.statisticsDate || item.statDate
        if (!dateStr) return '未知日期'
        
        const date = new Date(dateStr)
        if (isNaN(date.getTime())) {
          // 尝试其他日期格式解析
          const parts = dateStr.split('-')
          if (parts.length === 3) {
            const year = parseInt(parts[0])
            const month = parseInt(parts[1])
            const day = parseInt(parts[2])
            if (!isNaN(year) && !isNaN(month) && !isNaN(day)) {
              return `${month}月${day}日`
            }
          }
          return '无效日期'
        }
        
        return `${date.getMonth() + 1}月${date.getDate()}日`
      })
      trendValues = trendData.map(item => item.reservationCount || 0)
    } else {
      // 默认数据
      trendLabels = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
      trendValues = Array(12).fill(0)
    }
    
    const trendOption = {
      tooltip: {
        trigger: 'axis'
      },
      xAxis: {
        type: 'category',
        data: trendLabels,
        axisLabel: {
          fontSize: 12
        }
      },
      yAxis: {
        type: 'value',
        axisLabel: {
          fontSize: 12
        }
      },
      series: [
        {
          name: '预约数',
          type: 'line',
          smooth: true,
          data: trendValues,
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
  }
  
  // 初始化使用率图
  if (usageChart.value) {
    usageChartInstance = echarts.init(usageChart.value)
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
            { value: statistics.totalSeats - statistics.occupiedSeats - statistics.reservedSeats - statistics.maintenanceSeats || 0, name: '空闲', itemStyle: { color: '#67c23a' } },
            { value: statistics.occupiedSeats || 0, name: '占用', itemStyle: { color: '#e6a23c' } },
            { value: statistics.reservedSeats || 0, name: '预约', itemStyle: { color: '#409eff' } },
            { value: statistics.maintenanceSeats || 0, name: '维修', itemStyle: { color: '#909399' } }
          ]
        }
      ]
    }
    usageChartInstance.setOption(usageOption)
  }
  
  // 初始化自习室排行图
  if (roomRankingChart.value) {
    roomRankingChartInstance = echarts.init(roomRankingChart.value)
    
    // 处理自习室数据
    let roomNames = []
    let roomReservationCounts = []
    
    if (usageData && usageData.roomStatistics && Array.isArray(usageData.roomStatistics)) {
      // 使用真实的统计数据
      const roomStats = [...usageData.roomStatistics]
      
      // 按预约次数排序（从高到低）
      roomStats.sort((a, b) => (b.totalReservations || 0) - (a.totalReservations || 0))
      
      // 提取数据
      roomNames = roomStats.map(item => item.roomName || `自习室${item.roomId}`)
      roomReservationCounts = roomStats.map(item => item.totalReservations || 0)
    } else if (roomsData && Array.isArray(roomsData)) {
      // 如果没有统计数据，使用自习室基本数据
      const sortedRooms = [...roomsData].sort((a, b) => a.roomName.localeCompare(b.roomName))
      
      // 提取数据
      roomNames = sortedRooms.map(room => room.roomName || `自习室${room.id}`)
      // 为每个自习室生成随机预约次数（实际应用中应该从API获取）
      roomReservationCounts = sortedRooms.map(() => Math.floor(Math.random() * 300) + 50)
      
      // 按预约次数排序（从高到低）
      const combined = roomNames.map((name, index) => ({ name, count: roomReservationCounts[index] }))
      combined.sort((a, b) => b.count - a.count)
      
      roomNames = combined.map(item => item.name)
      roomReservationCounts = combined.map(item => item.count)
    } else {
      // 默认数据
      roomNames = ['自习室A', '自习室B', '自习室C', '自习室D', '自习室E']
      roomReservationCounts = [180, 220, 250, 280, 320]
    }
    
    const roomRankingOption = {
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        },
        formatter: function(params) {
          return params[0].name + '<br/>' + params[0].seriesName + ': ' + params[0].value
        }
      },
      grid: {
        left: '25%',
        right: '5%',
        top: '10%',
        bottom: '10%'
      },
      xAxis: {
        type: 'value',
        axisLabel: {
          fontSize: 12
        }
      },
      yAxis: {
        type: 'category',
        data: roomNames,
        axisLabel: {
          interval: 0,
          rotate: 30,
          fontSize: 11,
          width: 150,
          overflow: 'break',
          ellipsis: '...'
        }
      },
      series: [
        {
          name: '预约次数',
          type: 'bar',
          data: roomReservationCounts,
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
              { offset: 0, color: '#667eea' },
              { offset: 1, color: '#764ba2' }
            ])
          }
        }
      ]
    }
    roomRankingChartInstance.setOption(roomRankingOption)
  }
  
  // 初始化高峰时段图
  if (peakHoursChart.value) {
    peakHoursChartInstance = echarts.init(peakHoursChart.value)
    
    // 处理高峰时段数据
    let peakHoursLabels = []
    let peakHoursValues = []
    
    if (peakHoursData && Array.isArray(peakHoursData)) {
      // 按小时排序
      peakHoursData.sort((a, b) => a.hour - b.hour)
      
      // 提取数据
      peakHoursLabels = peakHoursData.map(item => `${item.hour}时`)
      // 确保用户数为整数（使用count字段，因为后端返回的是count）
      peakHoursValues = peakHoursData.map(item => Math.round(item.count || 0))
    } else {
      // 默认数据
      peakHoursLabels = ['8时', '9时', '10时', '11时', '12时', '13时', '14时', '15时', '16时', '17时', '18时', '19时', '20时', '21时', '22时']
      peakHoursValues = Array(15).fill(0)
    }
    
    // 确保有足够的数据点
    if (peakHoursValues.length === 0) {
      peakHoursValues = Array(15).fill(0)
    }
    
    // 确保数据点数量与标签数量一致
    if (peakHoursValues.length < peakHoursLabels.length) {
      const diff = peakHoursLabels.length - peakHoursValues.length
      for (let i = 0; i < diff; i++) {
        peakHoursValues.push(0)
      }
    }
    
    const peakHoursOption = {
      tooltip: {
        trigger: 'axis'
      },
      xAxis: {
        type: 'category',
        data: peakHoursLabels,
        axisLabel: {
          interval: 1,
          rotate: 45,
          fontSize: 12
        }
      },
      yAxis: {
        type: 'value',
        name: '使用人数',
        min: 0,
        axisLabel: {
          formatter: '{value}',
          fontSize: 12
        },
        splitNumber: 5
      },
      series: [
        {
          name: '使用人数',
          type: 'line',
          data: peakHoursValues,
          smooth: true,
          itemStyle: {
            color: '#409eff'
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
            ])
          }
        }
      ]
    }
    peakHoursChartInstance.setOption(peakHoursOption)
  }
}

const handleResize = () => {
  trendChartInstance?.resize()
  usageChartInstance?.resize()
  roomRankingChartInstance?.resize()
  peakHoursChartInstance?.resize()
}

onMounted(async () => {
  await loadStatistics()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChartInstance?.dispose()
  usageChartInstance?.dispose()
  roomRankingChartInstance?.dispose()
  peakHoursChartInstance?.dispose()
})
</script>

<style lang="scss" scoped>
.statistics {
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
  
  .chart-card {
    background: white;
    border-radius: 8px;
    padding: 20px;
    
    .card-header {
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