<template>
  <div class="app-container">
    <div class="filter-container">
      <el-input
        v-model="queryParams.username"
        :placeholder="$t('table.systemLog.username')"
        class="filter-item search-item"
      />
      <el-input
        v-model="queryParams.operation"
        :placeholder="$t('table.systemLog.operation')"
        class="filter-item search-item"
      />
      <el-date-picker
        v-model="queryParams.timeRange"
        :range-separator="null"
        :start-placeholder="$t('table.systemLog.createTime')"
        value-format="YYYY-MM-DD"
        class="filter-item search-item date-range-item"
        type="daterange"
      />
      <el-button class="filter-item" type="primary" plain @click="search">{{ $t('table.search') }}</el-button>
      <el-button class="filter-item" type="warning" plain @click="reset">{{ $t('table.reset') }}</el-button>
      <el-dropdown
        v-has-any-permission="['log:delete','log:export']"
        trigger="click"
        class="filter-item"
      >
        <el-button>
          {{ $t('table.more') }}
          <el-icon><ArrowDown /></el-icon>
        </el-button>
        <template #dropdown>
            <el-dropdown-menu>
          <el-dropdown-item
            v-has-permission="['log:delete']"
            @click="batchDelete"
          >{{ $t('table.delete') }}</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['log:export']"
            @click="exportExcel"
          >{{ $t('table.export') }}</el-dropdown-item>
        </el-dropdown-menu>
          </template>
      </el-dropdown>
    </div>
    <el-table
      ref="tableRef"
      :key="tableKey"
      v-loading="loading"
      :data="list"
      border
      fit
      style="width: 100%;"
      @selection-change="onSelectChange"
      @sort-change="sortChange"
    >
      <el-table-column type="selection" align="center" width="40px" />
      <el-table-column
        :label="$t('table.systemLog.username')"
        prop="username"
        :show-overflow-tooltip="true"
        align="center"
        min-width="100px"
      >
        <template #default="scope">
          <span>{{ scope.row.username }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemLog.operation')"
        prop="operation"
        :show-overflow-tooltip="true"
        align="center"
        min-width="120px"
      >
        <template #default="scope">
          <span>{{ scope.row.operation }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemLog.method')"
        prop="method"
        :show-overflow-tooltip="true"
        align="center"
        min-width="120px"
      >
        <template #default="scope">
          <span>{{ scope.row.method }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemLog.params')"
        prop="params"
        :show-overflow-tooltip="true"
        align="center"
        min-width="120px"
      >
        <template #default="scope">
          <span>{{ scope.row.params }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemLog.ip')"
        prop="ip"
        :show-overflow-tooltip="true"
        align="center"
        min-width="120px"
      >
        <template #default="scope">
          <span>{{ scope.row.ip }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemLog.location')"
        prop="location"
        :show-overflow-tooltip="true"
        align="center"
        min-width="120px"
      >
        <template #default="scope">
          <span>{{ scope.row.location }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemLog.createTime')"
        prop="createTime"
        :show-overflow-tooltip="true"
        align="center"
        min-width="150px"
        sortable="custom"
      >
        <template #default="scope">
          <span>{{ scope.row.createTime }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.systemLog.time')"
        prop="time"
        :show-overflow-tooltip="true"
        align="center"
        min-width="110px"
        sortable="custom"
      >
        <template #default="{row}">
          <el-tag :type="timeFilter(row.time)">{{ transTime(row.time) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.operation')"
        align="center"
        min-width="110px"
        class-name="small-padding fixed-width"
      >
        <template #default="{row}">
          <el-icon
            v-has-permission="['log:delete']"
            class="table-operation"
            style="color: #f50;"
            @click="singleDelete(row)"
          ><Delete /></el-icon>
          <el-link
            v-has-no-permission="['log:delete']"
            class="no-perm"
          >{{ $t('tips.noPermission') }}</el-link>
        </template>
      </el-table-column>
    </el-table>
    <pagination
      v-show="total>0"
      :total="total"
      v-model:page="pagination.num"
      v-model:limit="pagination.size"
      @pagination="fetch"
    />
  </div>
</template>
<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：系统日志列表页（迁移自 Vue 2 SystemLog；filters.timeFilter 迁函数，$refs.table 迁 tableRef）
 */
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Delete } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import request from '@/utils/request'
import Pagination from '@/components/Pagination/index.vue'

const { t } = useI18n()

// filters.timeFilter 迁为组件内函数（Vue 3 移除过滤器管道语法）
function timeFilter(time: number) {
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

const tableKey = ref(0)
const loading = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const queryParams = ref<Record<string, any>>({})
const sort = ref<Record<string, any>>({})
const selection = ref<any[]>([])
const pagination = reactive({
  size: 10,
  num: 1
})

const tableRef = ref<any>(null)

onMounted(() => {
  fetch()
})

function onSelectChange(sel: any[]) {
  selection.value = sel
}

function exportExcel() {
  request.download(
    'system/log/excel',
    {
      pageSize: pagination.size,
      pageNum: pagination.num,
      ...queryParams.value
    },
    `log_${new Date().getTime()}.xlsx`
  )
}

function fetch(params: Record<string, any> = {}) {
  params.pageSize = pagination.size
  params.pageNum = pagination.num
  if (queryParams.value.timeRange) {
    params.createTimeFrom = queryParams.value.timeRange[0]
    params.createTimeTo = queryParams.value.timeRange[1]
  }
  loading.value = true
  request.get('system/log', {
    ...params
  }).then((r) => {
    const data = r.data.data
    total.value = data.total
    list.value = data.rows
    loading.value = false
  })
}

function singleDelete(row: any) {
  tableRef.value.toggleRowSelection(row, true)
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
      const logIds: any[] = []
      selection.value.forEach((l) => {
        logIds.push(l.id)
      })
      deleteLogs(logIds)
    })
    .catch(() => {
      clearSelections()
    })
}

function clearSelections() {
  tableRef.value.clearSelection()
}

function deleteLogs(logIds: any[]) {
  request.delete(`system/log/${logIds}`).then(() => {
    ElMessage({
      message: t('tips.deleteSuccess'),
      type: 'success'
    })
    search()
  })
}

function search() {
  fetch({
    ...queryParams.value,
    ...sort.value
  })
}

function reset() {
  queryParams.value = {}
  sort.value = {}
  tableRef.value.clearSort()
  tableRef.value.clearFilter()
  search()
}

function transTime(time: number) {
  return `${time} ms`
}

function sortChange(val: any) {
  sort.value.field = val.prop
  sort.value.order = val.order
  search()
}
</script>
