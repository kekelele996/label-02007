<template>
  <div class="records-page">
    <div class="card">
      <div class="card-header">
        <el-form :inline="true" :model="queryForm" class="filter-form">
          <el-form-item label="类型">
            <el-select v-model="queryForm.type" placeholder="全部" clearable style="width: 100px">
              <el-option label="收入" :value="1" />
              <el-option label="支出" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="日期">
            <el-date-picker v-model="dateRange" type="daterange" range-separator="至" 
              start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadRecords">查询</el-button>
          </el-form-item>
        </el-form>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>记一笔
        </el-button>
      </div>

      <el-table :data="records" stripe v-loading="loading" style="width: 100%">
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
              {{ row.type === 1 ? '+' : '-' }}¥{{ Number(row.amount).toFixed(2) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" min-width="120">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-popconfirm title="确定删除此记录?" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination v-model:current-page="queryForm.current" v-model:page-size="queryForm.size"
        :total="total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next"
        @change="loadRecords" style="margin-top: 16px; justify-content: flex-end" />
    </div>

    <RecordDialog v-model="dialogVisible" :record="currentRecord" @success="loadRecords" />
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getRecords, deleteRecord } from '@/api/record'
import RecordDialog from '@/components/RecordDialog.vue'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const currentRecord = ref(null)
const dateRange = ref([])

const queryForm = ref({
  current: 1,
  size: 10,
  type: null,
  startDate: null,
  endDate: null
})

watch(dateRange, (val) => {
  queryForm.value.startDate = val?.[0] || null
  queryForm.value.endDate = val?.[1] || null
})

const loadRecords = async () => {
  loading.value = true
  try {
    const res = await getRecords(queryForm.value)
    records.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  currentRecord.value = null
  dialogVisible.value = true
}

const handleEdit = (row) => {
  currentRecord.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = async (id) => {
  await deleteRecord(id)
  ElMessage.success('删除成功')
  loadRecords()
}

onMounted(loadRecords)
</script>

<style lang="scss" scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}

.filter-form {
  :deep(.el-form-item) {
    margin-bottom: 0;
  }
}
</style>
