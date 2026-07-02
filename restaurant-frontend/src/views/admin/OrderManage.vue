<template>
  <div class="order-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>订单管理</span>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索订单号"
          style="width: 300px; margin-right: 10px;"
          clearable
          @clear="handleSearch"
        >
          <template #append>
            <el-button @click="handleSearch" :icon="Search" />
          </template>
        </el-input>
        
        <el-select 
          v-model="searchStatus" 
          placeholder="选择状态" 
          style="width: 200px;"
          clearable
          @change="handleSearch"
        >
          <el-option label="全部状态" :value="''" />
          <el-option label="待支付" value="PENDING" />
          <el-option label="已支付" value="PAID" />
          <el-option label="配送中" value="DELIVERING" />
          <el-option label="已完成" value="COMPLETED" />
          <el-option label="已取消" value="CANCELLED" />
        </el-select>
      </div>

      <!-- 订单列表 -->
      <div class="order-list">
        <el-card 
          v-for="order in orderList" 
          :key="order.id" 
          class="order-card"
          shadow="hover"
        >
          <div class="order-header">
            <div class="order-info">
              <span class="order-no">订单号：{{ order.orderNo }}</span>
              <span class="order-user">用户：{{ order.username }}</span>
              <span class="order-time">{{ formatTime(order.createTime) }}</span>
            </div>
            <el-tag :type="getStatusType(order.status)">
              {{ getStatusText(order.status) }}
            </el-tag>
          </div>

          <!-- 订单商品 -->
          <div class="order-items">
            <div 
              v-for="detail in order.orderDetails" 
              :key="detail.id"
              class="order-item"
            >
              <span class="item-name">{{ detail.dishName }}</span>
              <span class="item-quantity">x{{ detail.quantity }}</span>
              <span class="item-price">¥{{ detail.price }}</span>
            </div>
          </div>

          <!-- 订单底部 -->
          <div class="order-footer">
            <div class="order-address">
              <el-icon><Location /></el-icon>
              <span>{{ order.address || '暂无地址' }}</span>
              <span class="phone">{{ order.phone }}</span>
            </div>
            <div class="order-actions">
              <div class="total-amount">
                <span>总计：</span>
                <span class="amount">¥{{ order.totalAmount }}</span>
              </div>
              <el-button 
                size="small" 
                @click="viewDetail(order)"
              >
                查看详情
              </el-button>
              <el-select 
  v-if="order.status !== 'CANCELLED' && order.status !== 'COMPLETED'"
  v-model="order.status"
  size="small"
  style="width: 140px;"
  @change="handleStatusChange(order)"
  :disabled="order.status === 'PENDING'"
>
  <el-option label="已支付" value="PAID" :disabled="order.status !== 'PAID'" />
  <el-option label="配送中" value="DELIVERING" :disabled="order.status === 'PENDING'" />
  <el-option label="已完成" value="COMPLETED" :disabled="order.status === 'PENDING'" />
</el-select>

<!-- 如果是待支付，提示用户需先支付 -->
<el-tag v-if="order.status === 'PENDING'" type="warning" size="small">
  等待用户支付
</el-tag>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 空状态 -->
      <el-empty v-if="orderList.length === 0" description="暂无订单" />

      <!-- 分页 -->
      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          @current-change="loadOrderList"
          layout="total, prev, pager, next"
          background
        />
      </div>
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="订单详情" width="600px">
      <div v-if="currentOrder">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">
            {{ currentOrder.orderNo }}
          </el-descriptions-item>
          <el-descriptions-item label="用户">
            {{ currentOrder.username }}
          </el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(currentOrder.status)">
              {{ getStatusText(currentOrder.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="下单时间" :span="2">
            {{ formatTime(currentOrder.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">
            {{ currentOrder.address }}
          </el-descriptions-item>
          <el-descriptions-item label="联系电话" :span="2">
            {{ currentOrder.phone }}
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2" v-if="currentOrder.remark">
            {{ currentOrder.remark }}
          </el-descriptions-item>
        </el-descriptions>

        <el-divider>订单商品</el-divider>

        <el-table :data="currentOrder.orderDetails" border>
          <el-table-column prop="dishName" label="菜品名称" />
          <el-table-column prop="price" label="单价" width="100">
            <template #default="{ row }">
              ¥{{ row.price }}
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80" align="center" />
          <el-table-column prop="amount" label="小计" width="100">
            <template #default="{ row }">
              ¥{{ row.amount }}
            </template>
          </el-table-column>
        </el-table>

        <div class="detail-total">
          <span>订单总额：</span>
          <span class="total-amount">¥{{ currentOrder.totalAmount }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Location } from '@element-plus/icons-vue'
import { getAdminOrderPage, updateOrderStatus } from '@/api/admin/order'
import dayjs from 'dayjs'

const orderList = ref([])
const searchKeyword = ref('')
const searchStatus = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailDialogVisible = ref(false)
const currentOrder = ref(null)

// 加载订单列表
const loadOrderList = async () => {
  try {
    const res = await getAdminOrderPage({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: searchKeyword.value,
      status: searchStatus.value
    })
    orderList.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载订单失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  pageNum.value = 1
  loadOrderList()
}

// 查看详情
const viewDetail = (order) => {
  currentOrder.value = order
  detailDialogVisible.value = true
}

// 修改订单状态
const handleStatusChange = async (order) => {
  try {
    await updateOrderStatus(order.id, order.status)
    ElMessage.success('状态修改成功')
    loadOrderList()
  } catch (error) {
    console.error('修改状态失败:', error)
    loadOrderList()
  }
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    'PENDING': '待支付',
    'PAID': '已支付',
    'DELIVERING': '配送中',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    'PENDING': 'warning',
    'PAID': 'success',
    'DELIVERING': 'primary',
    'COMPLETED': 'info',
    'CANCELLED': 'danger'
  }
  return typeMap[status] || ''
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

onMounted(() => {
  loadOrderList()
})
</script>

<style scoped>
.order-manage {
  max-width: 1400px;
  margin: 0 auto;
}

.card-header {
  font-size: 16px;
  font-weight: bold;
}

.search-bar {
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.order-card {
  border: 1px solid #ebeef5;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.order-info {
  display: flex;
  gap: 20px;
  align-items: center;
  flex-wrap: wrap;
}

.order-no {
  font-weight: bold;
  color: #303133;
}

.order-user {
  color: #606266;
}

.order-time {
  font-size: 12px;
  color: #909399;
}

.order-items {
  padding: 15px 0;
  border-bottom: 1px solid #ebeef5;
}

.order-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
}

.item-name {
  flex: 1;
  color: #606266;
}

.item-quantity {
  width: 80px;
  text-align: center;
  color: #909399;
}

.item-price {
  width: 100px;
  text-align: right;
  color: #f56c6c;
  font-weight: bold;
}

.order-footer {
  padding-top: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-address {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  font-size: 14px;
}

.phone {
  color: #409eff;
}

.order-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.total-amount {
  font-size: 16px;
}

.amount {
  color: #f56c6c;
  font-size: 20px;
  font-weight: bold;
  margin-left: 5px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.detail-total {
  text-align: right;
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
  font-size: 18px;
}

.detail-total .total-amount {
  color: #f56c6c;
  font-size: 24px;
  font-weight: bold;
  margin-left: 10px;
}
</style>