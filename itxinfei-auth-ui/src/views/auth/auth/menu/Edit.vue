<template>
  <el-dialog
    :close-on-click-modal="false"
    :title="title"
    :type="type"
    v-model="isVisible"
    :width="width"
    top="50px"
  >
    <el-form ref="formRef" :model="resource" :rules="rules" label-position="right" label-width="100px">
      <el-form-item :label="$t('table.resource.code')" prop="code">
        <el-input
          v-model="resource.code"
          :disabled="type==='edit'"
          @keyup.enter="submitForm"
        />
        <p class="note">建议使用:作为分隔符，并以view、add、update、delete、export、import、download、upload等关键词结尾</p>
        <p class="note">如：menu:add、 resource:view、 file:upload</p>
      </el-form-item>
      <el-form-item :label="$t('table.resource.name')" prop="name" @keyup.enter="submitForm">
        <el-input v-model="resource.name" />
      </el-form-item>
      <el-form-item
        :label="$t('table.resource.describe')"
        prop="describe"
        @keyup.enter="submitForm"
      >
        <el-input v-model="resource.describe" />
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
 * 描述：资源新增/编辑弹窗（迁移自 Vue 2 ResourceEdit；code 编辑态禁用）
 */
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { useI18n } from 'vue-i18n'
import resourceApi from '@/api/Resource.js'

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

const resource = reactive<Record<string, any>>(initResource())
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
      max: 255,
      message: t('rules.range4to10'),
      trigger: 'blur'
    },
    {
      validator: (_rule: any, _value: any, callback: (e?: Error | string) => void) => {
        callback()
      },
      trigger: 'blur'
    }
  ],
  name: {
    required: true,
    message: t('rules.require'),
    trigger: 'blur'
  }
}

function initResource() {
  return {
    id: '',
    name: '',
    code: '',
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

function setResource(val: any) {
  if (val) {
    Object.assign(resource, { ...val })
  }
}

function close() {
  emit('close')
}

function reset() {
  // 先清除校验，再清除表单，不然有奇怪的bug
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.assign(resource, initResource())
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
  resourceApi.save(resource).then((response: any) => {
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
  resourceApi.update(resource).then((response: any) => {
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

defineExpose({ setResource })
</script>

<style lang="scss" scoped>
p.note {
  font-size: 12px;
  margin: 0;
  padding: 0;
  line-height: 1.4rem;
}
</style>
