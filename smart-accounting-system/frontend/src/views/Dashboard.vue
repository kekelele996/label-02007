<template>
  <div class="dashboard">
    <el-row :gutter="16">
      <el-col :span="8">
        <div class="card stat-card">
          <div class="stat-value amount-income">¥{{ formatMoney(summary.totalIncome) }}</div>
          <div class="stat-label">本月收入</div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="card stat-card">
          <div class="stat-value amount-expense">¥{{ formatMoney(summary.totalExpense) }}</div>
          <div class="stat-label">本月支出</div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="card stat-card">
          <div class="stat-value" :class="summary.balance >= 0 ? 'amount-income' : 'amount-expense'">
            ¥{{ formatMoney(summary.balance) }}
          </div>
          <div class="stat-label">本月结余</div>
        </div>
      </el-col>
    </el-row>

    <div class="card" style="margin-top: 16px">
      <div class="card-header">
        <h3>最近记录</h3>
        <el-button type="primary" @click="showAddDialog = true">
          <el-icon><Plus /></el-icon>记一笔
        </el-button>
      </div>
      <el-table :data="recentRecords" stripe style="width: 100%">
        <el-table-column prop="recordDate" label="日期" min-width="100" />
        <el-table-column prop="categoryName" label="分类" min-width="80">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'success' : 'danger'" size="small">
              {{ row.categoryName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" min-width="100">
          <template #default="{ row }">
            <span :class="row.type === 1 ? 'amount-income' : 'amount-expense'">
              {{ row.type === 1 ? '+' : '-' }}¥{{ formatMoney(row.amount) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
      </el-table>
    </div>

    <RecordDialog v-model="showAddDialog" @success="loadData" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import dayjs from 'dayjs'
import { getSummary } from '@/api/statistics'
import { getRecords } from '@/api/record'
import RecordDialog from '@/components/RecordDialog.vue'

const summary = ref({ totalIncome: 0, totalExpense: 0, balance: 0 })
const recentRecords = ref([])
const showAddDialog = ref(false)

const formatMoney = (val) => {
  return Number(val || 0).toFixed(2)
}

const loadData = async () => {
  const startDate = dayjs().startOf('month').format('YYYY-MM-DD')
  const endDate = dayjs().endOf('month').format('YYYY-MM-DD')
  
  summary.value = await getSummary({ startDate, endDate })
  
  const res = await getRecords({ current: 1, size: 5 })
  recentRecords.value = res.records
}

onMounted(loadData)
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  
  h3 {
    margin: 0;
    font-size: 16px;
    color: #303133;
  }
}
</style>
