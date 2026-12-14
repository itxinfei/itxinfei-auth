<template>
  <div class="app-container">
    <el-row :gutter="10">
      <el-col :sm="12" :xs="24">
        <el-card class="box-card">
          <template #header>
            <div class="clearfix">
              <span>字典列表</span>
            </div>
          </template>
          <dictionary ref="dictionaryRef" @dictionaryClick="dictionaryClick" @resetItem="resetItem" />
        </el-card>
      </el-col>
      <el-col :sm="12" :xs="24">
        <el-card class="box-card">
          <template #header>
            <div class="clearfix">
              <span>字典详情</span>
            </div>
          </template>
          <dictionary-item ref="dictionaryItemRef" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：字典管理容器页（迁移自 Vue 2 DictionaryManage；左右两卡片分发点击事件）
 */
import { ref } from 'vue'
import Dictionary from './Dictionary.vue'
import DictionaryItem from './DictionaryItem.vue'

const dictionaryRef = ref<any>(null)
const dictionaryItemRef = ref<any>(null)

function dictionaryClick(row: any) {
  dictionaryItemRef.value.dictionaryClick(row)
}

function resetItem() {
  dictionaryItemRef.value.dictionaryClick({ id: -1 })
}
</script>
<style lang="scss" scoped>
.el-card :deep(.el-card__body ){
  padding: 0px;
}
</style>
