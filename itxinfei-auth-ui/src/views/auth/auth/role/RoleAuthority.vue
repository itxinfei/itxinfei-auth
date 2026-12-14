<template>
  <el-dialog
    :close-on-click-modal="false"
    :title="title"
    v-model="isVisible"
    :width="width"
    top="50px"
  >
    <el-form
      ref="formRef"
      :model="roleAuthority"
      :rules="rules"
      label-position="top"
      label-width="100px"
    >
      <el-scrollbar style="height:800px">
        <el-row :gutter="12">
          <el-col :span="8">
            <el-card class="box-card">
              <el-form-item label="菜单" prop="menuIdList">
                <div align="left" style="margin-left:24px;">
                  <el-checkbox
                    v-model="checkedMenu"
                    :indeterminate="isIndeterminate"
                    @change="checkedAll"
                  />全选/反选
                </div>
                <el-tree
                  ref="menuTreeRef"
                  :check-strictly="true"
                  :data="menuTree"
                  :default-checked-keys="roleAuthority.menuIdList"
                  :default-expanded-keys="roleAuthority.menuIdList"
                  :disabled="disabled"
                  :expand-on-click-node="false"
                  default-expand-all
                  highlight-current
                  node-key="id"
                  show-checkbox
                  @check="checkMenu"
                  @node-click="nodeClick"
                />
              </el-form-item>
            </el-card>
          </el-col>
          <el-col :span="16">
            <el-card class="box-card">
              <el-form-item label="资源" prop="resourceIdList">
                <el-table
                  :key="tableKey"
                  ref="tableRef"
                  v-loading="loading"
                  :data="tableData.records"
                  border
                  fit
                  row-key="id"
                  style="width: 100%;"
                  @select="onSelect"
                  @select-all="onAllSelect"
                >
                  <el-table-column
                    :reserve-selection="true"
                    align="center"
                    type="selection"
                    width="40px"
                  />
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
                    :label="$t('table.resource.method')"
                    :show-overflow-tooltip="true"
                    align="center"
                    prop="method"
                  >
                    <template #default="scope">
                      <span>{{ scope.row.method }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column
                    :label="$t('table.resource.url')"
                    :show-overflow-tooltip="true"
                    align="center"
                    prop="url"
                  >
                    <template #default="scope">
                      <span>{{ scope.row.url }}</span>
                    </template>
                  </el-table-column>
                </el-table>
              </el-form-item>
            </el-card>
          </el-col>
        </el-row>
      </el-scrollbar>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button plain type="warning" @click="isVisible = false">{{ $t('common.cancel') }}</el-button>
        <el-button
          :disabled="disabled"
          plain
          type="primary"
          @click="submitForm"
        >{{ $t('common.confirm') }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：角色菜单资源授权弹窗（迁移自 Vue 2 RoleAuthorityEdit；菜单树勾选联动 + 资源表勾选）
 */
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { useI18n } from 'vue-i18n'
import roleApi from '@/api/Role.js'
import menuApi from '@/api/Menu.js'
import resourceApi from '@/api/Resource.js'

const { t } = useI18n()

const props = withDefaults(defineProps<{
  dialogVisible?: boolean
}>(), {
  dialogVisible: false
})

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'success'): void
}>()

const roleAuthority = reactive<Record<string, any>>(initRoleAuthority())
const screenWidth = ref(0)
const width = ref(initWidth())
const menuTree = ref<any[]>([])
const resourceList = ref<any[]>([])
const rules: Record<string, any> = {}
const tableKey = ref(0)
const loading = ref(false)
const tableData = reactive<any>({
  total: 0
})
const selection = ref<any[]>([])
const disabled = ref(false)
const isIndeterminate = ref(false)
const checkedMenu = ref(false)

const formRef = ref<any>(null)
const menuTreeRef = ref<any>(null)
const tableRef = ref<any>(null)

const isVisible = computed<boolean>({
  get: () => props.dialogVisible,
  set: () => {
    close()
    reset()
  }
})

const title = computed(() => '配置菜单资源')

function allMenuIdList() {
  const menuIdList: any[] = []
  getMenuIdList(menuTree.value, menuIdList)
  return menuIdList
}

function getMenuIdList(menuList: any[], menuIdList: any[]) {
  if (menuList) {
    menuList.forEach(item => {
      menuIdList.push(item.id)
      if (item.children && item.children.length > 0) {
        getMenuIdList(item.children, menuIdList)
      }
    })
  }
}

function checkedAll() {
  if (checkedMenu.value) {
    //全选
    menuTreeRef.value.setCheckedKeys(allMenuIdList())
    isIndeterminate.value = false
  } else {
    //取消选中
    menuTreeRef.value.setCheckedKeys([])
    isIndeterminate.value = false
  }
}

function nodeClick(data: any) {
  loading.value = true
  tableRef.value.clearSelection()
  resourceApi
    .page({ current: 1, size: 10000, menuId: data.id })
    .then((response: any) => {
      const res = response.data
      Object.assign(tableData, res.data)
      loading.value = false
      displayTable()
    })
}

function displayTable() {
  tableData.records.forEach(item => {
    roleAuthority.resourceIdList.forEach(resourceId => {
      if (item.id === resourceId) {
        tableRef.value.toggleRowSelection(item, true)
      }
    })
  })
}

function onAllSelect(sel: any[]) {
  onSelect(sel)
}

function onSelect(sel: any[]) {
  console.info(sel)
  const currentSelect = sel.map(item => item.id)
  const currentAllData = tableData.records.map(item => item.id)
  let removeDatas = []
  if (currentAllData.length != currentSelect.length) {
    currentSelect.sort()
    currentAllData.sort()
    for (var i = 0; i < currentAllData.length; i++) {
      if (currentAllData[i] != currentSelect[i - removeDatas.length]) {
        removeDatas.push(currentAllData[i])
      }
    }
  }
  if (removeDatas.length > 0) {
    removeDatas.forEach(val => {
      let index = roleAuthority.resourceIdList.indexOf(val)
      roleAuthority.resourceIdList.splice(index, 1)
    })
  }
  roleAuthority.resourceIdList = Array.from(
    new Set([...roleAuthority.resourceIdList, ...currentSelect])
  )
  selection.value = sel
  const old = menuTreeRef.value.getCheckedKeys()
  const must = sel.map(item => item.menuId)
  const newSelected = Array.from(new Set([...old, ...must]))
  menuTreeRef.value.setCheckedKeys(newSelected)
  newSelected.forEach(item => {
    selectedParent(item)
  })
}

function initMenuTree() {
  menuApi.allTree({}).then((response: any) => {
    const res = response.data
    menuTree.value = res.data
  })
}

function initRoleAuthority() {
  return {
    roleId: '',
    menuIdList: [],
    resourceIdList: []
  }
}

function initWidth() {
  screenWidth.value = document.body.clientWidth
  if (screenWidth.value < 991) {
    return '90%'
  } else if (screenWidth.value < 1400) {
    return '45%'
  } else {
    return '1000px'
  }
}

function setRoleAuthority(val: any) {
  roleAuthority.roleId = val.id
  roleApi.findAuthorityIdByRoleId(val.id).then((response: any) => {
    const res = response.data
    roleAuthority.menuIdList = res.data.menuIdList
    roleAuthority.resourceIdList = res.data.resourceIdList
    menuTreeRef.value.setCheckedKeys(res.data.menuIdList)
    res.data.menuIdList.forEach(item => {
      selectedParent(item)
    })
  })
}

function close() {
  emit('close')
}

function reset() {
  // 先清除校验，再清除表单，不然有奇怪的bug
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.assign(roleAuthority, initRoleAuthority())
  menuTreeRef.value?.setCheckedKeys([])
  tableRef.value?.clearSelection()
}

function submitForm() {
  formRef.value?.validate((valid: boolean) => {
    if (valid) {
      editSubmit()
    } else {
      return false
    }
  })
}

function editSubmit() {
  roleAuthority.menuIdList = menuTreeRef.value
    .getHalfCheckedKeys()
    .concat(menuTreeRef.value.getCheckedKeys())

  roleApi.saveRoleAuthority(roleAuthority).then((response: any) => {
    const res = response.data
    if (res.isSuccess) {
      isVisible.value = false
      ElMessage({
        message: t('tips.createSuccess'),
        type: 'success'
      })
      emit('success')
    }
  })
}

function checkMenu(data: any, node: any) {
  if (node.checkedKeys.length === 0) {
    //取消
    checkedMenu.value = false
    isIndeterminate.value = false
  } else if (node.checkedKeys.length === allMenuIdList().length) {
    //全选
    checkedMenu.value = true
    isIndeterminate.value = false
  } else {
    // 中立
    checkedMenu.value = false
    isIndeterminate.value = true
  }

  // 用于：父子节点严格互不关联时，父节点勾选变化时通知子节点同步变化，实现单向关联。
  let selected = node.checkedKeys.indexOf(data.id) // -1未选中
  // 选中
  if (selected !== -1) {
    // 子节点只要被选中父节点就被选中
    selectedParent(data)
    // 统一处理子节点为相同的勾选状态
    uniteChildSame(data, true)
  } else {
    // 未选中 处理子节点全部未选中
    if (data.children && data.children.length !== 0) {
      uniteChildSame(data, false)
    }
  }
}

// 统一处理子节点为相同的勾选状态
function uniteChildSame(data: any, isSelected: boolean) {
  menuTreeRef.value.setChecked(data.id, isSelected)
  if (data.children) {
    for (let i = 0; i < data.children.length; i++) {
      uniteChildSame(data.children[i], isSelected)
    }
  }
}

// 统一处理父节点为选中
function selectedParent(data: any) {
  let currentNode = menuTreeRef.value.getNode(data)
  if (currentNode.parent.key !== undefined) {
    menuTreeRef.value.setChecked(currentNode.parent, true)
    selectedParent(currentNode.parent)
  }
}

function onResize() {
  width.value = initWidth()
}

onMounted(() => {
  initMenuTree()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
})

defineExpose({ setRoleAuthority })
</script>

<style lang="scss" scoped>
</style>
