<template>
  <div class="group-management">
    <div class="page-header">
      <h2>学习小组管理</h2>
    </div>

    <div class="page-card">
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索小组名称"
          prefix-icon="Search"
          style="width: 300px"
          @keyup.enter="loadGroups"
        />
        <el-button type="primary" @click="loadGroups">搜索</el-button>
      </div>

      <el-table :data="groups" style="width: 100%" border>
        <el-table-column prop="id" label="小组ID" width="80" />
        <el-table-column prop="groupName" label="小组名称" />
        <el-table-column prop="description" label="小组描述" show-overflow-tooltip />
        <el-table-column prop="createdBy" label="创建者ID" width="100" />
        <el-table-column prop="memberCount" label="成员数" width="80" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewGroup(scope.row)">查看</el-button>
            <el-button type="danger" size="small" @click="deleteGroup(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-if="total > 0"
        :current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        style="margin-top: 20px"
        @current-change="handlePageChange"
      />

      <!-- 小组详情对话框 -->
      <el-dialog
        v-model="dialogVisible"
        title="小组详情"
        width="600px"
      >
        <div v-if="selectedGroup">
          <el-form :model="selectedGroup" label-width="100px">
            <el-form-item label="小组名称">
              {{ selectedGroup.groupName }}
            </el-form-item>
            <el-form-item label="小组描述">
              {{ selectedGroup.description || '暂无描述' }}
            </el-form-item>
            <el-form-item label="创建者ID">
              {{ selectedGroup.createdBy }}
            </el-form-item>
            <el-form-item label="创建时间">
              {{ selectedGroup.createTime }}
            </el-form-item>
            <el-form-item label="成员列表">
              <el-tag v-for="(memberId, index) in selectedGroup.members" :key="memberId" style="margin-right: 10px; margin-bottom: 10px">
                {{ memberId }}
              </el-tag>
              <div v-if="!selectedGroup.members || selectedGroup.members.length === 0" class="empty-members">
                暂无成员
              </div>
            </el-form-item>
          </el-form>
        </div>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="dialogVisible = false">关闭</el-button>
          </span>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import * as groupApi from '@/api/group'

// 数据
const groups = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')

// 对话框
const dialogVisible = ref(false)
const selectedGroup = ref(null)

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

// 查看小组详情
const viewGroup = async (group) => {
  try {
    const membersResponse = await groupApi.getGroupMembers(group.id)
    if (membersResponse.code === 200) {
      selectedGroup.value = {
        ...group,
        members: membersResponse.data
      }
      dialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取小组成员失败')
  }
}

// 删除小组
const deleteGroup = async (groupId) => {
  try {
    await ElMessageBox.confirm('确定要删除这个学习小组吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await groupApi.deleteGroup(groupId)
    if (response.code === 200) {
      ElMessage.success('删除小组成功')
      loadGroups()
    } else {
      ElMessage.error(response.msg)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除小组失败')
    }
  }
}

// 分页处理
const handlePageChange = (page) => {
  currentPage.value = page
  loadGroups()
}

// 初始化
onMounted(() => {
  loadGroups()
})
</script>

<style lang="scss" scoped>
.group-management {
  .search-bar {
    display: flex;
    gap: 10px;
    margin-bottom: 20px;
  }

  .empty-members {
    color: #909399;
    font-size: 14px;
    margin-top: 10px;
  }
}
</style>