<template>
  <div class="app-container">
    <div class="filter-container">
      <label style="color:#909399;font-weight:500;">编码：</label>
      <el-input
        v-model="queryParams.code"
        :placeholder="$t('table.role.code')"
        class="filter-item search-item"
        clearable
      />
      <label style="color:#909399;font-weight:500;">角色名称：</label>
      <el-input
        v-model="queryParams.name"
        :placeholder="$t('table.role.name')"
        class="filter-item search-item"
        clearable
      />
      <el-date-picker
        v-model="queryParams.timeRange"
        :range-separator="null"
        class="filter-item search-item date-range-item"
        end-placeholder="结束日期"
        format="YYYY-MM-DD HH:mm:ss"
        start-placeholder="开始日期"
        type="daterange"
        style="width: 300px;"
        value-format="YYYY-MM-DD HH:mm:ss"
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
        v-has-any-permission="['role:add','role:delete','role:export']"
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
            v-has-permission="['role:add']"
            @click="add"
          >{{ $t('table.add') }}</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['role:delete']"
            @click="batchDelete"
          >{{ $t('table.delete') }}</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['role:export']"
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
        <el-table-column :label="$t('table.role.code')" align="center" prop="code" width="200px">
          <template #default="scope">
            <span>{{ scope.row.code }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.role.name')"
          :show-overflow-tooltip="true"
          align="center"
          prop="name"
        >
          <template #default="scope">
            <span>{{ scope.row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t('table.role.describe')"
          :show-overflow-tooltip="true"
          align="center"
          prop="describe"
        >
          <template #default="scope">
            <span>{{ scope.row.describe }}</span>
          </template>
        </el-table-column>
			<!--
        <el-table-column :label="$t('table.role.dsType')" align="center" width="100px">
          <template #default="scope">
            <span>{{ scope.row.dsType.desc }}</span>
          </template>
        </el-table-column>
			-->
        <el-table-column :label="$t('table.role.readonly')" align="center" width="80px">
          <template #default="scope">
            <span>{{ scope.row.readonly ? '是' : '否' }}</span>
          </template>
        </el-table-column>
        <el-table-column
          :filter-method="filterStatus"
          :filters="[{ text: $t('common.status.valid'), value: true }, { text: $t('common.status.invalid'), value: false }]"
          :label="$t('table.role.status')"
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
          width="150px"
        >
          <template #default="{row}">
            <i v-hasPermission="['role:update']" style="color:#009EFF;" @click="edit(row)">编辑</i>
            <el-divider direction="vertical"></el-divider>
            <el-dropdown v-has-any-permission="['role:delete','role:auth','role:config']">
              <span class="el-dropdown-link" style="color:#009EFF;">
                {{ $t('table.more') }}
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
            <el-dropdown-menu>
                <el-dropdown-item
                  v-hasPermission="['role:delete']"
                  :icon="Delete"
                  style="color: #E05635;"
                  @click="singleDelete(row)"
                >删除</el-dropdown-item>
                <el-dropdown-item
                  v-hasPermission="['role:auth']"
                  :icon="User"
                  style="color: #009EFF;"
                  @click="authUser(row)"
                >授权</el-dropdown-item>
                <el-dropdown-item
                  v-hasPermission="['role:config']"
                  :icon="Setting"
                  style="color: #009EFF;"
                  @click="authResource(row)"
                >配置</el-dropdown-item>
              </el-dropdown-menu>
          </template>
            </el-dropdown>

            <el-link
              v-has-no-permission="['role:update','role:delete','role:auth','role:config']"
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
      <role-edit
        ref="editRef"
        :dialog-visible="dialog.isVisible"
        :type="dialog.type"
        @close="editClose"
        @success="editSuccess"
      />
      <user-role
        ref="userRoleRef"
        :dialog-visible="userRoleDialog.isVisible"
        @close="userRoleClose"
        @success="userRoleSuccess"
      />
      <role-authority
        ref="roleAuthorityRef"
        :dialog-visible="roleAuthorityDialog.isVisible"
        @close="roleAuthorityClose"
        @success="roleAuthoritySuccess"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：角色管理列表页（迁移自 Vue 2 RoleManage；筛选/表格/分页/三个子弹窗）
 */
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Delete, User, Setting } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import Pagination from '@/components/Pagination/index.vue'
import RoleEdit from './Edit.vue'
import UserRole from './UserRole.vue'
import RoleAuthority from './RoleAuthority.vue'
import roleApi from '@/api/Role.js'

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
const userRoleDialog = reactive({
  isVisible: false
})
const roleAuthorityDialog = reactive({
  isVisible: false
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
const userRoleRef = ref<any>(null)
const roleAuthorityRef = ref<any>(null)

onMounted(() => {
  fetch()
})

function filterStatus(value: boolean, row: any) {
  return row.status === value
}

function editClose() {
  dialog.isVisible = false
}

function userRoleClose() {
  userRoleDialog.isVisible = false
}

function roleAuthorityClose() {
  roleAuthorityDialog.isVisible = false
}

function editSuccess() {
  search()
}

function userRoleSuccess() {
  search()
}

function roleAuthoritySuccess() {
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
  roleApi.delete({ ids: ids }).then((response: any) => {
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
  editRef.value.setRole(false)
}

function edit(row: any) {
  editRef.value.setRole(row)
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
  roleApi.page(params).then((response: any) => {
    const res = response.data
    loading.value = false
    Object.assign(tableData, res.data)
  })
}

function sortChange(val: any) {
  sort.field = val.prop
  sort.order = val.order
  search()
}

function authResource(row: any) {
  roleAuthorityDialog.isVisible = true
  roleAuthorityRef.value.setRoleAuthority(row)
}

function authUser(row: any) {
  userRoleDialog.isVisible = true
  userRoleRef.value.setUserRole(row)
}
</script>
<style lang="scss">
.search-role {
  background-color: #e05635;
  color: #fff;
  border-radius: 5px;
}
.reset-role {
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
</style>
