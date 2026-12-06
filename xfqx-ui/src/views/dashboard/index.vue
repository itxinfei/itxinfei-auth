<template>
  <div class="dashboard-container">
    <el-row :gutter="20" class="dashboard-row">
      <el-col :xs="24" :sm="12" :span="6">
        <el-card class="box-card">
          <div class="stat-float">
            <img src="@/assets/wd.png" class="stat-logo" />
            <div class="stat-block">
              <div class="stat-name">昌平网点</div>
              <div class="stat-sub">北京省/北京市/昌平区/金燕龙</div>
            </div>
            <div class="stat-block">
              <div class="stat-num">0</div>
              <div class="stat-sub">下属机构</div>
            </div>
            <div class="stat-block">
              <div class="stat-num">120</div>
              <div class="stat-sub">系统员工</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :span="6">
        <el-card class="box-card">
          <div class="stat-float">
            <img src="@/assets/dfpzy.png" class="stat-logo stat-logo-offset" />
            <div class="stat-block">
              <div class="stat-num stat-num-danger">65</div>
              <div class="stat-sub">待分配作业范围</div>
            </div>
            <img src="@/assets/qjdb.png" class="stat-logo stat-logo-offset" />
            <div class="stat-block">
              <div class="stat-num stat-num-danger">3456</div>
              <div class="stat-sub">取件待办</div>
            </div>
            <img src="@/assets/pjdb.png" class="stat-logo stat-logo-offset" />
            <div class="stat-block">
              <div class="stat-num stat-num-danger">120</div>
              <div class="stat-sub">派件待办</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <!-- 订单总量 订单分布-->
    <el-row :gutter="20" class="dashboard-row">
      <el-col :xs="24" :sm="12">
        <el-card class="hots">
          <template #header>
            <span class="header-title">订单总量</span>
          </template>
          <div ref="chartRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12">
        <el-card class="hots">
          <template #header>
            <span class="header-title">订单分布</span>
          </template>
          <div ref="mapRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>
    <!-- 订单总量 订单分布 /-->
    <!-- 作业信息 -->
    <el-card class="hots">
      <template #header>
        <span class="header-title">作业信息</span>
      </template>
      <div class="work-float">
        <el-card class="box-card work-card">
          <div>
            <span class="work-num">300</span>
            <br />取件任务
          </div>
          <div class="work-item">
            <span class="work-num">300</span>
            <br />仓库任务
          </div>
          <div class="work-item">
            <span class="work-num">300</span>
            <br />派件任务
          </div>
        </el-card>
        <el-card class="box-card work-card" shadow="hover">
          <div>
            <span class="work-num">300</span>
            <br />取件任务待派遣
          </div>
          <div class="work-item">
            <span class="work-num">300</span>
            <br />仓库任务
          </div>
          <div class="work-item">
            <span class="work-num">300</span>
            <br />派件任务
          </div>
        </el-card>
        <el-card class="box-card work-card" shadow="hover">
          <div>
            <span class="work-num">300</span>
            <br />取件任务
          </div>
          <div class="work-item">
            <span class="work-num">300</span>
            <br />仓库任务
          </div>
          <div class="work-item">
            <span class="work-num">300</span>
            <br />派件任务
          </div>
        </el-card>
        <el-card class="box-card work-card" shadow="hover">
          <div>
            <span class="work-num">300</span>
            <br />取件任务
          </div>
          <div class="work-item">
            <span class="work-num">300</span>
            <br />仓库任务
          </div>
          <div class="work-item">
            <span class="work-num">300</span>
            <br />派件任务
          </div>
        </el-card>

        <div ref="pieRef" class="work-chart"></div>
      </div>
    </el-card>
    <!-- 作业信息 /-->
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfqx
 * 描述：工作台（迁移自 Vue 2 Dashboard；echarts 3 图表原样，内联 style 收进 class）
 */
import { onMounted, onBeforeUnmount, ref } from 'vue'
import echarts from 'echarts'
// @ts-ignore echarts 4 的地图注册副作用导入
import 'echarts/map/js/china.js'

const chartRef = ref<HTMLDivElement>()
const mapRef = ref<HTMLDivElement>()
const pieRef = ref<HTMLDivElement>()

let charts: any[] = []

function storeChart(el: HTMLDivElement | undefined, option: any) {
  if (!el) return
  const chart = echarts.init(el)
  chart.setOption(option)
  charts.push(chart)
}

function chinaConfigure() {
  storeChart(mapRef.value, {
    backgroundColor: '#fff',
    tooltip: {},
    geo: {
      map: 'china',
      roam: true,
      label: {
        show: true,
        textStyle: { color: 'rgba(0,0,0,0.4)' }
      },
      itemStyle: {
        borderColor: 'rgba(0, 0, 0, 0.2)',
        emphasis: {
          areaColor: null,
          shadowOffsetX: 0,
          shadowOffsetY: 0,
          shadowBlur: 20,
          borderWidth: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    },
    series: [
      { type: 'scatter', coordinateSystem: 'geo' },
      {
        name: '启动次数',
        type: 'map',
        geoIndex: 0,
        data: [
          { name: '北京', value: 599 },
          { name: '上海', value: 142 },
          { name: '黑龙江', value: 44 },
          { name: '深圳', value: 92 },
          { name: '湖北', value: 810 },
          { name: '四川', value: 453 }
        ]
      }
    ]
  })
}

function aa() {
  storeChart(pieRef.value, {
    title: { left: 'center' },
    series: [
      {
        name: '半径模式',
        type: 'pie',
        radius: [20, 110],
        center: ['60%', '40%'],
        roseType: 'radius',
        label: { show: false },
        emphasis: { label: { show: true } },
        data: [
          { value: 7, name: '待出库' },
          { value: 6, name: '未出库' },
          { value: 5, name: '已出库' },
          { value: 4, name: '已出库1' },
          { value: 3, name: '已出库2' },
          { value: 2, name: '已出库3' },
          { value: 1, name: '已出库4' }
        ]
      }
    ]
  })
}

onMounted(() => {
  storeChart(chartRef.value, {
    color: ['#f44'],
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    xAxis: [
      {
        type: 'category',
        data: [
          '1月',
          '2月',
          '3月',
          '4月',
          '5月',
          '6月',
          '7月',
          '8月',
          '9月',
          '10月',
          '11月',
          '12月'
        ],
        axisTick: { alignWithLabel: true }
      }
    ],
    yAxis: [{ type: 'value' }],
    series: [
      {
        name: '每月花费',
        type: 'bar',
        barWidth: '60%',
        data: [995, 666, 444, 858, 654, 236, 645, 546, 846, 225, 547, 356]
      }
    ]
  })
  chinaConfigure()
  aa()
  window.addEventListener('resize', resizeAll)
})

function resizeAll() {
  charts.forEach((c) => c.resize())
}

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeAll)
  charts.forEach((c) => c.dispose())
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  margin: 10px;
}

.dashboard-row {
  margin-top: 20px;
  margin-bottom: 20px;
}

.chart {
  height: 337px;
  margin: 0 auto;
}

.work-chart {
  height: 300px;
  margin: 0 auto;
}

.box-card {
  padding: 5px 10px;

  .header-title {
    color: #97a8be;
    font-size: 14px;
  }
}

.stat-float {
  display: flex;
  align-items: center;
  min-height: 60px;
  padding: 5px 20px;

  .stat-logo {
    height: 44px;
    width: auto;
  }

  .stat-logo-offset {
    margin-left: 10px;
    margin-top: 10px;
  }

  .stat-block {
    margin: 10px;
    float: none;
  }

  .stat-name {
    color: #333333;
  }

  .stat-num {
    color: #3681ff;
    text-align: center;
  }

  .stat-num-danger {
    color: #f04b30;
  }

  .stat-sub {
    color: #999999;
    font-size: 14px;
    margin-top: 5px;
  }
}

.work-float {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
}

.work-card {
  width: 120px;
  margin: 20px 5px;
}

.work-item {
  margin-top: 20px;
}

.work-num {
  color: #f04b30;
}

.hots {
  height: 400px;
  position: relative;

  .header-title {
    color: #97a8be;
  }
}
</style>
