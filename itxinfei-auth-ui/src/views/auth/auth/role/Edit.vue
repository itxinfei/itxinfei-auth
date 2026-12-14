<template>
  <el-dialog
    :close-on-click-modal="false"
    :title="title"
    :type="type"
    v-model="isVisible"
    :width="width"
    top="50px"
  >
    <el-form
      ref="formRef"
      :model="role"
      :rules="rules"
      label-position="right"
      label-width="100px"
    >
      <el-form-item :label="$t('table.role.code')" prop="code">
        <el-input v-model="role.code" :disabled="type==='edit'" />
      </el-form-item>
      <el-form-item :label="$t('table.role.name')" prop="name">
        <el-input v-model="role.name" />
      </el-form-item>
      <el-form-item :label="$t('table.role.status')" prop="status">
        <el-radio-group v-model="role.status">
          <el-radio-button :value="true">{{ $t('common.status.valid') }}</el-radio-button>
          <el-radio-button :value="false">{{ $t('common.status.invalid') }}</el-radio-button>
        </el-radio-group>
      </el-form-item>
      <el-form-item :label="$t('table.role.describe')" prop="describe">
        <el-input v-model="role.describe" />
      </el-form-item>
		  <!--
      <el-form-item :label="$t('table.role.dsType')" prop="dsType">
        <el-radio-group v-model="role.dsType.code" @change="dsTypeChange">
          <el-radio-button
            v-for="(item, key, index) in enums"
            :key="key"
            :value="key"
          >{{ item }}</el-radio-button>
        </el-radio-group>
      </el-form-item>
		  -->
      <el-form-item :label="$t('table.role.orgList')" prop="orgList">
        <el-tree
          ref="orgTreeRef"
          :check-strictly="true"
          :data="orgList"
          :default-checked-keys="role.orgList"
          :default-expanded-keys="role.orgList"
          :expand-on-click-node="false"
          highlight-current
          node-key="id"
          show-checkbox
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button plain type="warning" @click="isVisible = false">{{ $t('common.cancel') }}</el-button>
        <el-button plain type="primary" @click="submitForm">{{ $t('common.confirm') }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：角色新增/编辑弹窗（迁移自 Vue 2 RoleEdit；单位树勾选、编码查重校验）
 */
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { useI18n } from 'vue-i18n'
import { useCommonStore } from '@/store/modules/common'
import roleApi from '@/api/Role.js'
import orgApi from '@/api/Org.js'

const { t } = useI18n()

const props = withDefaults(defineProps<{
  dialogVisible?: boolean
  type?: string
}>(), {
  dialogVisible: false,
  type: 'add'
})

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'success'): void
}>()

const commonStore = useCommonStore()

const role = reactive<Record<string, any>>(initRole())
const screenWidth = ref(0)
const width = ref(initWidth())
const orgList = ref<any[]>([])
const orgHidden = ref(true)

const formRef = ref<any>(null)
const orgTreeRef = ref<any>(null)

const isVisible = computed<boolean>({
  get: () => props.dialogVisible,
  set: () => {
    close()
    reset()
  }
})

const title = computed(() => {
  return props.type === 'add'
    ? t('common.add')
    : t('common.edit')
})

const enums = computed(() => commonStore.enums)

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
      message: t('rules.range4to10'),
      trigger: 'blur'
    },
    {
      validator: (_rule: any, value: string, callback: (e?: Error | string) => void) => {
        if (props.type !== 'add' && value && value.trim().length > 0) {
          roleApi.check(value).then((response: any) => {
            const res = response.data
            if (res.data) {
              callback('编码重复')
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
  status: {
    required: true,
    message: t('rules.require'),
    trigger: 'blur'
  },
  orgList: {
    validator: (_rule: any, _value: any, callback: (e?: Error | string) => void) => {
      if (role.dsType.code === 'CUSTOMIZE') {
        if (orgTreeRef.value.getCheckedKeys().length > 0) {
          callback()
        } else {
          callback('请至少选择一个单位或部门')
        }
      } else {
        callback()
      }
    }
  }
}

function initRole() {
  return {
    id: '',
    code: '',
    name: '',
    orgList: [],
    status: true,
    describe: '',
    dsType: {
      code: 'ALL',
      desc: ''
    }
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

function onResize() {
  width.value = initWidth()
}

function initOrg() {
  orgApi.allTree({ status: true }).then((response: any) => {
    const res = response.data
    orgList.value = res.data
  })
}

function setRole(val: any) {
  if (val) {
    Object.assign(role, { ...val })
    orgHidden.value = false
    if (!orgHidden.value) {
      roleApi.get(val.id).then((response: any) => {
        const res = response.data
        if (res.isSuccess) {
          role.orgList = res.data.orgList
          orgTreeRef.value.setCheckedKeys(res.data.orgList)
        }
      })
    }
  }
}

function close() {
  emit('close')
}

function reset() {
  // 先清除校验，再清除表单，不然有奇怪的bug
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.keys(role).forEach(k => delete role[k])
  Object.assign(role, initRole())
  orgHidden.value = true
  orgTreeRef.value?.setCheckedKeys([])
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
  if (orgHidden.value && role.orgList) {
    role.orgList.length = 0
  } else {
    role.orgList = orgTreeRef.value.getCheckedKeys()
  }

  if (props.type === 'add') {
    save()
  } else {
    update()
  }
}

function save() {
  roleApi.save(role).then((response: any) => {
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

function update() {
  roleApi.update(role).then((response: any) => {
    const res = response.data
    if (res.isSuccess) {
      isVisible.value = false
      ElMessage({
        message: t('tips.updateSuccess'),
        type: 'success'
      })
      emit('success')
    }
  })
}

function dsTypeChange(value: string) {
  orgHidden.value = value !== 'CUSTOMIZE'
}

onMounted(() => {
  initOrg()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
})

defineExpose({ setRole })
</script>

<style lang="scss" scoped>
</style>
