<template>
  <div class="evaluation">
    <div class="page-header">
      <h2>我的评价</h2>
    </div>

    <div class="evaluation-table page-card">
      <el-table v-loading="loading" :data="evaluations" stripe empty-text="暂无评价记录">
        <el-table-column prop="studyRoom.roomName" label="自习室" min-width="180">
          <template #default="{ row }">
            {{ row.studyRoom?.roomName || '未知自习室' }}
          </template>
        </el-table-column>
        <el-table-column prop="score" label="评分" width="180">
          <template #default="{ row }">
            <el-rate v-model="row.score" disabled show-score />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="createTime" label="评价时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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
          @size-change="loadEvaluations"
          @current-change="loadEvaluations"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyEvaluations, deleteEvaluation } from '@/api/evaluation'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const evaluations = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const loadEvaluations = async () => {
  loading.value = true
  try {
    const res = await getMyEvaluations({
      current: currentPage.value,
      size: pageSize.value
    })
    if (res.data) {
      evaluations.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载评价失败:', error)
    evaluations.value = []
  } finally {
    loading.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该评价吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteEvaluation(row.id)
    ElMessage.success('评价删除成功')
    loadEvaluations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadEvaluations()
})
</script>

<style lang="scss" scoped>
.evaluation {
  .evaluation-table {
    min-height: 400px;
  }
}
</style>
