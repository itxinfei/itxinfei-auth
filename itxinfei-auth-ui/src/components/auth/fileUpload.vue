<template>
  <div>
    <el-upload
      :ref="(el) => { uploadEl = el }"
      :accept="accept"
      :action="action"
      :auto-upload="autoUpload"
      :before-remove="beforeRemove"
      :class="isUpload === false ? 'hidebtn' : ''"
      :data="fileOtherData"
      :file-list="fileList"
      :headers="headers"
      :limit="limit"
      :multiple="multiple"
      :on-change="handleChange"
      :on-error="handleError"
      :on-exceed="handleExceed"
      :on-preview="handlePreview"
      :show-file-list="true"
      class="upload-demo"
    >
      <el-button v-if="isUpload" size="small" type="primary">点击上传</el-button>
    </el-upload>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：文件上传组件（迁移自 Vue 2 fileUpload；字符串 ref 改模板 ref；旧 vuex hasLoading 键已无对应 store，删赋值）
 */
import { ref, computed, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import db from '@/utils/localstorage'
import commonApi from '@/api/Common'

const props = withDefaults(
  defineProps<{
    multiple?: boolean
    autoUpload?: boolean
    isUpload?: boolean
    limit?: number | null
    accept?: string
    acceptSize?: number | null
    fileOtherData?: Record<string, any>
  }>(),
  {
    multiple: true,
    autoUpload: true,
    isUpload: true,
    limit: null,
    accept: '',
    acceptSize: null,
    fileOtherData: () => ({ id: null, bizId: '', bizType: '', isSingle: false })
  }
)

const emit = defineEmits<{
  setId: [enabled: boolean, response: any]
  fileLengthVaild: [length: number]
}>()

const uploadEl = ref<any>(null)

// 默认附件列表
const fileList = ref<any[]>([])
// 附件上传业务态（props 默认值拷贝，避免直接改 props）
const fileOtherData = reactive<Record<string, any>>(props.fileOtherData)
// 删除附件列表
const removeFileAry = ref<string[]>([])
// 新增附件列表
const addFileAry = ref<string[]>([])
// 上传成功的文件数
const successNum = ref(0)
// 上传失败的文件数
const errorNum = ref(0)
// 已上传的文件数
const uploadTotalNum = ref(0)
// 是否上传失败
const isUploadError = ref(false)
const action = `${import.meta.env.VITE_APP_BASE_API}/file/attachment/upload`

const headers = computed(() => ({
  token: db.get('TOKEN', '') || '',
  tenant: db.get('TENANT', '') || ''
}))

// 附件初始化
function init({ id, bizId, bizType, isSingle, isDetail }: any) {
  fileOtherData.bizId = bizId
  fileOtherData.id = id || ''
  fileOtherData.bizType = bizType
  fileOtherData.isSingle = isSingle || false
  fileList.value.length = 0
  removeFileAry.value = []
  addFileAry.value = []
  successNum.value = 0
  errorNum.value = 0
  uploadTotalNum.value = 0
  isUploadError.value = false
  if (isDetail) {
    getAttachment()
  }
  emit('fileLengthVaild', 0)
}

// 删除文件时的钩子
function beforeRemove(file: any) {
  if (file.bizId) {
    removeFileAry.value.push(file.id)
  } else {
    addFileAry.value.map((item, index) => {
      if (item === file.name) {
        addFileAry.value.splice(index, 1)
        return false
      }
    })
  }
}

// 文件状态改变时的钩子
function handleChange(file: any, list: any[]) {
  if (file.response) {
    if (file.response.isSuccess) {
      const remoteFile = file.response.data
      fileOtherData.bizId = remoteFile.bizId
      emit("setId", uploadTotalNum.value === list.length, file.response)
      if (file.response.data.fileType) {
        ElMessage.success('上传成功')
      }
      successNum.value++
    } else {
      ElMessage.error(file.response.msg)
      isUploadError.value = true
      errorNum.value++
    }
  } else {
    if (props.acceptSize) {
      const isLtAcceptSize = file.size > props.acceptSize
      if (isLtAcceptSize) {
        ElMessage.error('只能上传' + (props.acceptSize as number) + '字节的文件!已为您过滤文件：' + file.name)
        list.forEach((item, index) => {
          if (item.uid === file.uid) {
            list.splice(index, 1)
          }
        })
      } else {
        if (!isUploadError.value) {
          addFileAry.value.push(file.name)
        }
        isUploadError.value = false
      }
    }
  }
  emit("fileLengthVaild", list.length + addFileAry.value.length)
}

// 附件上传失败
function handleError() {
  ElMessage.error('附件上传失败，请重试')
  isUploadError.value = true
  // 旧代码 this.$store.state.hasLoading = false，删除
}

// 查询附件
async function getAttachment() {
  const res: any = await commonApi.getAttachment({
    bizIds: fileOtherData.bizId,
    bizTypes: fileOtherData.bizType
  })
  if (res.status === 200) {
    if (res.data.code === 0) {
      if (res.data.data.length > 0) {
        const data = res.data.data[0].list
        data.map((item: any) => {
          item.name = item.submittedFileName
        })
        fileList.value = data
        emit('fileLengthVaild', fileList.value.length)
      }
    }
  }
}

// 预览文件
function handlePreview(file: any) {
  window.open(file.url)
}

// 文件超出个数限制时的钩子
function handleExceed() {
  ElMessage('当前最多允许上传' + props.limit + '个文件')
}

// 返回附件新增及删除数组长度
function handleBack() {
  return {
    addLength: addFileAry.value.length,
    removeLength: removeFileAry.value.length
  }
}

// 服务器删除附件
async function deleteAttachment() {
  const res: any = await commonApi.deleteAttachment({
    ids: removeFileAry.value
  })
  if (res.status === 200) {
    if (res.data.code !== 0) {
      ElMessage(res.data.msg)
    }
  }
}

// 附件上传服务器触发方法
function submitFile(bizId: string, bizType: string, isSingle: boolean) {
  fileOtherData.bizId = bizId
  fileOtherData.bizType = bizType
  fileOtherData.isSingle = isSingle
  fileList.value.map((item: any) => {
    removeFileAry.value.push(item.id)
  })
  if (fileList.value.length > 0) {
    deleteAttachment()
  }
  uploadEl.value.submit()
  emit('fileLengthVaild', fileList.value.length)
}

// 父组件调用回传附件新增及删除数组长度
function fileBack() {
  emit('fileLengthVaild', fileList.value.length + addFileAry.value.length)
}

defineExpose({ init, submitFile, handleBack, fileBack })

// 旧 props.uploadRef 字符串 ref 已废弃；父组件按 ref 调用 init/submitFile
</script>

<style lang="scss" scoped>
.hidebtn {
  :deep(.el-upload--picture-card) {
    display: none;
  }
}
</style>
