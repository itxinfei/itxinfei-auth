<template>
  <div class="app-container">
    <div class="filter-container">
      <el-input
        v-model="queryParams.receiver"
        :placeholder="$t('table.smsSendStatus.receiver')"
        class="filter-item search-item"
      />
      <el-input
        v-model="queryParams.bizId"
        :placeholder="$t('table.smsSendStatus.bizId')"
        class="filter-item search-item"
      />
      <el-input
        v-model="queryParams.ext"
        :placeholder="$t('table.smsSendStatus.ext')"
        class="filter-item search-item"
      />
      <el-button class="filter-item" plain type="primary" @click="search">{{ $t('table.search') }}</el-button>
      <el-button class="filter-item" plain type="warning" @click="reset">{{ $t('table.reset') }}</el-button>
    </div>

    <el-table
      :key="tableKey"
      ref="tableRef"
      v-loading="loading"
      :data="tableData.records"
      border
      fit
      style="width: 100%;"
      @filter-change="filterChange"
      @selection-change="onSelectChange"
      @sort-change="sortChange"
    >
      <el-table-column align="center" type="selection" width="40px" />
      <el-table-column
        :label="$t('table.smsSendStatus.receiver')"
        :show-overflow-tooltip="true"
        align="center"
        prop="receiver"
        width="120px"
      >
        <template #default="scope">
          <span>{{ scope.row.receiver }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :filter-multiple="false"
        :filters="sendStatusFilters"
        :label="$t('table.smsSendStatus.sendStatus')"
        :show-overflow-tooltip="true"
        align="center"
        column-key="sendStatus"
        prop="sendStatus"
        width="100px"
      >
        <template #default="scope">
          <span>{{ scope.row.sendStatus.desc }}</span>
        </template>
      </el-table-column>

      <el-table-column
        :label="$t('table.smsSendStatus.bizId')"
        :show-overflow-tooltip="true"
        align="center"
        prop="bizId"
      >
        <template #default="scope">
          <span>{{ scope.row.bizId }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.smsSendStatus.ext')"
        :show-overflow-tooltip="true"
        align="center"
        prop="ext"
        width="150px"
      >
        <template #default="scope">
          <span>{{ scope.row.ext }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.smsSendStatus.code')"
        :show-overflow-tooltip="true"
        align="center"
        prop="code"
        width="120px"
      >
        <template #default="scope">
          <span>{{ scope.row.code }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.smsSendStatus.message')"
        :show-overflow-tooltip="true"
        align="center"
      >
        <template #default="scope">
          <span>{{ scope.row.message }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('table.smsSendStatus.fee')" align="center" width="80px">
        <template #default="scope">
          <span>{{ scope.row.fee }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.createTime')"
        align="center"
        prop="createTime"
        sortable="custom"
        width="170px"
      >
        <template #default="scope">
          <span>{{ scope.row.createTime }}</span>
        </template>
      </el-table-column>
    </el-table>
    <pagination
      v-show="tableData.total>0"
      v-model:limit="pagination.size"
      v-model:page="pagination.current"
      :total="Number(tableData.total)"
      @pagination="fetch"
    />
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：短信发送状态列表（嵌入短信编辑页 view 态展示，迁移自 Vue 2 Options API）
 */
import { computed, reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import Pagination from '@/components/Pagination/index.vue'
import smsSendStatusApi from '@/api/SmsSendStatus.js'
import { converEnum } from '@/utils/utils'
import { useCommonStore } from '@/store/modules/common'

interface SmsSendStatusRow {
  receiver: string
  sendStatus: { code: string; desc: string }
  bizId: string
  ext: string
  code: string
  message: string
  fee: number
  createTime: string
}

withDefaults(defineProps<{ dialogVisible?: boolean }>(), {
  dialogVisible: false
})

const { t } = useI18n()
const commonStore = useCommonStore()

const tableRef = ref<any>(null)
const tableKey = ref(0)
const queryParams = reactive<{ taskId: number | string; receiver?: string; bizId?: string; ext?: string }>({ taskId: 0 })
const sort = reactive<Record<string, any>>({})
const selection = ref<SmsSendStatusRow[]>([])
const loading = ref(false)
const tableData = reactive<{ total: number; records: SmsSendStatusRow[] }>({ total: 0, records: [] })
const pagination = reactive({ size: 10, current: 1 })

const sendStatusFilters = computed(() => converEnum(commonStore.enums.SendStatus))

// 注意：原组件 mounted 中 fetch 被注释，首屏不自动查询，由父组件 setTaskId 触发
function onSelectChange(selectionRows: SmsSendStatusRow[]) {
  selection.value = selectionRows
}

function search() {
  fetch({
    ...queryParams,
    ...sort
  })
}

function setTaskId(taskId: number | string) {
  queryParams.taskId = taskId
  fetch({
    ...queryParams,
    ...sort
  })
}

// script setup 组件默认不暴露方法，父组件需经 ref 调用 setTaskId
defineExpose({ setTaskId })

function reset() {
  const taskId = queryParams.taskId
  Object.keys(queryParams).forEach(key => {
    if (key !== 'taskId') delete queryParams[key]
  })
  queryParams.taskId = taskId
  Object.keys(sort).forEach(key => delete sort[key])
  tableRef.value?.clearSort()
  tableRef.value?.clearFilter()
  search()
}

function clearSelections() {
  tableRef.value?.clearSelection()
}

function fetch(params: Record<string, any> = {}) {
  loading.value = true
  params.size = pagination.size
  params.current = pagination.current
  smsSendStatusApi.page(params).then((response: any) => {
    const res = response.data
    loading.value = false
    Object.assign(tableData, res.data)
  })
}

function sortChange(val: { prop: string; order: string | null }) {
  sort.field = val.prop
  sort.order = val.order
  search()
}

function filterChange(filters: Record<string, any[]>) {
  for (const key in filters) {
    queryParams[key] = filters[key][0]
  }
  search()
}
</script>
<style lang="scss" scoped>
</style>
