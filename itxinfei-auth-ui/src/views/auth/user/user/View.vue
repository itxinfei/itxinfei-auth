<template>
  <el-dialog :title="$t('common.view')" v-model="isVisible" :width="width" class="user-view">
    <el-row :gutter="10">
      <el-col :sm="24" :xs="24">
        <div class="img-wrapper">
          <el-avatar :key="user.avatar" :src="user.avatar" fit="fill">
            <el-avatar>{{ userAvatarChar(user.name) }}</el-avatar>
          </el-avatar>
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="10">
      <el-col :sm="12" :xs="24">
        <div class="view-item">
          <el-icon><User /></el-icon>
          <span>{{ $t('table.user.account') +'：' }}</span>
          {{ user.account }}
        </div>
      </el-col>
      <el-col :sm="12" :xs="24">
        <div class="view-item">
          <el-icon><Briefcase /></el-icon>
          <span>{{ $t('table.user.name') +'：' }}</span>
          {{ user.name }}
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="10">
      <el-col :sm="12" :xs="24">
        <div class="view-item">
          <el-icon><User /></el-icon>
          <span>{{ $t('table.user.email') +'：' }}</span>
          {{ user.email }}
        </div>
      </el-col>
      <el-col :sm="12" :xs="24">
        <div class="view-item">
          <el-icon><Briefcase /></el-icon>
          <span>{{ $t('table.user.mobile') +'：' }}</span>
          {{ user.mobile }}
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="10">
      <el-col :sm="12" :xs="24">
        <div class="view-item">
          <el-icon><Trophy /></el-icon>
          <span>{{ $t('table.user.orgId') +'：' }}</span>
          {{ user.orgId }}
        </div>
      </el-col>
      <el-col :sm="12" :xs="24">
        <div class="view-item">
          <el-icon><Phone /></el-icon>
          <span>{{ $t('table.user.stationId') +'：' }}</span>
          {{ user.stationId }}
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="10">
      <el-col :sm="12" :xs="24">
        <div class="view-item">
          <el-icon><Star /></el-icon>
          <span>{{ $t('table.user.sex') +'：' }}</span>
          {{ user.sex?.desc }}
        </div>
      </el-col>
      <el-col :sm="12" :xs="24">
        <div class="view-item">
          <el-icon><QuestionFilled /></el-icon>
          <span>{{ $t('table.user.status') +'：' }}</span>
          {{ user.status ? $t('common.status.valid') : $t('common.status.invalid') }}
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="10">
      <el-col :sm="12" :xs="24">
        <div class="view-item">
          <el-icon><Clock /></el-icon>
          <span>{{ $t('table.user.createTime') +'：' }}</span>
          {{ user.createTime }}
        </div>
      </el-col>
      <el-col :sm="12" :xs="24">
        <div class="view-item">
          <el-icon><Brush /></el-icon>
          <span>{{ $t('table.user.updateTime') +'：' }}</span>
          {{ user.updateTime }}
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="10">
      <el-col :sm="12" :xs="24">
        <div class="view-item">
          <el-icon><Calendar /></el-icon>
          <span>{{ $t('table.user.lastLoginTime') +'：' }}</span>
          {{ user.lastLoginTime ? user.lastLoginTime: $t('tips.neverLogin') }}
        </div>
      </el-col>
      <el-col :sm="12" :xs="24">
        <div class="view-item">
          <el-icon><Calendar /></el-icon>
          <span>{{ $t('table.user.passwordExpireTime') +'：' }}</span>
          {{ user.passwordExpireTime }}
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="10">
      <el-col :sm="12" :xs="24">
        <div class="view-item">
          <el-icon><Calendar /></el-icon>
          <span>{{ $t('table.user.passwordErrorLastTime') +'：' }}</span>
          {{ user.passwordErrorLastTime }}
        </div>
      </el-col>
      <el-col :sm="12" :xs="24">
        <div class="view-item">
          <el-icon><Calendar /></el-icon>
          <span>{{ $t('table.user.passwordErrorNum') +'：' }}</span>
          {{ user.passwordErrorNum }}
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="10">
      <el-col :sm="24" :xs="24">
        <div class="view-item">
          <el-icon><Document /></el-icon>
          <span>{{ $t('table.user.workDescribe') +'：' }}</span>
          {{ user.workDescribe ? user.workDescribe: $t('tips.nothing') }}
        </div>
      </el-col>
    </el-row>
  </el-dialog>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：用户查看弹窗（迁移自 Vue 2 UserView；过滤器迁函数、el-icon-xxx 迁 EP 图标组件）
 */
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useI18n } from 'vue-i18n'
import { User, Briefcase, Trophy, Phone, Star, QuestionFilled, Clock, Brush, Calendar, Document } from '@element-plus/icons-vue'

const { t } = useI18n()

const props = withDefaults(defineProps<{
  dialogVisible?: boolean
}>(), {
  dialogVisible: false
})

const emit = defineEmits<{
  (e: 'close'): void
}>()

const screenWidth = ref(0)
const width = ref(initWidth())
const user = ref<Record<string, any>>({
  sex: {
    desc: ''
  }
})

// userAvatarFilter(name) 迁为函数（Vue 3 移除过滤器管道语法）
function userAvatarChar(name: string) {
  return name ? name.charAt(0) : '无'
}

const isVisible = computed<boolean>({
  get: () => props.dialogVisible,
  set: () => {
    close()
  }
})

function initWidth() {
  screenWidth.value = document.body.clientWidth
  if (screenWidth.value < 550) {
    return '95%'
  } else if (screenWidth.value < 990) {
    return '580px'
  } else if (screenWidth.value < 1400) {
    return '600px'
  } else {
    return '650px'
  }
}

function setUser(val: any) {
  user.value = { ...val }
}

function close() {
  emit('close')
}

function onResize() {
  width.value = initWidth()
}

onMounted(() => {
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
})

defineExpose({ setUser })
</script>
<style lang="scss" scoped>
.user-view {
  .img-wrapper {
    text-align: center;
    margin-top: -1.5rem;
    margin-bottom: 10px;
    img {
      width: 4rem;
      border-radius: 50%;
    }
  }
  .view-item {
    margin: 7px;
    i {
      font-size: 0.97rem;
    }
    span {
      margin-left: 5px;
    }
  }
}
</style>
