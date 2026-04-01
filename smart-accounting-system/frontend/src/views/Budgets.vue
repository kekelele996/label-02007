<template>
  <div class="budgets">
    <div class="card">
      <div class="card-header">
        <h3>预算管理</h3>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增预算
        </el-button>
      </div>

      <el-form :inline="true" :model="searchForm">
        <el-form-item label="月份">
          <el-date-picker
            v-model="searchForm.budgetMonth"
            type="month"
            placeholder="选择月份"
            value-format="YYYY-MM"
            @change="loadData"
          />
        </el-form-item>
      </el-form>

      <el-table :data="budgetList" stripe style="width: 100%">
        <el-table-column prop="budgetMonth" label="月份" width="120" />
        <el-table-column prop="categoryName" label="预算类型" width="120">
          <template #default="{ row }">
            <el-tag :type="row.categoryId ? 'info' : 'primary'" size="small">
              {{ row.categoryName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="预算金额" width="150">
          <template #default="{ row }">
            <span class="amount">¥{{ formatMoney(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editMode ? '编辑预算' : '新增预算'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="预算月份" prop="budgetMonth">
          <el-date-picker
            v-model="form.budgetMonth"
            type="month"
            placeholder="选择月份"
            value-format="YYYY-MM"
            style="width: 100%"
            :disabled="editMode"
          />
        </el-form-item>
        <el-form-item label="预算类型" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="选择预算类型" style="width: 100%">
            <el-option :label="'总预算'" :value="null" />
            <el-option v-for="cat in expenseCategories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="预算金额" prop="amount">
          <el-input-number v-model="form.amount" :min="0.01" :precision="2" :step="100" style="width: 100%" />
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
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getBudgets, createBudget, updateBudget, deleteBudget } from '@/api/budget'
import { getCategories } from '@/api/category'

const searchForm = ref({
  budgetMonth: null
})

const budgetList = ref([])
const expenseCategories = ref([])
const dialogVisible = ref(false)
const editMode = ref(false)
const editingId = ref(null)
const formRef = ref()
const submitting = ref(false)

const form = ref({
  budgetMonth: dayjs().format('YYYY-MM'),
  categoryId: null,
  amount: null
})

const rules = {
  budgetMonth: [{ required: true, message: '请选择预算月份', trigger: 'change' }],
  amount: [{ required: true, message: '请输入预算金额', trigger: 'blur' }]
}

const formatMoney = (val) => {
  return Number(val || 0).toFixed(2)
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const loadData = async () => {
  budgetList.value = await getBudgets(searchForm.value.budgetMonth)
  budgetList.value.forEach(item => {
    item.categoryName = item.categoryId ? '分类预算' : '总预算'
  })
}

const loadCategories = async () => {
  const categories = await getCategories(2)
  expenseCategories.value = categories
}

const handleAdd = () => {
  editMode.value = false
  editingId.value = null
  form.value = {
    budgetMonth: dayjs().format('YYYY-MM'),
    categoryId: null,
    amount: null
  }
  formRef.value?.resetFields()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  editMode.value = true
  editingId.value = row.id
  form.value = {
    budgetMonth: row.budgetMonth,
    categoryId: row.categoryId,
    amount: Number(row.amount)
  }
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该预算吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteBudget(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {
  }
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (editMode.value) {
      await updateBudget(editingId.value, form.value)
      ElMessage.success('修改成功')
    } else {
      await createBudget(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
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
    font-size: 16px;
    color: #303133;
  }
}

.amount {
  font-weight: 600;
  color: #409eff;
}
</style>
