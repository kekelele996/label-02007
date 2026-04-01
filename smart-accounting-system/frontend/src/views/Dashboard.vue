<template>
  <div class="dashboard">
    <el-row :gutter="16">
      <el-col :span="6">
        <div class="card stat-card">
          <div class="stat-value amount-income">¥{{ formatMoney(summary.totalIncome) }}</div>
          <div class="stat-label">本月收入</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="card stat-card">
          <div class="stat-value amount-expense">¥{{ formatMoney(summary.totalExpense) }}</div>
          <div class="stat-label">本月支出</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="card stat-card">
          <div class="stat-value" :class="summary.balance >= 0 ? 'amount-income' : 'amount-expense'">
            ¥{{ formatMoney(summary.balance) }}
          </div>
          <div class="stat-label">本月结余</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="card stat-card">
          <div v-if="budgetProgress.totalBudget" class="budget-stat">
            <div class="budget-percentage" :class="budgetProgress.totalBudget.status">
              {{ budgetProgress.totalBudget.percentage }}%
            </div>
            <div class="budget-info">
              <div class="stat-label">预算进度</div>
              <div class="budget-detail">
                剩余 ¥{{ formatMoney(budgetProgress.totalBudget.remainingAmount) }}
              </div>
            </div>
          </div>
          <div v-else class="no-budget">
            <div class="no-budget-text">暂无预算</div>
            <div class="stat-label">点击设置预算</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <div v-if="budgetProgress.totalBudget" class="card budget-progress-card" style="margin-top: 16px">
      <div class="progress-header">
        <span class="progress-title">本月预算执行情况</span>
        <router-link to="/budgets" class="go-budget-link">查看详情 →</router-link>
      </div>
      <el-progress
        :percentage="budgetProgress.totalBudget.percentage"
        :color="getProgressColor(budgetProgress.totalBudget.status)"
        :stroke-width="16"
      />
      <div class="progress-stats">
        <div class="stat-item">
          <span class="label">预算额度</span>
          <span class="value">¥{{ formatMoney(budgetProgress.totalBudget.budgetAmount) }}</span>
        </div>
        <div class="stat-item">
          <span class="label">已支出</span>
          <span class="value">¥{{ formatMoney(budgetProgress.totalBudget.actualAmount) }}</span>
        </div>
        <div class="stat-item">
          <span class="label">剩余额度</span>
          <span class="value" :class="budgetProgress.totalBudget.status">
            ¥{{ formatMoney(budgetProgress.totalBudget.remainingAmount) }}
          </span>
        </div>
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
import { getBudgetProgress } from '@/api/budget'
import RecordDialog from '@/components/RecordDialog.vue'

const summary = ref({ totalIncome: 0, totalExpense: 0, balance: 0 })
const budgetProgress = ref({})
const recentRecords = ref([])
const showAddDialog = ref(false)

const getProgressColor = (status) => {
  switch (status) {
    case 'danger': return '#f56c6c'
    case 'warning': return '#e6a23c'
    default: return '#67c23a'
  }
}

const formatMoney = (val) => {
  return Number(val || 0).toFixed(2)
}

const loadData = async () => {
  const startDate = dayjs().startOf('month').format('YYYY-MM-DD')
  const endDate = dayjs().endOf('month').format('YYYY-MM-DD')
  const budgetMonth = dayjs().format('YYYY-MM')
  
  summary.value = await getSummary({ startDate, endDate })
  budgetProgress.value = await getBudgetProgress(budgetMonth)
  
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

.budget-stat {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .budget-percentage {
    font-size: 28px;
    font-weight: 700;
    
    &.danger {
      color: #f56c6c;
    }
    
    &.warning {
      color: #e6a23c;
    }
    
    &.normal {
      color: #67c23a;
    }
  }
  
  .budget-info {
    flex: 1;
    text-align: left;
    
    .budget-detail {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }
  }
}

.no-budget {
  .no-budget-text {
    font-size: 20px;
    color: #c0c4cc;
    font-weight: 600;
  }
}

.budget-progress-card {
  .progress-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    
    .progress-title {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }
    
    .go-budget-link {
      color: #409eff;
      font-size: 14px;
      text-decoration: none;
    }
  }
  
  .progress-stats {
    display: flex;
    justify-content: space-around;
    margin-top: 16px;
    
    .stat-item {
      text-align: center;
      
      .label {
        display: block;
        font-size: 12px;
        color: #909399;
        margin-bottom: 4px;
      }
      
      .value {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
        
        &.danger {
          color: #f56c6c;
        }
        
        &.warning {
          color: #e6a23c;
        }
        
        &.normal {
          color: #67c23a;
        }
      }
    }
  }
}
</style>
