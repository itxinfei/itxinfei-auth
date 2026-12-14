<template>
  <div class="app-container">
    <div class="filter-container">
      <el-input v-model="queryParams.clientId" placeholder="clientId" class="filter-item search-item" />
      <el-button class="filter-item" type="primary" plain @click="search">
        {{ $t('table.search') }}
      </el-button>
      <el-button class="filter-item" type="warning" plain @click="reset">
        {{ $t('table.reset') }}
      </el-button>
      <el-dropdown v-has-any-permission="['user:add','user:delete','user:reset','user:export']" trigger="click" class="filter-item">
        <el-button>
          {{ $t('table.more') }}<el-icon class="el-icon--right"><ArrowDown /></el-icon>
        </el-button>
        <template #dropdown>
            <el-dropdown-menu>
          <el-dropdown-item v-has-permission="['client:add']" @click="add">{{ $t('table.add') }}</el-dropdown-item>
          <el-dropdown-item v-has-permission="['client:delete']" @click="batchDelete">{{ $t('table.delete') }}</el-dropdown-item>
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
      :highlight-current-row="true"
      @selection-change="onSelectChange"
    >
      <el-table-column type="selection" align="center" width="40px" />
      <el-table-column label="clientId" prop="clientId" :show-overflow-tooltip="true" align="center">
        <template #default="scope">
          <span>{{ scope.row.clientId }}</span>
        </template>
      </el-table-column>
      <el-table-column label="clientSecret" prop="clientSecret" :show-overflow-tooltip="true" align="center" min-width="100px">
        <template #default>
          <span>******</span>
        </template>
      </el-table-column>
      <el-table-column label="scope" prop="scope" :show-overflow-tooltip="true" align="center">
        <template #default="scope">
          <span>{{ scope.row.scope }}</span>
        </template>
      </el-table-column>
      <el-table-column label="authorizedGrantTypes" prop="authorizedGrantTypes" :show-overflow-tooltip="true" align="center" min-width="170px">
        <template #default="scope">
          <span>{{ scope.row.authorizedGrantTypes }}</span>
        </template>
      </el-table-column>
      <el-table-column label="accessTokenValidity" prop="accessTokenValidity" :show-overflow-tooltip="true" align="center" min-width="160px">
        <template #default="scope">
          <span>{{ scope.row.accessTokenValidity }} s</span>
        </template>
      </el-table-column>
      <el-table-column label="refreshTokenValidity" prop="refreshTokenValidity" :show-overflow-tooltip="true" align="center" min-width="160px">
        <template #default="scope">
          <span>{{ (scope.row.refreshTokenValidity) ? (scope.row.refreshTokenValidity + 's') : '' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="webServerRedirectUri" prop="webServerRedirectUri" :show-overflow-tooltip="true" align="center" min-width="180px">
        <template #default="scope">
          <span>{{ scope.row.webServerRedirectUri }}</span>
        </template>
      </el-table-column>
      <el-table-column label="autoapprove" prop="autoapprove" :show-overflow-tooltip="true" align="center" min-width="140px">
        <template #default="{row}">
          <el-tag v-if="row.autoapprove !== null" :type="approveFilter(row.autoapprove)">
            {{ transApprove(row.autoapprove) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column :label="$t('table.operation')" align="center" min-width="150px" class-name="small-padding fixed-width" fixed="right">
        <template #default="{row}">
          <el-icon v-hasPermission="['client:decrypt']" class="table-operation" style="color: #87d068;" @click="unlock(row)"><Unlock /></el-icon>
          <el-icon v-hasPermission="['client:update']" class="table-operation" style="color: #2db7f5;" @click="edit(row)"><Setting /></el-icon>
          <el-icon v-hasPermission="['client:delete']" class="table-operation" style="color: #f50;" @click="singleDelete(row)"><Delete /></el-icon>
          <el-link v-has-no-permission="['client:decrypt','client:update','client:delete']" class="no-perm">
            {{ $t('tips.noPermission') }}
          </el-link>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" v-model:page="pagination.num" v-model:limit="pagination.size" :total="total" @pagination="fetch" />
    <client-edit
      ref="editRef"
      :dialog-visible="dialog.isVisible"
      :title="dialog.title"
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
 * 描述：OAuth 客户端管理列表页（迁移自 Vue 2 ClientManage；filters 迁函数、图标迁 EP）
 */
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Unlock, Setting, Delete } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import request from '@/utils/request'
import Pagination from '@/components/Pagination/index.vue'
import ClientEdit from './Edit.vue'

const { t } = useI18n()

// filters.approveFilter 迁为组件内函数（Vue 3 移除过滤器管道语法）
function approveFilter(status: number) {
  const map: Record<number, string> = {
    1: 'success',
    0: 'danger'
  }
  return map[status]
}

const dialog = reactive({
  isVisible: false,
  title: '',
  type: ''
})
const tableKey = ref(0)
const loading = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const queryParams = ref<Record<string, any>>({})
const selection = ref<any[]>([])
const pagination = reactive({
  size: 10,
  num: 1
})

const tableRef = ref<any>(null)
const editRef = ref<any>(null)

onMounted(() => {
  fetch()
})

function transApprove(v: number) {
  switch (v) {
    case 0:
      return 'false'
    case 1:
      return 'true'
    default:
      return ''
  }
}

function editSuccess() {
  search()
}

function editClose() {
  dialog.isVisible = false
}

function onSelectChange(sel: any[]) {
  selection.value = sel
}

function add() {
  dialog.title = t('common.add')
  dialog.isVisible = true
  dialog.type = 'add'
}

function edit(row: any) {
  editRef.value.setClient(row)
  dialog.title = t('common.edit')
  dialog.isVisible = true
  dialog.type = 'edit'
}

function unlock(row: any) {
  request.get(`auth/client/secret/${row.clientId}`).then((r) => {
    ElMessage({
      showClose: true,
      message: t('tips.clientOriginSecret') + r.data.data,
      duration: 0,
      type: 'success'
    })
  })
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
      const clientIds: string[] = []
      selection.value.forEach((c) => {
        clientIds.push(c.clientId)
      })
      deleteClients(clientIds)
    })
    .catch(() => {
      clearSelections()
    })
}

function singleDelete(row: any) {
  tableRef.value.toggleRowSelection(row, true)
  batchDelete()
}

function deleteClients(clientIds: string[]) {
  request.delete('auth/client', { clientIds }).then(() => {
    ElMessage({
      message: t('tips.deleteSuccess'),
      type: 'success'
    })
    search()
  })
}

function clearSelections() {
  tableRef.value.clearSelection()
}

function search() {
  fetch({
    ...queryParams.value
  })
}

function reset() {
  queryParams.value = {}
  search()
}

function fetch(params: Record<string, any> = {}) {
  params.pageSize = pagination.size
  params.pageNum = pagination.num
  loading.value = true
  request.get('auth/client', {
    ...params
  }).then((r) => {
    const data = r.data.data
    total.value = data.total
    list.value = data.rows
    loading.value = false
  })
}
</script>

<style lang="scss" scoped>
</style>
