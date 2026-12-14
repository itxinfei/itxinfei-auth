<template>
  <el-dropdown trigger="click" @command="handleSetSize">
    <div>
      <svg-icon class-name="size-icon" icon-class="size" />
    </div>
    <template #dropdown>
      <el-dropdown-menu>
        <el-dropdown-item
          v-for="item of sizeOptions"
          :key="item.value"
          :disabled="size === item.value"
          :command="item.value"
        >
          {{ item.label }}
        </el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：全局尺寸切换（迁移自 Vue 2 SizeSelect；$store 生成式 state → Pinia setting store）
 */
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useSettingStore } from '@/store/modules/setting'
import { useTagsViewStore } from '@/store/modules/tagsView'

const route = useRoute()
const router = useRouter()
const settingStore = useSettingStore()
const tagsViewStore = useTagsViewStore()

const sizeOptions = [
  { label: 'Default', value: 'default' },
  { label: 'Medium', value: 'medium' },
  { label: 'Small', value: 'small' },
  { label: 'Mini', value: 'mini' }
]

const size = computed(() => settingStore.size)

function handleSetSize(sizeVal: string) {
  settingStore.setSize(sizeVal)
  refreshView()
  ElMessage.success('Switch Size Success')
}

function refreshView() {
  // In order to make the cached page re-rendered
  tagsViewStore.delAllCachedViews()
  const { fullPath } = route
  router.replace({
    path: '/redirect' + fullPath
  })
}
</script>
