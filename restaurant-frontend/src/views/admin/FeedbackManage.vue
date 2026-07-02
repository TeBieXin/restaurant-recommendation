<template>
  <div class="feedback-manage">
    <el-card>
      <template #header>
        <div class="card-header">反馈管理</div>
      </template>

      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索用户或反馈内容" clearable style="width: 300px" />
        <el-select v-model="status" placeholder="处理状态" clearable style="width: 160px">
          <el-option value="PENDING" label="待处理" />
          <el-option value="PROCESSED" label="已处理" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
      </div>

      <el-table :data="list" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column label="订单号" min-width="140">
          <template #default="{ row }">
            <span v-if="row.orderNo">{{ row.orderNo }}</span>
            <span v-else style="color: #c0c4cc">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="rating" label="评分" width="90" />
        <el-table-column prop="content" label="反馈内容" min-width="260" />
        <el-table-column prop="adminReply" label="管理员回复" min-width="220" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'PROCESSED' ? 'success' : 'warning'">
              {{ row.status === 'PROCESSED' ? '已处理' : '待处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="openHandle(row)">处理</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager" v-if="total > 0">
        <el-pagination
          :current-page="pageNum"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="onPageChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="处理反馈" width="540px">
      <el-form label-width="90px">
        <el-form-item label="反馈内容">
          <div>{{ current?.content || '-' }}</div>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option value="PENDING" label="待处理" />
            <el-option value="PROCESSED" label="已处理" />
          </el-select>
        </el-form-item>
        <el-form-item label="回复">
          <el-input v-model="form.adminReply" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminFeedbackPage, handleFeedback } from '@/api/admin/feedback'

const keyword = ref('')
const status = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const list = ref([])
const dialogVisible = ref(false)
const current = ref(null)
const form = ref({ status: 'PROCESSED', adminReply: '' })

const loadList = async () => {
  const res = await getAdminFeedbackPage({
    pageNum: pageNum.value,
    pageSize: pageSize.value,
    keyword: keyword.value,
    status: status.value
  })
  list.value = res.data.records || []
  total.value = res.data.total || 0
}

const search = () => {
  pageNum.value = 1
  loadList()
}

const onPageChange = (page) => {
  pageNum.value = page
  loadList()
}

const openHandle = (row) => {
  current.value = row
  form.value = {
    status: row.status || 'PROCESSED',
    adminReply: row.adminReply || ''
  }
  dialogVisible.value = true
}

const submitHandle = async () => {
  await handleFeedback(current.value.id, form.value)
  ElMessage.success('处理成功')
  dialogVisible.value = false
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.feedback-manage {
  max-width: 1400px;
  margin: 0 auto;
}
.search-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}
.card-header {
  font-size: 16px;
  font-weight: 700;
}
.pager {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}
</style>
