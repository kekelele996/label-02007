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
        <h3>本月预算</h3>
        <el-button type="primary" link @click="$router.push('/budgets')">管理预算</el-button>
      </div>
      <div v-if="budgetProgress.budgetAmount" class="budget-container">
        <div class="budget-info">
          <div class="budget-item">
            <div class="budget-label">预算总额</div>
            <div class="budget-value">¥{{ formatMoney(budgetProgress.budgetAmount) }}</div>
          </div>
          <div class="budget-item">
            <div class="budget-label">已支出</div>
            <div class="budget-value expense">¥{{ formatMoney(budgetProgress.totalExpense) }}</div>
          </div>
          <div class="budget-item">
            <div class="budget-label">剩余</div>
            <div class="budget-value" :class="budgetProgress.remaining >= 0 ? 'remaining' : 'over'">
              ¥{{ formatMoney(budgetProgress.remaining) }}
            </div>
          </div>
        </div>
        <div class="progress-wrapper">
          <el-progress
            :percentage="Number(budgetProgress.percentage)"
            :color="progressColor"
            :stroke-width="20"
          />
          <div class="progress-status" :class="budgetProgress.status">
            {{ statusText }}
          </div>
        </div>
      </div>
      <div v-else class="no-budget">
        <el-empty description="暂无预算设置" :image-size="80">
          <el-button type="primary" @click="$router.push('/budgets')">去设置</el-button>
        </el-empty>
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
import { ref, computed, onMounted } from 'vue'
import dayjs from 'dayjs'
import { getSummary } from '@/api/statistics'
import { getRecords } from '@/api/record'
import { getBudgetProgress } from '@/api/budget'
import RecordDialog from '@/components/RecordDialog.vue'

const summary = ref({ totalIncome: 0, totalExpense: 0, balance: 0 })
const recentRecords = ref([])
const showAddDialog = ref(false)
const budgetProgress = ref({})

const progressColor = computed(() => {
  const status = budgetProgress.value.status
  if (status === 'OVER') return '#f56c6c'
  if (status === 'WARNING') return '#e6a23c'
  return '#67c23a'
})

const statusText = computed(() => {
  const status = budgetProgress.value.status
  if (status === 'OVER') return '⚠️ 已超支'
  if (status === 'WARNING') return '⚡ 接近预算'
  if (status === 'NORMAL') return '✓ 预算正常'
  return ''
})

const formatMoney = (val) => {
  return Number(val || 0).toFixed(2)
}

const loadData = async () => {
  const startDate = dayjs().startOf('month').format('YYYY-MM-DD')
  const endDate = dayjs().endOf('month').format('YYYY-MM-DD')
  const currentMonth = dayjs().format('YYYY-MM')
  
  summary.value = await getSummary({ startDate, endDate })
  budgetProgress.value = await getBudgetProgress(currentMonth)
  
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

.budget-container {
  .budget-info {
    display: flex;
    justify-content: space-around;
    margin-bottom: 24px;
  }
  
  .budget-item {
    text-align: center;
    
    .budget-label {
      font-size: 14px;
      color: #909399;
      margin-bottom: 8px;
    }
    
    .budget-value {
      font-size: 20px;
      font-weight: 600;
      color: #303133;
      
      &.expense {
        color: #f56c6c;
      }
      
      &.remaining {
        color: #67c23a;
      }
      
      &.over {
        color: #f56c6c;
      }
    }
  }
  
  .progress-wrapper {
    position: relative;
    padding: 0 20px;
  }
  
  .progress-status {
    text-align: center;
    margin-top: 8px;
    font-size: 14px;
    font-weight: 600;
    
    &.OVER {
      color: #f56c6c;
    }
    
    &.WARNING {
      color: #e6a23c;
    }
    
    &.NORMAL {
      color: #67c23a;
    }
  }
}

.no-budget {
  padding: 20px 0;
}
</style>
