<template>
  <div class="app-container">
    <div class="filter-container">
      <label style="color:#909399;font-weight:500;">岗位名称：</label>
      <el-input
        v-model="queryParams.name"
        :placeholder="$t('table.station.name')"
        class="filter-item search-item"
      />
      <label style="color:#909399;font-weight:500;">组织：</label>
      <!-- vue-treeselect 无 Vue 3 版，按迁移规则降级为扁平 el-select：v-model 仍绑 orgId，标签为层级路径 -->
      <el-select
        v-model="queryParams.orgId"
        :placeholder="$t('table.station.orgId')"
        class="filter-item search-item"
        clearable
        filterable
      >
        <el-option
          v-for="item in orgOptions"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
      <label style="color:#909399;font-weight:500;">日期：</label>
      <el-date-picker
        v-model="queryParams.timeRange"
        :range-separator="null"
        class="filter-item search-item date-range-item"
        end-placeholder="结束日期"
        format="YYYY-MM-DD HH:mm:ss"
        start-placeholder="开始日期"
        type="daterange"
        value-format="YYYY-MM-DD HH:mm:ss"
      />
      <el-button
        style="background-color: #E05635;color: #fff;border-radius: 5px;border-color: #DCDFE6;"
        @click="search"
      >{{ $t('table.search') }}</el-button>
      <el-button
        style="background-color: #fff;color: #606266;;border-radius:5px;border-color: #DCDFE6;"
        @click="reset"
      >{{ $t('table.reset') }}</el-button>
      <el-dropdown
        v-has-any-permission="['station:add','station:delete','station:export']"
        class="filter-item"
        trigger="click"
      >
        <el-button
          style="height:40px;margin-top:6px;background-color: #fff;color: #606266;border-color: #DCDFE6"
        >
          {{ $t('table.more') }}
          <el-icon class="el-icon--right"><ArrowDown /></el-icon>
        </el-button>
        <template #dropdown>
            <el-dropdown-menu>
          <el-dropdown-item
            v-has-permission="['station:add']"
            @click="add"
          >{{ $t('table.add') }}</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['station:delete']"
            @click="batchDelete"
          >{{ $t('table.delete') }}</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['station:export']"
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
        @selection-change="onSelectChange"
        @sort-change="sortChange"
      >
        <el-table-column align="center" type="selection" width="40px" />
        <el-table-column
          :label="$t('table.station.name')"
          :show-overflow-tooltip="true"
          align="center"
          prop="name"
        >
          <template #default="scope">
            <span>{{ scope.row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.station.describe')"
          :show-overflow-tooltip="true"
          align="center"
          prop="describe"
        >
          <template #default="scope">
            <span>{{ scope.row.describe }}</span>
          </template>
        </el-table-column>
        <el-table-column :label="$t('table.station.orgId')" align="center" width="100px">
          <template #default="scope">
            <span>{{ scope.row.orgId }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :filter-method="filterStatus"
          :filters="[{ text: $t('common.status.valid'), value: true }, { text: $t('common.status.invalid'), value: false }]"
          :label="$t('table.station.status')"
          class-name="status-col"
          width="70px"
        >
          <template #default="{row}">
            <el-tag
              :type="statusFilter(row.status)"
            >{{ row.status ? $t('common.status.valid') : $t('common.status.invalid') }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.createTime')"
          align="center"
          prop="createTime"
          sortable="custom"
          width="160px"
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
            <!--   <i @click="edit(row)" class="el-icon-edit table-operation" style="color: #2db7f5;" v-hasPermission="['station:update']" />
            <i @click="singleDelete(row)" class="el-icon-delete table-operation" style="color: #f50;" v-hasPermission="['station:delete']" />-->
            <i v-hasPermission="['station:update']" style="color: #009EFF;" @click="edit(row)">修改</i>
            <el-divider direction="vertical"></el-divider>
            <i
              v-hasPermission="['station:delete']"
              style="color: #E05635;"
              @click="singleDelete(row)"
            >删除</i>
			<!--
            <el-link
              v-has-no-permission="['station:update','station:delete']"
              class="no-perm"
            >{{ $t('tips.noPermission') }}</el-link>
			-->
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
      <station-edit
        ref="editRef"
        :dialog-visible="dialog.isVisible"
        :type="dialog.type"
        @close="editClose"
        @success="editSuccess"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：岗位管理列表页（迁移自 Vue 2 StationManage；筛选/表格/删除）
 */
import { reactive, ref, computed, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import Pagination from '@/components/Pagination/index.vue'
import StationEdit from './Edit.vue'
import stationApi from '@/api/Station.js'
import orgApi from '@/api/Org.js'

const { t } = useI18n()
const route = useRoute()

// filters.statusFilter 迁为组件内函数（Vue 3 移除过滤器管道语法）
function statusFilter(status: boolean) {
  return status ? 'success' : 'danger'
}

const dialog = reactive({
  isVisible: false,
  type: 'add'
})
const tableKey = ref(0)
const orgList = ref<any[]>([])
const queryParams = ref<Record<string, any>>({})
const sort = ref<Record<string, any>>({})
const selection = ref<any[]>([])
const loading = ref(false)
const tableData = reactive<any>({
  total: 0
})
const pagination = reactive({
  size: 10,
  current: 1
})

const tableRef = ref<any>(null)
const editRef = ref<any>(null)

// org 树降级为扁平选项：值为 orgId，标签为层级路径（与 vue-treeselect 的 v-model 口径一致）
function flattenOrgs(list: any[], parent = ''): any[] {
  const result: any[] = []
  list.forEach((node) => {
    const label = parent ? `${parent} / ${node.name}` : node.name
    result.push({ value: node.id, label })
    if (node.children && node.children.length) {
      result.push(...flattenOrgs(node.children, label))
    }
  })
  return result
}
const orgOptions = computed(() => flattenOrgs(orgList.value))

watch(
  () => route.path,
  (path) => {
    if (path === '/user/station') {
      initOrg()
    }
  }
)

onMounted(() => {
  initOrg()
  fetch()
})

function initOrg() {
  orgApi
    .allTree({ status: true })
    .then((response: any) => {
      const res = response.data
      orgList.value = res.data
    })
    .catch(() => {
      ElMessage({
        message: t('tips.getDataFail'),
        type: 'error'
      })
    })
}

function filterStatus(value: boolean, row: any) {
  return row.status === value
}

function editClose() {
  dialog.isVisible = false
}

function editSuccess() {
  search()
}

function onSelectChange(sel: any[]) {
  selection.value = sel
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

function exportExcel() {
  ElMessage({
    message: '待完善',
    type: 'warning'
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
      const ids: any[] = []
      selection.value.forEach((u: any) => {
        ids.push(u.id)
      })
      deleteRows(ids)
    })
    .catch(() => {
      clearSelections()
    })
}

function clearSelections() {
  tableRef.value.clearSelection()
}

function deleteRows(ids: any[]) {
  stationApi.delete({ ids: ids }).then((response: any) => {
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

function add() {
  dialog.type = 'add'
  dialog.isVisible = true
  editRef.value.setStation(false, orgList.value)
}

function edit(row: any) {
  editRef.value.setStation(row, orgList.value)
  dialog.type = 'edit'
  dialog.isVisible = true
}

function fetch(params: Record<string, any> = {}) {
  loading.value = true
  params.size = pagination.size
  params.current = pagination.current
  if (queryParams.value.timeRange) {
    params.startCreateTime = queryParams.value.timeRange[0]
    params.endCreateTime = queryParams.value.timeRange[1]
  }
  stationApi.page(params).then((response: any) => {
    const res = response.data
    loading.value = false
    if (res.isError) {
      return
    }
    Object.assign(tableData, res.data)
  })
}

function sortChange(val: any) {
  sort.value.field = val.prop
  sort.value.order = val.order
  search()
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
</style>
