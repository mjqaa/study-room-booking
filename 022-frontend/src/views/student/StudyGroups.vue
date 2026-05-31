<template>
  <div class="study-groups">
    <div class="page-header">
      <h2>学习小组</h2>
      <el-button type="primary" @click="openCreateGroupDialog">创建小组</el-button>
    </div>

    <div class="page-card section">
      <h3>我的小组</h3>
      <div v-if="myGroups.length === 0" class="empty-state">
        <el-empty description="还没有加入任何学习小组" />
      </div>
      <el-row :gutter="20" v-else>
        <el-col :span="8" v-for="group in myGroups" :key="group.id" class="group-card">
          <el-card shadow="hover">
            <template #header>
              <div class="group-header">
                <span>{{ group.groupName }}</span>
                <el-dropdown>
                  <el-button size="small" type="text">
                    <el-icon><Setting /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item @click="leaveGroup(group.id)">退出小组</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </template>
            <div class="group-info">
              <p>{{ group.description || '暂无描述' }}</p>
              <p class="group-members">{{ group.memberCount || 0 }} 名成员</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div class="page-card section">
      <h3>推荐小组</h3>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索小组"
        prefix-icon="Search"
        style="margin-bottom: 20px; max-width: 400px;"
        @keyup.enter="loadGroups"
      />
      <div v-if="groups.length === 0" class="empty-state">
        <el-empty description="暂无推荐小组" />
      </div>
      <el-row :gutter="20" v-else>
        <el-col :span="8" v-for="group in groups" :key="group.id" class="group-card">
          <el-card shadow="hover">
            <template #header>
              <div class="group-header">
                <span>{{ group.groupName }}</span>
              </div>
            </template>
            <div class="group-info">
              <p>{{ group.description || '暂无描述' }}</p>
              <p class="group-members">{{ group.memberCount || 0 }} 名成员</p>
              <el-button type="primary" size="small" @click="joinGroup(group.id)" style="margin-top: 10px">加入小组</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <div class="pagination-wrapper">
        <el-pagination
          v-if="total > 0"
          :current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <!-- 创建小组对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="创建学习小组"
      width="500px"
    >
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item label="小组名称" prop="groupName">
          <el-input v-model="form.groupName" placeholder="请输入小组名称" />
        </el-form-item>
        <el-form-item label="小组描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            placeholder="请输入小组描述"
            :rows="3"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="createGroup">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Setting } from '@element-plus/icons-vue'
import * as groupApi from '@/api/group'

// 数据
const myGroups = ref([])
const groups = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')

// 对话框
const dialogVisible = ref(false)
const form = reactive({
  groupName: '',
  description: ''
})
const rules = reactive({
  groupName: [
    { required: true, message: '请输入小组名称', trigger: 'blur' },
    { min: 2, max: 20, message: '小组名称长度在 2 到 20 之间', trigger: 'blur' }
  ],
  description: [
    { max: 200, message: '小组描述长度不能超过 200', trigger: 'blur' }
  ]
})
const formRef = ref(null)

// 加载我的小组
const loadMyGroups = async () => {
  try {
    const response = await groupApi.getMyGroups()
    if (response.code === 200) {
      myGroups.value = response.data
      // 为每个小组获取成员数
      for (const group of myGroups.value) {
        const membersResponse = await groupApi.getGroupMembers(group.id)
        if (membersResponse.code === 200) {
          group.memberCount = membersResponse.data.length
        }
      }
    }
  } catch (error) {
    ElMessage.error('获取我的小组失败')
  }
}

// 加载小组列表
const loadGroups = async () => {
  try {
    const response = await groupApi.getGroupList({
      current: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value
    })
    if (response.code === 200) {
      groups.value = response.data.records
      total.value = response.data.total
      // 为每个小组获取成员数
      for (const group of groups.value) {
        const membersResponse = await groupApi.getGroupMembers(group.id)
        if (membersResponse.code === 200) {
          group.memberCount = membersResponse.data.length
        }
      }
    }
  } catch (error) {
    ElMessage.error('获取小组列表失败')
  }
}

// 创建小组
const createGroup = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const response = await groupApi.createGroup(form)
        if (response.code === 200) {
          ElMessage.success('创建小组成功')
          dialogVisible.value = false
          form.groupName = ''
          form.description = ''
          loadMyGroups()
          loadGroups()
        } else {
          ElMessage.error(response.msg)
        }
      } catch (error) {
        ElMessage.error('创建小组失败')
      }
    }
  })
}

// 加入小组
const joinGroup = async (groupId) => {
  try {
    const response = await groupApi.joinGroup(groupId)
    if (response.code === 200) {
      ElMessage.success('加入小组成功')
      loadMyGroups()
      loadGroups()
    } else {
      ElMessage.error(response.msg)
    }
  } catch (error) {
    ElMessage.error('加入小组失败')
  }
}

// 退出小组
const leaveGroup = async (groupId) => {
  try {
    const response = await groupApi.leaveGroup(groupId)
    if (response.code === 200) {
      ElMessage.success('退出小组成功')
      loadMyGroups()
      loadGroups()
    } else {
      ElMessage.error(response.msg)
    }
  } catch (error) {
    ElMessage.error('退出小组失败')
  }
}

// 打开创建小组对话框
const openCreateGroupDialog = () => {
  dialogVisible.value = true
}

// 分页处理
const handlePageChange = (page) => {
  currentPage.value = page
  loadGroups()
}

// 初始化
onMounted(() => {
  loadMyGroups()
  loadGroups()
})
</script>

<style lang="scss" scoped>
.study-groups {
  .section {
    margin-bottom: 20px;

    h3 {
      margin: 0 0 20px;
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }
  }

  .group-card {
    margin-bottom: 20px;
  }

  .group-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;
  }

  .group-info {
    p {
      margin: 0 0 8px;
      color: #606266;
    }
  }

  .group-members {
    font-size: 12px;
    color: #909399;
  }

  .empty-state {
    padding: 40px 0;
    text-align: center;
  }
}
</style>