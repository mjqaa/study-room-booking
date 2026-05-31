<template>
  <div class="credit-history">
    <div class="page-header">
      <h2>信用记录</h2>
    </div>

    <el-row :gutter="16" class="credit-summary">
      <el-col :xs="24" :sm="8">
        <div class="summary-card">
          <div class="summary-value" :class="creditClass">{{ userStore.creditScore }}</div>
          <div class="summary-label">当前信用分</div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="8">
        <div class="summary-card">
          <div class="summary-value positive">{{ totalGain }}</div>
          <div class="summary-label">累计获得</div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="8">
        <div class="summary-card">
          <div class="summary-value negative">{{ totalLoss }}</div>
          <div class="summary-label">累计扣除</div>
        </div>
      </el-col>
    </el-row>

    <div class="page-card">
      <el-table v-loading="loading" :data="creditRecords" stripe empty-text="暂无信用记录">
        <el-table-column prop="scoreChange" label="分数变动" width="120">
          <template #default="{ row }">
            <span :class="row.scoreChange > 0 ? 'text-success' : 'text-danger'">
              {{ row.scoreChange > 0 ? '+' : '' }}{{ row.scoreChange }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="changeReason" label="变动原因" min-width="300" />
        <el-table-column prop="createTime" label="时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          :total="total"
          @size-change="loadCreditRecords"
          @current-change="loadCreditRecords"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getMyCreditList } from '@/api/credit'
import dayjs from 'dayjs'

const userStore = useUserStore()
const creditRecords = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const creditClass = computed(() => {
  const score = userStore.creditScore
  if (score >= 90) return 'text-success'
  if (score >= 70) return 'text-warning'
  if (score >= 60) return 'text-danger'
  return 'text-info'
})

const totalGain = computed(() => {
  return creditRecords.value
    .filter(r => r.scoreChange > 0)
    .reduce((sum, r) => sum + r.scoreChange, 0)
})

const totalLoss = computed(() => {
  return creditRecords.value
    .filter(r => r.scoreChange < 0)
    .reduce((sum, r) => sum + Math.abs(r.scoreChange), 0)
})

const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const loadCreditRecords = async () => {
  loading.value = true
  try {
    const res = await getMyCreditList({
      current: currentPage.value,
      size: pageSize.value
    })
    if (res.data && res.data.records) {
      creditRecords.value = res.data.records
      total.value = res.data.total
    } else if (Array.isArray(res.data)) {
      creditRecords.value = res.data
      total.value = res.data.length
    }
  } catch (error) {
    console.error('加载信用记录失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => loadCreditRecords())
</script>

<style lang="scss" scoped>
.credit-history {
  .credit-summary {
    margin-bottom: 16px;
  }

  .summary-card {
    background: #fff;
    border-radius: 8px;
    padding: 24px;
    text-align: center;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
    margin-bottom: 16px;

    .summary-value {
      font-size: 32px;
      font-weight: 700;
      margin-bottom: 8px;

      &.text-success { color: #67c23a; }
      &.text-warning { color: #e6a23c; }
      &.text-danger { color: #f56c6c; }
      &.text-info { color: #909399; }
      &.positive { color: #67c23a; }
      &.negative { color: #f56c6c; }
    }

    .summary-label {
      font-size: 14px;
      color: #909399;
    }
  }

  .text-success { color: #67c23a; font-weight: 600; }
  .text-danger { color: #f56c6c; font-weight: 600; }
}
</style>
