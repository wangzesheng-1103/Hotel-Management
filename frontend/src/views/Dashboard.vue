<template>
  <div class="dashboard">
    <h2 class="page-title">营收数据看板</h2>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="statistics-cards">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon :size="40" class="stat-icon" color="#409eff">
              <House />
            </el-icon>
            <div class="stat-info">
              <div class="stat-label">总房间数</div>
              <div class="stat-value">{{ statistics.totalRooms || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon :size="40" class="stat-icon" color="#67c23a">
              <Check />
            </el-icon>
            <div class="stat-info">
              <div class="stat-label">空闲房间</div>
              <div class="stat-value">{{ statistics.availableRooms || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon :size="40" class="stat-icon" color="#e6a23c">
              <User />
            </el-icon>
            <div class="stat-info">
              <div class="stat-label">已入住</div>
              <div class="stat-value">{{ statistics.occupiedRooms || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon :size="40" class="stat-icon" color="#f56c6c">
              <TrendCharts />
            </el-icon>
            <div class="stat-info">
              <div class="stat-label">入住率</div>
              <div class="stat-value">{{ statistics.occupancyRate || 0 }}%</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 收入统计 -->
    <el-row :gutter="20" class="revenue-cards">
      <el-col :xs="24" :sm="12" :md="8">
        <el-card>
          <template #header>
            <span>今日订单</span>
          </template>
          <div class="revenue-value">{{ statistics.todayOrders || 0 }}</div>
          <div class="revenue-label">笔</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="8">
        <el-card>
          <template #header>
            <span>今日收入</span>
          </template>
          <div class="revenue-value">¥{{ statistics.todayRevenue || 0 }}</div>
          <div class="revenue-label">元</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="8">
        <el-card>
          <template #header>
            <span>本月收入</span>
          </template>
          <div class="revenue-value">¥{{ statistics.monthRevenue || 0 }}</div>
          <div class="revenue-label">元</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 收入趋势图 -->
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>近7天收入趋势</span>
          </template>
          <div ref="chartRef" style="height: 400px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { dashboardApi } from '@/api'
import { ElMessage } from 'element-plus'

const statistics = ref({})
const chartRef = ref(null)
let chartInstance = null

const loadStatistics = async () => {
  try {
    const data = await dashboardApi.getStatistics()
    statistics.value = data
    await nextTick()
    initChart()
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const initChart = () => {
  if (!chartRef.value) return

  if (chartInstance) {
    chartInstance.dispose()
  }

  chartInstance = echarts.init(chartRef.value)

  const revenueData = statistics.value.revenueData || []
  const dates = revenueData.map(item => item.date.substring(5))
  const revenues = revenueData.map(item => item.revenue)

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}<br/>收入: ¥{c}'
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value',
      name: '收入(元)',
      axisLabel: {
        formatter: '¥{value}'
      }
    },
    series: [
      {
        name: '收入',
        type: 'line',
        data: revenues,
        smooth: true,
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
            ]
          }
        },
        itemStyle: {
          color: '#409eff'
        }
      }
    ],
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    }
  }

  chartInstance.setOption(option)
}

onMounted(() => {
  loadStatistics()
  window.addEventListener('resize', () => {
    if (chartInstance) {
      chartInstance.resize()
    }
  })
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.page-title {
  margin-bottom: 20px;
  font-size: 24px;
  color: #303133;
}

.statistics-cards {
  margin-bottom: 20px;
}

.stat-card {
  height: 100%;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.revenue-cards {
  margin-bottom: 20px;
}

.revenue-value {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
  margin: 10px 0;
}

.revenue-label {
  font-size: 14px;
  color: #909399;
}
</style>

