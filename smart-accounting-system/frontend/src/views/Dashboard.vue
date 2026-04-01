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

    <div class="card" style="margin-top: 16px" v-if="budgetStatus.totalBudget > 0">
      <div class="card-header">
        <h3>本月预算</h3>
        <router-link to="/budget">
          <el-button type="primary" link>查看详情</el-button>
        </router-link>
      </div>
      <div class="budget-summary">
        <div class="budget-info">
          <div class="info-item">
            <span class="label">总预算</span>
            <span class="value">¥{{ formatMoney(budgetStatus.totalBudget) }}</span>
          </div>
          <div class="info-item">
            <span class="label">已支出</span>
            <span class="value expense">¥{{ formatMoney(budgetStatus.totalSpent) }}</span>
          </div>
          <div class="info-item">
            <span class="label">剩余</span>
            <span class="value" :class="budgetStatus.totalBudget - budgetStatus.totalSpent >= 0 ? 'income' : 'expense'">
              ¥{{ formatMoney(budgetStatus.totalBudget - budgetStatus.totalSpent) }}
            </span>
          </div>
        </div>
        <el-progress
          :percentage="Number(budgetStatus.percentage)"
          :status="getProgressStatus(budgetStatus.status)"
          :stroke-width="16"
        />
      </div>
    </div>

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
import { getBudgetStatus } from '@/api/budget'
import RecordDialog from '@/components/RecordDialog.vue'

const summary = ref({ totalIncome: 0, totalExpense: 0, balance: 0 })
const budgetStatus = ref({ totalBudget: 0, totalSpent: 0, percentage: 0, status: 'normal' })
const recentRecords = ref([])
const showAddDialog = ref(false)

const formatMoney = (val) => {
  return Number(val || 0).toFixed(2)
}

const getProgressStatus = (status) => {
  if (status === 'over') return 'exception'
  if (status === 'warning') return 'warning'
  return ''
}

const loadData = async () => {
  const startDate = dayjs().startOf('month').format('YYYY-MM-DD')
  const endDate = dayjs().endOf('month').format('YYYY-MM-DD')
  const budgetMonth = dayjs().format('YYYY-MM')
  
  const [summaryRes, budgetRes, recordsRes] = await Promise.all([
    getSummary({ startDate, endDate }),
    getBudgetStatus(budgetMonth),
    getRecords({ current: 1, size: 5 })
  ])
  
  summary.value = summaryRes
  budgetStatus.value = budgetRes
  recentRecords.value = recordsRes.records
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

.budget-summary {
  .budget-info {
    display: flex;
    gap: 40px;
    margin-bottom: 16px;

    .info-item {
      display: flex;
      flex-direction: column;

      .label {
        font-size: 14px;
        color: #909399;
        margin-bottom: 4px;
      }

      .value {
        font-size: 20px;
        font-weight: 600;

        &.income {
          color: #67c23a;
        }

        &.expense {
          color: #f56c6c;
        }
      }
    }
  }
}
</style>
