<template>
  <div class="block">
    <el-timeline>
      <el-timeline-item
        v-for="(item,index) of timeline"
        :key="index"
        :timestamp="item.createTime"
        placement="top"
      >
        <el-card>
          <p>
            <el-icon><Link /></el-icon>
            {{ $t('table.loginLog.requestIp') }}：{{ item.requestIp }}
          </p>
          <p>
            <el-icon><Location /></el-icon>
            {{ $t('table.loginLog.location') }}：{{ item.location }}
          </p>
          <p>
            <el-icon><QuestionFilled /></el-icon>
            {{ $t('table.loginLog.browser') }}：{{ item.browser }}
          </p>
          <p>
            <el-icon><Monitor /></el-icon>
            {{ $t('table.loginLog.operatingSystem') }}：{{ item.operatingSystem }}
          </p>
        </el-card>
      </el-timeline-item>
    </el-timeline>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：登录日志时间线（迁移自 Vue 2 Timeline；el-icon-xxx 类名改 Element Plus 图标组件）
 */
import { ref, onMounted } from 'vue'
import { Link, Location, QuestionFilled, Monitor } from '@element-plus/icons-vue'
import loginLogApi from '@/api/LoginLog'

const props = withDefaults(
  defineProps<{
    user?: any
  }>(),
  {
    user: () => ({})
  }
)

const timeline = ref<any[]>([])

function getTimeLine() {
  loginLogApi
    .page({ current: 1, size: 10, userId: props.user.id })
    .then((response: any) => {
      const res = response.data
      timeline.value = res.data.records
    })
}

onMounted(() => {
  getTimeLine()
})
</script>
<style lang="scss" scoped>
.el-card.is-always-shadow {
  box-shadow: none;
}
.el-card {
  border: 1px solid #f1f1f1;
  border-radius: 2px;
}
</style>
