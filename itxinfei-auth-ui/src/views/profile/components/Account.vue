<template>
  <el-form
    ref="form"
    :model="user"
    :rules="rules"
    class="form"
    label-position="right"
    label-width="80px"
  >
    <el-form-item :label="$t('table.user.name')" prop="email">
      <el-input v-model="user.name" />
    </el-form-item>
    <el-form-item :label="$t('table.user.email')" prop="email">
      <el-input v-model="user.email" />
    </el-form-item>
    <el-form-item :label="$t('table.user.mobile')" prop="mobile">
      <el-input v-model="user.mobile" />
    </el-form-item>
    <el-form-item :label="$t('table.user.sex')" prop="sex">
      <el-select v-model="user.sex.code" placeholder value>
        <el-option v-for="(item, key, index) in enums.Sex" :key="index" :label="item" :value="key" />
      </el-select>
    </el-form-item>
    <el-form-item :label="$t('table.user.workDescribe')" prop="workDescribe">
      <el-input v-model="user.workDescribe" rows="3" type="textarea" />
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
 * 描述：个人资料编辑表单（迁移自 Vue 2 Account；vuex common.enums 迁 Pinia）
 */
import { reactive, ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { validMobile } from '@/utils/my-validate'
import userApi from '@/api/User'
import { useUserStore } from '@/store/modules/account'
import { useCommonStore } from '@/store/modules/common'

const { t } = useI18n()
const userStore = useUserStore()
const commonStore = useCommonStore()

const props = withDefaults(
  defineProps<{
    user?: any
  }>(),
  {
    user: () => ({ name: '', email: '' })
  }
)

const form = ref<any>(null)

const rules = reactive({
  email: {
    type: 'email',
    message: t('rules.email'),
    trigger: 'blur'
  },
  mobile: {
    validator: (rule: any, value: string, callback: any) => {
      if (value !== '' && !validMobile(value)) {
        callback(t('rules.mobile'))
      } else {
        callback()
      }
    },
    trigger: 'blur'
  },
  sex: {
    required: true,
    message: t('rules.require'),
    trigger: 'change'
  },
  workDescribe: { max: 255, message: '内容超过255字符', trigger: 'blur' }
})

const user = computed(() => props.user || {})
const enums = computed(() => commonStore.enums)

function submit() {
  form.value.validate((valid: boolean) => {
    if (valid) {
      const temp = { ...user.value }
      temp.account = temp.status = temp.avatar = temp.avatar = null
      userApi.update({ ...temp }).then((response: any) => {
        const res = response.data
        if (res.isSuccess) {
          ElMessage({
            message: t('tips.updateSuccess'),
            type: 'success'
          })
        }
        userStore.setUser(user.value)
      })
    } else {
      return false
    }
  })
}
</script>
<style lang="scss" scoped>
.form {
  padding: 10px 0 0 0;
}
</style>
