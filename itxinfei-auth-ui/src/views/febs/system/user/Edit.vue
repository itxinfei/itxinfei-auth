<template>
  <el-dialog
    :title="title"
    :width="width"
    top="50px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    v-model="isVisible"
  >
    <el-form ref="formRef" :model="user" :rules="rules" label-position="right" label-width="100px">
      <el-form-item :label="$t('table.user.username')" prop="username">
        <el-input v-model="user.username" :readonly="user.userId === '' ? false : 'readonly'" />
      </el-form-item>
      <el-form-item v-show="user.userId === ''" :label="$t('table.user.password')" prop="password">
        <el-tooltip class="item" effect="dark" :content="$t('tips.defaultPassword')" placement="top-start">
          <el-input value="1234qwer" type="password" readonly />
        </el-tooltip>
      </el-form-item>
      <el-form-item :label="$t('table.user.email')" prop="email">
        <el-input v-model="user.email" />
      </el-form-item>
      <el-form-item :label="$t('table.user.mobile')" prop="mobile">
        <el-input v-model="user.mobile" />
      </el-form-item>
      <el-form-item :label="$t('table.user.dept')" prop="deptId">
        <el-tree-select
          v-model="user.deptId"
          :data="depts"
          :props="{ label: 'label', value: 'id', children: 'children' }"
          check-strictly
          :render-after-expand="false"
          placeholder=" "
          style="width:100%"
        />
      </el-form-item>
      <el-form-item :label="$t('table.user.role')" prop="roleId">
        <el-select v-model="user.roleId" multiple placeholder="" style="width:100%">
          <el-option
            v-for="item in roles"
            :key="item.roleId"
            :label="item.roleName"
            :value="String(item.roleId)"
          />
        </el-select>
      </el-form-item>
      <el-form-item :label="$t('table.user.sex')" prop="sex">
        <el-select v-model="user.sex" placeholder="" style="width:100%">
          <el-option value="0" :label="$t('common.sex.male') " />
          <el-option value="1" :label="$t('common.sex.female') " />
          <el-option value="2" :label="$t('common.sex.secret') " />
        </el-select>
      </el-form-item>
      <el-form-item :label="$t('table.user.status')" prop="status">
        <el-radio-group v-model="user.status">
          <el-radio label="1">{{ $t('common.status.valid') }}</el-radio>
          <el-radio label="0">{{ $t('common.status.invalid') }}</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button type="warning" plain @click="isVisible = false">
          {{ $t('common.cancel') }}
        </el-button>
        <el-button type="primary" plain @click="submitForm">
          {{ $t('common.confirm') }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：用户新增/编辑弹窗（迁移自 Vue 2 UserEdit；vue-treeselect 依赖缺失改 el-tree-select，其余接口不变）
 */
import { computed, reactive, ref, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { useI18n } from 'vue-i18n'
import { validMobile } from '@/utils/my-validate'
import request from '@/utils/request'

const { t } = useI18n()

const props = withDefaults(
  defineProps<{
    dialogVisible?: boolean
    title?: string
  }>(),
  {
    dialogVisible: false,
    title: ''
  }
)

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'success'): void
}>()

const screenWidth = ref(0)
const width = ref(initWidth())
const depts = ref<any[]>([])
const roles = ref<any[]>([])
const user = reactive<Record<string, any>>(initUser())

// 校验器闭包需要跟随 user 变化，直接读取响应式 user 即可
const rules = {
  username: [
    { required: true, message: t('rules.require'), trigger: 'blur' },
    { min: 4, max: 10, message: t('rules.range4to10'), trigger: 'blur' },
    {
      validator: (rule: any, value: string, callback: (e?: Error | string) => void) => {
        if (!user.userId) {
          request.get(`system/user/check/${value}`).then((r) => {
            if (!r.data) {
              callback(t('rules.usernameExist'))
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
  email: { type: 'email', message: t('rules.email'), trigger: 'blur' },
  mobile: {
    validator: (rule: any, value: string, callback: (e?: Error | string) => void) => {
      if (value !== '' && !validMobile(value)) {
        callback(t('rules.mobile'))
      } else {
        callback()
      }
    },
    trigger: 'blur'
  },
  roleId: { required: true, message: t('rules.require'), trigger: 'change' },
  sex: { required: true, message: t('rules.require'), trigger: 'change' },
  status: { required: true, message: t('rules.require'), trigger: 'blur' }
}

// EP dialog v-model：关闭时同步父组件并重置表单
const isVisible = computed<boolean>({
  get() {
    return props.dialogVisible
  },
  set() {
    close()
    reset()
  }
})

function initUser() {
  return {
    userId: '',
    username: '',
    password: '1234qwer',
    email: '',
    mobile: '',
    sex: '',
    status: '1',
    deptId: null,
    roleId: []
  }
}

function initWidth() {
  screenWidth.value = document.body.clientWidth
  if (screenWidth.value < 991) {
    return '90%'
  } else if (screenWidth.value < 1400) {
    return '45%'
  } else {
    return '800px'
  }
}

function initDept() {
  request.get('system/dept').then((r) => {
    depts.value = r.data.data.rows
  }).catch((error) => {
    console.error(error)
    ElMessage({
      message: t('tips.getDataFail'),
      type: 'error'
    })
  })
}

function initRoles() {
  request.get('system/role/options').then((r) => {
    roles.value = r.data.data
  }).catch((error) => {
    console.error(error)
    ElMessage({
      message: t('tips.getDataFail'),
      type: 'error'
    })
  })
}

function setUser(val: any) {
  Object.keys(user).forEach((k) => {
    delete (user as any)[k]
  })
  Object.assign(user, { ...val })
}

function close() {
  emit('close')
}

const formRef = ref<any>(null)

function submitForm() {
  formRef.value?.validate((valid: boolean) => {
    if (valid) {
      if (!user.userId) {
        // create
        user.roleId = (user.roleId as string[]).join(',')
        request.post('system/user', { ...user }).then(() => {
          isVisible.value = false
          ElMessage({
            message: t('tips.createSuccess'),
            type: 'success'
          })
          emit('success')
        })
      } else {
        // update
        user.roleId = (user.roleId as string[]).join(',')
        user.createTime = user.modifyTime = user.lastLoginTime = null
        request.put('system/user', { ...user }).then(() => {
          isVisible.value = false
          ElMessage({
            message: t('tips.updateSuccess'),
            type: 'success'
          })
          emit('success')
        })
      }
    }
  })
}

function reset() {
  // 先清除校验，再清除表单，不然有奇怪的bug
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.keys(user).forEach((k) => {
    delete (user as any)[k]
  })
  Object.assign(user, initUser())
}

const onResize = () => {
  width.value = initWidth()
}

onMounted(() => {
  initDept()
  initRoles()
  window.onresize = onResize
})

onBeforeUnmount(() => {
  if (window.onresize === onResize) {
    window.onresize = null
  }
})

defineExpose({ setUser })
</script>

<style lang="scss" scoped></style>
