<template>
  <div class="app-container">
    <div class="filter-container">
      <el-input
        v-model="queryParams.code"
        :placeholder="$t('table.systemApi.code')"
        class="filter-item search-item"
      />
      <el-input
        v-model="queryParams.name"
        :placeholder="$t('table.systemApi.name')"
        class="filter-item search-item"
      />
      <el-input
        v-model="queryParams.serviceId"
        :placeholder="$t('table.systemApi.serviceId')"
        class="filter-item search-item"
      />
      <el-date-picker
        v-model="queryParams.timeRange"
        :range-separator="null"
        :start-placeholder="$t('table.createTime')"
        class="filter-item search-item date-range-item"
        format="yyyy-MM-dd HH:mm:ss"
        type="datetimerange"
        value-format="yyyy-MM-dd HH:mm:ss"
      />
      <el-button class="filter-item" plain type="primary" @click="search">{{ $t('table.search') }}</el-button>
      <el-button class="filter-item" plain type="warning" @click="reset">{{ $t('table.reset') }}</el-button>
      <el-dropdown
        v-has-any-permission="['systemApi:delete','systemApi:export']"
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
            v-has-permission="['systemApi:add']"
            @click="add"
          >{{ $t('table.add') }}</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['systemApi:delete']"
            @click="batchDelete"
          >{{ $t('table.delete') }}</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['systemApi:export']"
            @click="exportExcel"
          >{{ $t('table.export') }}</el-dropdown-item>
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
      @cell-click="cellClick"
      @filter-change="filterChange"
      @selection-change="onSelectChange"
      @sort-change="sortChange"
    >
      <el-table-column align="center" type="selection" width="40px" />
      <el-table-column
        :label="$t('table.systemApi.code')"
        :show-overflow-tooltip="true"
        align="center"
        prop="code"
      >
        <template #default="scope">
          <span>{{ scope.row.code }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemApi.name')"
        :show-overflow-tooltip="true"
        align="left"
        min-width="120px"
        prop="name"
      >
        <template #default="scope">
          <span>{{ scope.row.name }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemApi.describe')"
        :show-overflow-tooltip="true"
        align="left"
        min-width="120px"
        prop="describe"
      >
        <template #default="scope">
          <span>{{ scope.row.describe }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemApi.requestMethod')"
        :show-overflow-tooltip="true"
        align="left"
        min-width="80px"
        prop="requestMethod"
      >
        <template #default="scope">
          <span>{{ scope.row.requestMethod }}</span>
        </template>
      </el-table-column>
      <!-- <el-table-column :label="$t('table.systemApi.contentType')" :show-overflow-tooltip="true" align="center" prop="contentType" width="120px">
        <template slot-scope="scope">
          <span>{{ scope.row.contentType }}</span>
        </template>
      </el-table-column>-->
      <el-table-column
        :label="$t('table.systemApi.serviceId')"
        :show-overflow-tooltip="true"
        align="center"
        min-width="180px"
        prop="serviceId"
      >
        <template #default="scope">
          <span>{{ scope.row.serviceId }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemApi.path')"
        :show-overflow-tooltip="true"
        align="left"
        min-width="200px"
        prop="path"
      >
        <template #default="scope">
          <span>{{ scope.row.path }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemApi.status')"
        :show-overflow-tooltip="true"
        align="center"
        prop="status"
        width="70px"
      >
        <template #default="scope">
          <el-badge :type="scope.row.status ? 'success' : 'danger'" class="status-item" is-dot />
          <span>{{ scope.row.status ? $t('common.status.valid') : $t('common.status.invalid') }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemApi.isAuth')"
        :show-overflow-tooltip="true"
        align="center"
        prop="isAuth"
        width="70px"
      >
        <template #default="scope">
          <span>{{ scope.row.isAuth ? '是' : '否' }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemApi.isOpen')"
        :show-overflow-tooltip="true"
        align="center"
        prop="isOpen"
        width="80px"
      >
        <template #default="scope">
          <span>{{ scope.row.isOpen ? '是' : '否' }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemApi.isPersist')"
        :show-overflow-tooltip="true"
        align="center"
        prop="isOpen"
        width="80px"
      >
        <template #default="scope">
          <span>{{ scope.row.isPersist ? '是' : '否' }}</span>
        </template>
      </el-table-column>

      <el-table-column
        :label="$t('table.createTime')"
        :show-overflow-tooltip="true"
        align="center"
        prop="className"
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
        fixed="right"
        width="110px"
      >
        <template #default="{ row }">
          <i
            v-has-permission="['systemApi:edit']"
            class="el-icon-edit table-operation"
            style="color: #2db7f5;"
            @click="edit(row)"
          />
          <i
            v-has-permission="['systemApi:delete']"
            class="el-icon-delete table-operation"
            style="color: #f50;"
            @click="singleDelete(row)"
          />
          <i class="el-icon-view table-operation" style="color: #87d068;" @click="onView(row)" />
        </template>
      </el-table-column>
    </el-table>
    <pagination
      v-show="tableData.total > 0"
      v-model:limit="pagination.size"
      v-model:page="pagination.current"
      :total="Number(tableData.total)"
      @pagination="fetch"
    />

    <el-drawer
      v-model="drawer"
      :before-close="closeDrawer"
      direction="rtl"
    >
      <template #header>
        <div class="clearfix">{{ currentRow.path }}</div>
      </template>
      <el-scrollbar style="height: 100%;">
        <el-card class="box-card">
          <div class="box-item">
            <span class="field-label">{{ $t('table.systemApi.code') }}:</span>
            <aside>{{ currentRow.code }}</aside>
          </div>
          <div class="box-item">
            <span class="field-label">{{ $t('table.systemApi.name') }}:</span>
            <aside style>{{ currentRow.name }}</aside>
          </div>
          <div class="box-item">
            <span class="field-label">{{ $t('table.systemApi.describe') }}:</span>
            <aside style>{{ currentRow.describe }}</aside>
          </div>
          <div class="box-item">
            <span class="field-label">{{ $t('table.systemApi.requestMethod') }}:</span>
            <aside style>{{ currentRow.requestMethod }}</aside>
          </div>
          <div class="box-item">
            <span class="field-label">{{ $t('table.systemApi.contentType') }}:</span>
            <aside style>{{ currentRow.contentType }}</aside>
          </div>
          <div class="box-item">
            <span class="field-label">{{ $t('table.systemApi.serviceId') }}:</span>
            <aside style>{{ currentRow.serviceId }}</aside>
          </div>
          <div class="box-item">
            <span class="field-label">{{ $t('table.systemApi.path') }}:</span>
            <aside style>{{ currentRow.path }}</aside>
          </div>
          <div class="box-item">
            <span class="field-label">{{ $t('table.systemApi.status') }}:</span>
            <aside style>{{ currentRow.status ? '是' : '否' }}</aside>
          </div>
          <div class="box-item">
            <span class="field-label">{{ $t('table.systemApi.isPersist') }}:</span>
            <aside style>{{ currentRow.isPersist ? '是' : '否' }}</aside>
          </div>
          <div class="box-item">
            <span class="field-label">{{ $t('table.systemApi.isAuth') }}:</span>
            <aside style>{{ currentRow.isAuth ? '是' : '否' }}</aside>
          </div>
          <div class="box-item">
            <span class="field-label">{{ $t('table.systemApi.isOpen') }}:</span>
            <aside style>{{ currentRow.isOpen ? '是' : '否' }}</aside>
          </div>
          <div class="box-item">
            <span class="field-label">{{ $t('table.systemApi.isPersist') }}:</span>
            <aside style>{{ currentRow.isPersist ? '是' : '否' }}</aside>
          </div>
          <div class="box-item">
            <span class="field-label">{{ $t('table.systemApi.className') }}:</span>
            <aside style>{{ currentRow.className + '.' + currentRow.methodName }}</aside>
          </div>
        </el-card>
      </el-scrollbar>
    </el-drawer>
    <system-api-edit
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
 * 描述：系统接口列表（迁移自 Vue 2 Options API；抽屉 visible.sync 改 v-model）
 */
import { reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination/index.vue'
import SystemApiEdit from './Edit.vue'
import systemApiApi from '@/api/SystemApi.js'

interface SystemApiRow {
  id: string | number
  code: string
  name: string
  describe?: string
  requestMethod?: string
  contentType?: string
  serviceId?: string
  path: string
  status: boolean
  isAuth: boolean
  isOpen: boolean
  isPersist: boolean
  className?: string
  methodName?: string
  createTime?: string
  [key: string]: any
}

const { t } = useI18n()

const editRef = ref<any>(null)
const tableRef = ref<any>(null)
const tableKey = ref(0)
const loading = ref(false)
const queryParams = reactive<Record<string, any>>({})
const sort = reactive<Record<string, any>>({})
const selection = ref<SystemApiRow[]>([])
const tableData = reactive<{ total: number; records: SystemApiRow[] }>({ total: 0, records: [] })
const pagination = reactive({ size: 10, current: 1 })
const drawer = ref(false)
const currentRow = ref<SystemApiRow | Record<string, any>>({})
const dialog = reactive({ isVisible: false, type: 'add' })

// created/mounted 等价：setup 顶层执行
fetch()

function onSelectChange(selectionRows: SystemApiRow[]) {
  selection.value = selectionRows
}

function exportExcel() {}

function fetch(params: Record<string, any> = {}) {
  params.current = pagination.current
  params.size = pagination.size
  if (queryParams.timeRange) {
    params.startCreateTime = queryParams.timeRange[0]
    params.endCreateTime = queryParams.timeRange[1]
  }
  loading.value = true

  systemApiApi.page(params).then((response: any) => {
    const res = response.data
    loading.value = false
    tableData.total = res.data.total
    tableData.records = res.data.records
  })
}

function singleDelete(row: SystemApiRow) {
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

  const isPersist = selection.value.findIndex(item => item.isPersist)
  if (isPersist > -1) {
    ElMessage({
      message: '不能删除内置数据',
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
      const logIds = selection.value.map(item => item.id)
      deleteSystemApis(logIds)
    })
    .catch(() => {
      clearSelections()
    })
}

function clearSelections() {
  tableRef.value?.clearSelection()
}

function deleteSystemApis(logIds: (string | number)[]) {
  systemApiApi.delete({ ids: logIds }).then((response: any) => {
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

function onView(row: SystemApiRow) {
  currentRow.value = row
  drawer.value = true
}

function closeDrawer(done: () => void) {
  done()
  currentRow.value = {}
}

function cellClick(row: SystemApiRow, column: { property: string }) {
  var oInput = document.createElement('input') //创建一个隐藏input（重要！）
  oInput.value = row[column.property] //赋值

  document.body.appendChild(oInput)
  oInput.select() // 选择对象
  document.execCommand('Copy') // 执行浏览器复制命令
  oInput.className = 'oInput'
  oInput.style.display = 'none'
}

function editClose() {
  dialog.isVisible = false
}

function editSuccess() {
  search()
}

function add() {
  dialog.type = 'add'
  dialog.isVisible = true
  editRef.value?.setSystemApi(false)
}

function edit(row: SystemApiRow) {
  editRef.value?.setSystemApi(row)
  dialog.type = 'edit'
  dialog.isVisible = true
}
</script>
<style lang="scss" scoped>
.item {
  margin-top: 7px;
}
.drawer-item {
  margin-top: 6px;
}
.box-item {
  margin-top: 15px;
  aside {
    word-wrap: break-word;
    margin-top: 15px;
  }
  pre {
    white-space: pre-wrap;
    font-size: 0.8em;
    line-height: 1.5em;
  }
}
</style>
