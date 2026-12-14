<template>
  <div class="menu">
    <el-row :gutter="10">
      <el-col :sm="7" :xs="24">
        <div class="app-container">
          <div class="filter-container-menu">
            <el-input
              v-model="name"
              :placeholder="$t('table.menu.name')"
              class="filter-item search-item"
              clearable
              @keyup.enter="search"
            />
            <el-button
              style="background-color: #E05635;color: #fff;border-radius: 5px;border-color: #DCDFE6;"
              @click="search"
            >{{ $t('table.search') }}&nbsp;</el-button>
            <el-button
              style="background-color: #fff;color: #606266;border-radius: 5px;border-color: #DCDFE6;"
              @click="reset"
            >{{ $t('table.reset') }}</el-button>
            <el-tooltip
              class="item"
              style="margin-top: 10px;"
              content="新增/删除时，请先勾选菜单"
              effect="dark"
              placement="right"
            >
              <el-dropdown
                v-has-any-permission="['menu:add','menu:delete','menu:export']"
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
                    v-has-permission="['menu:add']"
                    @click="add"
                  >{{ $t('table.add') }}</el-dropdown-item>
                  <el-dropdown-item
                    v-has-permission="['menu:delete']"
                    @click="deleteMenu"
                  >{{ $t('table.delete') }}</el-dropdown-item>
                  <el-dropdown-item
                    v-has-permission="['menu:export']"
                    @click="exportExcel"
                  >{{ $t('table.export') }}</el-dropdown-item>
                </el-dropdown-menu>
          </template>
              </el-dropdown>
            </el-tooltip>
          </div>
          <commonTree ref="menuTreeRef" :tree-data="menuTree" @nodeClick="nodeClick">
            <template #default="treeNode">
              <span class="tree-icon">
                <i :class="treeNode.data.icon ? treeNode.data.icon : 'el-icon-document'" />
              </span>
              <span class="tree-icon">
                <el-badge
                  :type="treeNode.data.isEnable ? 'success' :'danger'"
                  class="status-item"
                  is-dot
                />
              </span>
            </template>
          </commonTree>
        </div>
      </el-col>
      <el-col :sm="8" :xs="24">
        <el-card class="box-card">
          <template #header>
            <div class="clearfix" style="background-color: #FCFBFF">
              <span>{{ menu.id === '' ? $t('common.add') : $t('common.edit') }}</span>
            </div>
          </template>
          <div>
            <el-form
              ref="formRef"
              :model="menu"
              :rules="rules"
              label-position="right"
              label-width="100px"
            >
              <el-form-item :label="$t('table.menu.parentId')" prop="parentId">
                <el-tooltip
                  :content="$t('tips.topId')"
                  class="item"
                  effect="dark"
                  placement="right"
                >
                  <el-input v-model="menu.parentId" readonly />
                </el-tooltip>
              </el-form-item>
              <el-form-item :label="$t('table.menu.name')" prop="name">
                <el-input v-model="menu.name" />
              </el-form-item>
              <!-- <el-form-item :label='$t("table.menu.type")' prop='type'>
                <el-radio-group v-model='menu.type'>
                  <el-radio label='DIR'>目录</el-radio>
                  <el-radio label='MENU'>菜单</el-radio>
                </el-radio-group>
              </el-form-item>-->
              <el-form-item :label="$t('table.menu.path')" prop="path">
                <el-input v-model="menu.path" @keyup.enter="menuPath" />
                <span>{{ menuComponent }}</span>
              </el-form-item>
              <el-form-item :label="$t('table.menu.icon')" prop="icon">
                <el-input v-model="menu.icon">
                  <template #append>
                    <el-button
                      :icon="Brush"
                      style="padding-left: 0;"
                      @click="chooseIcons"
                    />
                  </template>
                </el-input>
              </el-form-item>
              <el-row>
                <el-col :span="17">
                  <el-form-item :label="$t('table.status')" prop="isEnable">
                    <el-switch
                      v-model="menu.isEnable"
                      :active-text="$t('common.status.valid')"
                      :inactive-text="$t('common.status.invalid')"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item :label="$t('table.menu.isPublic')" prop="isPublic">
                    <el-switch
                      v-model="menu.isPublic"
                      :active-text="$t('common.yes')"
                      :inactive-text="$t('common.no')"
                    />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-form-item :label="$t('table.menu.sortValue')" prop="sortValue">
                <el-input-number
                  v-model="menu.sortValue"
                  :max="100"
                  :min="0"
                  @change="handleNumChange"
                />
              </el-form-item>
              <el-form-item :label="$t('table.menu.group')" prop="group">
                <el-tooltip class="item" content="用于区分多组菜单" effect="dark" placement="right">
                  <el-input v-model="menu.group" />
                </el-tooltip>
              </el-form-item>
              <el-form-item :label="$t('table.menu.describe')" prop="describe">
                <el-input v-model="menu.describe" />
              </el-form-item>
            </el-form>
          </div>
        </el-card>
        <el-card class="box-card submit-card">
          <el-row>
            <el-col :span="24" style="text-align: center">
              <el-button
                style="background-color: #E05635;color: #fff;"
                @click="submit"
              >{{ menu.id === '' ? $t('common.add') : $t('common.edit') }}</el-button>
            </el-col>
          </el-row>
        </el-card>
      </el-col>

      <el-col :sm="9" :xs="24">
        <el-card class="box-card">
          <div class="app-container">
            <div class="filter-container">
              <el-input
                v-model="resourceQueryParams.code"
                :placeholder="$t('table.resource.code')"
                class="filter-item search-item"
                style="width: 155px;"
              />
              <el-input
                v-model="resourceQueryParams.name"
                :placeholder="$t('table.resource.name')"
                class="filter-item search-item"
                style="width: 155px;"
              />
              <el-button
                style="background-color: #E05635;color: #fff;border-radius: 5px;border-color: #DCDFE6;"
                @click="resourceSearch"
              >{{ $t('table.search') }}</el-button>
              <el-dropdown
                v-has-any-permission="['resource:add','resource:delete']"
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
                    v-has-permission="['resource:add']"
                    :disabled="!menu.id"
                    @click="resourceAdd"
                  >{{ $t('table.add') }}</el-dropdown-item>
                  <el-dropdown-item
                    v-has-permission="['resource:delete']"
                    @click="resourceBatchDelete"
                  >{{ $t('table.delete') }}</el-dropdown-item>
                </el-dropdown-menu>
          </template>
              </el-dropdown>
            </div>

            <el-table
              :key="resourceTableKey"
              ref="resourceTableRef"
              v-loading="resourceLoading"
              :data="resourceTableData.records"
              fit
              :header-cell-style="{background:'#FCFBFF',border:'0'}"
              style="width: 100%;"
              @selection-change="onResourceSelectChange"
              @sort-change="resourceSortChange"
            >
              <el-table-column align="center" type="selection" width="40px" />
              <el-table-column
                :label="$t('table.resource.code')"
                :show-overflow-tooltip="true"
                align="center"
                prop="code"
              >
                <template #default="scope">
                  <span>{{ scope.row.code }}</span>
                </template>
              </el-table-column>
              <el-table-column
                :label="$t('table.resource.name')"
                :show-overflow-tooltip="true"
                align="center"
                prop="name"
              >
                <template #default="scope">
                  <span>{{ scope.row.name }}</span>
                </template>
              </el-table-column>
              <el-table-column
                :label="$t('table.operation')"
                align="center"
                class-name="small-padding fixed-width"
                width="100px"
              >
                <template #default="{row}">
                  <i
                    v-hasPermission="['resource:update']"
                    style="color: #009EFF;"
                    @click="resourceEdit(row)"
                  >修改</i>
                  <el-divider direction="vertical"></el-divider>
                  <i
                    v-hasPermission="['resource:delete']"
                    style="color: #E05635;"
                    @click="resourceSingleDelete(row)"
                  >删除</i>
                  <el-link
                    v-has-no-permission="['resource:update','resource:delete']"
                    class="no-perm"
                  >{{ $t('tips.noPermission') }}</el-link>
                </template>
              </el-table-column>
            </el-table>
            <pagination
              v-show="resourceTableData.total>0"
              v-model:limit="resourcePagination.size"
              v-model:page="resourcePagination.current"
              :total="Number(resourceTableData.total)"
              @pagination="resourceFetch"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
    <Icons :dialog-visible="iconVisible" @choose="chooseIcon" @close="iconVisible = false" />
    <resource-edit
      ref="resourceEditRef"
      :dialog-visible="dialog.isVisible"
      :type="dialog.type"
      @close="resourceEditClose"
      @success="resourceEditSuccess"
    />
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：菜单管理页（迁移自 Vue 2 MenuManage；三栏：菜单树 / 菜单编辑 / 所属资源表）
 */
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Brush } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import commonTree from '@/components/itxinfei-auth/CommonTree.vue'
import Icons from './Icons.vue'
import ResourceEdit from './Edit.vue'
import Pagination from '@/components/Pagination/index.vue'
import menuApi from '@/api/Menu.js'
import resourceApi from '@/api/Resource.js'

const { t } = useI18n()

const dialog = reactive({
  isVisible: false,
  type: 'add'
})
const iconVisible = ref(false)
const menuTree = ref<any[]>([])
const name = ref('')
const menu = reactive<Record<string, any>>(initMenu())
const resourceQueryParams = reactive<Record<string, any>>({
  menuId: null
})
const resourceTableKey = ref(0)
const resourceSort = reactive<Record<string, any>>({})
const resourceLoading = ref(false)
const resourceSelection = ref<any[]>([])
const resourceTableData = reactive<any>({
  total: 0
})
const resourcePagination = reactive({
  size: 10,
  current: 1
})

const menuTreeRef = ref<any>(null)
const formRef = ref<any>(null)
const resourceTableRef = ref<any>(null)
const resourceEditRef = ref<any>(null)

const rules = {
  name: [
    {
      required: true,
      message: t('rules.require'),
      trigger: 'blur'
    },
    {
      min: 1,
      max: 255,
      message: t('rules.range2to10'),
      trigger: 'blur'
    }
  ],
  path: [
    {
      max: 255,
      message: t('rules.noMoreThan100'),
      trigger: 'blur'
    },
    {
      required: true,
      message: t('rules.require'),
      trigger: 'blur'
    },
    {
      validator: (_rule: any, value: string, callback: (e?: Error | string) => void) => {
        const path = menu.path
        const isUrl = isUrlFn(path)

        if (value === '/' || (!isUrl && value.endsWith('/'))) {
          callback('请填写有效的路由地址')
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const menuComponent = computed(() => {
  let comp = ''
  if (menu.path && menu.path !== '/') {
    const isUrl = isUrlFn(menu.path)
    if (isUrl) {
      comp = `跳转地址：${menu.path}`
    } else {
      comp = `前端组件：itxinfei-auth${menu.path}/Index.vue`
    }
  } else {
    comp = `前端组件：itxinfei-auth/Index.vue`
  }
  return comp
})

watch(() => menu.path, () => {
  computedComponent()
})

function isUrlFn(path: string) {
  const urls = [
    'http://',
    '/http://',
    'https://',
    '/https://',
    'www.',
    '/www.'
  ]
  const urlIndex = urls.findIndex(item => {
    return path.startsWith(item)
  })
  return urlIndex >= 0
}

function menuPath() {
  const isUrl = isUrlFn(menu.path)
  if (!isUrl && !menu.path.startsWith('/')) {
    menu.path = '/' + menu.path
  } else if (isUrl) {
    if (menu.path.startsWith('/')) {
      menu.path = menu.path.substr(1)
    }
  }
}

function computedComponent() {
  const isUrl = isUrlFn(menu.path)
  if (isUrl) {
    menu.component = 'Layout'
  } else {
    if (menu.path) {
      menu.component = `itxinfei-auth${menu.path}/Index`
    } else {
      menu.component = `itxinfei-auth/Index`
    }
  }
}

function initMenuTree() {
  menuApi.allTree({}).then((response: any) => {
    const res = response.data
    menuTree.value = res.data
  })
}

function initMenu() {
  return {
    id: '',
    name: '',
    describe: '',
    code: '',
    isPublic: false,
    path: '',
    component: '',
    isEnable: true,
    sortValue: '',
    parentId: 0,
    icon: '',
    group: ''
  }
}

function exportExcel() {
  ElMessage({
    message: '带完善',
    type: 'success'
  })
}

function nodeClick(data: any) {
  Object.assign(menu, { ...data })
  menu.name = menu.label
  formRef.value?.clearValidate()

  resourceQueryParams.menuId = data.id
  resourceSearch()
}

function handleNumChange(val: any) {
  menu.sortValue = val
}

function chooseIcons() {
  iconVisible.value = true
}

function chooseIcon(icon: string) {
  menu.icon = icon
  iconVisible.value = false
}

function submit() {
  formRef.value?.validate((valid: boolean) => {
    if (valid) {
      menu.createTime = menu.updateTime = null
      if (menu.id) {
        update()
      } else {
        save()
      }
    } else {
      return false
    }
  })
}

function save() {
  console.log(menu.component)
  menuApi.save(menu).then((response: any) => {
    const res = response.data
    if (res.isSuccess) {
      ElMessage({
        message: t('tips.createSuccess'),
        type: 'success'
      })
    }
    reset()
  })
}

function update() {
  console.log(menu)
  menuApi.update(menu).then((response: any) => {
    const res = response.data
    if (res.isSuccess) {
      ElMessage({
        message: t('tips.updateSuccess'),
        type: 'success'
      })
    }
    reset()
  })
}

function reset() {
  initMenuTree()
  name.value = ''
  resetForm()
}

function search() {
  menuTreeRef.value.$refs.treeRef.filter(name.value)
}

function add() {
  resetForm()
  const checked = menuTreeRef.value.$refs.treeRef.getCheckedKeys()
  if (checked.length > 1) {
    ElMessage({
      message: t('tips.onlyChooseOne'),
      type: 'warning'
    })
  } else if (checked.length > 0) {
    menu.parentId = checked[0]
  } else {
    menu.parentId = 0
  }
  resourceQueryParams.menuId = null
  resourceReset()
}

function deleteMenu() {
  const checked = menuTreeRef.value.$refs.treeRef.getCheckedKeys()
  if (checked.length === 0) {
    ElMessage({
      message: t('tips.noNodeSelected'),
      type: 'warning'
    })
  } else {
    ElMessageBox.confirm(
      t('tips.confirmDeleteNode'),
      t('common.tips'),
      {
        confirmButtonText: t('common.confirm'),
        cancelButtonText: t('common.cancel'),
        type: 'warning'
      }
    )
      .then(() => {
        menuApi.delete({ ids: checked }).then((response: any) => {
          const res = response.data
          if (res.isSuccess) {
            ElMessage({
              message: t('tips.deleteSuccess'),
              type: 'success'
            })
          }
          reset()
          resourceQueryParams.menuId = null
          resourceReset()
        })
      })
      .catch(() => {
        menuTreeRef.value.$refs.treeRef.setCheckedKeys([])
      })
  }
}

function resetForm() {
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.assign(menu, initMenu())
}

function resourceAdd() {
  dialog.type = 'add'
  dialog.isVisible = true
  // 弹窗组件挂载时序不确定，取不到实例时只打开空表单，避免整页报错
  resourceEditRef.value?.setResource?.({
    menuId: menu.id
  })
}

function resourceEdit(row: any) {
  dialog.type = 'edit'
  dialog.isVisible = true
  row.menuId = menu.id
  resourceEditRef.value?.setResource?.(row)
}

function resourceSingleDelete(row: any) {
  resourceTableRef.value.toggleRowSelection(row, true)
  resourceBatchDelete()
}

function resourceBatchDelete() {
  if (!resourceSelection.value.length) {
    ElMessage({
      message: t('tips.noDataSelected'),
      type: 'warning'
    })
    return
  }
  ElMessageBox.confirm(t('tips.confirmDeleteNode'), t('common.tips'), {
    confirmButtonText: t('common.confirm'),
    cancelButtonText: t('common.cancel'),
    type: 'warning'
  }).then(() => {
    const ids = resourceSelection.value.map(item => item.id)
    resourceApi.delete({ ids: ids }).then((response: any) => {
      const res = response.data
      if (res.isSuccess) {
        ElMessage({
          message: t('tips.deleteSuccess'),
          type: 'success'
        })
      }
      resourceReset()
    })
  })
}

function resourceReset() {
  resourceQueryParams.code = ''
  resourceQueryParams.name = ''
  resourceSort.field = ''
  resourceSort.order = ''
  resourceTableRef.value.clearSort()
  resourceTableRef.value.clearFilter()
  resourceSearch()
}

function resourceSearch() {
  resourceFetch({
    ...resourceQueryParams,
    ...resourceSort
  })
}

function resourceFetch(params: Record<string, any> = {}) {
  params.size = resourcePagination.size
  params.current = resourcePagination.current

  params = { ...resourceQueryParams, ...params }
  if (params.menuId) {
    resourceLoading.value = true
    resourceApi.page(params).then((response: any) => {
      const res = response.data
      Object.assign(resourceTableData, res.data)
      resourceLoading.value = false
    })
  } else {
    Object.assign(resourceTableData, {})
  }
}

function resourceSortChange(val: any) {
  resourceSort.field = val.prop
  resourceSort.order = val.order
  resourceSearch()
}

function onResourceSelectChange(selection: any[]) {
  resourceSelection.value = selection
}

function resourceEditClose() {
  dialog.isVisible = false
}

function resourceEditSuccess() {
  resourceSearch()
}

initMenuTree()
</script>
<style lang="scss">
.el-button:hover,
.el-button:focus,
.search {
  background-color: #e05635;
}
.el-button:hover,
.el-button:focus,
.reset {
  background-color: #fff;
}
.menu {
  margin: 10px;
  .app-container {
    margin: 0 0 10px 0 !important;
  }
}
.el-card.is-always-shadow {
  box-shadow: none;
}
/* 原 Vue2 用 -2rem 叠按钮卡，EP2 下会盖住表单，改为正常间距 */
.submit-card {
  margin-top: 8px;
}
.el-card {
  border-radius: 0;
  border: none;
  .el-card__header {
    padding: 10px 20px !important;
    border-bottom: 1px solid #f1f1f1 !important;
  }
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
.common-tree .el-tree-node__content .custom-tree-node {
  width: 70%;
}
</style>
