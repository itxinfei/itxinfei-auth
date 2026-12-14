<template>
  <div class="app-container">
    <div class="filter-container">
      <el-input
        v-model="queryParams.appId"
        :placeholder="$t('table.smsTemplate.appId')"
        class="filter-item search-item"
      />
      <el-input
        v-model="queryParams.customCode"
        :placeholder="$t('table.smsTemplate.customCode')"
        class="filter-item search-item"
      />
      <el-input
        v-model="queryParams.name"
        :placeholder="$t('table.smsTemplate.name')"
        class="filter-item search-item"
      />
      <el-input
        v-model="queryParams.templateCode"
        :placeholder="$t('table.smsTemplate.templateCode')"
        class="filter-item search-item"
      />
      <el-input
        v-model="queryParams.signName"
        :placeholder="$t('table.smsTemplate.signName')"
        class="filter-item search-item"
      />
      <el-date-picker
        v-model="queryParams.timeRange"
        :range-separator="null"
        class="filter-item search-item date-range-item"
        end-placeholder="结束日期"
        format="yyyy-MM-dd HH:mm:ss"
        start-placeholder="开始日期"
        type="daterange"
        value-format="yyyy-MM-dd HH:mm:ss"
      />
      <el-button class="filter-item" plain type="primary" @click="search">{{ $t('table.search') }}</el-button>
      <el-button class="filter-item" plain type="warning" @click="reset">{{ $t('table.reset') }}</el-button>
      <el-dropdown
        v-has-any-permission="['sms:template:add','sms:template:delete','sms:template:export']"
        class="filter-item"
        trigger="click"
      >
        <el-button>
          {{ $t('table.more') }}
          <i class="el-icon-arrow-down el-icon--right" />
        </el-button>
        <template #dropdown>
            <el-dropdown-menu>
          <el-dropdown-item
            v-has-permission="['sms:template:add']"
            @click="add"
          >{{ $t('table.add') }}</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['sms:template:delete']"
            @click="batchDelete"
          >{{ $t("table.delete") }}</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['sms:template:export']"
            @click="exportExcel"
          >{{ $t("table.export") }}</el-dropdown-item>
        </el-dropdown-menu>
          </template>
      </el-dropdown>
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
        :filter-multiple="false"
        :filters="providerTypeFilters"
        :label="$t('table.smsTemplate.providerType')"
        :show-overflow-tooltip="true"
        align="center"
        column-key="providerType"
        prop="providerType"
        width="100px"
      >
        <template #default="scope">
          <span>{{ scope.row.providerType.desc }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.smsTemplate.appId')"
        :show-overflow-tooltip="true"
        align="center"
        prop="appId"
      >
        <template #default="scope">
          <span>{{ scope.row.appId }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.smsTemplate.appSecret')"
        :show-overflow-tooltip="true"
        align="center"
        prop="appSecret"
      >
        <template #default="scope">
          <span>{{ scope.row.appSecret }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.smsTemplate.name')"
        :show-overflow-tooltip="true"
        align="center"
        prop="name"
        width="150px"
      >
        <template #default="scope">
          <span>{{ scope.row.name }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.smsTemplate.customCode')"
        :show-overflow-tooltip="true"
        align="center"
        prop="customCode"
      >
        <template #default="scope">
          <span>{{ scope.row.customCode }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('table.smsTemplate.templateCode')" align="center" width="150px">
        <template #default="scope">
          <span>{{ scope.row.templateCode }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('table.smsTemplate.signName')" align="center" width="150px">
        <template #default="scope">
          <span>{{ scope.row.signName }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.smsTemplate.templateDescribe')"
        align="center"
        width="150px"
      >
        <template #default="scope">
          <span>{{ scope.row.templateDescribe }}</span>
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
      <el-table-column
        :label="$t('table.operation')"
        align="center"
        class-name="small-padding fixed-width"
        width="100px"
      >
        <template #default="{row}">
          <i
            v-hasPermission="['sms:template:update']"
            class="el-icon-edit table-operation"
            style="color: #2db7f5;"
            @click="edit(row)"
          />
          <i
            v-hasPermission="['sms:template:delete']"
            class="el-icon-delete table-operation"
            style="color: #f50;"
            @click="singleDelete(row)"
          />
          <el-link
            v-has-no-permission="['sms:template:update','sms:template:delete']"
            class="no-perm"
          >{{ $t("tips.noPermission") }}</el-link>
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
    <sms-template-edit
      ref="editRef"
      :dialog-visible="dialog.isVisible"
      :type="dialog.type"
      @close="editClose"
      @success="editSuccess"
    />
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：短信模板管理列表页（迁移自 Vue 2 Options API 到组合式 API）
 */
import { computed, reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination/index.vue'
import SmsTemplateEdit from './Edit.vue'
import smsTemplateApi from '@/api/SmsTemplate.js'
import { converEnum } from '@/utils/utils'
import { useCommonStore } from '@/store/modules/common'

interface SmsTemplateRow {
  id: string | number
  providerType: { code: string; desc: string }
  appId: string
  appSecret: string
  name: string
  customCode: string
  templateCode: string
  signName: string
  templateDescribe: string
  createTime: string
}

const { t } = useI18n()
const commonStore = useCommonStore()

const editRef = ref<InstanceType<typeof SmsTemplateEdit>>()
const tableRef = ref<any>(null)
const tableKey = ref(0)
const dialog = reactive({ isVisible: false, type: 'add' })
const queryParams = reactive<Record<string, any>>({})
const sort = reactive<Record<string, any>>({})
const selection = ref<SmsTemplateRow[]>([])
const loading = ref(false)
const tableData = reactive<{ total: number; records: SmsTemplateRow[] }>({ total: 0, records: [] })
const pagination = reactive({ size: 10, current: 1 })

const providerTypeFilters = computed(() => converEnum(commonStore.enums.ProviderType))

// created/mounted 等价
fetch()

function editClose() {
  dialog.isVisible = false
}

function editSuccess() {
  search()
}

function onSelectChange(selectionRows: SmsTemplateRow[]) {
  selection.value = selectionRows
}

function search() {
  fetch({
    ...queryParams,
    ...sort
  })
}

function reset() {
  Object.keys(queryParams).forEach(key => delete queryParams[key])
  Object.keys(sort).forEach(key => delete sort[key])
  tableRef.value?.clearSort()
  tableRef.value?.clearFilter()
  search()
}

function exportExcel() {
  ElMessage({
    message: '待完善',
    type: 'warning'
  })
}

function clearSelections() {
  tableRef.value?.clearSelection()
}

function deleteTemplates(ids: (string | number)[]) {
  smsTemplateApi.delete({ ids: ids }).then((response: any) => {
    const res = response.data
    if (res.isSuccess) {
      ElMessage({
        message: t('tips.deleteSuccess'),
        type: 'success'
      })
    }
    search()
  })
}

function singleDelete(row: SmsTemplateRow) {
  tableRef.value?.toggleRowSelection(row, true)
  batchDelete()
}

function batchDelete() {
  if (!selection.value.length) {
    ElMessage({
      message: t('tips.noDataSelected'),
      type: 'warning'
    })
    return
  }
  ElMessageBox.confirm(t('tips.confirmDelete'), t('common.tips'), {
    confirmButtonText: t('common.confirm'),
    cancelButtonText: t('common.cancel'),
    type: 'warning'
  })
    .then(() => {
      const ids: (string | number)[] = []
      selection.value.forEach(u => {
        ids.push(u.id)
      })
      deleteTemplates(ids)
    })
    .catch(() => {
      clearSelections()
    })
}

function add() {
  dialog.type = 'add'
  dialog.isVisible = true
  editRef.value?.setSmsTemplate(false)
}

function edit(row: SmsTemplateRow) {
  editRef.value?.setSmsTemplate(row)
  dialog.type = 'edit'
  dialog.isVisible = true
}

function fetch(params: Record<string, any> = {}) {
  loading.value = true
  params.size = pagination.size
  params.current = pagination.current
  if (queryParams.timeRange) {
    params.startCreateTime = queryParams.timeRange[0]
    params.endCreateTime = queryParams.timeRange[1]
  }
  smsTemplateApi.page(params).then((response: any) => {
    const res = response.data
    loading.value = false
    if (res.isError) {
      return
    }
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
