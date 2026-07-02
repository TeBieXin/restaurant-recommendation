<template>
  <div class="system-setting">
    <el-card class="mb-card">
      <template #header>
        <div class="card-header">系统设置</div>
      </template>
      <el-table :data="list" stripe>
        <el-table-column prop="settingKey" label="配置键" width="220" />
        <el-table-column prop="description" label="说明" width="220" />
        <el-table-column label="配置值" min-width="300">
          <template #default="{ row }">
            <el-input v-model="row.settingValue" />
          </template>
        </el-table-column>
        <el-table-column label="启用" width="100" align="center">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="save(row)">保存</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card>
      <template #header>
        <div class="hours-header">
          <span class="card-header">运营时间</span>
          <div class="hours-header-actions">
            <span class="switch-label">启用下单时间限制</span>
            <el-switch v-model="hoursEnabled" :active-value="true" :inactive-value="false" />
          </div>
        </div>
      </template>

      <p class="hours-intro">
        设置用户可下单时段；关闭「启用下单时间限制」后，用户任意时间均可下单。以下配送/收货时间供业务参考，可与定时任务扩展联动。
      </p>

      <el-form
        :model="hoursForm"
        label-width="200px"
        label-position="right"
        class="hours-form"
      >
        <el-form-item label="运营时间名称">
          <el-input v-model="hoursForm.timeName" placeholder="例如：默认运营时间" maxlength="80" show-word-limit />
          <div class="field-hint">
            自定义名称，便于在多个报价/门店场景中区分不同运营时段。
          </div>
        </el-form-item>

        <el-form-item label="描述">
          <el-input v-model="hoursForm.timeDesc" type="textarea" :rows="2" placeholder="简要说明" maxlength="200" show-word-limit />
        </el-form-item>

        <el-form-item label="用户下单时间限制">
          <div class="inline-time-row">
            <el-time-select
              v-model="hoursForm.orderStartTime"
              start="00:00"
              step="00:30"
              end="23:30"
              placeholder="开始"
              style="width: 130px"
            />
            <el-select v-model="hoursForm.orderEndDay" placeholder="日期" style="width: 110px">
              <el-option v-for="d in dayOptions" :key="d.value" :label="d.label" :value="d.value" />
            </el-select>
            <el-time-select
              v-model="hoursForm.orderEndTime"
              start="00:00"
              step="00:30"
              end="23:30"
              placeholder="结束"
              style="width: 130px"
            />
          </div>
          <div class="field-hint">设置用户可下单时间；当前系统按服务器本地时间在开始—结束之间允许下单（支持跨日：开始时间晚于结束时间表示至次日结束）。</div>
        </el-form-item>

        <el-form-item label="订单变为「配送中」时间">
          <div class="inline-time-row">
            <el-select v-model="hoursForm.deliveringDay" placeholder="日期" style="width: 110px">
              <el-option v-for="d in dayOptions" :key="d.value" :label="d.label" :value="d.value" />
            </el-select>
            <el-time-select
              v-model="hoursForm.deliveringTime"
              start="00:00"
              step="00:30"
              end="23:30"
              placeholder="时间"
              style="width: 130px"
            />
          </div>
          <div class="field-hint">配置参考：到达该时间点后订单可批量切为配送中（需配合定时任务实现）。</div>
        </el-form-item>

        <el-form-item label="收货时间限制">
          <div class="inline-time-row">
            <el-select v-model="hoursForm.receiptDay" placeholder="日期" style="width: 110px">
              <el-option v-for="d in dayOptions" :key="d.value" :label="d.label" :value="d.value" />
            </el-select>
            <el-time-select
              v-model="hoursForm.receiptTime"
              start="00:00"
              step="00:30"
              end="23:30"
              placeholder="时间"
              style="width: 130px"
            />
            <span class="tilde">~</span>
          </div>
          <div class="field-hint">期望收货时间窗口的配置参考。</div>
        </el-form-item>

        <el-form-item label="收货间隔">
          <el-select v-model="hoursForm.deliveryIntervalHours" placeholder="间隔" style="width: 160px">
            <el-option v-for="h in intervalOptions" :key="h" :label="`${h} 小时`" :value="h" />
          </el-select>
          <div class="field-hint">可选收货时段的最小间隔（展示与后续预约配送扩展用）。</div>
        </el-form-item>

        <el-form-item label="部分时间不配送">
          <el-switch
            v-model="hoursForm.partialNoDeliveryEnabled"
            active-text="开启"
            inactive-text="关闭"
          />
          <div class="field-hint">开启后可扩展维护不配送时段；当前仅保存配置。</div>
        </el-form-item>

        <el-form-item>
          <el-button @click="resetOperatingHours">取消</el-button>
          <el-button type="primary" @click="saveOperatingHours">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getSystemSettings, saveSystemSetting } from '@/api/admin/system'

const list = ref([])
const hoursEnabled = ref(true)
const operatingHoursMeta = ref({ id: null })

const dayOptions = [
  { label: '当天', value: 'SAME_DAY' },
  { label: '第二天', value: 'NEXT_DAY' }
]

const intervalOptions = [1, 2, 3, 4, 5, 6, 8, 10, 12]

function defaultHoursForm() {
  return {
    timeName: '默认运营时间',
    timeDesc: '初始默认的运营时间',
    orderStartTime: '07:00',
    orderEndDay: 'SAME_DAY',
    orderEndTime: '20:00',
    deliveringDay: 'NEXT_DAY',
    deliveringTime: '06:00',
    receiptDay: 'NEXT_DAY',
    receiptTime: '08:00',
    deliveryIntervalHours: 6,
    partialNoDeliveryEnabled: false
  }
}

const hoursForm = ref(defaultHoursForm())

const loadList = async () => {
  const res = await getSystemSettings()
  const all = res.data || []
  list.value = all.filter((r) => r.settingKey !== 'operating_hours')

  const oh = all.find((r) => r.settingKey === 'operating_hours')
  if (oh) {
    operatingHoursMeta.value = { id: oh.id }
    hoursEnabled.value = oh.status === 1
    try {
      const parsed = JSON.parse(oh.settingValue || '{}')
      hoursForm.value = { ...defaultHoursForm(), ...parsed }
    } catch {
      hoursForm.value = defaultHoursForm()
    }
  } else {
    operatingHoursMeta.value = { id: null }
    hoursEnabled.value = true
    hoursForm.value = defaultHoursForm()
  }
}

const save = async (row) => {
  await saveSystemSetting(row)
  ElMessage.success('保存成功')
  loadList()
}

const saveOperatingHours = async () => {
  await saveSystemSetting({
    id: operatingHoursMeta.value?.id,
    settingKey: 'operating_hours',
    description: '运营时间',
    status: hoursEnabled.value ? 1 : 0,
    settingValue: JSON.stringify(hoursForm.value)
  })
  ElMessage.success('运营时间已保存')
  loadList()
}

const resetOperatingHours = () => {
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.system-setting {
  max-width: 960px;
  margin: 0 auto;
}
.mb-card {
  margin-bottom: 20px;
}
.card-header {
  font-size: 16px;
  font-weight: 700;
}
.hours-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}
.hours-header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
.switch-label {
  font-size: 14px;
  color: #606266;
}
.hours-intro {
  margin: 0 0 20px;
  font-size: 13px;
  color: #909399;
  line-height: 1.6;
}
.hours-form {
  max-width: 720px;
}
.field-hint {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
  max-width: 560px;
}
.inline-time-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}
.tilde {
  color: #909399;
  font-size: 14px;
}
</style>
