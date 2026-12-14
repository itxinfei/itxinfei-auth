<template>
  <el-dialog
    :title="title"
    :width="width"
    top="50px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    v-model="isVisible"
  >
    <el-form ref="formRef" :model="client" :rules="rules" label-position="right" label-width="165px">
      <el-form-item label="clientId" prop="clientId">
        <el-input v-model="client.clientId" :readonly="type === 'add' ? false : 'readonly'" />
      </el-form-item>
      <el-form-item label="clientSecret" prop="clientSecret">
        <el-input v-model="client.clientSecret" :readonly="type === 'add' ? false : 'readonly'" />
      </el-form-item>
      <el-form-item label="scope" prop="scope">
        <el-input v-model="client.scope" />
      </el-form-item>
      <el-form-item label="authorizedGrantTypes" prop="authorizedGrantTypes">
        <el-select v-model="client.authorizedGrantTypes" multiple value="" placeholder="" style="width:100%">
          <el-option
            v-for="item in grantTypes"
            :key="item.type"
            :label="item.type"
            :value="item.type"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="webServerRedirectUri" prop="webServerRedirectUri">
        <el-input v-model="client.webServerRedirectUri" />
      </el-form-item>
      <el-form-item label="accessTokenValidity" prop="accessTokenValidity">
        <el-input v-model="client.accessTokenValidity" />
      </el-form-item>
      <el-form-item label="refreshTokenValidity" prop="refreshTokenValidity">
        <el-input v-model="client.refreshTokenValidity" />
      </el-form-item>
      <el-form-item label="autoapprove" prop="autoapprove">
        <el-select v-model="client.autoapprove" placeholder="" value="" style="width:100%">
          <el-option label="true" value="1" />
          <el-option label="false" value="0" />
        </el-select>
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
 * 描述：OAuth 客户端新增/编辑弹窗（迁移自 Vue 2 ClientEdit；visible.sync 迁 v-model，resize 监听补清理）
 */
import { computed, reactive, ref, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { useI18n } from 'vue-i18n'
import { isIntegerGreaterThanZero, validURL } from '@/utils/my-validate'
import request from '@/utils/request'

const { t } = useI18n()

const props = withDefaults(
  defineProps<{
    dialogVisible?: boolean
    title?: string
    type?: string
  }>(),
  {
    dialogVisible: false,
    title: '',
    type: ''
  }
)

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'success'): void
}>()

const screenWidth = ref(0)
const width = ref(initWidth())
const client = reactive<Record<string, any>>(initClient())
const grantTypes = [
  { type: 'refresh_token' },
  { type: 'authorization_code' },
  { type: 'client_credentials' },
  { type: 'password' },
  { type: 'implicit' }
]

// 校验器闭包需要跟随 type 变化，惰性读取 props（props 是响应式的，闭包取值不会固化旧值）
function isAddType(): boolean {
  return props.type === 'add'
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

function initClient() {
  return {
    clientId: '',
    resourceIds: '',
    clientSecret: '',
    scope: '',
    authorizedGrantTypes: '',
    webServerRedirectUri: '',
    accessTokenValidity: null,
    refreshTokenValidity: null,
    autoapprove: ''
  }
}

const rules = {
  clientId: [
    { required: true, message: t('rules.require'), trigger: 'blur' },
    { min: 3, max: 20, message: t('rules.range3to20'), trigger: 'blur' },
    {
      validator: (rule: any, value: string, callback: (e?: Error | string) => void) => {
        if (isAddType()) {
          request.get(`auth/client/check/${value}`).then((r) => {
            if (!r.data) {
              callback(t('rules.clientIdExist'))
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
  scope: [
    { max: 100, message: t('rules.noMoreThan100'), trigger: 'blur' },
    { required: true, message: t('rules.require'), trigger: 'blur' }
  ],
  webServerRedirectUri: {
    validator: (rule: any, value: string, callback: (e?: Error | string) => void) => {
      if (value !== '' && value != null && !validURL(value)) {
        callback(new Error(t('rules.invalidURL')))
      } else {
        callback()
      }
    },
    trigger: 'blur'
  },
  clientSecret: [
    { required: true, message: t('rules.require'), trigger: 'blur' },
    { min: 6, max: 20, message: t('rules.range6to20'), trigger: 'blur' }
  ],
  accessTokenValidity: [
    { required: true, message: t('rules.require'), trigger: 'blur' },
    {
      validator: (rule: any, value: string, callback: (e?: Error | string) => void) => {
        if (!isIntegerGreaterThanZero(value)) {
          callback(new Error(t('rules.invalidInteger')))
        } else if (value.toString().length > 11) {
          callback(new Error(t('rules.noMoreThan11')))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  refreshTokenValidity: {
    validator: (rule: any, value: string, callback: (e?: Error | string) => void) => {
      if (value === null || value === '') {
        callback()
      } else if (!isIntegerGreaterThanZero(value)) {
        callback(new Error(t('rules.invalidInteger')))
      } else if (value.toString().length > 11) {
        callback(new Error(t('rules.noMoreThan11')))
      } else {
        callback()
      }
    },
    trigger: 'blur'
  },
  authorizedGrantTypes: { required: true, message: t('rules.require'), trigger: 'blur' }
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

function setClient(val: any) {
  Object.assign(client, { ...val })
  let authorizedGrantTypes: string[] = []
  if (client.authorizedGrantTypes && typeof client.authorizedGrantTypes === 'string') {
    authorizedGrantTypes = client.authorizedGrantTypes.split(',')
    client.authorizedGrantTypes = authorizedGrantTypes
  }
  client.clientSecret = '******'
  client.autoapprove = client.autoapprove !== null ? client.autoapprove + '' : ''
}

const formRef = ref<any>(null)

function submitForm() {
  formRef.value?.validate((valid: boolean) => {
    if (valid) {
      if (isAddType()) {
        // create
        client.authorizedGrantTypes = (client.authorizedGrantTypes as string[]).join(',')
        request.post('auth/client', { ...client }).then(() => {
          isVisible.value = false
          ElMessage({
            message: t('tips.createSuccess'),
            type: 'success'
          })
          emit('success')
        })
      } else {
        // update
        client.authorizedGrantTypes = (client.authorizedGrantTypes as string[]).join(',')
        request.put('auth/client', { ...client }).then(() => {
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

function close() {
  emit('close')
}

function reset() {
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.keys(client).forEach((k) => {
    delete (client as any)[k]
  })
  Object.assign(client, initClient())
}

const onResize = () => {
  width.value = initWidth()
}

onMounted(() => {
  window.onresize = onResize
})

onBeforeUnmount(() => {
  // 原实现直接覆盖 window.onresize，这里补清理避免多实例互相干扰
  if (window.onresize === onResize) {
    window.onresize = null
  }
})

defineExpose({ setClient })
</script>
