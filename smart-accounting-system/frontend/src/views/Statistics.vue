<template>
  <div class="statistics-page">
    <!-- 顶部筛选区 -->
    <div class="filter-section">
      <div class="filter-left">
        <el-icon class="filter-icon"><DataAnalysis /></el-icon>
        <span class="filter-title">统计报表</span>
      </div>
      <div class="filter-right">
        <el-date-picker 
          v-model="dateRange" 
          type="daterange" 
          range-separator="至"
          start-placeholder="开始日期" 
          end-placeholder="结束日期" 
          value-format="YYYY-MM-DD"
          :shortcuts="dateShortcuts"
          @change="loadData" 
        />
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="8">
        <div class="stat-card income">
          <div class="stat-icon">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ formatMoney(summary.totalIncome) }}</div>
            <div class="stat-label">总收入</div>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card expense">
          <div class="stat-icon">
            <el-icon><Goods /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ formatMoney(summary.totalExpense) }}</div>
            <div class="stat-label">总支出</div>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card balance" :class="{ negative: summary.balance < 0 }">
          <div class="stat-icon">
            <el-icon><Wallet /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ formatMoney(summary.balance) }}</div>
            <div class="stat-label">结余</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 饼图区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-header">
            <span class="chart-title">收入分类占比</span>
            <el-tag type="success" size="small">收入</el-tag>
          </div>
          <div ref="incomePieRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-header">
            <span class="chart-title">支出分类占比</span>
            <el-tag type="danger" size="small">支出</el-tag>
          </div>
          <div ref="expensePieRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 趋势图 -->
    <div class="chart-card trend-card">
      <div class="chart-header">
        <span class="chart-title">收支趋势</span>
        <div class="legend-custom">
          <span class="legend-item income"><i></i>收入</span>
          <span class="legend-item expense"><i></i>支出</span>
        </div>
      </div>
      <div ref="trendRef" class="chart-container trend-chart"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import { getSummary, getCategoryStats, getTrendStats } from '@/api/statistics'

const dateRange = ref([
  dayjs().startOf('month').format('YYYY-MM-DD'),
  dayjs().endOf('month').format('YYYY-MM-DD')
])

const dateShortcuts = [
  { text: '本周', value: () => [dayjs().startOf('week').format('YYYY-MM-DD'), dayjs().endOf('week').format('YYYY-MM-DD')] },
  { text: '本月', value: () => [dayjs().startOf('month').format('YYYY-MM-DD'), dayjs().endOf('month').format('YYYY-MM-DD')] },
  { text: '近三月', value: () => [dayjs().subtract(3, 'month').format('YYYY-MM-DD'), dayjs().format('YYYY-MM-DD')] },
  { text: '今年', value: () => [dayjs().startOf('year').format('YYYY-MM-DD'), dayjs().endOf('year').format('YYYY-MM-DD')] }
]

const summary = ref({ totalIncome: 0, totalExpense: 0, balance: 0 })
const incomePieRef = ref()
const expensePieRef = ref()
const trendRef = ref()

let incomeChart, expenseChart, trendChart

const formatMoney = (val) => Number(val || 0).toFixed(2)

const loadData = async () => {
  const [startDate, endDate] = dateRange.value || []
  
  summary.value = await getSummary({ startDate, endDate })
  
  const incomeStats = await getCategoryStats({ type: 1, startDate, endDate })
  const expenseStats = await getCategoryStats({ type: 2, startDate, endDate })
  const trendData = await getTrendStats({ startDate, endDate })
  
  renderPieChart(incomeChart, incomeStats, ['#95de64', '#73d13d', '#52c41a', '#389e0d', '#237804'])
  renderPieChart(expenseChart, expenseStats, ['#ff7875', '#ff4d4f', '#f5222d', '#cf1322', '#a8071a'])
  renderTrendChart(trendData)
}

const renderPieChart = (chart, data, colors) => {
  const chartData = data.map(item => ({
    name: item.categoryName,
    value: Number(item.totalAmount)
  }))
  
  chart.setOption({
    tooltip: { 
      trigger: 'item', 
      formatter: '{b}<br/>金额: ¥{c}<br/>占比: {d}%',
      backgroundColor: 'rgba(255,255,255,0.95)',
      borderColor: '#eee',
      borderWidth: 1,
      textStyle: { color: '#333' }
    },
    color: colors,
    series: [{
      type: 'pie',
      radius: ['45%', '75%'],
      center: ['50%', '55%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{b}', fontSize: 12 },
      labelLine: { show: true, length: 10, length2: 15 },
      data: chartData.length ? chartData : [{ name: '暂无数据', value: 0, itemStyle: { color: '#e0e0e0' } }],
      emphasis: { 
        itemStyle: { shadowBlur: 20, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.2)' },
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      }
    }]
  })
}

const renderTrendChart = (data) => {
  const dates = data.map(d => d.date)
  const incomes = data.map(d => Number(d.income))
  const expenses = data.map(d => Number(d.expense))
  
  trendChart.setOption({
    tooltip: { 
      trigger: 'axis',
      backgroundColor: 'rgba(255,255,255,0.95)',
      borderColor: '#eee',
      borderWidth: 1,
      textStyle: { color: '#333' },
      formatter: (params) => {
        let result = `<div style="font-weight:600;margin-bottom:8px">${params[0].axisValue}</div>`
        params.forEach(p => {
          result += `<div style="display:flex;align-items:center;gap:8px;margin:4px 0">
            <span style="width:10px;height:10px;border-radius:50%;background:${p.color}"></span>
            <span>${p.seriesName}: ¥${p.value.toFixed(2)}</span>
          </div>`
        })
        return result
      }
    },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: { 
      type: 'category', 
      data: dates,
      axisLine: { lineStyle: { color: '#e0e0e0' } },
      axisLabel: { color: '#666' }
    },
    yAxis: { 
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#f0f0f0', type: 'dashed' } },
      axisLabel: { color: '#666', formatter: '¥{value}' }
    },
    series: [
      { 
        name: '收入', 
        type: 'line', 
        data: incomes, 
        smooth: true, 
        symbol: 'circle',
        symbolSize: 8,
        itemStyle: { color: '#52c41a' },
        lineStyle: { width: 3 },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(82, 196, 26, 0.3)' },
          { offset: 1, color: 'rgba(82, 196, 26, 0.05)' }
        ])}
      },
      { 
        name: '支出', 
        type: 'line', 
        data: expenses, 
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        itemStyle: { color: '#ff4d4f' },
        lineStyle: { width: 3 },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(255, 77, 79, 0.3)' },
          { offset: 1, color: 'rgba(255, 77, 79, 0.05)' }
        ])}
      }
    ]
  })
}

onMounted(() => {
  incomeChart = echarts.init(incomePieRef.value)
  expenseChart = echarts.init(expensePieRef.value)
  trendChart = echarts.init(trendRef.value)
  loadData()
  
  window.addEventListener('resize', () => {
    incomeChart?.resize()
    expenseChart?.resize()
    trendChart?.resize()
  })
})

onUnmounted(() => {
  incomeChart?.dispose()
  expenseChart?.dispose()
  trendChart?.dispose()
})
</script>

<style lang="scss" scoped>
.statistics-page {
  padding: 0;
}

.filter-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: #fff;
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.filter-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.filter-icon {
  font-size: 24px;
  color: #409eff;
}

.filter-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 24px;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  transition: transform 0.3s, box-shadow 0.3s;
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  }
  
  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28px;
    margin-right: 16px;
  }
  
  .stat-content {
    flex: 1;
  }
  
  .stat-value {
    font-size: 28px;
    font-weight: 700;
    margin-bottom: 4px;
  }
  
  .stat-label {
    font-size: 14px;
    color: #909399;
  }
  
  &.income {
    .stat-icon { background: linear-gradient(135deg, #95de64 0%, #52c41a 100%); color: #fff; }
    .stat-value { color: #52c41a; }
  }
  
  &.expense {
    .stat-icon { background: linear-gradient(135deg, #ff7875 0%, #ff4d4f 100%); color: #fff; }
    .stat-value { color: #ff4d4f; }
  }
  
  &.balance {
    .stat-icon { background: linear-gradient(135deg, #69c0ff 0%, #1890ff 100%); color: #fff; }
    .stat-value { color: #1890ff; }
    
    &.negative .stat-value { color: #ff4d4f; }
  }
}

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.chart-container {
  height: 280px;
}

.trend-card {
  .chart-container {
    height: 320px;
  }
}

.legend-custom {
  display: flex;
  gap: 16px;
  
  .legend-item {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    color: #606266;
    
    i {
      width: 12px;
      height: 12px;
      border-radius: 3px;
    }
    
    &.income i { background: #52c41a; }
    &.expense i { background: #ff4d4f; }
  }
}
</style>
