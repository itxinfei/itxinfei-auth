<template>
  <el-dialog
    :close-on-click-modal="false"
    :close-on-press-escape="true"
    :title="title"
    :type="type"
    v-model="isVisible"
    :width="width"
    top="50px"
  >
    <el-form
      ref="formRef"
      :model="smsTemplate"
      :rules="rules"
      label-position="right"
      label-width="100px"
    >
      <el-form-item :label="$t('table.smsTemplate.providerType')" prop="providerType">
        <el-select v-model="smsTemplate.providerType.code" placeholder style="width:100%" value>
          <el-option
            v-for="(item, key, index) in enums.ProviderType"
            :key="index"
            :label="item"
            :value="key"
          />
        </el-select>
      </el-form-item>
      <el-form-item :label="$t('table.smsTemplate.appId')" prop="appId">
        <el-input v-model="smsTemplate.appId" />
      </el-form-item>
      <el-form-item :label="$t('table.smsTemplate.appSecret')" prop="appSecret">
        <el-input v-model="smsTemplate.appSecret" />
      </el-form-item>
      <el-form-item :label="$t('table.smsTemplate.url')" prop="url">
        <el-input v-model="smsTemplate.url" />
      </el-form-item>
      <el-form-item :label="$t('table.smsTemplate.customCode')" prop="customCode">
        <el-input v-model="smsTemplate.customCode" :disabled="type === 'edit'" />
      </el-form-item>
      <el-form-item :label="$t('table.smsTemplate.name')" prop="name">
        <el-input v-model="smsTemplate.name" />
      </el-form-item>
      <el-form-item :label="$t('table.smsTemplate.content')" prop="content">
        <el-input v-model="smsTemplate.content" />
        <aside>
          百度云：使用 ${xx} 作为占位符
          <br />
          阿里云：使用 ${xx} 作为占位符
          <br />
          腾讯云：使用 {xx} 作为占位符
        </aside>
      </el-form-item>
      <el-form-item :label="$t('table.smsTemplate.templateCode')" prop="templateCode">
        <el-input v-model="smsTemplate.templateCode" />
      </el-form-item>
      <el-form-item :label="$t('table.smsTemplate.signName')" prop="signName">
        <el-input v-model="smsTemplate.signName" />
      </el-form-item>
      <el-form-item :label="$t('table.smsTemplate.templateDescribe')" prop="templateDescribe">
        <el-input v-model="smsTemplate.templateDescribe" />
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
 * 描述：短信模板编辑弹窗（迁移自 Vue 2 Options API；新增校验自定义编码唯一性）
 */
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import smsTemplateApi from '@/api/SmsTemplate.js'
import { useCommonStore } from '@/store/modules/common'

interface SmsTemplateData {
  id: string | number
  providerType: { code: string }
  appId: string
  appSecret: string
  url: string
  customCode: string
  name: string
  content: string
  templateParams: string
  templateCode: string
  signName: string
  templateDescribe: string
}

const props = withDefaults(defineProps<{ dialogVisible?: boolean; type?: string }>(), {
  dialogVisible: false,
  type: 'add'
})

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'success'): void
}>()

const { t } = useI18n()
const commonStore = useCommonStore()

const formRef = ref<FormInstance>()
const smsTemplate = reactive<SmsTemplateData>(initSmsTemplate())
let screenWidth = 0

// 原 computed.isVisible：get 取 dialogVisible prop，set 关闭并重置
const isVisible = computed<boolean>({
  get: () => props.dialogVisible,
  set: () => {
    close()
    reset()
  }
})

const title = computed(() =>
  props.type === 'add' ? t('common.add') : t('common.edit')
)

const enums = computed(() => commonStore.enums)

const rules = reactive<FormRules>({
  providerType: [
    {
      required: true,
      message: t('rules.require'),
      trigger: 'change'
    }
  ],
  appId: [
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
    }
  ],
  appSecret: [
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
    }
  ],
  customCode: [
    {
      min: 0,
      max: 20,
      message: t('rules.range4to10'),
      trigger: 'blur'
    },
    {
      validator: (_rule: any, value: string, callback: (message?: string | Error) => void) => {
        if (props.type === 'add' && value.trim() !== '') {
          smsTemplateApi.check(value).then((response: any) => {
            const res = response.data
            if (res.data) {
              callback('自定义编码重复')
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
  content: {
    required: true,
    message: t('rules.require'),
    trigger: 'blur'
  },
  templateCode: {
    required: true,
    message: t('rules.require'),
    trigger: 'blur'
  }
})

function initSmsTemplate(): SmsTemplateData {
  return {
    id: '',
    providerType: { code: '' },
    appId: '',
    appSecret: '',
    url: '',
    customCode: '',
    name: '',
    content: '',
    templateParams: '',
    templateCode: '',
    signName: '',
    templateDescribe: ''
  }
}

function initWidth(): string {
  screenWidth = document.body.clientWidth
  if (screenWidth < 991) {
    return '90%'
  } else if (screenWidth < 1400) {
    return '45%'
  } else {
    return '800px'
  }
}

const width = ref(initWidth())

// 原 setSmsTemplate 直接浅拷贝行数据；这里 Object.assign 保持同一效果
// 父组件新增时传 false（原实现即如此，false 表示不拷贝）
function setSmsTemplate(val: false | Partial<SmsTemplateData>) {
  if (val) {
    Object.assign(smsTemplate, val)
  }
}

// script setup 组件默认不暴露方法，父组件需经 ref 调用 setSmsTemplate
defineExpose({ setSmsTemplate })

function close(): void {
  emit('close')
}

function reset(): void {
  // 先清除校验，再清除表单，不然有奇怪的bug
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.assign(smsTemplate, initSmsTemplate())
}

function submitForm(): void {
  // EP 的 validate 回调（FormValidateCallback）不接收返回值，非法时直接不提交
  formRef.value?.validate(valid => {
    if (valid) {
      editSubmit()
    }
  })
}

function editSubmit(): void {
  if (props.type === 'add') {
    save()
  } else {
    update()
  }
}

function save(): void {
  smsTemplateApi.save(smsTemplate).then((response: any) => {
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

function update(): void {
  smsTemplateApi.update(smsTemplate).then((response: any) => {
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

function handleResize(): void {
  width.value = initWidth()
}

// mounted 等价：原实现直接覆盖 window.onresize，这里改为 addEventListener 并在卸载时移除
onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
})
</script>
<style lang="scss" scoped>
aside {
  margin-top: 10px;
  margin-bottom: 0;
}
</style>
