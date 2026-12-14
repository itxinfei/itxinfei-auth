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
      :model="dictionary"
      :rules="rules"
      label-position="right"
      label-width="100px"
    >
      <el-form-item :label="$t('table.dictionary.code')" prop="code">
        <el-input v-model="dictionary.code" :disabled="type==='edit'" />
      </el-form-item>
      <el-form-item :label="$t('table.dictionary.name')" prop="name">
        <el-input v-model="dictionary.name" />
      </el-form-item>
      <el-form-item :label="$t('table.dictionary.status')" prop="status">
        <el-radio-group v-model="dictionary.status">
          <el-radio :value="true">{{ $t('common.status.valid') }}</el-radio>
          <el-radio :value="false">{{ $t('common.status.invalid') }}</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item :label="$t('table.dictionary.describe')" prop="describe">
        <el-input v-model="dictionary.describe" />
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
 * 描述：字典新增/编辑弹窗（迁移自 Vue 2 DictionaryEdit；code 编辑态禁用）
 */
import { reactive, ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { useI18n } from 'vue-i18n'
import dictionaryApi from '@/api/Dictionary.js'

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

const dictionary = reactive<Record<string, any>>(initDictionary())
const screenWidth = ref(0)
const width = ref(initWidth())

const formRef = ref<any>(null)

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

const rules = {
  code: [
    {
      required: true,
      message: t('rules.require'),
      trigger: 'blur'
    },
    {
      min: 1,
      max: 64,
      message: t('rules.range4to10'),
      trigger: 'blur'
    }
  ],
  name: [
    {
      required: true,
      message: t('rules.require'),
      trigger: 'blur'
    },
    {
      min: 1,
      max: 64,
      message: t('rules.range4to10'),
      trigger: 'blur'
    }
  ],
  describe: [
    {
      min: 1,
      max: 200,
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

function initDictionary() {
  return {
    id: '',
    name: '',
    code: '',
    status: true,
    describe: ''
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

function setDictionary(val: any) {
  if (val) {
    Object.assign(dictionary, { ...val })
  }
}

function close() {
  emit('close')
}

function reset() {
  // 先清除校验，再清除表单，不然有奇怪的bug
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.assign(dictionary, initDictionary())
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
  dictionaryApi.save(dictionary).then((response: any) => {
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
  dictionaryApi.update(dictionary).then((response: any) => {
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
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
})

defineExpose({ setDictionary })
</script>

<style lang="scss" scoped>
</style>
