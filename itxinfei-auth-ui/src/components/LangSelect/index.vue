<template>
  <el-dropdown trigger="click" class="international" @command="handleSetLanguage">
    <div>
      <svg-icon
        class-name="international-icon"
        icon-class="language"
      />
    </div>
    <template #dropdown>
      <el-dropdown-menu>
        <el-dropdown-item :disabled="language === 'zh'" command="zh">
          中文
        </el-dropdown-item>
        <el-dropdown-item :disabled="language === 'en'" command="en">
          English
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
 * 描述：语言切换（迁移自 Vue 2 LangSelect；vuex setting/commit → Pinia setting store）
 */
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { useSettingStore } from '@/store/modules/setting'

const { t } = useI18n()
const settingStore = useSettingStore()

const language = computed(() => settingStore.language)

function handleSetLanguage(lang: string) {
  settingStore.setLanguage(lang)
  ElMessage.success(t('tips.switchLanguageSuccess'))
}
</script>

<style scoped>
.international-icon {
  color: var(--text-caption);
}
</style>
