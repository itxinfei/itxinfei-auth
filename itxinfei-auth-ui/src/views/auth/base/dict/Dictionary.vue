<template>
  <div class="app-container">
    <div class="filter-container">
      <el-input
        v-model="queryParams.code"
        :placeholder="$t('table.dictionary.code')"
        class="filter-item search-item"
      />
      <el-input
        v-model="queryParams.name"
        :placeholder="$t('table.dictionary.name')"
        class="filter-item search-item"
      />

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
      @row-click="rowClick"
      @selection-change="onSelectChange"
      @sort-change="sortChange"
    >
      <el-table-column align="center" type="selection" width="40px" />
      <el-table-column
        :label="$t('table.dictionary.code')"
        :show-overflow-tooltip="true"
        align="center"
        prop="name"
      >
        <template #default="scope">
          <span>{{ scope.row.code }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.dictionary.name')"
        :show-overflow-tooltip="true"
        align="center"
        prop="name"
      >
        <template #default="scope">
          <span>{{ scope.row.name }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.dictionary.describe')"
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
        :label="$t('table.dictionary.status')"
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
    <dictionary-edit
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
 * 描述：字典列表页（迁移自 Vue 2 DictionaryManage；筛选/表格/分页/新增编辑弹窗）
 */
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Edit, Delete } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import Pagination from '@/components/Pagination/index.vue'
import DictionaryEdit from './Edit.vue'
import dictionaryApi from '@/api/Dictionary.js'

const { t } = useI18n()

const emit = defineEmits<{
  (e: 'dictionaryClick', row: any): void
  (e: 'resetItem'): void
}>()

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
const queryParams = reactive<Record<string, any>>({})
const sort = reactive<Record<string, any>>({})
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

onMounted(() => {
  fetch()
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
  Object.keys(queryParams).forEach(k => delete queryParams[k])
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
  dictionaryApi.delete({ ids: ids }).then((response: any) => {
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
  editRef.value.setDictionary(false)
}

function edit(row: any) {
  editRef.value.setDictionary(row)
  dialog.type = 'edit'
  dialog.isVisible = true
}

function fetch(params: Record<string, any> = {}) {
  loading.value = true
  params.size = pagination.size
  params.current = pagination.current
  dictionaryApi.page(params).then((response: any) => {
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

function rowClick(row: any) {
  emit('dictionaryClick', row)
}
</script>
<style lang="scss" scoped>
</style>
