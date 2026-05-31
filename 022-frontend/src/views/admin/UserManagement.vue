<template>
  <div class="user-management">
    <div class="page-header">
      <h2>用户管理</h2>
    </div>
    
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.keyword" placeholder="用户名" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态">
            <el-option label="全部" value="" />
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <el-table :data="users" stripe v-loading="loading">
      <el-table-column prop="id" label="用户ID" width="80" />
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="realName" label="真实姓名" />
      <el-table-column prop="department" label="院系" />
      <el-table-column prop="grade" label="年级" width="80" />
      <el-table-column prop="phone" label="手机号" width="120" />
      <el-table-column prop="creditScore" label="信用分" width="80" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="handleDetail(row)">详情</el-button>
          <el-button size="small" type="primary" @click="handleAdjustCredit(row)">调整信用分</el-button>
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
    
    <el-dialog v-model="detailDialogVisible" title="用户详情" width="500px">
      <el-descriptions :column="1">
        <el-descriptions-item label="用户ID">{{ selectedUser.id }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ selectedUser.username }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ selectedUser.realName }}</el-descriptions-item>
        <el-descriptions-item label="院系">{{ selectedUser.department }}</el-descriptions-item>
        <el-descriptions-item label="年级">{{ selectedUser.grade }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ selectedUser.phone }}</el-descriptions-item>
        <el-descriptions-item label="信用分">{{ selectedUser.creditScore }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ selectedUser.status === 1 ? '启用' : '禁用' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ selectedUser.createTime }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="creditDialogVisible" title="调整信用分" width="400px">
      <el-form ref="creditForm" :model="creditForm" :rules="creditRules" label-width="100px">
        <el-form-item label="用户" disabled>
          <el-input v-model="creditForm.username" />
        </el-form-item>
        <el-form-item label="当前信用分" disabled>
          <el-input v-model="creditForm.currentCredit" />
        </el-form-item>
        <el-form-item label="调整分数" prop="creditChange">
          <el-input-number v-model="creditForm.creditChange" :min="-100" :max="100" />
        </el-form-item>
        <el-form-item label="调整原因">
          <el-input v-model="creditForm.reason" type="textarea" rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="creditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreditSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserList, updateUserStatus, adjustCreditScore } from '@/api/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const users = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchForm = reactive({
  keyword: '',
  status: ''
})
const detailDialogVisible = ref(false)
const selectedUser = ref({})
const creditDialogVisible = ref(false)
const creditForm = reactive({
  username: '',
  currentCredit: 0,
  creditChange: 0,
  reason: ''
})
const creditRules = {
  creditChange: [{ required: true, message: '请输入调整分数', trigger: 'change' }]
}
const creditFormRef = ref()

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await getUserList({ current: currentPage.value, size: pageSize.value, keyword: searchForm.keyword })
    if (res.data && res.data.records) {
      // 过滤掉管理员账号
      const filteredRecords = res.data.records.filter(user => user.username !== 'admin')
      users.value = filteredRecords
      total.value = filteredRecords.length
    } else if (res.data && Array.isArray(res.data)) {
      // 过滤掉管理员账号
      const filteredUsers = res.data.filter(user => user.username !== 'admin')
      users.value = filteredUsers
      total.value = filteredUsers.length
    } else {
      users.value = []
      total.value = 0
    }
  } catch (error) {
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadUsers()
}

const resetForm = () => {
  Object.assign(searchForm, {
    keyword: '',
    status: ''
  })
  currentPage.value = 1
  loadUsers()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadUsers()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  loadUsers()
}

const handleStatusChange = async (row) => {
  try {
    await updateUserStatus(row.id, row.status)
    ElMessage.success('状态更新成功')
  } catch (error) {
    ElMessage.error('状态更新失败')
    row.status = row.status === 1 ? 0 : 1
  }
}

const handleDetail = (row) => {
  selectedUser.value = row
  detailDialogVisible.value = true
}

const handleAdjustCredit = (row) => {
  Object.assign(creditForm, {
    username: row.username,
    currentCredit: row.creditScore,
    creditChange: 0,
    reason: ''
  })
  creditDialogVisible.value = true
}

const handleCreditSubmit = async () => {
  const valid = await creditFormRef.value.validate()
  if (!valid) return
  
  try {
    const user = users.value.find(u => u.username === creditForm.username)
    if (user) {
      await adjustCreditScore(user.id, {
        creditChange: creditForm.creditChange,
        reason: creditForm.reason
      })
      ElMessage.success('信用分调整成功')
      creditDialogVisible.value = false
      loadUsers()
    }
  } catch (error) {
    ElMessage.error('信用分调整失败')
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style lang="scss" scoped>
.user-management {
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
  
  .search-bar {
    margin-bottom: 20px;
  }
  
  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>