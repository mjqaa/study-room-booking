<template>
  <div class="study-duration-management">
    <div class="page-header">
      <h2>学习时长管理</h2>
    </div>

    <el-row :gutter="16" class="stats-row">
      <el-col :xs="24" :md="8">
        <div class="stat-card stat-blue">
          <div class="stat-header">
            <Timer style="width: 24px; height: 24px;" />
          </div>
          <div class="stat-body">
            <div class="stat-value">{{ formatDuration(overallStatistics.totalDuration || 0) }}</div>
            <div class="stat-label">总学习时长</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :md="8">
        <div class="stat-card stat-green">
          <div class="stat-header">
            <Check style="width: 24px; height: 24px;" />
          </div>
          <div class="stat-body">
            <div class="stat-value">{{ formatDuration(overallStatistics.todayDuration || 0) }}</div>
            <div class="stat-label">今日学习时长</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :md="8">
        <div class="stat-card stat-purple">
          <div class="stat-header">
            <DataLine style="width: 24px; height: 24px;" />
          </div>
          <div class="stat-body">
            <div class="stat-value">{{ overallStatistics.totalCount || 0 }}</div>
            <div class="stat-label">总学习次数</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <div class="page-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户ID">
          <el-input v-model="searchForm.userId" placeholder="请输入用户ID" clearable />
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            placeholder="开始日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="studyDurationList" stripe>
        <el-table-column prop="userId" label="用户ID" width="120" />
        <el-table-column prop="startTime" label="开始时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.endTime) }}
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
        <el-table-column prop="reservationId" label="预约ID" width="120" />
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
import { ref, onMounted } from 'vue'
import { getAllStudyDuration, getOverallStudyStatistics } from '@/api/studyDuration'
import { Timer, Check, DataLine } from '@element-plus/icons-vue'

const overallStatistics = ref({})
const studyDurationList = ref([])
const searchForm = ref({
  userId: '',
  startDate: null,
  endDate: null
})
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadData = async () => {
  try {
    const statsRes = await getOverallStudyStatistics()
    if (statsRes.code === 200) {
      overallStatistics.value = statsRes.data
    }
    await loadStudyDurationList()
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

const loadStudyDurationList = async () => {
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value
    }
    if (searchForm.value.userId) params.userId = searchForm.value.userId
    if (searchForm.value.startDate) params.startDate = searchForm.value.startDate
    if (searchForm.value.endDate) params.endDate = searchForm.value.endDate

    const res = await getAllStudyDuration(params)
    if (res.code === 200) {
      studyDurationList.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error('加载学习时长记录失败:', error)
  }
}

const resetForm = () => {
  searchForm.value = { userId: '', startDate: null, endDate: null }
  currentPage.value = 1
  loadData()
}

const formatDuration = (minutes) => {
  if (!minutes) return '0分钟'
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  if (hours > 0) return `${hours}小时${mins}分钟`
  return `${mins}分钟`
}

const formatDateTime = (datetime) => {
  if (!datetime) return ''
  return new Date(datetime).toLocaleString('zh-CN')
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

onMounted(() => loadData())
</script>

<style lang="scss" scoped>
.study-duration-management {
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

  .search-form {
    padding-bottom: 8px;
  }
}
</style>
