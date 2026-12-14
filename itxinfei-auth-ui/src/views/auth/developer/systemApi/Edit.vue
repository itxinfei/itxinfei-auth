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
      :model="systemApi"
      :rules="rules"
      label-position="right"
      label-width="100px"
    >
      <el-form-item :label="$t('table.systemApi.serviceId')" prop="serviceId">
        <el-select
          v-model="systemApi.serviceId"
          :disabled="type === 'view'"
          placeholder
          style="width:100%"
          value
        >
          <el-option
            v-for="item in serviceList"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item :label="$t('table.systemApi.code')" prop="code">
        <el-input v-model="systemApi.code" :disabled="type === 'view' || type === 'edit' " />
      </el-form-item>
      <el-form-item :label="$t('table.systemApi.name')" prop="name">
        <el-input v-model="systemApi.name" :disabled="type === 'view'" />
      </el-form-item>
      <el-form-item :label="$t('table.systemApi.path')" prop="path">
        <el-input v-model="systemApi.path" :disabled="type === 'view'" />
      </el-form-item>
      <el-form-item :label="$t('table.systemApi.status')" prop="status">
        <el-radio-group v-model="systemApi.status" border="true" size="small">
          <el-radio-button :label="true">{{ $t('common.status.valid') }}</el-radio-button>
          <el-radio-button :label="false">{{ $t('common.status.invalid') }}</el-radio-button>
        </el-radio-group>
        <aside class="tips">禁用：提示"请求地址,禁止访问!";</aside>
      </el-form-item>
      <el-form-item :label="$t('table.systemApi.isAuth')" prop="isAuth">
        <el-radio-group v-model="systemApi.isAuth" size="small">
          <el-radio-button :label="true">{{ $t('common.yes') }}</el-radio-button>
          <el-radio-button :label="false">{{ $t('common.no') }}</el-radio-button>
        </el-radio-group>
        <aside class="tips">是：未认证登录,提示"认证失败,请重新登录!";否: 不需要认证登录</aside>
      </el-form-item>
      <!-- <el-form-item :label="$t('table.systemApi.isOpen')" prop="isOpen">
        <el-radio-group size="small" v-model="systemApi.isOpen">
          <el-radio-button :label="true">{{ $t('common.yes') }}</el-radio-button>
          <el-radio-button :label="false">{{ $t('common.no') }}</el-radio-button>
        </el-radio-group>
        <aside class="tips">否:提示"请求地址,拒绝访问!"</aside>
      </el-form-item>-->
      <el-form-item :label="$t('table.systemApi.describe')" prop="describe">
        <el-input v-model="systemApi.describe" />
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
 * 描述：系统接口新增/编辑弹窗（迁移自 Vue 2 Options API；未引 codemirror，无需降级）
 */
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import systemApiApi from '@/api/SystemApi'

const { t } = useI18n()

const props = withDefaults(
  defineProps<{
    dialogVisible?: boolean
    type?: string
  }>(),
  {
    dialogVisible: false,
    type: 'add'
  }
)

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'success'): void
}>()

interface SystemApiForm {
  id: string
  code: string
  name: string
  describe: string
  requestMethod: string
  contentType: string
  serviceId: string
  path: string
  status: boolean
  isOpen: boolean
  isAuth: boolean
}

const formRef = ref<any>(null)
const screenWidth = ref(0)
const width = ref(initWidth())

const systemApi = ref<SystemApiForm>(initSystemApi())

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
    }
  ],
  status: {
    required: true,
    message: t('rules.require'),
    trigger: 'blur'
  },
  serviceId: [
    {
      required: true,
      message: t('rules.require'),
      trigger: 'blur'
    },
    {
      min: 1,
      max: 50,
      message: t('rules.range4to10'),
      trigger: 'blur'
    }
  ]
}

const serviceList: { id: string; name: string }[] = [{ id: 'itxinfei-auth-auth-server', name: '权限服务' }]

const title = computed(() => (props.type === 'add' ? t('common.add') : t('common.edit')))

// 原 :visible.sync="isVisible" 的 setter：关闭时触发 close + reset
const isVisible = computed<boolean>({
  get() {
    return props.dialogVisible
  },
  set() {
    close()
    reset()
  }
})

function initSystemApi(): SystemApiForm {
  return {
    id: '',
    code: '',
    name: '',
    describe: '',
    requestMethod: '',
    contentType: '',
    serviceId: '',
    path: '',
    status: true,
    isOpen: true,
    isAuth: false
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

function loadListOptions({ callback }: { callback: () => void }) {
  callback()
}

function setSystemApi(val: SystemApiForm | Record<string, any> | null, orgs?: any[]) {
  if (val) {
    systemApi.value = { ...(val as SystemApiForm) }
  }
}

function close() {
  emit('close')
}

function reset() {
  // 先清除校验，再清除表单，不然有奇怪的bug
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  systemApi.value = initSystemApi()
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
  if (props.type === 'add') {
    save()
  } else {
    update()
  }
}

function save() {
  systemApiApi.save(systemApi.value).then((response: any) => {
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
  systemApiApi.update(systemApi.value).then((response: any) => {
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

onMounted(() => {
  window.onresize = () => {
    return (() => {
      width.value = initWidth()
    })()
  }
})

defineExpose({ setSystemApi })
</script>
<style lang="scss" scoped>
.tips {
  margin-bottom: 0;
  padding: 0px 10px;
}
</style>
