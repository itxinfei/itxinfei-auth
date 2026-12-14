<template>
  <div class="app-container">
    <div class="filter-container">
      <el-input v-model="queryParams.username" :placeholder="$t('table.user.username')" class="filter-item search-item" />
      <el-input v-model="queryParams.deptName" :placeholder="$t('table.user.dept')" class="filter-item search-item" />
      <el-date-picker
        v-model="queryParams.timeRange"
        :range-separator="null"
        :start-placeholder="$t('table.user.createTime')"
        value-format="YYYY-MM-DD"
        class="filter-item search-item date-range-item"
        type="daterange"
      />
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
          <el-dropdown-item v-has-permission="['user:add']" @click="add">{{ $t('table.add') }}</el-dropdown-item>
          <el-dropdown-item v-has-permission="['user:delete']" @click="batchDelete">{{ $t('table.delete') }}</el-dropdown-item>
          <el-dropdown-item v-has-permission="['user:reset']" @click="resetPassword">{{ $t('table.resetPassword') }}</el-dropdown-item>
          <el-dropdown-item v-has-permission="['user:export']" @click="exportExcel">{{ $t('table.export') }}</el-dropdown-item>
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
      <el-table-column :label="$t('table.user.username')" prop="username" :show-overflow-tooltip="true" align="center" min-width="120px">
        <template #default="scope">
          <span>{{ scope.row.username }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.user.sex')"
        :filters="[{ text: $t('common.sex.male'), value: '0' }, { text: $t('common.sex.female'), value: '1' }, { text: $t('common.sex.secret'), value: '2' }]"
        :filter-method="filterSex"
        class-name="status-col"
      >
        <template #default="{row}">
          <el-tag :type="sexFilter(row.sex)">
            {{ transSex(row.sex) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column :label="$t('table.user.email')" :show-overflow-tooltip="true" align="center" min-width="150px">
        <template #default="scope">
          <span>{{ scope.row.email }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('table.user.dept')" align="center" min-width="100px">
        <template #default="scope">
          <span>{{ scope.row.deptName }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.user.status')"
        :filters="[{ text: $t('common.status.valid'), value: '1' }, { text: $t('common.status.invalid'), value: '0' }]"
        :filter-method="filterStatus"
        class-name="status-col"
      >
        <template #default="{row}">
          <el-tag :type="statusFilter(row.status)">
            {{ row.status === '1' ? $t('common.status.valid') : $t('common.status.invalid') }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column :label="$t('table.user.createTime')" prop="createTime" align="center" min-width="180px" sortable="custom">
        <template #default="scope">
          <span>{{ scope.row.createTime }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('table.operation')" align="center" min-width="150px" class-name="small-padding fixed-width">
        <template #default="{row}">
          <el-icon v-hasPermission="['user:view']" class="table-operation" style="color: #87d068;" @click="view(row)"><View /></el-icon>
          <el-icon v-hasPermission="['user:update']" class="table-operation" style="color: #2db7f5;" @click="edit(row)"><Setting /></el-icon>
          <el-icon v-hasPermission="['user:delete']" class="table-operation" style="color: #f50;" @click="singleDelete(row)"><Delete /></el-icon>
          <el-link v-has-no-permission="['user:view','user:update','user:delete']" class="no-perm">
            {{ $t('tips.noPermission') }}
          </el-link>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" v-model:page="pagination.num" v-model:limit="pagination.size" :total="total" @pagination="fetch" />
    <user-edit
      ref="editRef"
      :dialog-visible="dialog.isVisible"
      :title="dialog.title"
      @success="editSuccess"
      @close="editClose"
    />
    <user-view
      ref="viewRef"
      :dialog-visible="userViewVisible"
      @close="viewClose"
    />
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：用户管理列表页（迁移自 Vue 2 UserManage；filters 迁函数，$store 迁 Pinia，接口走 request）
 */
import { computed, reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, View, Setting, Delete } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import request from '@/utils/request'
import { useUserStore } from '@/store/modules/account'
import Pagination from '@/components/Pagination/index.vue'
import UserEdit from './Edit.vue'
import UserView from './View.vue'

const { t } = useI18n()

// filters 迁为组件内函数（Vue 3 移除过滤器管道语法）
function sexFilter(status: any) {
  const map: Record<string | number, string> = {
    0: 'success',
    1: 'danger',
    2: 'info'
  }
  return map[status]
}

function statusFilter(status: any) {
  const map: Record<string | number, string> = {
    0: 'danger',
    1: 'success'
  }
  return map[status]
}

const userStore = useUserStore()
const currentUser = computed(() => userStore.user || {})

const dialog = reactive({
  isVisible: false,
  title: ''
})
const userViewVisible = ref(false)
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
const editRef = ref<any>(null)
const viewRef = ref<any>(null)

onMounted(() => {
  fetch()
})

function transSex(sex: any) {
  switch (sex) {
    case '0':
      return t('common.sex.male')
    case '1':
      return t('common.sex.female')
    default:
      return t('common.sex.secret')
  }
}

function filterStatus(value: any, row: any) {
  return row.status === value
}

function filterSex(value: any, row: any) {
  return row.sex === value
}

function viewClose() {
  userViewVisible.value = false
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
  request.download('system/user/excel', {
    pageSize: pagination.size,
    pageNum: pagination.num,
    ...queryParams.value
  }, `user_${new Date().getTime()}.xlsx`)
}

function add() {
  dialog.title = t('common.add')
  dialog.isVisible = true
}

function resetPassword() {
  if (!selection.value.length) {
    ElMessage({
      message: t('tips.noDataSelected'),
      type: 'warning'
    })
    return
  }
  ElMessageBox.confirm(t('tips.confirmRestPassword'), t('common.tips'), {
    confirmButtonText: t('common.confirm'),
    cancelButtonText: t('common.cancel'),
    type: 'warning'
  })
    .then(() => {
      const userNames: string[] = []
      selection.value.forEach((u) => {
        userNames.push(u.username)
      })
      request.put('system/user/password/reset', {
        usernames: userNames.join(',')
      }).then(() => {
        ElMessage({
          message: t('tips.resetPasswordSuccess'),
          type: 'success'
        })
        clearSelections()
      })
    })
    .catch(() => {
      clearSelections()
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
      const userIds: string[] = []
      let contain = false
      selection.value.forEach((u) => {
        if (u.userId === currentUser.value.userId) {
          contain = true
          return
        }
        userIds.push(u.userId)
      })
      if (contain) {
        ElMessage({
          message: t('tips.containCurrentUser'),
          type: 'warning'
        })
        clearSelections()
      } else {
        deleteRows(userIds)
      }
    })
    .catch(() => {
      clearSelections()
    })
}

function clearSelections() {
  tableRef.value.clearSelection()
}

function deleteRows(userIds: string[]) {
  request.delete(`system/user/${userIds}`).then(() => {
    ElMessage({
      message: t('tips.deleteSuccess'),
      type: 'success'
    })
    search()
  })
}

function view(row: any) {
  viewRef.value.setUser(row)
  userViewVisible.value = true
}

function edit(row: any) {
  let roleId: string[] = []
  if (row.roleId && typeof row.roleId === 'string') {
    roleId = row.roleId.split(',')
    row.roleId = roleId
  }
  editRef.value.setUser(row)
  dialog.title = t('common.edit')
  dialog.isVisible = true
}

function fetch(params: Record<string, any> = {}) {
  params.pageSize = pagination.size
  params.pageNum = pagination.num
  if (queryParams.value.timeRange) {
    params.createTimeFrom = queryParams.value.timeRange[0]
    params.createTimeTo = queryParams.value.timeRange[1]
  }
  loading.value = true
  request.get('system/user', {
    ...params
  }).then((r) => {
    const data = r.data.data
    total.value = data.total
    list.value = data.rows
    loading.value = false
  })
}

function sortChange(val: any) {
  sort.value.field = val.prop
  sort.value.order = val.order
  search()
}
</script>

<style lang="scss" scoped></style>
