<template>
  <div class="wallet-page">
    <el-row :gutter="20">
      <el-col :xs="24" :lg="10">
        <el-card class="wallet-card" shadow="hover">
          <template #header>
            <div class="card-head">
              <span>我的钱包</span>
            </div>
          </template>
          <div class="balance-box">
            <div class="balance-label">当前余额</div>
            <div class="balance-value">¥{{ formatAmount(balance) }}</div>
          </div>
          <div class="quick-amounts">
            <el-button v-for="v in [20, 50, 100, 200, 500]" :key="v" @click="amount = v">
              ¥{{ v }}
            </el-button>
          </div>
          <el-form label-width="90px">
            <el-form-item label="充值金额">
              <el-input-number v-model="amount" :min="1" :max="100000" :step="10" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loading" @click="handleRecharge">立即充值</el-button>
            </el-form-item>
          </el-form>
          <div class="tip">说明：当前为演示充值，不接入真实支付。</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="14">
        <el-card class="wallet-card" shadow="never">
          <template #header>
            <div class="card-head">
              <span>充值说明</span>
            </div>
          </template>
          <el-alert type="info" :closable="false" show-icon title="充值后可在此页实时看到余额变化。" />
          <el-divider />
          <ul class="desc-list">
            <li>单次充值金额必须大于 0。</li>
            <li>单次充值上限为 100000 元。</li>
            <li>如需对接真实支付，可在此基础上接入支付网关。</li>
          </ul>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getWalletInfo, rechargeWallet } from '@/api/user'

const balance = ref(0)
const amount = ref(100)
const loading = ref(false)

const formatAmount = (v) => {
  const n = Number(v || 0)
  return n.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const loadWallet = async () => {
  const res = await getWalletInfo()
  balance.value = Number(res.data.balance || 0)
}

const handleRecharge = async () => {
  if (!amount.value || Number(amount.value) <= 0) {
    ElMessage.warning('请输入正确的充值金额')
    return
  }
  loading.value = true
  try {
    const res = await rechargeWallet(amount.value)
    balance.value = Number(res.data.balance || 0)
    ElMessage.success('充值成功')
  } finally {
    loading.value = false
  }
}

onMounted(loadWallet)
</script>

<style scoped>
.wallet-page {
  max-width: 1200px;
  margin: 0 auto;
}
.wallet-card {
  margin-bottom: 20px;
}
.card-head {
  font-size: 16px;
  font-weight: 700;
}
.balance-box {
  border-radius: 12px;
  padding: 18px;
  background: linear-gradient(135deg, #fff7ed, #ffedd5);
  margin-bottom: 16px;
}
.balance-label {
  color: #9a3412;
  font-size: 13px;
}
.balance-value {
  margin-top: 8px;
  font-size: 34px;
  font-weight: 800;
  color: #c2410c;
}
.quick-amounts {
  margin-bottom: 14px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
.tip {
  margin-top: 4px;
  font-size: 12px;
  color: #a1a1aa;
}
.desc-list {
  margin: 0;
  padding-left: 18px;
  color: #52525b;
  line-height: 1.9;
}
</style>
