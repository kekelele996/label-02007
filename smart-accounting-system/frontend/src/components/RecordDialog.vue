<template>
  <el-dialog v-model="visible" :title="props.record ? '编辑记录' : '记一笔'" width="500px" @close="resetForm">
    <el-alert
      v-if="budgetWarning.show"
      :type="budgetWarning.type"
      :title="budgetWarning.title"
      :description="budgetWarning.description"
      :closable="false"
      style="margin-bottom: 16px"
    />
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
      <el-form-item label="类型" prop="type">
        <el-radio-group v-model="form.type" @change="handleTypeChange">
          <el-radio-button :value="1">收入</el-radio-button>
          <el-radio-button :value="2">支出</el-radio-button>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="分类" prop="categoryId">
        <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
          <el-option v-for="cat in filteredCategories" :key="cat.id" :label="cat.name" :value="cat.id">
            <el-icon><component :is="cat.icon || 'Wallet'" /></el-icon>
            <span style="margin-left: 8px">{{ cat.name }}</span>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="金额" prop="amount">
        <el-input-number v-model="form.amount" :min="0.01" :precision="2" :step="10" style="width: 100%" />
      </el-form-item>
      <el-form-item label="日期" prop="recordDate">
        <el-date-picker v-model="form.recordDate" type="date" placeholder="选择日期" 
          value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注信息（选填）" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getCategories } from '@/api/category'
import { createRecord, updateRecord } from '@/api/record'
import { checkBudgetWarning } from '@/api/budget'

const props = defineProps({ record: Object })
const emit = defineEmits(['update:modelValue', 'success'])

const visible = defineModel({ type: Boolean, default: false })
const formRef = ref()
const submitting = ref(false)
const categories = ref([])
const budgetWarning = ref({
  show: false,
  type: 'warning',
  title: '',
  description: ''
})

const form = ref({
  type: 2,
  categoryId: null,
  amount: null,
  recordDate: dayjs().format('YYYY-MM-DD'),
  remark: ''
})

const rules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  recordDate: [{ required: true, message: '请选择日期', trigger: 'change' }]
}

const filteredCategories = computed(() => categories.value.filter(c => c.type === form.value.type))

const loadCategories = async () => {
  categories.value = await getCategories()
}

const handleTypeChange = () => {
  form.value.categoryId = null
}

const resetForm = () => {
  form.value = {
    type: 2,
    categoryId: null,
    amount: null,
    recordDate: dayjs().format('YYYY-MM-DD'),
    remark: ''
  }
  budgetWarning.value = {
    show: false,
    type: 'warning',
    title: '',
    description: ''
  }
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  await formRef.value.validate()
  
  if (!props.record && form.value.type === 2 && form.value.amount) {
    const recordMonth = form.value.recordDate.substring(0, 7)
    const result = await checkBudgetWarning(recordMonth, form.value.amount)
    
    if (result.warningType !== 'NONE') {
      if (result.warningType === 'OVER') {
        budgetWarning.value = {
          show: true,
          type: 'error',
          title: '⚠️ 预算超支警告',
          description: `添加这笔支出后，本月总支出将达到 ¥${Number(result.newTotal).toFixed(2)}，超出预算 ¥${Number(result.newTotal - result.budgetAmount).toFixed(2)}`
        }
      } else if (result.warningType === 'WARNING') {
        budgetWarning.value = {
          show: true,
          type: 'warning',
          title: '⚡ 预算预警',
          description: `添加这笔支出后，本月总支出将达到 ¥${Number(result.newTotal).toFixed(2)}，已达到预算的 ${Number(result.newPercentage).toFixed(1)}%`
        }
      }
      
      try {
        await ElMessageBox.confirm('是否继续提交？', '预算提示', {
          confirmButtonText: '继续提交',
          cancelButtonText: '取消',
          type: result.warningType === 'OVER' ? 'error' : 'warning'
        })
      } catch {
        return
      }
    }
  }
  
  submitting.value = true
  try {
    if (props.record) {
      await updateRecord(props.record.id, form.value)
      ElMessage.success('修改成功')
    } else {
      await createRecord(form.value)
      ElMessage.success('添加成功')
    }
    visible.value = false
    emit('success')
  } finally {
    submitting.value = false
  }
}

watch(visible, (val) => {
  if (val) {
    loadCategories()
    if (props.record) {
      form.value = {
        type: props.record.type,
        categoryId: props.record.categoryId,
        amount: Number(props.record.amount),
        recordDate: props.record.recordDate,
        remark: props.record.remark || ''
      }
    }
  }
})
</script>
