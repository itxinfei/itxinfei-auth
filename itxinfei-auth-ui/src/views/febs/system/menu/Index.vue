<template>
  <div class="menu">
    <el-row :gutter="10">
      <el-col :xs="24" :sm="12">
        <div class="app-container">
          <div class="filter-container">
            <el-input
              v-model="menuName"
              :placeholder="$t('table.menu.menuName')"
              class="filter-item search-item"
            />
            <el-button
              class="filter-item"
              type="primary"
              plain
              @click="search"
            >{{ $t('table.search') }}</el-button>
            <el-button
              class="filter-item"
              type="warning"
              plain
              @click="reset"
            >{{ $t('table.reset') }}</el-button>
            <el-dropdown
              v-has-any-permission="['menu:add','menu:delete','menu:export']"
              trigger="click"
              class="filter-item"
            >
              <el-button>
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
          </div>
          <el-tree
            ref="menuTreeRef"
            :data="menuTree"
            :check-strictly="true"
            show-checkbox
            accordion
            node-key="id"
            highlight-current
            :filter-node-method="filterNode"
            @node-click="nodeClick"
          />
        </div>
      </el-col>
      <el-col :xs="24" :sm="12">
        <el-card class="box-card">
          <template #header>
            <div class="clearfix">
              <span>{{ menu.menuId === '' ? $t('common.add') : $t('common.edit') }}</span>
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
                  class="item"
                  effect="dark"
                  :content="$t('tips.topId')"
                  placement="top-start"
                >
                  <el-input v-model="menu.parentId" readonly />
                </el-tooltip>
              </el-form-item>
              <el-form-item :label="$t('table.menu.menuName')" prop="menuName">
                <el-input
                  v-model="menu.menuName"
                  :readonly="menu.menuId === '' ? false : 'readonly'"
                />
              </el-form-item>
              <el-form-item :label="$t('table.menu.type')" prop="type">
                <el-radio-group v-model="menu.type" :disabled="menu.menuId !== ''">
                  <el-radio label="0">{{ $t('common.menu.menu') }}</el-radio>
                  <el-radio label="1">{{ $t('common.menu.button') }}</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item v-show="menu.type === '0'" :label="$t('table.menu.icon')" prop="icon">
                <el-input v-model="menu.icon">
                  <template #append>
                    <el-button :icon="Brush" style="padding-left: 0;" @click="chooseIcons" />
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item v-show="menu.type === '0'" :label="$t('table.menu.path')" prop="path">
                <el-input v-model="menu.path" />
              </el-form-item>
              <el-form-item
                v-show="menu.type === '0'"
                :label="$t('table.menu.component')"
                prop="component"
              >
                <el-input v-model="menu.component" />
              </el-form-item>
              <el-form-item :label="$t('table.menu.perms')" prop="perms">
                <el-input v-model="menu.perms" />
              </el-form-item>
              <el-form-item
                v-show="menu.type === '0'"
                :label="$t('table.menu.orderNum')"
                prop="orderNum"
              >
                <el-input-number
                  v-model="menu.orderNum"
                  :min="0"
                  :max="100"
                  @change="handleNumChange"
                />
              </el-form-item>
            </el-form>
          </div>
        </el-card>
        <el-card class="box-card" style="margin-top: -2rem;">
          <el-row>
            <el-col :span="24" style="text-align: right">
              <el-button
                type="primary"
                plain
                @click="submit"
              >{{ menu.menuId === '' ? $t('common.add') : $t('common.edit') }}</el-button>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
    <Icons :dialog-visible="iconVisible" @close="iconVisible = false" @choose="chooseIcon" />
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：菜单树管理页（迁移自 Vue 2 MenuManage；图标按钮改 EP append 插槽）
 */
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Brush } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import request from '@/utils/request'
import Icons from './Icons.vue'

const { t } = useI18n()

const iconVisible = ref(false)
const menuTree = ref<any[]>([])
const menuName = ref('')
const menu = reactive<Record<string, any>>(initMenu())
const rules = {
  menuName: [
    {
      required: true,
      message: t('rules.require'),
      trigger: 'blur'
    },
    {
      min: 2,
      max: 10,
      message: t('rules.range2to10'),
      trigger: 'blur'
    }
  ],
  path: {
    max: 100,
    message: t('rules.noMoreThan100'),
    trigger: 'blur'
  },
  component: {
    max: 100,
    message: t('rules.noMoreThan100'),
    trigger: 'blur'
  },
  perms: {
    max: 50,
    message: t('rules.noMoreThan50'),
    trigger: 'blur'
  }
}

const menuTreeRef = ref<any>(null)
const formRef = ref<any>(null)

onMounted(() => {
  initMenuTree()
})

function initMenuTree() {
  request.get('system/menu').then((r) => {
    menuTree.value = r.data.data.rows
  })
}

function initMenu() {
  return {
    menuId: '',
    menuName: '',
    parentId: 0,
    path: '',
    component: '',
    perms: '',
    type: '0',
    orderNum: 0,
    icon: ''
  }
}

function exportExcel() {
  request.download(
    'system/menu/excel',
    {
      menuName: menuName.value
    },
    `menu_${new Date().getTime()}.xlsx`
  )
}

function filterNode(value: string, data: any) {
  if (!value) return true
  return data.label.indexOf(value) !== -1
}

function nodeClick(data: any) {
  Object.assign(menu, { ...data })
  menu.menuName = menu.label
  menu.menuId = menu.id
  formRef.value?.clearValidate()
}

function handleNumChange(val: number) {
  menu.orderNum = val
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
      menu.createTime = menu.modifyTime = null
      if (menu.menuId) {
        request.put('system/menu', { ...menu }).then(() => {
          ElMessage({
            message: t('tips.updateSuccess'),
            type: 'success'
          })
          reset()
        })
      } else {
        request.post('system/menu', { ...menu }).then(() => {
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

function reset() {
  initMenuTree()
  menuName.value = ''
  resetForm()
}

function search() {
  menuTreeRef.value.filter(menuName.value)
}

function add() {
  resetForm()
  const checked = menuTreeRef.value.getCheckedKeys()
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
}

function deleteMenu() {
  const checked = menuTreeRef.value.getCheckedKeys()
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
        menu.menuIds = checked.join(',')
        request.delete(`system/menu/${menu.menuIds}`).then(() => {
          ElMessage({
            message: t('tips.deleteSuccess'),
            type: 'success'
          })
          reset()
        })
      })
      .catch(() => {
        menuTreeRef.value.setCheckedKeys([])
      })
  }
}

function resetForm() {
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.keys(menu).forEach((k) => {
    delete (menu as any)[k]
  })
  Object.assign(menu, initMenu())
}
</script>

<style lang="scss" scoped>
.menu {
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
