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
      :model="application"
      :rules="rules"
      label-position="right"
      label-width="100px"
    >
      <el-form-item v-show="type !== 'add' " :label="$t('table.application.appKey')" prop="appKey">
        <el-input v-model="application.appKey" :disabled="type === 'view' || type === 'edit' " />
      </el-form-item>
      <el-form-item
        v-show="type !== 'add' "
        :label="$t('table.application.appSecret')"
        prop="appSecret"
      >
        <el-input v-model="application.appSecret" :disabled="type === 'view' || type === 'edit' " />
      </el-form-item>
      <el-form-item :label="$t('table.application.name')" prop="name">
        <el-input v-model="application.name" :disabled="type === 'view'" />
      </el-form-item>
      <el-form-item :label="$t('table.application.website')" prop="website">
        <el-input v-model="application.website" :disabled="type === 'view'" />
      </el-form-item>
      <el-form-item :label="$t('table.application.icon')" prop="icon">
        <el-input v-model="application.icon" :disabled="type === 'icon'" />
      </el-form-item>
      <el-form-item :label="$t('table.application.appType')" prop="appType">
        <el-radio-group v-model="application.appType.code" border="true" size="small">
          <el-radio-button
            v-for="(item, key, index) in enums.ApplicationAppTypeEnum"
            :key="index"
            :label="key"
            :value="key"
          >{{ item }}</el-radio-button>
        </el-radio-group>
      </el-form-item>
      <el-form-item :label="$t('table.application.status')" prop="status">
        <el-radio-group v-model="application.status" border="true" size="small">
          <el-radio-button :label="true">{{ $t('common.status.valid') }}</el-radio-button>
          <el-radio-button :label="false">{{ $t('common.status.invalid') }}</el-radio-button>
        </el-radio-group>
        <aside class="tips">禁用：提示"请求地址,禁止访问!";</aside>
      </el-form-item>
      <el-form-item :label="$t('table.application.describe')" prop="describe">
        <el-input v-model="application.describe" />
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
 * 描述：应用新增/编辑弹窗（迁移自 Vue 2 Options API；dialog 可见性 visible.sync 改 v-model）
 */
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import applicationApi from '@/api/Application'
import { useCommonStore } from '@/store/modules/common'

const { t } = useI18n()
const commonStore = useCommonStore()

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

interface ApplicationForm {
  id: string
  appKey: string
  appSecret: string
  website: string
  name: string
  icon: string
  appType: { code: string }
  describe: string
  status: boolean
}

const formRef = ref<any>(null)
const screenWidth = ref(0)
const width = ref(initWidth())

const application = ref<ApplicationForm>(initApplication())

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
  }
}

const enums = computed(() => commonStore.enums || {})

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

function initApplication(): ApplicationForm {
  return {
    id: '',
    appKey: '',
    appSecret: '',
    website: '',
    name: '',
    icon: '',
    appType: { code: 'SERVER' },
    describe: '',
    status: true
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

function setApplication(val: ApplicationForm | Record<string, any> | null, orgs?: any[]) {
  if (val) {
    application.value = { ...(val as ApplicationForm) }
  }
}

function close() {
  emit('close')
}

function reset() {
  // 先清除校验，再清除表单，不然有奇怪的bug
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  application.value = initApplication()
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
  applicationApi.save(application.value).then((response: any) => {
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
  applicationApi.update(application.value).then((response: any) => {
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

defineExpose({ setApplication })
</script>
<style lang="scss" scoped>
.tips {
  margin-bottom: 0;
  padding: 0px 10px;
}
</style>
