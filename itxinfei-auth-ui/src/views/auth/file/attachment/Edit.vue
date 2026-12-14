<template>
  <el-dialog
    v-el-drag-dialog
    :close-on-click-modal="false"
    :title="title"
    :type="type"
    v-model="isVisible"
    :width="width"
    top="50px"
    @dragDialog="handleDrag"
  >
    <el-form
      ref="formRef"
      :model="attachment"
      :rules="rules"
      label-position="right"
      label-width="100px"
    >
      <el-form-item :label="$t('table.attachment.bizId')" prop="bizId">
        <el-input v-model="attachment.bizId" />
      </el-form-item>

      <el-form-item :label="$t('table.attachment.bizType')" prop="bizType">
        <el-input v-model="attachment.bizType" />
      </el-form-item>
      <el-form-item label="文件" prop="fileLength">
        <fileUpload
          ref="fileRef"
          :accept-size="2*1024*1024"
          :auto-upload="false"
          :limit="5"
          @fileLengthVaild="fileLengthVaild"
          @setId="setIdAndSubmit"
        >
          <template #trigger>
            <el-button size="small" type="primary">选取文件</el-button>
          </template>
          <template #tip>
            <div class="el-upload__tip">文件不超过2MB</div>
          </template>
        </fileUpload>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button plain type="warning" @click="isVisible = false">{{ $t('common.cancel') }}</el-button>
        <el-button
          :disabled="disabled"
          plain
          type="primary"
          @click="submitForm"
        >{{ $t('common.confirm') }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>
<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：附件上传弹窗（迁移自 Vue 2 Options API；fileUpload 组件仍为 Vue 2 存量，import 路径保留 @/components/itxinfei-auth/fileUpload.vue）
 */
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import elDragDialog from '@/directive/el-drag-dialog'
import fileUpload from '@/components/itxinfei-auth/fileUpload.vue'

const vElDragDialog = elDragDialog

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

interface AttachmentForm {
  id: string
  bizId: string
  bizType: string
  file: any
  isSingle: boolean
}

const formRef = ref<any>(null)
const fileRef = ref<any>(null)
const screenWidth = ref(0)
const width = ref(initWidth())

const accept = 'image/jpeg, image/gif, image/png'
const attachment = ref<AttachmentForm>(initAttachment())
const fileLength = ref(0)
const disabled = ref(false)

function initAttachment(): AttachmentForm {
  return {
    id: '',
    bizId: '',
    bizType: '',
    file: null,
    isSingle: false
  }
}

const rules = {
  bizType: [
    {
      required: true,
      message: t('rules.require'),
      trigger: 'blur'
    },
    {
      min: 0,
      max: 255,
      message: t('rules.range0to255'),
      trigger: 'blur'
    }
  ],
  bizId: {
    min: 0,
    max: 255,
    message: t('rules.range0to255'),
    trigger: 'blur'
  },
  fileLength: {
    required: true,
    trigger: 'change',
    validator: (rule: any, value: any, callback: (error?: Error) => void) => {
      if (fileLength.value === 0) {
        callback(new Error('请上传文件'))
      } else if (fileLength.value > 5) {
        callback(new Error('一次性只能上传5个文件'))
      } else {
        callback()
      }
    }
  }
}

const title = computed(() => t('common.upload'))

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

function handleDrag() {
  console.log(`我被拖动了`)
}

// 附件长度校验
function fileLengthVaild(data: any) {
  fileLength.value = data || 0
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

function setAttachment(val: AttachmentForm | Record<string, any> | null) {
  if (val) {
    attachment.value = { ...(val as AttachmentForm) }
  }
}

function close() {
  emit('close')
}

function reset() {
  // 先清除校验，再清除表单，不然有奇怪的bug
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  attachment.value = initAttachment()
  fileRef.value?.init({
    id: '',
    bizId: '',
    bizType: ''
  })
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
  disabled.value = true
  fileRef.value?.submitFile(
    attachment.value.id,
    attachment.value.bizId,
    attachment.value.bizType
  )
}

function setIdAndSubmit(isUploadCompleted: boolean) {
  if (isUploadCompleted) {
    disabled.value = false
    isVisible.value = false
    ElMessage({
      message: t('tips.createSuccess'),
      type: 'success'
    })
    emit('success')
  }
}

onMounted(() => {
  window.onresize = () => {
    return (() => {
      width.value = initWidth()
    })()
  }
})

defineExpose({ setAttachment, setIdAndSubmit })
</script>
<style lang="scss" scoped>
</style>
