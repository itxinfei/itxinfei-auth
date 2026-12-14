<template>
  <div class="org">
    <el-row :gutter="10">
      <el-col :sm="8" :xs="10">
        <div class="app-container">
          <div class="filter-container">
            <el-input
              v-model="name"
              :placeholder="$t('table.org.name')"
              class="filter-item search-item"
              clearable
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
              v-has-any-permission="['org:add','org:delete','org:export']"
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
                  v-has-permission="['org:add']"
                  @click="add"
                >{{ $t('table.add') }}</el-dropdown-item>
                <el-dropdown-item
                  v-has-permission="['org:delete']"
                  @click="deleteOrg"
                >{{ $t('table.delete') }}</el-dropdown-item>
                <el-dropdown-item
                  v-has-permission="['org:export']"
                  @click="exportExcel"
                >{{ $t('table.export') }}</el-dropdown-item>
              </el-dropdown-menu>
          </template>
            </el-dropdown>
          </div>
          <el-tree
            ref="orgTreeRef"
            :check-strictly="true"
            :data="orgTree"
            :filter-node-method="filterNode"
            :props="{ label: 'name', children: 'children' }"
            default-expand-all
            highlight-current
            node-key="id"
            show-checkbox
            @node-click="nodeClick"
          />
        </div>
      </el-col>
      <el-col :sm="16" :xs="24">
        <el-card class="box-card">
          <template #header>
            <div class="clearfix">
              <span>{{ org.id === '' ? t('common.add') : t('common.edit') }}</span>
            </div>
          </template>
          <div>
            <el-form
              ref="formRef"
              :model="org"
              :rules="rules"
              label-position="right"
              label-width="100px"
            >
              <el-form-item :label="$t('table.org.parentId')" prop="parentId">
                <el-tooltip
                  :content="$t('tips.topId')"
                  class="item"
                  effect="dark"
                  placement="top-start"
                >
                  <el-input v-model="org.parentId" readonly />
                </el-tooltip>
              </el-form-item>
              <el-form-item :label="$t('table.org.name')" prop="name">
                <el-input v-model="org.name" />
              </el-form-item>
              <el-form-item :label="$t('table.org.abbreviation')" prop="abbreviation">
                <el-input v-model="org.abbreviation" />
              </el-form-item>
              <el-form-item :label="$t('table.org.describe')" prop="describe">
                <el-input v-model="org.describe" />
              </el-form-item>
              <el-form-item :label="$t('table.org.status')" prop="status">
                <el-radio-group v-model="org.status">
                  <el-radio :value="true">{{ $t('common.status.valid') }}</el-radio>
                  <el-radio :value="false">{{ $t('common.status.invalid') }}</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item :label="$t('table.org.sortValue')" prop="sortValue">
                <el-input-number
                  v-model="org.sortValue"
                  :max="100"
                  :min="0"
                  @change="handleNumChange"
                />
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
              >{{ org.id === '' ? t('common.add') : t('common.edit') }}</el-button>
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
 * 描述：单位管理页（迁移自 Vue 2 OrgManager；左侧单位树 + 右侧编辑表单）
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import orgApi from '@/api/Org.js'

const { t } = useI18n()

const name = ref('')
const orgTree = ref<any[]>([])
const org = reactive<Record<string, any>>(initOrg())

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
      message: t('rules.range3to10'),
      trigger: 'blur'
    }
  ]
}

const formRef = ref<any>(null)
const orgTreeRef = ref<any>(null)

function initOrg() {
  return {
    id: '',
    abbreviation: '',
    name: '',
    parentId: 0,
    status: true,
    describe: '',
    sortValue: 0
  }
}

onMounted(() => {
  initOrgTree()
})

function initOrgTree() {
  orgApi.allTree({}).then((response: any) => {
    const res = response.data
    orgTree.value = res.data
  })
}

function exportExcel() {
  ElMessage({
    message: '待完善',
    type: 'warning'
  })
  // request.download('system/org/excel', { name: name }, `org_${new Date().getTime()}.xlsx`)
}

function handleNumChange(_val: number) {
  org.sortValue = _val
}

function filterNode(value: string, data: any) {
  if (!value) return true
  return data.label.indexOf(value) !== -1
}

function nodeClick(data: any) {
  Object.assign(org, { ...data })
  formRef.value?.clearValidate()
}

function add() {
  resetForm()
  const checked = orgTreeRef.value.getCheckedKeys()
  if (checked.length > 1) {
    ElMessage({
      message: t('tips.onlyChooseOne'),
      type: 'warning'
    })
  } else if (checked.length > 0) {
    org.parentId = checked[0]
  } else {
    org.parentId = 0
  }
}

function deleteOrg() {
  const checked = orgTreeRef.value.getCheckedKeys()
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
        orgApi.delete({ ids: checked }).then((response: any) => {
          const res = response.data
          if (res.isSuccess) {
            ElMessage({
              message: t('tips.deleteSuccess'),
              type: 'success'
            })
          }
          reset()
        })
      })
      .catch(() => {
        orgTreeRef.value.setCheckedKeys([])
      })
  }
}

function search() {
  orgTreeRef.value.filter(name.value)
}

function reset() {
  initOrgTree()
  name.value = ''
  resetForm()
}

function submit() {
  formRef.value?.validate((valid: boolean) => {
    if (valid) {
      if (org.id) {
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
  orgApi.save({ ...org }).then((response: any) => {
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
  orgApi.update({ ...org }).then((response: any) => {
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

function resetForm() {
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.keys(org).forEach((k) => delete org[k])
  Object.assign(org, initOrg())
}
</script>
<style lang="scss">
.addEdit {
  background-color: #e05635;
  color: #fff;
  border-radius: 5px;
  &:hover {
    background-color: #e05635;
    color: #fff;
    border-color: #dcdfe6;
  }
}
.org {
  margin: 10px;
  .app-container {
    margin: 0 0 10px 0 !important;
  }
}
.el-card.is-always-shadow {
  box-shadow: none;
}
/* 原 Vue2 用 -2rem 让按钮卡压住表单卡底部，EP2 卡片内边距更大导致按钮溢出卡片，改为正常间距 */
.submit-card {
  margin-top: 8px;
}
.el-card {
  border-radius: 0;
  border: none;
  .el-card__header {
    background: #f8faff;
    // padding: 10px 20px !important;
    border-bottom: 0px solid #e6ebf5;
  }
}
</style>
