<template>
  <div class="user-manage">
    <el-card>
      <template #header>
        <div class="card-header">用户管理</div>
      </template>

      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索用户名/姓名/手机号" clearable style="width: 280px" />
        <el-select v-model="status" placeholder="状态" clearable style="width: 140px">
          <el-option :value="1" label="启用" />
          <el-option :value="0" label="禁用" />
        </el-select>
        <el-select v-model="role" placeholder="角色" clearable style="width: 140px">
          <el-option value="USER" label="用户" />
          <el-option value="ADMIN" label="管理员" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </div>

      <el-table :data="list" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="140" />
        <el-table-column prop="realName" label="姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="role" label="角色" width="100" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button size="small" @click="changeStatus(row, row.status === 1 ? 0 : 1)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="warning" @click="resetPassword(row.id)">重置密码</el-button>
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminUserPage, resetUserPassword, updateUserStatus } from '@/api/admin/user'

const keyword = ref('')
const status = ref(null)
const role = ref('')
const list = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadList = async () => {
  const res = await getAdminUserPage({
    pageNum: pageNum.value,
    pageSize: pageSize.value,
    keyword: keyword.value,
    status: status.value,
    role: role.value
  })
  list.value = res.data.records || []
  total.value = res.data.total || 0
}

const handleSearch = () => {
  pageNum.value = 1
  loadList()
}

const onPageChange = (page) => {
  pageNum.value = page
  loadList()
}

const changeStatus = async (row, nextStatus) => {
  await updateUserStatus(row.id, nextStatus)
  ElMessage.success('状态更新成功')
  loadList()
}

const resetPassword = async (id) => {
  await resetUserPassword(id, '123456')
  ElMessage.success('密码已重置为 123456')
}

onMounted(loadList)
</script>

<style scoped>
.user-manage {
  max-width: 1400px;
  margin: 0 auto;
}
.search-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
.card-header {
  font-size: 16px;
  font-weight: 700;
}
</style>
