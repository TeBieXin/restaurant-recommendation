<template>
    <div class="order-list-page">
      <div class="container">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>我的订单</span>
            </div>
          </template>
  
          <!-- 状态筛选 -->
          <div class="status-tabs">
            <el-button
              v-for="item in statusList"
              :key="item.value"
              :type="selectedStatus === item.value ? 'primary' : ''"
              @click="handleStatusChange(item.value)"
            >
              {{ item.label }}
              <el-badge 
                v-if="item.value === 'PENDING' && statusCounts.pending > 0" 
                :value="statusCounts.pending" 
                class="badge"
              />
            </el-button>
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
                  <span class="order-time">{{ formatTime(order.createTime) }}</span>
                </div>
                <el-tag :type="getStatusType(order.status)">
                  {{ getStatusText(order.status) }}
                </el-tag>
              </div>
  
              <!-- 订单商品列表 -->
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
                <div class="order-address" v-if="order.address">
                  <el-icon><Location /></el-icon>
                  <span>{{ order.address }}</span>
                  <span class="phone">{{ order.phone }}</span>
                </div>
                <div class="order-actions">
                  <div class="total-amount">
                    <span>总计：</span>
                    <span class="amount">¥{{ order.totalAmount }}</span>
                  </div>
                  
                  <!-- 操作按钮 -->
                  <el-button 
                    size="small" 
                    @click="viewDetail(order.id)"
                  >
                    查看详情
                  </el-button>
                  
                  <!-- 待支付：显示支付和取消按钮 -->
                  <template v-if="order.status === 'PENDING'">
                    <el-button 
                      type="primary" 
                      size="small" 
                      @click="handlePay(order.id)"
                    >
                      立即支付
                    </el-button>
                    <el-button 
                      type="danger" 
                      size="small" 
                      @click="handleCancel(order.id)"
                    >
                      取消订单
                    </el-button>
                  </template>
                  
                  <!-- 配送中：显示确认收货按钮 -->
                  <el-button 
                    v-if="order.status === 'DELIVERING'"
                    type="success" 
                    size="small" 
                    @click="handleConfirm(order.id)"
                  >
                    确认收货
                  </el-button>
                  
                  <!-- 已完成：显示再来一单按钮 -->
                  <el-button 
                    v-if="order.status === 'COMPLETED'"
                    type="primary" 
                    size="small" 
                    @click="handleReorder(order)"
                  >
                    再来一单
                  </el-button>
                </div>
              </div>
  
              <!-- 订单进度 -->
              <div class="order-progress" v-if="order.status !== 'CANCELLED'">
                <el-steps :active="getProgressStep(order.status)" finish-status="success">
                  <el-step title="提交订单" :description="formatTime(order.createTime)" />
                  <el-step title="支付完成" />
                  <el-step title="商家配送" />
                  <el-step title="确认收货" />
                </el-steps>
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
      </div>
  
      <!-- 订单详情对话框 -->
      <el-dialog v-model="detailDialogVisible" title="订单详情" width="600px">
        <div v-if="currentOrder">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="订单号">
              {{ currentOrder.orderNo }}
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
  
      <!-- 支付对话框 -->
      <el-dialog v-model="payDialogVisible" title="订单支付" width="500px">
        <div class="pay-container">
          <div class="pay-amount">
            <span>支付金额：</span>
            <span class="amount">¥{{ currentPayAmount }}</span>
          </div>
          
          <el-divider />
          
          <div class="pay-methods">
            <div class="method-title">选择支付方式：</div>
            <el-radio-group v-model="payMethod" size="large">
              <el-radio-button value="alipay">
                <el-icon><Wallet /></el-icon>
                支付宝
              </el-radio-button>
              <el-radio-button value="wechat">
                <el-icon><ChatDotRound /></el-icon>
                微信支付
              </el-radio-button>
              <el-radio-button value="balance">
                <el-icon><CreditCard /></el-icon>
                余额支付
              </el-radio-button>
            </el-radio-group>
          </div>
  
          <div class="pay-tips">
            <el-alert
              title="提示：此为演示系统，点击确认支付即可完成支付"
              type="info"
              :closable="false"
            />
          </div>
        </div>
  
        <template #footer>
          <el-button @click="payDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmPay" :loading="paying">
            确认支付
          </el-button>
        </template>
      </el-dialog>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted, computed } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { Location, Wallet, ChatDotRound, CreditCard } from '@element-plus/icons-vue'
  import { 
    getOrderPage, 
    getOrderById, 
    cancelOrder,
    payOrder,
    confirmOrder 
  } from '@/api/order'
  import { addToCart } from '@/api/cart'
  import dayjs from 'dayjs'
  
  const router = useRouter()
  
  const statusList = [
    { label: '全部', value: '' },
    { label: '待支付', value: 'PENDING' },
    { label: '已支付', value: 'PAID' },
    { label: '配送中', value: 'DELIVERING' },
    { label: '已完成', value: 'COMPLETED' },
    { label: '已取消', value: 'CANCELLED' }
  ]
  
  const selectedStatus = ref('')
  const orderList = ref([])
  const pageNum = ref(1)
  const pageSize = ref(10)
  const total = ref(0)
  const detailDialogVisible = ref(false)
  const currentOrder = ref(null)
  const payDialogVisible = ref(false)
  const currentPayOrderId = ref(null)
  const currentPayAmount = ref(0)
  const payMethod = ref('alipay')
  const paying = ref(false)
  
  // 各状态订单数量
  const statusCounts = ref({
    pending: 0,
    paid: 0,
    delivering: 0,
    completed: 0,
    cancelled: 0
  })
  
  // 加载订单列表
  const loadOrderList = async () => {
    try {
      const res = await getOrderPage({
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        status: selectedStatus.value
      })
      orderList.value = res.data.records
      total.value = res.data.total
      
      // 加载待支付订单数量
      loadStatusCounts()
    } catch (error) {
      console.error('加载订单失败:', error)
    }
  }
  
  // 加载各状态订单数量
  const loadStatusCounts = async () => {
    try {
      const res = await getOrderPage({ pageNum: 1, pageSize: 1, status: 'PENDING' })
      statusCounts.value.pending = res.data.total
    } catch (error) {
      console.error('加载订单数量失败:', error)
    }
  }
  
  // 状态筛选
  const handleStatusChange = (status) => {
    selectedStatus.value = status
    pageNum.value = 1
    loadOrderList()
  }
  
  // 查看详情
  const viewDetail = async (id) => {
    try {
      const res = await getOrderById(id)
      currentOrder.value = res.data
      detailDialogVisible.value = true
    } catch (error) {
      console.error('加载订单详情失败:', error)
    }
  }
  
  // 支付订单
  const handlePay = (orderId) => {
    const order = orderList.value.find(o => o.id === orderId)
    if (order) {
      currentPayOrderId.value = orderId
      currentPayAmount.value = order.totalAmount
      payDialogVisible.value = true
    }
  }
  
  // 确认支付
  const confirmPay = async () => {
    paying.value = true
    try {
      await payOrder(currentPayOrderId.value)
      ElMessage.success('支付成功！商家正在准备您的订单')
      payDialogVisible.value = false
      loadOrderList()
    } catch (error) {
      console.error('支付失败:', error)
    } finally {
      paying.value = false
    }
  }
  
  // 取消订单
  const handleCancel = async (id) => {
    try {
      await ElMessageBox.confirm('确定要取消这个订单吗？', '提示', {
        type: 'warning'
      })
      
      await cancelOrder(id)
      ElMessage.success('订单已取消')
      loadOrderList()
    } catch (error) {
      if (error !== 'cancel') {
        console.error('取消订单失败:', error)
      }
    }
  }
  
  // 确认收货
  const handleConfirm = async (id) => {
    try {
      await ElMessageBox.confirm('确认已收到商品吗？', '提示', {
        type: 'success'
      })
      
      await confirmOrder(id)
      ElMessage.success('订单已完成，期待您的再次光临！')
      loadOrderList()
    } catch (error) {
      if (error !== 'cancel') {
        console.error('确认收货失败:', error)
      }
    }
  }
  
  // 再来一单
  const handleReorder = async (order) => {
    try {
      await ElMessageBox.confirm('将订单中的所有商品加入购物车？', '提示', {
        type: 'info'
      })
      
      // 将订单详情中的商品加入购物车
      for (const detail of order.orderDetails) {
        await addToCart({ dishId: detail.dishId, quantity: detail.quantity })
      }
      
      ElMessage.success('已加入购物车')
      router.push('/user/cart')
    } catch (error) {
      if (error !== 'cancel') {
        console.error('再来一单失败:', error)
      }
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
  
  // 获取进度步骤
  const getProgressStep = (status) => {
    const stepMap = {
      'PENDING': 0,
      'PAID': 1,
      'DELIVERING': 2,
      'COMPLETED': 3
    }
    return stepMap[status] || 0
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
  .order-list-page {
    min-height: 100%;
  }
  
  .container {
    max-width: 1200px;
    margin: 0 auto;
  }
  
  .card-header {
    font-size: 18px;
    font-weight: bold;
  }
  
  .status-tabs {
    margin-bottom: 20px;
    display: flex;
    gap: 10px;
    flex-wrap: wrap;
  }
  
  .status-tabs .badge {
    margin-left: 5px;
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
    flex-direction: column;
    gap: 5px;
  }
  
  .order-no {
    font-weight: bold;
    color: #303133;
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
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .order-address {
    display: flex;
    align-items: center;
    gap: 5px;
    color: #606266;
    font-size: 14px;
  }
  
  .phone {
    margin-left: 10px;
    color: #409eff;
  }
  
  .order-actions {
    display: flex;
    align-items: center;
    gap: 10px;
    flex-wrap: wrap;
  }
  
  .total-amount {
    font-size: 16px;
    margin-right: 10px;
  }
  
  .amount {
    color: #f56c6c;
    font-size: 20px;
    font-weight: bold;
    margin-left: 5px;
  }
  
  .order-progress {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;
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
  
  /* 支付对话框样式 */
  .pay-container {
    padding: 20px 0;
  }
  
  .pay-amount {
    text-align: center;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;
  }
  
  .pay-amount span:first-child {
    font-size: 16px;
    color: #606266;
    margin-right: 10px;
  }
  
  .pay-amount .amount {
    font-size: 36px;
    color: #f56c6c;
    font-weight: bold;
  }
  
  .pay-methods {
    margin: 20px 0;
  }
  
  .method-title {
    font-size: 14px;
    color: #606266;
    margin-bottom: 15px;
  }
  
  .pay-methods :deep(.el-radio-button) {
    margin-right: 10px;
    margin-bottom: 10px;
  }
  
  .pay-methods :deep(.el-radio-button__inner) {
    padding: 12px 20px;
  }
  
  .pay-tips {
    margin-top: 20px;
  }
  </style>