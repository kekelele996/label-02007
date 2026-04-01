<template>
  <div class="budget-page">
    <div class="card">
      <div class="card-header">
        <div class="header-left">
          <el-date-picker
            v-model="selectedMonth"
            type="month"
            placeholder="选择月份"
            value-format="YYYY-MM"
            @change="loadData"
          />
        </div>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增预算
        </el-button>
      </div>

      <div class="budget-summary" v-if="budgetStatus.totalBudget > 0">
        <div class="summary-item">
          <span class="label">总预算</span>
          <span class="value">¥{{ formatMoney(budgetStatus.totalBudget) }}</span>
        </div>
        <div class="summary-item">
          <span class="label">已支出</span>
          <span class="value expense">¥{{ formatMoney(budgetStatus.totalSpent) }}</span>
        </div>
        <div class="summary-item">
          <span class="label">剩余</span>
          <span class="value" :class="budgetStatus.totalBudget - budgetStatus.totalSpent >= 0 ? 'income' : 'expense'">
            ¥{{ formatMoney(budgetStatus.totalBudget - budgetStatus.totalSpent) }}
          </span>
        </div>
        <div class="summary-progress">
          <el-progress
            :percentage="Number(budgetStatus.percentage)"
            :status="getProgressStatus(budgetStatus.status)"
            :stroke-width="12"
          />
        </div>
      </div>

      <el-table :data="budgets" stripe style="width: 100%; margin-top: 20px">
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="row.categoryId ? '' : 'primary'" size="small">
              {{ row.categoryId ? '分类预算' : '总预算' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="分类名称" width="150">
          <template #default="{ row }">
            <span v-if="row.categoryName">{{ row.categoryName }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="预算金额" width="150">
          <template #default="{ row }">
            <span class="budget-amount">¥{{ formatMoney(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="已支出" width="150">
          <template #default="{ row }">
            <span class="spent-amount">¥{{ formatMoney(row.spentAmount || 0) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="进度">
          <template #default="{ row }">
            <div class="progress-wrapper">
              <el-progress
                :percentage="getBudgetPercentage(row)"
                :status="getBudgetStatus(row)"
                :stroke-width="8"
                style="flex: 1"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-popconfirm title="确定删除此预算?" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="currentBudget ? '编辑预算' : '新增预算'"
      width="450px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="月份" prop="budgetMonth">
          <el-date-picker
            v-model="form.budgetMonth"
            type="month"
            placeholder="选择月份"
            value-format="YYYY-MM"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="isTotalBudget">
            <el-radio :label="true">总预算</el-radio>
            <el-radio :label="false">分类预算</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="!isTotalBudget" label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option
              v-for="cat in expenseCategories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="预算金额" prop="amount">
          <el-input-number
            v-model="form.amount"
            :min="0"
            :precision="2"
            :step="100"
            style="width: 100%"
            placeholder="请输入预算金额"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { getBudgetsByMonth, createBudget, updateBudget, deleteBudget, getBudgetStatus } from '@/api/budget'
import { getCategories } from '@/api/category'

const selectedMonth = ref(dayjs().format('YYYY-MM'))
const budgets = ref([])
const budgetStatus = ref({ totalBudget: 0, totalSpent: 0, percentage: 0, status: 'normal', categoryBudgets: [] })
const expenseCategories = ref([])

const dialogVisible = ref(false)
const currentBudget = ref(null)
const formRef = ref(null)
const isTotalBudget = ref(true)

const form = ref({
  budgetMonth: '',
  categoryId: null,
  amount: 0
})

const rules = {
  budgetMonth: [{ required: true, message: '请选择月份', trigger: 'change' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  amount: [{ required: true, message: '请输入预算金额', trigger: 'blur' }]
}

const formatMoney = (val) => {
  return Number(val || 0).toFixed(2)
}

const getBudgetPercentage = (row) => {
  if (row.amount <= 0) return 0
  const percentage = ((row.spentAmount || 0) / row.amount) * 100
  return Math.min(percentage, 100).toFixed(1)
}

const getBudgetStatus = (row) => {
  if (row.amount <= 0) return ''
  const percentage = ((row.spentAmount || 0) / row.amount) * 100
  if (percentage >= 100) return 'exception'
  if (percentage >= 80) return 'warning'
  return ''
}

const getProgressStatus = (status) => {
  if (status === 'over') return 'exception'
  if (status === 'warning') return 'warning'
  return ''
}

const loadData = async () => {
  const [budgetsRes, statusRes] = await Promise.all([
    getBudgetsByMonth(selectedMonth.value),
    getBudgetStatus(selectedMonth.value)
  ])
  budgets.value = budgetsRes
  budgetStatus.value = statusRes
}

const loadExpenseCategories = async () => {
  expenseCategories.value = await getCategories(2)
}

const handleAdd = () => {
  currentBudget.value = null
  isTotalBudget.value = true
  form.value = {
    budgetMonth: selectedMonth.value,
    categoryId: null,
    amount: 0
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  currentBudget.value = row
  isTotalBudget.value = !row.categoryId
  form.value = {
    budgetMonth: row.budgetMonth,
    categoryId: row.categoryId,
    amount: row.amount
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()

  const data = {
    ...form.value,
    categoryId: isTotalBudget.value ? null : form.value.categoryId
  }

  if (currentBudget.value) {
    await updateBudget(currentBudget.value.id, data)
    ElMessage.success('修改成功')
  } else {
    await createBudget(data)
    ElMessage.success('创建成功')
  }

  dialogVisible.value = false
  loadData()
}

const handleDelete = async (id) => {
  await deleteBudget(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => {
  loadData()
  loadExpenseCategories()
})
</script>

<style lang="scss" scoped>
.budget-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    flex-wrap: wrap;
    gap: 12px;

    .header-left {
      display: flex;
      align-items: center;
      gap: 12px;
    }
  }

  .budget-summary {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 24px;
    border-radius: 12px;
    color: #fff;

    .summary-item {
      display: inline-flex;
      flex-direction: column;
      margin-right: 48px;

      .label {
        font-size: 14px;
        opacity: 0.8;
        margin-bottom: 4px;
      }

      .value {
        font-size: 24px;
        font-weight: 600;

        &.income {
          color: #67c23a;
        }

        &.expense {
          color: #f56c6c;
        }
      }
    }

    .summary-progress {
      margin-top: 20px;

      :deep(.el-progress__text) {
        color: #fff;
      }
    }
  }

  .budget-amount {
    font-weight: 600;
    color: #409eff;
  }

  .spent-amount {
    color: #f56c6c;
  }

  .progress-wrapper {
    display: flex;
    align-items: center;
    gap: 12px;
  }
}
</style>
