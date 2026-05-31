<template>
  <div class="announcement-management">
    <div class="page-header">
      <h2>公告管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增公告
      </el-button>
    </div>

    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索公告标题"
        clearable
        style="width: 300px"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
    </div>

    <el-table :data="announcements" stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '已发布' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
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

    <!-- 公告编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
    >
      <el-form ref="announcementForm" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="10"
            placeholder="请输入公告内容"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">已发布</el-radio>
            <el-radio :label="0">草稿</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue'
import {
  saveAnnouncement,
  updateAnnouncement,
  deleteAnnouncement,
  getAnnouncementDetail,
  getAnnouncementList
} from '@/api/announcement'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const announcements = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const dialogVisible = ref(false)
const dialogTitle = ref('新增公告')
const announcementForm = ref()

const form = reactive({
  id: null,
  title: '',
  content: '',
  status: 1,
  createBy: null
})

const rules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' }
  ]
}

const loadAnnouncements = async () => {
  try {
    const res = await getAnnouncementList({
      current: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value
    })
    if (res.data) {
      announcements.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error('Failed to load announcements:', error)
    ElMessage.error('加载公告失败')
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadAnnouncements()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadAnnouncements()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  loadAnnouncements()
}

const handleAdd = () => {
  form.id = null
  form.title = ''
  form.content = ''
  form.status = 1
  form.createBy = userStore.userInfo?.id
  dialogTitle.value = '新增公告'
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  try {
    const res = await getAnnouncementDetail(row.id)
    if (res.data) {
      form.id = res.data.id
      form.title = res.data.title
      form.content = res.data.content
      form.status = res.data.status
      form.createBy = res.data.createBy
      dialogTitle.value = '编辑公告'
      dialogVisible.value = true
    }
  } catch (error) {
    console.error('Failed to get announcement detail:', error)
    ElMessage.error('获取公告详情失败')
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该公告吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await deleteAnnouncement(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadAnnouncements()
    } else {
      ElMessage.error('删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete announcement:', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  try {
    await announcementForm.value.validate()
    
    let res
    if (form.id) {
      res = await updateAnnouncement(form)
    } else {
      res = await saveAnnouncement(form)
    }
    
    if (res.code === 200) {
      ElMessage.success(form.id ? '更新成功' : '保存成功')
      dialogVisible.value = false
      loadAnnouncements()
    } else {
      ElMessage.error(form.id ? '更新失败' : '保存失败')
    }
  } catch (error) {
    console.error('Failed to submit announcement:', error)
    if (error !== 'cancel') {
      ElMessage.error('提交失败')
    }
  }
}

onMounted(() => {
  loadAnnouncements()
})
</script>

<style lang="scss" scoped>
.announcement-management {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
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
