<template>
  <el-form
    ref="form"
    :model="p"
    :rules="rules"
    class="form"
    label-position="right"
    label-width="80px"
  >
    <el-form-item :label="$t('table.user.oldPassword')" prop="oldPassword">
      <el-input v-model="p.oldPassword" type="password" />
    </el-form-item>
    <el-form-item :label="$t('table.user.newPassword')" prop="password">
      <el-input v-model="p.password" type="password" />
    </el-form-item>
    <el-form-item :label="$t('table.user.confirmPassword')" prop="confirmPassword">
      <el-input v-model="p.confirmPassword" type="password" />
    </el-form-item>
    <el-form-item>
      <el-button plain type="primary" @click="submit">{{ $t('common.edit') }}</el-button>
    </el-form-item>
  </el-form>
</template>
<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：修改密码表单（迁移自 Vue 2 Password）
 */
import { reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import userApi from '@/api/User'

const { t } = useI18n()

const props = withDefaults(
  defineProps<{
    user?: any
  }>(),
  {
    user: () => ({})
  }
)

const form = ref<any>(null)

const p = reactive({
  oldPassword: '',
  password: '',
  confirmPassword: ''
})

const rules = {
  oldPassword: [
    { required: true, message: t('rules.require'), trigger: 'blur' }
  ],
  password: [
    {
      required: true,
      message: t('rules.require'),
      trigger: 'blur'
    },
    {
      min: 6,
      max: 20,
      message: t('rules.range6to20'),
      trigger: 'blur'
    }
  ],
  confirmPassword: [
    {
      required: true,
      message: t('rules.require'),
      trigger: 'blur'
    },
    {
      validator: (rule: any, value: string, callback: any) => {
        if (p.password !== value) {
          callback(t('tips.notEqual'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

function submit() {
  form.value.validate((valid: boolean) => {
    if (valid) {
      debugger
      userApi
        .updatePassword({
          ...p,
          ...{ id: props.user.id }
        })
        .then((response: any) => {
          const res = response.data
          if (res.isSuccess) {
            ElMessage({
              message: t('tips.updateSuccess'),
              type: 'success'
            })
            form.value.clearValidate()
            form.value.resetFields()
          }
        })
    } else {
      return false
    }
  })
}
</script>
