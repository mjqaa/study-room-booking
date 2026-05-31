<template>
  <div class="study-duration">
    <div class="page-header">
      <h2>学习时长统计</h2>
      <el-select v-model="days" size="small" @change="loadData" style="width: 140px;">
        <el-option label="最近7天" :value="7" />
        <el-option label="最近30天" :value="30" />
        <el-option label="最近90天" :value="90" />
      </el-select>
    </div>

    <el-row :gutter="16" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-blue">
          <div class="stat-header">
            <Timer style="width: 24px; height: 24px;" />
          </div>
          <div class="stat-body">
            <div class="stat-value">{{ formatDuration(statistics.totalDuration || 0) }}</div>
            <div class="stat-label">总学习时长</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-green">
          <div class="stat-header">
            <Check style="width: 24px; height: 24px;" />
          </div>
          <div class="stat-body">
            <div class="stat-value">{{ formatDuration(statistics.todayDuration || 0) }}</div>
            <div class="stat-label">今日学习时长</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-purple">
          <div class="stat-header">
            <DataLine style="width: 24px; height: 24px;" />
          </div>
          <div class="stat-body">
            <div class="stat-value">{{ statistics.totalCount || 0 }}</div>
            <div class="stat-label">总学习次数</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-orange">
          <div class="stat-header">
            <TrendCharts style="width: 24px; height: 24px;" />
          </div>
          <div class="stat-body">
            <div class="stat-value">{{ formatDuration(statistics.averageDuration || 0) }}</div>
            <div class="stat-label">平均每次时长</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <div class="page-card chart-section">
      <h3>学习时长趋势</h3>
      <div ref="chartRef" class="chart-container"></div>
    </div>

    <div class="page-card">
      <h3>学习记录</h3>
      <el-table :data="studyDurationList" stripe>
        <el-table-column prop="startTime" label="开始时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="学习时长" width="140">
          <template #default="{ row }">
            {{ formatDuration(row.duration) }}
          </template>
        </el-table-column>
        <el-table-column prop="date" label="日期" width="140">
          <template #default="{ row }">
            {{ formatDate(row.date) }}
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick, onUnmounted } from 'vue'
import { getUserStudyDuration, getStudyStatistics, getDailyStudyDuration } from '@/api/studyDuration'
import * as echarts from 'echarts'
import { Timer, Check, DataLine, TrendCharts } from '@element-plus/icons-vue'

const chartRef = ref(null)
let chartInstance = null
const statistics = ref({})
const studyDurationList = ref([])
const dailyDuration = ref({})
const days = ref(7)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadData = async () => {
  try {
    const statsRes = await getStudyStatistics()
    if (statsRes.code === 200) {
      statistics.value = statsRes.data
    }

    const dailyRes = await getDailyStudyDuration(days.value)
    if (dailyRes.code === 200) {
      dailyDuration.value = dailyRes.data
      nextTick(() => renderChart())
    }

    await loadStudyDurationList()
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

const loadStudyDurationList = async () => {
  try {
    const res = await getUserStudyDuration({
      current: currentPage.value,
      size: pageSize.value
    })
    if (res.code === 200) {
      studyDurationList.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error('加载学习记录失败:', error)
  }
}

const renderChart = () => {
  if (!chartRef.value) return
  if (chartInstance) chartInstance.dispose()

  chartInstance = echarts.init(chartRef.value)

  const dates = dailyDuration.value.map(item => item.date)
  const durations = dailyDuration.value.map(item => item.duration)

  chartInstance.setOption({
    tooltip: {
      trigger: 'axis',
      formatter: (params) => `${params[0].name}<br/>学习时长: ${formatDuration(params[0].value)}`
    },
    grid: { left: '3%', right: '4%', bottom: '10%', top: '10px', containLabel: true },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: { rotate: 45, fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      name: '分钟',
      axisLabel: { formatter: '{value} 分钟' }
    },
    series: [{
      data: durations,
      type: 'line',
      smooth: true,
      areaStyle: { color: 'rgba(64, 158, 255, 0.15)' },
      itemStyle: { color: '#409eff' },
      lineStyle: { width: 2 }
    }]
  })

  window.addEventListener('resize', () => chartInstance?.resize())
}

const formatDuration = (minutes) => {
  if (!minutes) return '0分钟'
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  if (hours > 0) return `${hours}小时${mins}分钟`
  return `${mins}分钟`
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadStudyDurationList()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  loadStudyDurationList()
}

watch(() => days.value, () => loadData())

onMounted(() => loadData())

onUnmounted(() => {
  chartInstance?.dispose()
})
</script>

<style lang="scss" scoped>
.study-duration {
  .stats-row {
    margin-bottom: 16px;
  }

  .stat-card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
    margin-bottom: 16px;
    transition: transform 0.2s;

    &:hover {
      transform: translateY(-2px);
    }

    .stat-header {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      flex-shrink: 0;
    }

    &.stat-blue .stat-header { background: linear-gradient(135deg, #409eff, #337ecc); }
    &.stat-green .stat-header { background: linear-gradient(135deg, #67c23a, #529b2e); }
    &.stat-purple .stat-header { background: linear-gradient(135deg, #7c3aed, #6d28d9); }
    &.stat-orange .stat-header { background: linear-gradient(135deg, #ea580c, #c2410c); }

    .stat-body {
      .stat-value {
        font-size: 20px;
        font-weight: 700;
        color: #303133;
        margin-bottom: 4px;
      }

      .stat-label {
        font-size: 13px;
        color: #909399;
      }
    }
  }

  .chart-section {
    margin-bottom: 16px;

    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 16px;
    }

    .chart-container {
      height: 320px;
    }
  }

  .page-card {
    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 16px;
      margin-top: 0;
    }
  }
}
</style>
