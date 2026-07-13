<template>
  <div class="event-statistics-container">
    <!-- 搜索区域 -->
    <div class="search-wrap">
      <el-form
        :model="queryParams"
        ref="queryFormRef"
        :inline="true"
        label-width="80px"
      >
        <el-form-item label="日期范围" prop="dateRange">
          <el-date-picker
            v-model="queryParams.dateRange"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            clearable
            class="!w-240px"
          />
        </el-form-item>
        <el-form-item label="事务类型" prop="eventType">
          <el-select
            v-model="queryParams.eventType"
            placeholder="请选择事务类型"
            clearable
            class="!w-200px"
          >
            <el-option
              v-for="type in eventTypeList"
              :key="type"
              :label="type"
              :value="type"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="标签" prop="tag">
          <el-input
            v-model="queryParams.tag"
            placeholder="请输入标签"
            clearable
            class="!w-200px"
          />
        </el-form-item>
        <el-form-item label="统计维度" prop="dimension">
          <el-select v-model="queryParams.dimension" class="!w-200px">
            <el-option label="按事务类型" value="event_type" />
            <el-option label="按标签" value="tag" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <Icon icon="ep:search" class="mr-5px" /> 搜索
          </el-button>
          <el-button @click="resetQuery">
            <Icon icon="ep:refresh" class="mr-5px" /> 重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 统计结果区域 -->
    <div class="statistics-content">
      <!-- 操作按钮 -->
      <div class="table-toolbar">
        <el-button
          type="success"
          @click="handleExport"
          :loading="exportLoading"
          v-hasPermi="['fabaosi:event-record:export']"
        >
          <Icon icon="ep:download" class="mr-5px" /> 导出统计
        </el-button>
        <el-radio-group v-model="chartType" class="ml-20px">
          <el-radio-button label="bar">柱状图</el-radio-button>
          <el-radio-button label="line">折线图</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 统计表格 -->
      <el-table
        v-loading="loading"
        :data="statisticsList"
        :stripe="true"
        border
        style="margin-bottom: 20px"
      >
        <el-table-column label="序号" type="index" width="60" align="center" />
        <el-table-column label="统计维度" prop="name" align="center" min-width="150" />
        <el-table-column label="数量" prop="count" align="center" width="120" />
        <el-table-column label="占比" prop="percentage" align="center" width="120">
          <template #default="{ row }">
            {{ row.percentage.toFixed(2) }}%
          </template>
        </el-table-column>
      </el-table>

      <!-- 统计图表 -->
      <div class="chart-wrap" v-loading="loading">
        <div ref="chartRef" style="width: 100%; height: 500px"></div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts" name="FabaosiEventRecordStatistics">
import * as echarts from 'echarts'
import { getEventRecordStatistics, exportEventRecordStatistics, getDistinctEventTypes, EventRecordStatisticsVO } from '@/api/fabaosi/eventRecord'
import download from '@/utils/download'

defineOptions({ name: 'FabaosiEventRecordStatistics' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(false)
const exportLoading = ref(false)
const statisticsList = ref<EventRecordStatisticsVO[]>([])
const queryFormRef = ref()
const chartRef = ref<HTMLDivElement>()
const chartType = ref<'bar' | 'line'>('bar')
let chartInstance: echarts.ECharts | null = null
const eventTypeList = ref<string[]>([])

const queryParams = ref({
  startDate: undefined,
  endDate: undefined,
  dateRange: [] as string[],
  eventType: undefined,
  tag: undefined,
  dimension: 'event_type'
})

/** 加载事务类型列表 */
const loadEventTypes = async () => {
  try {
    eventTypeList.value = await getDistinctEventTypes()
  } catch (e) {
    eventTypeList.value = []
  }
}

/** 查询统计数据 */
const getStatistics = async () => {
  loading.value = true
  try {
    // 处理日期范围
    if (queryParams.value.dateRange && queryParams.value.dateRange.length === 2) {
      queryParams.value.startDate = queryParams.value.dateRange[0]
      queryParams.value.endDate = queryParams.value.dateRange[1]
    } else {
      queryParams.value.startDate = undefined
      queryParams.value.endDate = undefined
    }

    const data = await getEventRecordStatistics(queryParams.value)
    statisticsList.value = data
    renderChart(data)
  } finally {
    loading.value = false
  }
}

/** 渲染图表 */
const renderChart = (data: EventRecordStatisticsVO[]) => {
  if (!chartRef.value) return

  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }

  const names = data.map(item => item.name)
  const counts = data.map(item => item.count)

  const option: echarts.EChartsOption = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: function(params: any) {
        const item = params[0]
        return `${item.name}<br/>数量：${item.value}<br/>占比：${data[item.dataIndex].percentage.toFixed(2)}%`
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: names,
      axisLabel: {
        interval: 0,
        rotate: names.length > 10 ? 45 : 0
      }
    },
    yAxis: {
      type: 'value',
      name: '数量'
    },
    series: [
      {
        name: '数量',
        type: chartType.value,
        data: counts,
        itemStyle: {
          color: '#409EFF'
        },
        smooth: chartType.value === 'line',
        areaStyle: chartType.value === 'line' ? { opacity: 0.3 } : undefined
      }
    ]
  }

  chartInstance.setOption(option)
}

/** 搜索按钮操作 */
const handleQuery = () => {
  getStatistics()
}

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value?.resetFields()
  queryParams.value.dimension = 'event_type'
  handleQuery()
}

/** 导出操作 */
const handleExport = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true

    // 处理日期范围
    const exportParams: any = {
      eventType: queryParams.value.eventType,
      tag: queryParams.value.tag,
      dimension: queryParams.value.dimension
    }
    if (queryParams.value.dateRange && queryParams.value.dateRange.length === 2) {
      exportParams.startDate = queryParams.value.dateRange[0]
      exportParams.endDate = queryParams.value.dateRange[1]
    }

    const data = await exportEventRecordStatistics(exportParams)
    download.excel(data, '大事统计.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 监听图表类型变化 */
watch(chartType, () => {
  if (statisticsList.value.length > 0) {
    renderChart(statisticsList.value)
  }
})

/** 初始化 */
onMounted(() => {
  getStatistics()
  loadEventTypes()
})

/** 组件卸载时销毁图表 */
onUnmounted(() => {
  if (chartInstance) {
    chartInstance.dispose()
  }
})
</script>

<style scoped lang="scss">
.event-statistics-container {
  padding: 20px;
}

.search-wrap {
  margin-bottom: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 4px;
}

.statistics-content {
  padding: 20px;
  background: #fff;
  border-radius: 4px;

  .table-toolbar {
    margin-bottom: 16px;
    display: flex;
    align-items: center;
  }

  .chart-wrap {
    margin-top: 20px;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 4px;
  }
}

.ml-20px {
  margin-left: 20px;
}
</style>
