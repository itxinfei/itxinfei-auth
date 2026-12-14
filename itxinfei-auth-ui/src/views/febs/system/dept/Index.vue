<template>
  <div class="dept">
    <el-row :gutter="10">
      <el-col :xs="24" :sm="12">
        <div class="app-container">
          <div class="filter-container">
            <el-input v-model="deptName" :placeholder="$t('table.dept.deptName')" class="filter-item search-item" />
            <el-button class="filter-item" type="primary" plain @click="search">
              {{ $t('table.search') }}
            </el-button>
            <el-button class="filter-item" type="warning" plain @click="reset">
              {{ $t('table.reset') }}
            </el-button>
            <el-dropdown v-has-any-permission="['dept:add','dept:delete','dept:export']" trigger="click" class="filter-item">
              <el-button>
                {{ $t('table.more') }}<el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
            <el-dropdown-menu>
                <el-dropdown-item v-has-permission="['dept:add']" @click="add">{{ $t('table.add') }}</el-dropdown-item>
                <el-dropdown-item v-has-permission="['dept:delete']" @click="deleteDept">{{ $t('table.delete') }}</el-dropdown-item>
                <el-dropdown-item v-has-permission="['dept:export']" @click="exportExcel">{{ $t('table.export') }}</el-dropdown-item>
              </el-dropdown-menu>
          </template>
            </el-dropdown>
          </div>
          <el-tree
            ref="deptTreeRef"
            :data="deptTree"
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
              <span>{{ dept.deptId === '' ? $t('common.add') : $t('common.edit') }}</span>
            </div>
          </template>
          <div>
            <el-form ref="formRef" :model="dept" :rules="rules" label-position="right" label-width="100px">
              <el-form-item :label="$t('table.dept.parentId')" prop="parentId">
                <el-tooltip class="item" effect="dark" :content="$t('tips.topId')" placement="top-start">
                  <el-input v-model="dept.parentId" readonly />
                </el-tooltip>
              </el-form-item>
              <el-form-item :label="$t('table.dept.deptName')" prop="deptName">
                <el-input v-model="dept.deptName" :readonly="dept.deptId === '' ? false : 'readonly'" />
              </el-form-item>
              <el-form-item :label="$t('table.dept.orderNum')" prop="orderNum">
                <el-input-number v-model="dept.orderNum" :min="0" :max="100" @change="handleNumChange" />
              </el-form-item>
            </el-form>
          </div>
        </el-card>
        <el-card class="box-card" style="margin-top: -2rem;">
          <el-row>
            <el-col :span="24" style="text-align: right">
              <el-button type="primary" plain @click="submit">{{ dept.deptId === '' ? $t('common.add') : $t('common.edit') }}</el-button>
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
 * 描述：部门树管理页（迁移自 Vue 2 DeptManager；tree ref 迁 ref 变量，接口走 request）
 */
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import request from '@/utils/request'

const { t } = useI18n()

const deptName = ref('')
const deptTree = ref<any[]>([])
const dept = reactive<Record<string, any>>(initDept())
const rules = {
  deptName: [
    { required: true, message: t('rules.require'), trigger: 'blur' },
    { min: 3, max: 10, message: t('rules.range3to10'), trigger: 'blur' }
  ]
}

const deptTreeRef = ref<any>(null)
const formRef = ref<any>(null)

onMounted(() => {
  initDeptTree()
})

function initDept() {
  return {
    deptId: '',
    deptName: '',
    parentId: 0,
    orderNum: 0
  }
}

function initDeptTree() {
  request.get('system/dept').then((r) => {
    deptTree.value = r.data.data.rows
  })
}

function exportExcel() {
  request.download('system/dept/excel', {
    deptName: deptName.value
  }, `dept_${new Date().getTime()}.xlsx`)
}

function handleNumChange(val: number) {
  dept.orderNum = val
}

function filterNode(value: string, data: any) {
  if (!value) return true
  return data.label.indexOf(value) !== -1
}

function nodeClick(data: any) {
  Object.assign(dept, { ...data })
  dept.deptName = dept.label
  dept.deptId = dept.id
  formRef.value?.clearValidate()
}

function add() {
  resetForm()
  const checked = deptTreeRef.value.getCheckedKeys()
  if (checked.length > 1) {
    ElMessage({
      message: t('tips.onlyChooseOne'),
      type: 'warning'
    })
  } else if (checked.length > 0) {
    dept.parentId = checked[0]
  } else {
    dept.parentId = 0
  }
}

function deleteDept() {
  const checked = deptTreeRef.value.getCheckedKeys()
  if (checked.length === 0) {
    ElMessage({
      message: t('tips.noNodeSelected'),
      type: 'warning'
    })
  } else {
    ElMessageBox.confirm(t('tips.confirmDeleteNode'), t('common.tips'), {
      confirmButtonText: t('common.confirm'),
      cancelButtonText: t('common.cancel'),
      type: 'warning'
    })
      .then(() => {
        dept.deptIds = checked.join(',')
        request.delete(`system/dept/${dept.deptIds}`).then(() => {
          ElMessage({
            message: t('tips.deleteSuccess'),
            type: 'success'
          })
          reset()
        })
      })
      .catch(() => {
        deptTreeRef.value.setCheckedKeys([])
      })
  }
}

function search() {
  deptTreeRef.value.filter(deptName.value)
}

function reset() {
  initDeptTree()
  deptName.value = ''
  resetForm()
}

function submit() {
  formRef.value?.validate((valid: boolean) => {
    if (valid) {
      dept.createTime = dept.modifyTime = null
      if (dept.deptId) {
        request.put('system/dept', { ...dept }).then(() => {
          ElMessage({
            message: t('tips.updateSuccess'),
            type: 'success'
          })
          reset()
        })
      } else {
        request.post('system/dept', { ...dept }).then(() => {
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

function resetForm() {
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.keys(dept).forEach((k) => {
    delete (dept as any)[k]
  })
  Object.assign(dept, initDept())
}
</script>

<style lang="scss" scoped>
  .dept {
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
