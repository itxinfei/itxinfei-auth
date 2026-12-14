<template>
  <el-dialog
    :title="$t('common.view')"
    :width="width"
    v-model="isVisible"
    class="user-view"
  >
    <el-row :gutter="10">
      <el-col :xs="24" :sm="24">
        <div class="img-wrapper">
          <img :src="avatar">
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="10">
      <el-col :xs="24" :sm="12">
        <div class="view-item">
          <el-icon><User /></el-icon> <span>{{ $t('table.user.username') +'：' }}</span> {{ user.username }}
        </div>
      </el-col>
      <el-col :xs="24" :sm="12">
        <div class="view-item">
          <el-icon><Suitcase /></el-icon> <span>{{ $t('table.user.dept') +'：' }}</span> {{ user.deptName }}
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="10">
      <el-col :xs="24" :sm="12">
        <div class="view-item">
          <el-icon><Trophy /></el-icon> <span>{{ $t('table.user.role') +'：' }}</span> {{ user.roleName }}
        </div>
      </el-col>
      <el-col :xs="24" :sm="12">
        <div class="view-item">
          <el-icon><PhoneFilled /></el-icon> <span>{{ $t('table.user.mobile') +'：' }}</span> {{ user.mobile }}
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="10">
      <el-col :xs="24" :sm="12">
        <div class="view-item">
          <el-icon><Star /></el-icon> <span>{{ $t('table.user.sex') +'：' }}</span> {{ transSex(user.sex) }}
        </div>
      </el-col>
      <el-col :xs="24" :sm="12">
        <div class="view-item">
          <el-icon><QuestionFilled /></el-icon> <span>{{ $t('table.user.status') +'：' }}</span> {{ user.status === '1' ? $t('common.status.valid') : $t('common.status.invalid') }}
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="10">
      <el-col :xs="24" :sm="12">
        <div class="view-item">
          <el-icon><Timer /></el-icon> <span>{{ $t('table.user.createTime') +'：' }}</span> {{ parseTime(user.createTime, '{y}-{m}-{d} {h}:{i}:{s}') }}
        </div>
      </el-col>
      <el-col :xs="24" :sm="12">
        <div class="view-item">
          <el-icon><Brush /></el-icon> <span>{{ $t('table.user.modifyTime') +'：' }}</span>
          {{ user.modifyTime }}
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="10">
      <el-col :xs="24" :sm="24">
        <div class="view-item">
          <el-icon><Calendar /></el-icon> <span>{{ $t('table.user.lastLoginTime') +'：' }}</span>
          {{ user.lastLoginTime ? user.lastLoginTime: $t('tips.neverLogin') }}
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="10">
      <el-col :xs="24" :sm="24">
        <div class="view-item">
          <el-icon><Document /></el-icon> <span>{{ $t('table.user.desc') +'：' }}</span> {{ user.description ? user.description: $t('tips.nothing') }}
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
 * 描述：用户详情弹窗（迁移自 Vue 2 UserView；require 头像改 import.meta.glob，过滤器迁函数）
 */
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { User, Suitcase, Trophy, PhoneFilled, Star, QuestionFilled, Timer, Brush, Calendar, Document } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { parseTime } from '@/utils/index'

const { t } = useI18n()

const props = withDefaults(
  defineProps<{
    dialogVisible?: boolean
  }>(),
  {
    dialogVisible: false
  }
)

const emit = defineEmits<{
  (e: 'close'): void
}>()

const screenWidth = ref(0)
const width = ref(initWidth())
const user = ref<Record<string, any>>({})

// EP dialog v-model：关闭时同步父组件
const isVisible = computed<boolean>({
  get() {
    return props.dialogVisible
  },
  set() {
    close()
  }
})

// Vite 无 require：头像资源改 import.meta.glob；img src 需要真实 URL，eager + ?url 取字符串
const avatarModules = import.meta.glob('@/assets/avatar/*', { eager: true, query: '?url', import: 'default' })

const avatar = computed(() => {
  const name = user.value.avatar || 'default.jpg'
  const file = Object.keys(avatarModules).find((f) => f.endsWith(`/${name}`))
  return file ? (avatarModules[file] as string) : ''
})

function transSex(sex: any) {
  switch (sex) {
    case '0':
      return t('common.sex.male')
    case '1':
      return t('common.sex.female')
    default:
      return t('common.sex.secret')
  }
}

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

const onResize = () => {
  width.value = initWidth()
}

onMounted(() => {
  window.onresize = onResize
})

onBeforeUnmount(() => {
  if (window.onresize === onResize) {
    window.onresize = null
  }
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
        font-size: .97rem;
      }
      span {
        margin-left: 5px;
      }
    }
  }
</style>
