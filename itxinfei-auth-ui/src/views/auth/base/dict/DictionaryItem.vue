<template>
  <div class="app-container">
    <div v-if="queryParams.dictionaryId === -1">
      <div class="my-code">点击字典查看详情</div>
    </div>
    <div v-else>
      <div class="filter-container">
        <el-input
          v-model="queryParams.code"
          :placeholder="$t('table.dictionaryItem.code')"
          class="filter-item search-item"
        />
        <el-input
          v-model="queryParams.name"
          :placeholder="$t('table.dictionaryItem.name')"
          class="filter-item search-item"
        />
        <!-- <el-date-picker
        :range-separator="null"
        class="filter-item search-item date-range-item"
        end-placeholder="结束日期"
        format="yyyy-MM-dd HH:mm:ss"
        start-placeholder="开始日期"
        type="daterange"
        v-model="queryParams.timeRange"
        value-format="yyyy-MM-dd HH:mm:ss"
        />-->
        <el-button class="filter-item" plain type="primary" @click="search">{{ $t('table.search') }}</el-button>
        <el-button class="filter-item" plain type="warning" @click="reset">{{ $t('table.reset') }}</el-button>
        <el-dropdown
          v-has-any-permission="['dict:add','dict:delete','dict:export']"
          class="filter-item"
          trigger="click"
        >
          <el-button>
            {{ $t('table.more') }}
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
            <el-dropdown-item
              v-has-permission="['dict:add']"
              @click="add"
            >{{ $t('table.add') }}</el-dropdown-item>
            <el-dropdown-item
              v-has-permission="['dict:delete']"
              @click="batchDelete"
            >{{ $t('table.delete') }}</el-dropdown-item>
            <el-dropdown-item
              v-has-permission="['dict:export']"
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
        size="mini"
        style="width: 100%;"
        @selection-change="onSelectChange"
        @sort-change="sortChange"
      >
        <el-table-column align="center" type="selection" width="40px" />
        <el-table-column
          :label="$t('table.dictionaryItem.code')"
          :show-overflow-tooltip="true"
          align="center"
          prop="name"
        >
          <template #default="scope">
            <span>{{ scope.row.code }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.dictionaryItem.name')"
          :show-overflow-tooltip="true"
          align="center"
          prop="name"
        >
          <template #default="scope">
            <span>{{ scope.row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.dictionaryItem.describe')"
          :show-overflow-tooltip="true"
          align="center"
          prop="describe"
        >
          <template #default="scope">
            <span>{{ scope.row.describe }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :filter-method="filterStatus"
          :filters="[{ text: $t('common.status.valid'), value: true }, { text: $t('common.status.invalid'), value: false }]"
          :label="$t('table.dictionaryItem.status')"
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
            <el-icon
              v-hasPermission="['dict:update']"
              class="table-operation"
              style="color: #2db7f5;"
              @click="edit(row)"
            ><Edit /></el-icon>
            <el-icon
              v-hasPermission="['dict:delete']"
              class="table-operation"
              style="color: #f50;"
              @click="singleDelete(row)"
            ><Delete /></el-icon>
            <el-link
              v-has-no-permission="['dict:update','dict:delete']"
              class="no-perm"
            >{{ $t('tips.noPermission') }}</el-link>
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
      <dictionaryItem-edit
        ref="editRef"
        :dialog-visible="dialog.isVisible"
        :type="dialog.type"
        @close="editClose"
        @success="editSuccess"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：字典项列表页（迁移自 Vue 2 DictionaryItemManage；随左侧字典点击切换数据源）
 */
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Edit, Delete } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import Pagination from '@/components/Pagination/index.vue'
import DictionaryItemEdit from './DictionaryItemEdit.vue'
import dictionaryItemApi from '@/api/DictionaryItem.js'
import dictionaryApi from '@/api/Dictionary.js'

const { t } = useI18n()

// filters.statusFilter 迁为组件内函数（Vue 3 移除过滤器管道语法）
function statusFilter(status: boolean) {
  const map: Record<string, string> = {
    false: 'danger',
    true: 'success'
  }
  return map[String(status)] || 'success'
}

const dialog = reactive({
  isVisible: false,
  type: 'add'
})
const tableKey = ref(0)
const queryParams = reactive<Record<string, any>>({
  dictionaryId: -1
})
const sort = reactive<Record<string, any>>({})
const selection = ref<any[]>([])
const loading = ref(false)
const dictionary = reactive<Record<string, any>>({
  id: null,
  code: ''
})
const tableData = reactive<any>({
  total: 0
})
const pagination = reactive({
  size: 10,
  current: 1
})

const tableRef = ref<any>(null)
const editRef = ref<any>(null)

onMounted(async () => {
  // 演示环境没有左侧字典列表可点，自动选中第一个字典，避免页面只剩“点击字典查看详情”
  if (import.meta.env.VITE_DEMO === 'true' && queryParams.dictionaryId === -1) {
    try {
      const res: any = await dictionaryApi.page({ pageNum: 1, pageSize: 1 })
      const first = res?.data?.records?.[0]
      if (first) {
        Object.assign(dictionary, { id: first.id, code: first.code })
        queryParams.dictionaryId = first.id
        if (first.name) dictionary.name = first.name
      }
    } catch {
      /* 取不到字典列表时保持空态 */
    }
  }
  fetch({
    ...queryParams,
    ...sort
  })
})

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
    ...queryParams,
    ...sort
  })
}

function reset() {
  queryParams.code = ''
  queryParams.name = ''
  queryParams.dictionaryId = dictionary.id
  Object.keys(sort).forEach(k => delete sort[k])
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
      const ids = []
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
  dictionaryItemApi.delete({ ids: ids }).then((response: any) => {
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
  editRef.value.setDictionaryItem({
    id: null,
    status: true,
    dictionaryId: dictionary.id,
    dictionaryCode: dictionary.code
  })
}

function edit(row: any) {
  editRef.value.setDictionaryItem(row)
  dialog.type = 'edit'
  dialog.isVisible = true
}

function fetch(params: Record<string, any> = {}) {
  loading.value = true

  params.size = pagination.size
  params.current = pagination.current
  dictionaryItemApi.page(params).then((response: any) => {
    const res = response.data
    loading.value = false
    if (res.isError) {
      return
    }
    Object.assign(tableData, res.data)
  })
}

function sortChange(val: any) {
  sort.field = val.prop
  sort.order = val.order
  search()
}

function dictionaryClick(dictionaryData: any) {
  queryParams.dictionaryId = dictionaryData.id
  Object.assign(dictionary, dictionaryData)
  search()
}
</script>
<style lang="scss" scoped>
</style>
