<template>
  <div class="categories-page">
    <el-row :gutter="16">
      <el-col :span="12">
        <div class="card">
          <div class="card-header">
            <h3>收入分类</h3>
            <el-button type="primary" size="small" @click="handleAdd(1)">
              <el-icon><Plus /></el-icon>添加
            </el-button>
          </div>
          <div class="category-list">
            <div v-for="item in incomeCategories" :key="item.id" class="category-item">
              <div class="category-info">
                <el-icon class="category-icon income"><component :is="item.icon || 'Wallet'" /></el-icon>
                <span>{{ item.name }}</span>
              </div>
              <div class="category-actions">
                <el-button type="primary" link size="small" @click="handleEdit(item)">编辑</el-button>
                <el-popconfirm title="确定删除此分类?" @confirm="handleDelete(item.id)">
                  <template #reference>
                    <el-button type="danger" link size="small">删除</el-button>
                  </template>
                </el-popconfirm>
              </div>
            </div>
            <div v-if="!incomeCategories.length" class="empty-state">暂无收入分类</div>
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="card">
          <div class="card-header">
            <h3>支出分类</h3>
            <el-button type="primary" size="small" @click="handleAdd(2)">
              <el-icon><Plus /></el-icon>添加
            </el-button>
          </div>
          <div class="category-list">
            <div v-for="item in expenseCategories" :key="item.id" class="category-item">
              <div class="category-info">
                <el-icon class="category-icon expense"><component :is="item.icon || 'ShoppingCart'" /></el-icon>
                <span>{{ item.name }}</span>
              </div>
              <div class="category-actions">
                <el-button type="primary" link size="small" @click="handleEdit(item)">编辑</el-button>
                <el-popconfirm title="确定删除此分类?" @confirm="handleDelete(item.id)">
                  <template #reference>
                    <el-button type="danger" link size="small">删除</el-button>
                  </template>
                </el-popconfirm>
              </div>
            </div>
            <div v-if="!expenseCategories.length" class="empty-state">暂无支出分类</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-dialog v-model="dialogVisible" :title="editingCategory ? '编辑分类' : '添加分类'" width="400px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="图标">
          <el-select v-model="form.icon" placeholder="选择图标">
            <el-option v-for="icon in iconOptions" :key="icon" :label="icon" :value="icon">
              <el-icon><component :is="icon" /></el-icon>
              <span style="margin-left: 8px">{{ icon }}</span>
            </el-option>
          </el-select>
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
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCategories, createCategory, updateCategory, deleteCategory } from '@/api/category'

const categories = ref([])
const dialogVisible = ref(false)
const editingCategory = ref(null)
const submitting = ref(false)
const formRef = ref()

const form = ref({ name: '', icon: '', type: 1 })
const rules = { name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }] }

const iconOptions = ['Wallet', 'Trophy', 'TrendCharts', 'Suitcase', 'Plus', 'Bowl', 'Van', 'ShoppingCart', 'Film', 'House', 'FirstAidKit', 'Reading', 'MoreFilled', 'CreditCard', 'Present', 'Money', 'Coin', 'GoodsFilled', 'Ticket', 'Phone']

const incomeCategories = computed(() => categories.value.filter(c => c.type === 1))
const expenseCategories = computed(() => categories.value.filter(c => c.type === 2))

const loadCategories = async () => {
  categories.value = await getCategories()
}

const handleAdd = (type) => {
  editingCategory.value = null
  form.value = { name: '', icon: '', type }
  dialogVisible.value = true
}

const handleEdit = (item) => {
  editingCategory.value = item
  form.value = { name: item.name, icon: item.icon, type: item.type }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (editingCategory.value) {
      await updateCategory(editingCategory.value.id, form.value)
      ElMessage.success('修改成功')
    } else {
      await createCategory(form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadCategories()
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (id) => {
  await deleteCategory(id)
  ElMessage.success('删除成功')
  loadCategories()
}

onMounted(loadCategories)
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  
  h3 { margin: 0; font-size: 16px; }
}

.category-list {
  max-height: 500px;
  overflow-y: auto;
}

.category-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 8px;
  background: #f5f7fa;
  transition: background 0.2s;
  
  &:hover { background: #e8f4ff; }
}

.category-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.category-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  
  &.income { background: #e8f5e9; color: #67c23a; }
  &.expense { background: #ffebee; color: #f56c6c; }
}
</style>
