<template>
  <div class="dashboard-container">
    <el-row :gutter="20" class="dashboard-row">
      <el-col :xs="24" :sm="12" :span="6">
        <el-card class="box-card">
          <div class="stat-float">
            <img src="@/assets/wd.png" class="stat-logo" />
            <div class="stat-block">
              <div class="stat-name">心飞软件 · 武汉</div>
              <div class="stat-sub">湖北省/武汉市/东湖高新区/研发中心</div>
            </div>
            <div class="stat-block">
              <div class="stat-num">6</div>
              <div class="stat-sub">下属机构</div>
            </div>
            <div class="stat-block">
              <div class="stat-num">128</div>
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
              <div class="stat-num stat-num-danger">12</div>
              <div class="stat-sub">待授权角色</div>
            </div>
            <img src="@/assets/qjdb.png" class="stat-logo stat-logo-offset" />
            <div class="stat-block">
              <div class="stat-num stat-num-danger">37</div>
              <div class="stat-sub">今日越权拒绝</div>
            </div>
            <img src="@/assets/pjdb.png" class="stat-logo stat-logo-offset" />
            <div class="stat-block">
              <div class="stat-num stat-num-danger">8</div>
              <div class="stat-sub">未读消息</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <!-- 登录趋势 / 登录地域分布-->
    <el-row :gutter="20" class="dashboard-row">
      <el-col :xs="24" :sm="12">
        <el-card class="hots">
          <template #header>
            <span class="header-title">登录趋势</span>
          </template>
          <div ref="chartRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12">
        <el-card class="hots">
          <template #header>
            <span class="header-title">登录地域分布</span>
          </template>
          <div ref="mapRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>
    <!-- 登录趋势 / 登录地域分布 /-->
    <!-- 作业信息 -->
    <el-card class="hots">
      <template #header>
        <span class="header-title">账号与权限概况</span>
      </template>
      <div class="work-float">
        <el-card class="box-card work-card">
          <div>
            <span class="work-num">128</span>
            <br />账号总数
          </div>
          <div class="work-item">
            <span class="work-num">121</span>
            <br />启用中
          </div>
          <div class="work-item">
            <span class="work-num">7</span>
            <br />已停用
          </div>
        </el-card>
        <el-card class="box-card work-card" shadow="hover">
          <div>
            <span class="work-num">12</span>
            <br />角色总数
          </div>
          <div class="work-item">
            <span class="work-num">94</span>
            <br />绑定用户
          </div>
          <div class="work-item">
            <span class="work-num">12</span>
            <br />待授权
          </div>
        </el-card>
        <el-card class="box-card work-card" shadow="hover">
          <div>
            <span class="work-num">46</span>
            <br />接口总数
          </div>
          <div class="work-item">
            <span class="work-num">9</span>
            <br />对外开放
          </div>
          <div class="work-item">
            <span class="work-num">37</span>
            <br />需鉴权
          </div>
        </el-card>
        <el-card class="box-card work-card" shadow="hover">
          <div>
            <span class="work-num">12</span>
            <br />接入应用
          </div>
          <div class="work-item">
            <span class="work-num">11</span>
            <br />在线
          </div>
          <div class="work-item">
            <span class="work-num">1</span>
            <br />停用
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
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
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
    tooltip: { trigger: 'item', formatter: '{b}<br/>登录 {c} 人次' },
    // geo + map 组合下必须给 visualMap，否则区域不上色只剩底图轮廓
    visualMap: {
      min: 0,
      max: 900,
      left: 10,
      bottom: 10,
      text: ['高', '低'],
      calculable: true,
      inRange: { color: ['#fdebe6', '#f6b9a8', '#e05635'] },
      textStyle: { color: '#606266', fontSize: 12 }
    },
    geo: {
      map: 'china',
      roam: true,
      label: {
        show: true,
        color: 'rgba(0, 0, 0, 0.45)',
        fontSize: 11
      },
      itemStyle: {
        areaColor: '#f5f6fa',
        borderColor: 'rgba(0, 0, 0, 0.15)',
        emphasis: {
          areaColor: '#f6b9a8',
          shadowOffsetX: 0,
          shadowOffsetY: 0,
          shadowBlur: 20,
          borderWidth: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    },
    series: [
      {
        name: '登录人次',
        type: 'map',
        geoIndex: 0,
        data: [
          { name: '湖北', value: 810 },
          { name: '上海', value: 142 },
          { name: '黑龙江', value: 44 },
          { name: '广东', value: 92 },
          { name: '四川', value: 453 },
          { name: '北京', value: 268 },
          { name: '浙江', value: 196 },
          { name: '江苏', value: 174 }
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
        name: '角色分布',
        type: 'pie',
        radius: [20, 110],
        center: ['60%', '40%'],
        roseType: 'radius',
        label: { show: false },
        emphasis: { label: { show: true } },
        data: [
          { value: 7, name: '超级管理员' },
          { value: 6, name: '系统管理员' },
          { value: 5, name: '安全审计员' },
          { value: 4, name: '应用开发者' },
          { value: 3, name: '部门主管' },
          { value: 2, name: '短信运营' },
          { value: 1, name: '只读观察员' }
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
        name: '每月登录人次',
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
  /* 固定 400px 会小于“卡片头 + 内边距 + 图表 337px”，出现内部滚动条 */
  min-height: 400px;
  position: relative;

  .header-title {
    color: #97a8be;
  }
}
</style>
