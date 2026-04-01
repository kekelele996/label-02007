<template>
  <div class="budgets-page">
    <div class="card-header">
      <h3>预算管理</h3>
      <div class="header-actions">
        <el-date-picker
          v-model="selectedMonth"
          type="month"
          value-format="YYYY-MM"
          placeholder="选择月份"
          @change="loadData"
          style="margin-right: 12px"
        />
        <el-button type="primary" @click="openDialog()">
          <el-icon><Plus /></el-icon>新增预算
        </el-button>
      </div>
    </div>

    <el-card v-if="progress.totalBudget" class="progress-card" style="margin-bottom: 16px">
      <div class="progress-header">
        <span class="progress-title">{{ selectedMonth }} 月预算执行进度</span>
        <span class="progress-summary">
          已支出 ¥{{ formatMoney(progress.totalBudget.actualAmount) }} / 
          预算 ¥{{ formatMoney(progress.totalBudget.budgetAmount) }}
        </span>
      </div>
      <el-progress
        :percentage="progress.totalBudget.percentage"
        :color="getProgressColor(progress.totalBudget.status)"
        :stroke-width="20"
      />
      <div class="progress-footer">
        <span :class="progress.totalBudget.status">
          {{ getStatusText(progress.totalBudget.status) }}
        </span>
        <span>剩余：¥{{ formatMoney(progress.totalBudget.remainingAmount) }}</span>
      </div>
    </el-card>

    <el-card>
      <el-table :data="budgets" stripe style="width: 100%">
        <el-table-column prop="budgetMonth" label="月份" min-width="100" />
        <el-table-column label="类型" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.categoryId ? 'info' : 'primary'" size="small">
              {{ row.categoryId ? '分类预算' : '总预算' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="分类" min-width="120">
          <template #default="{ row }">
            {{ getCategoryName(row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="预算金额" min-width="120">
          <template #default="{ row }">
            <span class="amount-text">¥{{ formatMoney(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm
              title="确定要删除这个预算吗？"
              @confirm="handleDelete(row.id)"
            >
              <template #reference>
                <el-button link type="danger" size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editBudget ? '编辑预算' : '新增预算'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="预算类型" prop="budgetType">
          <el-radio-group v-model="form.budgetType" @change="handleTypeChange">
            <el-radio :value="1">总预算</el-radio>
            <el-radio :value="2">分类预算</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.budgetType === 2" label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="cat in expenseCategories" :key="cat.id" :label="cat.name" :value="cat.id">
              <el-icon><component :is="cat.icon || 'Wallet'" /></el-icon>
              <span style="margin-left: 8px">{{ cat.name }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="预算金额" prop="amount">
          <el-input-number v-model="form.amount" :min="0.01" :precision="2" :step="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预算月份" prop="budgetMonth">
          <el-date-picker v-model="form.budgetMonth" type="month" value-format="YYYY-MM" 
            placeholder="选择月份" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { getBudgets, createBudget, updateBudget, deleteBudget, getBudgetProgress } from '@/api/budget'
import { getCategories } from '@/api/category'

const budgets = ref([])
const categories = ref([])
const progress = ref({})
const selectedMonth = ref(dayjs().format('YYYY-MM'))
const dialogVisible = ref(false)
const editBudget = ref(null)
const formRef = ref()
const submitting = ref(false)

const form = ref({
  budgetType: 1,
  categoryId: null,
  amount: null,
  budgetMonth: dayjs().format('YYYY-MM')
})

const rules = {
  amount: [{ required: true, message: '请输入预算金额', trigger: 'blur' }],
  budgetMonth: [{ required: true, message: '请选择预算月份', trigger: 'change' }]
}

const expenseCategories = computed(() => categories.value.filter(c => c.type === 2))

const formatMoney = (val) => {
  return Number(val || 0).toFixed(2)
}

const getCategoryName = (categoryId) => {
  if (!categoryId) return '全部分类'
  const cat = categories.value.find(c => c.id === categoryId)
  return cat ? cat.name : '未知分类'
}

const getProgressColor = (status) => {
  switch (status) {
    case 'danger': return '#f56c6c'
    case 'warning': return '#e6a23c'
    default: return '#67c23a'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 'danger': return '已超支'
    case 'warning': return '接近预算'
    default: return '正常'
  }
}

const loadData = async () => {
  budgets.value = await getBudgets(selectedMonth.value)
  progress.value = await getBudgetProgress(selectedMonth.value)
}

const loadCategories = async () => {
  categories.value = await getCategories()
}

const handleTypeChange = () => {
  form.value.categoryId = null
}

const openDialog = (budget = null) => {
  editBudget.value = budget
  if (budget) {
    form.value = {
      budgetType: budget.categoryId ? 2 : 1,
      categoryId: budget.categoryId,
      amount: Number(budget.amount),
      budgetMonth: budget.budgetMonth
    }
  } else {
    form.value = {
      budgetType: 1,
      categoryId: null,
      amount: null,
      budgetMonth: selectedMonth.value
    }
  }
  formRef.value?.resetFields()
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    const data = {
      categoryId: form.value.budgetType === 2 ? form.value.categoryId : null,
      amount: form.value.amount,
      budgetMonth: form.value.budgetMonth
    }
    if (editBudget.value) {
      await updateBudget(editBudget.value.id, data)
      ElMessage.success('修改成功')
    } else {
      await createBudget(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (id) => {
  await deleteBudget(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => {
  loadData()
  loadCategories()
})
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  
  h3 {
    margin: 0;
    font-size: 18px;
    color: #303133;
  }
  
  .header-actions {
    display: flex;
    align-items: center;
  }
}

.progress-card {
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
    
    .progress-summary {
      color: #606266;
    }
  }
  
  .progress-footer {
    display: flex;
    justify-content: space-between;
    margin-top: 8px;
    font-size: 14px;
    
    .danger {
      color: #f56c6c;
      font-weight: 600;
    }
    
    .warning {
      color: #e6a23c;
      font-weight: 600;
    }
    
    .normal {
      color: #67c23a;
    }
  }
}

.amount-text {
  font-weight: 600;
  color: #409eff;
}
</style>
