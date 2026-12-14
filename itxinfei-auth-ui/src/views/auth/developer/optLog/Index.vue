<template>
  <div class="app-container">
    <div class="filter-container">
      <label style="color:#909399;font-weight:500;">操作人：</label>
      <el-input
        v-model="queryParams.userName"
        :placeholder="$t('table.optLog.userName')"
        class="filter-item search-item"
        clearable
      />
      <label style="color:#909399;font-weight:500;">IP：</label>
      <el-input
        v-model="queryParams.requestIp"
        :placeholder="$t('table.optLog.requestIp')"
        class="filter-item search-item"
        clearable
      />
      <label style="color:#909399;font-weight:500;">创建时间：</label>
      <el-date-picker
        v-model="queryParams.timeRange"
        :range-separator="null"
        :start-placeholder="$t('table.createTime')"
        class="filter-item search-item date-range-item"
        format="yyyy-MM-dd HH:mm:ss"
        type="datetimerange"
        style="width:300px;"
        value-format="yyyy-MM-dd HH:mm:ss"
      />
      <el-button
        style="background-color: #E05635;color: #fff;border-radius: 5px;border-color: #DCDFE6;"
        @click="search"
      >{{ $t('table.search') }}</el-button>
      <el-button
        style="background-color: #fff;color: #606266;border-radius: 5px;border-color: #DCDFE6;"
        @click="reset"
      >{{ $t('table.reset') }}</el-button>
      <el-dropdown
        v-has-any-permission="['optLog:delete','optLog:export']"
        class="filter-item"
        trigger="click"
      >
        <el-button
          style="height:40px;margin-top:6px;background-color: #fff;color: #606266;border-color: #DCDFE6"
        >
          {{ $t('table.more') }}
          <i class="el-icon-arrow-down el-icon--right" />
        </el-button>
        <template #dropdown>
            <el-dropdown-menu>
          <el-dropdown-item
            v-has-permission="['optLog:delete']"
            @click="batchDelete"
          >{{ $t('table.delete') }}</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['optLog:export']"
            @click="exportExcel"
          >{{ $t('table.export') }}</el-dropdown-item>
        </el-dropdown-menu>
          </template>
      </el-dropdown>
    </div>
    <el-card shadow="never" style="margin-top: 10px;">
      <el-table
        :key="tableKey"
        ref="tableRef"
        v-loading="loading"
        :data="tableData.records"
        :header-cell-style="{background:'#FCFBFF',border:'0'}"
        fit
        style="width: 100%;"
        @filter-change="filterChange"
        @selection-change="onSelectChange"
        @sort-change="sortChange"
      >
        <el-table-column align="center" type="selection" width="40px" />
        <el-table-column
          :label="$t('table.optLog.userName')"
          :show-overflow-tooltip="true"
          align="center"
          prop="userName"
          width="100px"
        >
          <template #default="scope">
            <span>{{ scope.row.userName }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.optLog.requestUri')"
          :show-overflow-tooltip="true"
          align="left"
          min-width="120px"
          prop="requestUri"
        >
          <template #default="scope">
            <span>{{ scope.row.requestUri }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :filter-multiple="false"
          :filters="httpMethodFilters"
          :label="$t('table.optLog.httpMethod')"
          :show-overflow-tooltip="true"
          align="center"
          column-key="httpMethod"
          prop="httpMethod"
          width="100px"
        >
          <template #default="scope">
            <span>{{ scope.row.httpMethod.desc }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.optLog.requestIp')"
          :show-overflow-tooltip="true"
          align="center"
          prop="requestIp"
          width="100px"
        >
          <template #default="scope">
            <span>{{ scope.row.requestIp }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.optLog.description')"
          :show-overflow-tooltip="true"
          align="center"
          min-width="100px"
          prop="description"
        >
          <template #default="scope">
            <span>{{ scope.row.description }}</span>
          </template>
        </el-table-column>

        <el-table-column
          :filter-multiple="false"
          :filters="typeFilters"
          :label="$t('table.optLog.type')"
          :show-overflow-tooltip="true"
          align="center"
          column-key="type"
          prop="type"
          width="80px"
        >
          <template #default="scope">
            <span>
              <el-badge
                :type="(scope.row.type && scope.row.type.code == 'OPT') ? 'success' : 'danger' "
                class="item"
                is-dot
              />
              {{ scope.row.type.desc }}
            </span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.optLog.actionMethod')"
          :show-overflow-tooltip="true"
          align="center"
          min-width="120px"
          prop="actionMethod"
        >
          <template #default="scope">
            <span>{{ scope.row.classPath + '.' + scope.row.actionMethod }}</span>
          </template>
        </el-table-column>

        <el-table-column
          :label="$t('table.optLog.startTime')"
          :show-overflow-tooltip="true"
          align="center"
          prop="startTime"
          sortable="custom"
          width="170px"
        >
          <template #default="scope">
            <span>{{ scope.row.startTime }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.optLog.consumingTime')"
          :show-overflow-tooltip="true"
          align="center"
          prop="consumingTime"
          width="110px"
        >
          <template #default="{ row }">
            <el-tag :type="timeTagType(row.consumingTime)">{{ transTime(row.consumingTime) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :formatter="uaForamt" label="终端 | 浏览器" prop="ua" width="120" />
        <el-table-column
          :label="$t('table.operation')"
          align="center"
          class-name="small-padding fixed-width"
          width="110px"
        >
          <template #default="{ row }">
            <i
              v-has-permission="['optLog:delete']"
              style="color: #009EFF;"
              @click="singleDelete(row)"
            >修改</i>
            <el-divider direction="vertical"></el-divider>
            <i v-has-permission="['optLog:view']" style="color: #009EFF;" @click="onView(row)">查看</i>
            <el-link
              v-has-no-permission="['optLog:delete','optLog:view']"
              class="no-perm"
            >{{ $t('tips.noPermission') }}</el-link>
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
    </el-card>

    <el-drawer
      v-model="drawer"
      :before-close="closeDrawer"
      direction="rtl"
    >
      <template #header>
        <div class="clearfix">
          <el-badge
            :type="(currentRow.type && currentRow.type.code == 'OPT') ? 'success' : 'danger' "
            class="item"
            is-dot
          />
          {{ currentRow.type ? currentRow.type.desc : '' }}
          {{ currentRow.requestUri }}
        </div>
      </template>
      <el-scrollbar style="height: 100%;">
        <el-card class="box-card">
          <div class="box-item">
            <span class="field-label">执行方法:</span>
            <aside>{{ currentRow.classPath + '.' + currentRow.actionMethod + '()' }}</aside>
          </div>

          <div class="box-item">
            <span class="field-label">请求参数:</span>
            <aside style>{{ currentRow.params }}</aside>
          </div>

          <div class="box-item">
            <span class="field-label">响应信息:</span>
            <aside style>
              <pre style="white-space: pre-wrap;">{{ currentRow.result ? JSON.stringify(JSON.parse(currentRow.result), null, 4) : '' }}</pre>
            </aside>
          </div>
          <div v-if="currentRow.type && currentRow.type['code']==='EX'" class="box-item">
            <span class="field-label">错误信息:</span>
            <aside>{{ currentRow.exDetail }}</aside>
          </div>
        </el-card>
      </el-scrollbar>
    </el-drawer>
  </div>
</template>
<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：操作日志列表（迁移自 Vue 2 Options API；timeFilter 管道改函数调用）
 */
import { reactive, ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination/index.vue'
import { readUserAgent, converEnum } from '@/utils/utils'
import optLogApi from '@/api/OptLog.js'
import { useCommonStore } from '@/store/modules/common'

interface OptLogRow {
  id: string | number
  userName?: string
  requestUri?: string
  requestIp?: string
  description?: string
  type?: { code: string; desc?: string }
  actionMethod?: string
  classPath?: string
  startTime?: string
  consumingTime?: number
  ua?: string
  params?: string
  result?: string
  exDetail?: string
  [key: string]: any
}

const { t } = useI18n()
const commonStore = useCommonStore()

const tableRef = ref<any>(null)
const tableKey = ref(0)
const loading = ref(false)
const queryParams = reactive<{ type: any; httpMethod: any; [key: string]: any }>({
  type: null,
  httpMethod: null
})
const sort = reactive<Record<string, any>>({})
const selection = ref<OptLogRow[]>([])
const tableData = reactive<{ total: number; records: OptLogRow[] }>({ total: 0, records: [] })
const pagination = reactive({ size: 10, current: 1 })
const drawer = ref(false)
const currentRow = ref<OptLogRow | Record<string, any>>({})

// 原 filters.timeFilter 管道 → 函数调用（filter 函数源码内联）
function timeTagType(time: number) {
  if (time < 500) {
    return 'success'
  } else if (time < 1000) {
    return ''
  } else if (time < 1500) {
    return 'warning'
  } else {
    return 'danger'
  }
}

// 原 methods.conver：枚举对象转表格 filters 列表（收敛到 utils.converEnum，与 myMsgs 同口径）
const typeFilters = computed(() => converEnum(commonStore.enums.LogType))
const httpMethodFilters = computed(() => converEnum(commonStore.enums.HttpMethod))

// created/mounted 等价：setup 顶层执行
fetch()

function onSelectChange(selectionRows: OptLogRow[]) {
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

  optLogApi.page(params).then((response: any) => {
    const res = response.data
    loading.value = false
    tableData.total = res.data.total
    tableData.records = res.data.records
  })
}

function singleDelete(row: OptLogRow) {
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
      const logIds = selection.value.map(item => item.id)
      deleteLog(logIds)
    })
    .catch(() => {
      clearSelections()
    })
}

function clearSelections() {
  tableRef.value?.clearSelection()
}

function deleteLog(logIds: (string | number)[]) {
  optLogApi.delete({ ids: logIds }).then((response: any) => {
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
  queryParams.type = null
  queryParams.httpMethod = null
  tableRef.value?.clearSort()
  tableRef.value?.clearFilter()
  search()
}

function transTime(time: number) {
  return `${time} ms`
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

function onView(row: OptLogRow) {
  currentRow.value = row
  drawer.value = true
}

function closeDrawer(done: () => void) {
  done()
  currentRow.value = {}
}

function uaForamt(row: OptLogRow) {
  let ua = readUserAgent(row.ua)
  return ua.terminal + '  |  ' + ua.browser
}
</script>
<style lang="scss">
.el-table {
  border: 1px solid #f7f6f9;
}
.el-table tr,
.el-table td {
  border-top: 0;
  border-right: 0;
  border-bottom: 1px solid #f7f6f9;
}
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
