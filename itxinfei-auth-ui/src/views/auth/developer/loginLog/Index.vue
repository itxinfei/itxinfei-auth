<template>
  <div class="app-container">
    <div class="filter-container">
      <label style="color:#909399;font-weight:500;">账号：</label>
      <el-input
        v-model="queryParams.account"
        :placeholder="$t('table.loginLog.account')"
        class="filter-item search-item"
        style="width: 150px;"
      />
      <label style="color:#909399;font-weight:500;">地区：</label>
      <el-input
        v-model="queryParams.location"
        :placeholder="$t('table.loginLog.location')"
        class="filter-item search-item"
        style="width: 150px;"
      />
      <label style="color:#909399;font-weight:500;">IP：</label>
      <el-input
        v-model="queryParams.requestIp"
        :placeholder="$t('table.loginLog.requestIp')"
        class="filter-item search-item"
        style="width: 150px;"
      />
      <label style="color:#909399;font-weight:500;">创始时间：</label>
      <el-date-picker
        v-model="queryParams.timeRange"
        :range-separator="null"
        :start-placeholder="$t('table.createTime')"
        class="filter-item search-item date-range-item"
        format="yyyy-MM-dd HH:mm:ss"
        type="datetimerange"
        style="width: 300px;"
        value-format="yyyy-MM-dd HH:mm:ss"
      />
      <el-button
        style="background-color: #E05635;color: #fff;border-radius: 5px;border-color: #DCDFE6;"
        @click="search"
      >{{ $t("table.search") }}</el-button>
      <el-button
        style="background-color: #fff;color: #606266;border-radius: 5px;border-color: #DCDFE6;"
        @click="reset"
      >{{ $t("table.reset") }}</el-button>
      <el-dropdown
        v-has-any-permission="['loginLog:delete', 'loginLog:export']"
        class="filter-item"
        trigger="click"
      >
        <el-button
          style="height:40px;margin-top:6px;background-color: #fff;color: #606266;border-color: #DCDFE6"
        >
          {{ $t("table.more") }}
          <i class="el-icon-arrow-down el-icon--right" />
        </el-button>
        <template #dropdown>
            <el-dropdown-menu>
          <el-dropdown-item
            v-has-permission="['loginLog:delete']"
            @click="batchDelete"
          >{{ $t("table.delete") }}</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['loginLog:export']"
            @click="exportExcel"
          >{{ $t("table.export") }}</el-dropdown-item>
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
        @selection-change="onSelectChange"
        @sort-change="sortChange"
      >
        <el-table-column align="center" type="selection" width="40px" />
        <el-table-column
          :label="$t('table.loginLog.userName')"
          :show-overflow-tooltip="true"
          align="center"
          min-width="80px"
          prop="userName"
        >
          <template #default="scope">
            <span>{{ scope.row.userName }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.loginLog.requestIp')"
          :show-overflow-tooltip="true"
          align="center"
          min-width="80px"
          prop="requestIp"
        >
          <template #default="scope">
            <span>{{ scope.row.requestIp }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.loginLog.browser')"
          :show-overflow-tooltip="true"
          align="center"
          prop="browser"
          width="120px"
        >
          <template #default="scope">
            <span>{{ scope.row.browser }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.loginLog.browserVersion')"
          :show-overflow-tooltip="true"
          align="center"
          prop="browserVersion"
          width="120px"
        >
          <template #default="scope">
            <span>{{ scope.row.browserVersion }}</span>
          </template>
        </el-table-column>

        <el-table-column
          :label="$t('table.loginLog.operatingSystem')"
          :show-overflow-tooltip="true"
          align="center"
          prop="operatingSystem"
          width="170px"
        >
          <template #default="scope">
            <span>{{ scope.row.operatingSystem }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.loginLog.location')"
          :show-overflow-tooltip="true"
          align="center"
          min-width="150px"
          prop="location"
        >
          <template #default="scope">
            <span>{{ scope.row.location }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.loginLog.loginDate')"
          :show-overflow-tooltip="true"
          align="center"
          prop="createTime"
          width="170px"
        >
          <template #default="scope">
            <span>{{ scope.row.createTime }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.loginLog.description')"
          :show-overflow-tooltip="true"
          align="left"
          column-key="description"
          prop="description"
        >
          <template #default="scope">
            <span>
              <el-badge
                :type="
                  scope.row.description && scope.row.description == '登录成功'
                    ? 'success'
                    : 'danger'
                "
                class="item"
                is-dot
              />
              {{ scope.row.description }}
            </span>
          </template>
        </el-table-column>

        <el-table-column
          :label="$t('table.operation')"
          align="center"
          class-name="small-padding fixed-width"
          width="100px"
        >
          <template #default="{ row }">
            <i
              v-has-permission="['loginLog:delete']"
              style="color: #E05635;"
              @click="singleDelete(row)"
            >删除</i>

            <el-link
              v-has-no-permission="['loginLog:delete']"
              class="no-perm"
            >{{ $t("tips.noPermission") }}</el-link>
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
  </div>
</template>
<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：登录日志列表（迁移自 Vue 2 Options API）
 */
import { reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination/index.vue'
import loginLogApi from '@/api/LoginLog.js'

interface LoginLogRow {
  id: string | number
  userName?: string
  requestIp?: string
  browser?: string
  browserVersion?: string
  operatingSystem?: string
  location?: string
  createTime?: string
  description?: string
  [key: string]: any
}

const { t } = useI18n()

const tableRef = ref<any>(null)
const tableKey = ref(0)
const loading = ref(false)
const queryParams = reactive<Record<string, any>>({})
const sort = reactive<Record<string, any>>({})
const selection = ref<LoginLogRow[]>([])
const tableData = reactive<{ total: number; records: LoginLogRow[] }>({ total: 0, records: [] })
const pagination = reactive({ size: 10, current: 1 })

// created/mounted 等价：setup 顶层执行
fetch()

function onSelectChange(selectionRows: LoginLogRow[]) {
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

  loginLogApi.page(params).then((response: any) => {
    const res = response.data
    loading.value = false
    tableData.total = res.data.total
    tableData.records = res.data.records
  })
}

function singleDelete(row: LoginLogRow) {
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
  loginLogApi.delete({ ids: logIds }).then((response: any) => {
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
</script>
<style lang="scss">
.search-loginlog {
  background-color: #e05635;
  color: #fff;
  border-radius: 5px;
}
.reset-loginlog {
  background-color: #fff;
  color: #000;
  border-radius: 5px;
}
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
</style>
