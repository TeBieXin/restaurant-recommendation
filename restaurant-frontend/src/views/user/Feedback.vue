<template>
  <div class="user-feedback">
    <el-row :gutter="20">
      <el-col :xs="24" :lg="10">
        <el-card>
          <template #header>
            <div class="card-header">提交反馈</div>
          </template>
          <el-form label-width="80px">
            <el-form-item label="订单" required>
              <el-select
                v-model="form.orderId"
                placeholder="请选择已支付/配送中的订单"
                filterable
                clearable
                style="width: 100%"
              >
                <el-option
                  v-for="o in reviewableOrders"
                  :key="o.id"
                  :label="orderOptionLabel(o)"
                  :value="o.id"
                />
              </el-select>
              <div v-if="!reviewableOrders.length" class="hint">暂无可评价订单（需已支付且未评价）</div>
            </el-form-item>
            <el-form-item label="评分">
              <el-rate v-model="form.rating" />
            </el-form-item>
            <el-form-item label="内容">
              <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入用餐体验或建议" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submit">提交反馈</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="14">
        <el-card>
          <template #header>
            <div class="card-header">我的反馈记录</div>
          </template>
          <el-table :data="list" stripe>
            <el-table-column prop="createTime" label="提交时间" width="180" />
            <el-table-column label="订单" min-width="160">
              <template #default="{ row }">
                <span v-if="row.orderNo">{{ row.orderNo }}</span>
                <span v-else class="muted">—</span>
              </template>
            </el-table-column>
            <el-table-column prop="rating" label="评分" width="80" />
            <el-table-column prop="content" label="反馈内容" min-width="220" />
            <el-table-column prop="adminReply" label="管理员回复" min-width="180" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'PROCESSED' ? 'success' : 'warning'">
                  {{ row.status === 'PROCESSED' ? '已处理' : '待处理' }}
                </el-tag>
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
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyFeedbackPage, submitFeedback } from '@/api/feedback'
import { getOrderPage } from '@/api/order'

const form = ref({
  orderId: null,
  rating: 5,
  content: ''
})

const orders = ref([])
const feedbackOrderIds = ref(new Set())

const list = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadList = async () => {
  const res = await getMyFeedbackPage({
    pageNum: pageNum.value,
    pageSize: pageSize.value
  })
  list.value = res.data.records || []
  total.value = res.data.total || 0
}

/** 拉取多页订单，用于下拉（已支付/配送/完成且未评价） */
const loadOrdersForReview = async () => {
  const collected = []
  let p = 1
  const size = 50
  for (let i = 0; i < 5; i++) {
    const res = await getOrderPage({ pageNum: p, pageSize: size })
    const records = res.data?.records || []
    collected.push(...records)
    if (records.length < size) break
    p++
  }
  orders.value = collected
}

const loadFeedbackOrderIds = async () => {
  const ids = new Set()
  let p = 1
  const size = 50
  for (let i = 0; i < 10; i++) {
    const res = await getMyFeedbackPage({ pageNum: p, pageSize: size })
    const records = res.data?.records || []
    records.forEach((r) => {
      if (r.orderId != null) ids.add(r.orderId)
    })
    if (records.length < size) break
    p++
  }
  feedbackOrderIds.value = ids
}

const reviewableOrders = computed(() => {
  const okStatus = ['PAID', 'DELIVERING', 'COMPLETED']
  return orders.value.filter(
    (o) => okStatus.includes(o.status) && !feedbackOrderIds.value.has(o.id)
  )
})

const statusText = (s) => {
  const m = {
    PENDING: '待支付',
    PAID: '已支付',
    DELIVERING: '配送中',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return m[s] || s
}

const orderOptionLabel = (o) => {
  const t = o.createTime ? String(o.createTime).replace('T', ' ').slice(0, 16) : ''
  const amt = o.totalAmount != null ? `¥${o.totalAmount}` : ''
  return `${o.orderNo || o.id} · ${statusText(o.status)} · ${amt} · ${t}`
}

const submit = async () => {
  if (!form.value.orderId) {
    ElMessage.warning('请选择要评价的订单')
    return
  }
  if (!form.value.content || !form.value.content.trim()) {
    ElMessage.warning('请先输入反馈内容')
    return
  }
  try {
    await submitFeedback(form.value)
    ElMessage.success('评价提交成功')
    form.value.content = ''
    form.value.rating = 5
    form.value.orderId = null
    await loadFeedbackOrderIds()
    loadList()
  } catch {
    /* 错误提示已由请求拦截器展示 */
  }
}

const refreshReviewData = async () => {
  await loadFeedbackOrderIds()
  await loadOrdersForReview()
}

const onPageChange = (page) => {
  pageNum.value = page
  loadList()
}

onMounted(async () => {
  await refreshReviewData()
  loadList()
})
</script>

<style scoped>
.user-feedback {
  max-width: 1400px;
  margin: 0 auto;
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
.hint {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
}
.muted {
  color: #c0c4cc;
}
</style>
