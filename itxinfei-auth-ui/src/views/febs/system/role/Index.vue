<template>
  <div class="role">
    <el-row :gutter="10">
      <el-col :xs="24" :sm="14">
        <div class="app-container">
          <div class="filter-container">
            <el-input v-model="queryParams.roleName" :placeholder="$t('table.role.roleName')" class="filter-item search-item" />
            <el-button class="filter-item" type="primary" plain @click="search">
              {{ $t('table.search') }}
            </el-button>
            <el-button class="filter-item" type="warning" plain @click="reset">
              {{ $t('table.reset') }}
            </el-button>
            <el-dropdown v-has-any-permission="['role:add','role:delete','role:export']" trigger="click" class="filter-item">
              <el-button>
                {{ $t('table.more') }}<el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
            <el-dropdown-menu>
                <el-dropdown-item v-has-permission="['role:add']" @click="add">{{ $t('table.add') }}</el-dropdown-item>
                <el-dropdown-item v-has-permission="['role:delete']" @click="batchDelete">{{ $t('table.delete') }}</el-dropdown-item>
                <el-dropdown-item v-has-permission="['role:export']" @click="exportExcel">{{ $t('table.export') }}</el-dropdown-item>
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
            <el-table-column :label="$t('table.role.roleName')" prop="username" :show-overflow-tooltip="true" align="center" min-width="100px">
              <template #default="scope">
                <span>{{ scope.row.roleName }}</span>
              </template>
            </el-table-column>
            <el-table-column :label="$t('table.role.remark')" prop="remark" :show-overflow-tooltip="true" align="center" min-width="200px">
              <template #default="scope">
                <span>{{ scope.row.remark }}</span>
              </template>
            </el-table-column>
            <el-table-column :label="$t('table.role.createTime')" prop="createTime" :show-overflow-tooltip="true" align="center" min-width="180px" sortable="custom">
              <template #default="scope">
                <span>{{ scope.row.createTime }}</span>
              </template>
            </el-table-column>
            <el-table-column :label="$t('table.operation')" align="center" width="150px" class-name="small-padding fixed-width">
              <template #default="{row}">
                <el-icon v-hasPermission="['role:update']" class="table-operation" style="color: #2db7f5;" @click="edit(row)"><Setting /></el-icon>
                <el-icon v-hasPermission="['role:delete']" class="table-operation" style="color: #f50;" @click="singleDelete(row)"><Delete /></el-icon>
                <el-link v-has-no-permission="['role:update','role:delete']" class="no-perm">
                  {{ $t('tips.noPermission') }}
                </el-link>
              </template>
            </el-table-column>
          </el-table>
          <pagination v-show="total>0" v-model:page="pagination.num" v-model:limit="pagination.size" :total="total" @pagination="fetch" />
        </div>
      </el-col>
      <el-col :xs="24" :sm="10">
        <el-card class="box-card">
          <template #header>
            <div class="clearfix">
              <span>{{ role.roleId === '' ? $t('common.add') : $t('common.edit') }}</span>
            </div>
          </template>
          <div>
            <el-form ref="formRef" :model="role" :rules="rules" label-position="right" label-width="100px">
              <el-form-item :label="$t('table.role.roleName')" prop="roleName">
                <el-input v-model="role.roleName" :readonly="role.roleId === '' ? false : 'readonly'" />
              </el-form-item>
              <el-form-item :label="$t('table.role.remark')" prop="remark">
                <el-input v-model="role.remark" type="textarea" rows="3" />
              </el-form-item>
              <el-form-item :label="$t('table.role.perms')" prop="remark">
                <el-tree
                  ref="permsTreeRef"
                  :data="permsTree"
                  :check-strictly="true"
                  show-checkbox
                  accordion
                  node-key="id"
                  highlight-current
                />
              </el-form-item>
            </el-form>
          </div>
        </el-card>
        <el-card class="box-card">
          <el-row>
            <el-col :span="24" style="text-align: right">
              <el-button type="primary" plain @click="submit">{{ role.roleId === '' ? $t('common.add') : $t('common.edit') }}</el-button>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：角色管理页（迁移自 Vue 2 RoleManage；双栏布局 + 权限树，接口走 request）
 */
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Setting, Delete } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import request from '@/utils/request'
import Pagination from '@/components/Pagination/index.vue'

const { t } = useI18n()

const tableKey = ref(0)
const loading = ref(false)
const list = ref<any[]>([])
const selection = ref<any[]>([])
const total = ref(0)
const permsTree = ref<any[]>([])
const queryParams = ref<Record<string, any>>({})
const sort = ref<Record<string, any>>({})
const pagination = reactive({
  size: 10,
  num: 1
})
const role = reactive<Record<string, any>>(initRole())

const rules = {
  roleName: [
    { required: true, message: t('rules.require'), trigger: 'blur' },
    { min: 3, max: 10, message: t('rules.range3to10'), trigger: 'blur' },
    {
      validator: (rule: any, value: string, callback: (e?: Error | string) => void) => {
        if (!role.roleId) {
          request.get(`system/role/check/${value}`).then((r) => {
            if (!r.data) {
              callback(t('rules.roleNameExist'))
            } else {
              callback()
            }
          })
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  remark: { max: 50, message: t('rules.noMoreThan50'), trigger: 'blur' }
}

const tableRef = ref<any>(null)
const formRef = ref<any>(null)
const permsTreeRef = ref<any>(null)

onMounted(() => {
  fetch()
  initMenuTree()
})

function initRole() {
  return {
    roleId: '',
    roleName: '',
    remark: ''
  }
}

function initMenuTree() {
  request.get('system/menu').then((r) => {
    permsTree.value = r.data.data.rows
  })
}

function onSelectChange(sel: any[]) {
  selection.value = sel
}

function clearSelections() {
  tableRef.value.clearSelection()
}

function exportExcel() {
  request.download('system/role/excel', {
    pageSize: pagination.size,
    pageNum: pagination.num,
    ...queryParams.value
  }, `role_${new Date().getTime()}.xlsx`)
}

function edit(row: any) {
  formRef.value?.clearValidate()
  Object.keys(role).forEach((k) => {
    delete (role as any)[k]
  })
  Object.assign(role, { ...row })
  if (role.menuIds) {
    permsTreeRef.value.setCheckedKeys(role.menuIds.split(','))
  } else {
    permsTreeRef.value.setCheckedKeys([])
  }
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
      const roleIds: string[] = []
      selection.value.forEach((r) => {
        roleIds.push(r.roleId)
      })
      deleteRoles(roleIds)
    })
    .catch(() => {
      clearSelections()
    })
}

function deleteRoles(roleIds: string[]) {
  request.delete(`system/role/${roleIds}`).then(() => {
    ElMessage({
      message: t('tips.deleteSuccess'),
      type: 'success'
    })
    search()
  })
}

function submit() {
  formRef.value?.validate((valid: boolean) => {
    if (valid) {
      role.menuIds = permsTreeRef.value.getCheckedKeys().join(',')
      role.createTime = role.modifyTime = null
      if (role.roleId) {
        request.put('system/role', { ...role }).then(() => {
          ElMessage({
            message: t('tips.updateSuccess'),
            type: 'success'
          })
          reset()
        })
      } else {
        request.post('system/role', { ...role }).then(() => {
          ElMessage({
            message: t('tips.createSuccess'),
            type: 'success'
          })
          reset()
        })
      }
    }
  })
}

function add() {
  resetForm()
}

function sortChange(val: any) {
  sort.value.field = val.prop
  sort.value.order = val.order
  search()
}

function reset() {
  resetForm()
  queryParams.value = {}
  sort.value = {}
  tableRef.value.clearSort()
  search()
}

function resetForm() {
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.keys(role).forEach((k) => {
    delete (role as any)[k]
  })
  Object.assign(role, initRole())
  permsTreeRef.value.setCheckedKeys([])
}

function search() {
  resetForm()
  fetch({
    ...queryParams.value,
    ...sort.value
  })
}

function fetch(params: Record<string, any> = {}) {
  loading.value = true
  params.pageSize = pagination.size
  params.pageNum = pagination.num
  request.get('system/role', { ...params }).then((r) => {
    const data = r.data.data
    list.value = data.rows
    total.value = data.total
    loading.value = false
  })
}
</script>

<style lang="scss" scoped>
  .role {
    margin: 10px;
    .app-container {
      margin: 0 0 10px 0 !important;
    }
  }
  .el-card.is-always-shadow {
    box-shadow: none;
  }
  .el-card {
    border-radius: 0;
    border: none;
    .el-card__header {
      padding: 10px 20px !important;
      border-bottom: 1px solid #f1f1f1 !important;
    }
  }
</style>
