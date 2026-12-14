<template>
  <div>
    <el-upload
      :ref="(el) => { uploadEl = el }"
      :accept="accept"
      :action="action"
      :auto-upload="autoUpload"
      :before-upload="beforeUpload"
      :class="{ limit: showUploadBtn }"
      :data="fileOtherData"
      :file-list="imgFileList"
      :headers="headers"
      :limit="limit"
      :multiple="multiple"
      :on-change="handleChange"
      :on-error="handleError"
      :on-exceed="handleExceed"
      :on-remove="handleRemove"
      :show-file-list="showFileList"
      class="avatar-uploader"
      list-type="picture-card"
    >
      <img v-if="imageUrl" :src="imageUrl" class="avatar" />
      <el-icon v-else><Plus /></el-icon>
    </el-upload>
    <el-dialog v-model="dialogVisible">
      <img :src="dialogImageUrl" alt="" width="100%" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：图片上传组件（迁移自 Vue 2 imgUpload；字符串 ref 改模板 ref；旧 vuex hasLoading 键已无对应 store，删赋值）
 */
import { ref, computed, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import db from '@/utils/localstorage'
import commonApi from '@/api/Common'

const props = withDefaults(
  defineProps<{
    multiple?: boolean
    autoUpload?: boolean
    showFileList?: boolean
    limit?: number | null
    accept?: string
    acceptSize?: number | null
    fileOtherData?: Record<string, any>
  }>(),
  {
    multiple: false,
    autoUpload: false,
    showFileList: true,
    limit: null,
    accept: 'image/jpeg, image/gif, image/png, image/bmp',
    acceptSize: null,
    fileOtherData: () => ({ bizId: '', bizType: '', isSingle: false })
  }
)

const emit = defineEmits<{
  setId: [bizId: string, url: string, remoteFile?: any]
  fileLengthVaild: [length: number]
}>()

const uploadEl = ref<any>(null)

const imageUrl = ref('')
const dialogImageUrl = ref('')
const dialogVisible = ref(false)
// 默认附件列表
const imgFileList = ref<any[]>([])
// 附件上传业务态（props 默认值拷贝，避免直接改 props）
const fileOtherData = reactive<Record<string, any>>(props.fileOtherData)
// 删除附件列表
const removeFileAry = ref<string[]>([])
// 新增附件列表
const addFileAry = ref<string[]>([])
// 是否上传失败
const isUploadError = ref(false)
const fileLength = ref(0)
const action = `${import.meta.env.VITE_APP_BASE_API}/file/attachment/upload`

const showUploadBtn = computed(
  () =>
    props.showFileList &&
    addFileAry.value.length + imgFileList.value.length === props.limit
)
const headers = computed(() => ({
  token: db.get('TOKEN', ''),
  tenant: db.get('TENANT', '')
}))

// 附件初始化
function init({ bizId, bizType, imageUrl: url, isSingle, isDetail }: any) {
  fileOtherData.bizId = bizId
  fileOtherData.bizType = bizType
  fileOtherData.isSingle = isSingle || false
  // imgFileList = []
  imgFileList.value.length = 0
  removeFileAry.value = []
  addFileAry.value = []
  imageUrl.value = url
  isUploadError.value = false
  if (isDetail) {
    getAttachment()
  }
}

// 附件上传前触发
function beforeUpload() {
  // 旧代码 this.$store.state.hasLoading = true，迁移后无对应 store 键，删除
}

// 文件状态改变时的钩子，添加文件、上传成功和上传失败时都会被调用
function handleChange(file: any, fileList: any[]) {
  if (file.response) {
    if (file.response.isSuccess) {
      const remoteFile = file.response.data
      fileOtherData.bizId = remoteFile.bizId
      imageUrl.value = remoteFile.url
      emit('setId', remoteFile.bizId, remoteFile.url, remoteFile)
    } else {
      ElMessage.error(file.response.msg)
      isUploadError.value = false
    }
  } else {
    if (props.acceptSize) {
      const isLtAcceptSize = file.size > props.acceptSize
      if (isLtAcceptSize) {
        setTimeout(() => {
          ElMessage.error(
            '只能上传' +
              renderSize(props.acceptSize as number) +
              '的文件!已为您过滤文件：' +
              file.name
          )
        }, 10)

        fileList.forEach((item, index) => {
          if (item.uid === file.uid) {
            fileList.splice(index, 1)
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
  // 旧代码 this.$store.state.hasLoading = false，删除
}

function renderSize(value: number | null | string) {
  if (null == value || value == '') {
    return '0 B'
  }
  const unitArr = new Array(
    'B',
    'KB',
    'MB',
    'GB',
    'TB',
    'PB',
    'EB',
    'ZB',
    'YB'
  )
  let index = 0
  let srcsize = parseFloat(value as string)
  index = Math.floor(Math.log(srcsize) / Math.log(1024))
  let size = srcsize / Math.pow(1024, index)
  const sizeStr = size.toFixed(2)
  if (unitArr[index]) {
    return sizeStr + unitArr[index]
  }
  return '文件太大'
}

// 附件上传失败
function handleError() {
  ElMessage.error('附件上传失败，请重试')
  isUploadError.value = true
  // 旧代码 this.$store.state.hasLoading = false，删除
  if (!props.showFileList) {
    imageUrl.value = ''
  }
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
          if (!props.showFileList) {
            imageUrl.value = item.url
          }
        })
        imgFileList.value = data
        emit('fileLengthVaild', imgFileList.value.length)
      }
    }
  }
}

// 删除附件回调
function handleRemove(file: any) {
  if (file.bizId) {
    removeFileAry.value.push(file.id)
    imgFileList.value.map((item, index) => {
      if (item.bizId === file.bizId) {
        imgFileList.value.splice(index, 1)
        return false
      }
    })
  } else {
    addFileAry.value.map((item, index) => {
      if (item === file.name) {
        addFileAry.value.splice(index, 1)
        return false
      }
    })
  }
}

// 文件超出个数限制时的钩子
function handleExceed() {
  ElMessage('当前最多允许上传' + props.limit + '张图片')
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
  if (!props.showFileList) {
    const length = uploadEl.value.uploadFiles.length - 1
    uploadEl.value.uploadFiles = [uploadEl.value.uploadFiles[length]]
    imgFileList.value.map((item: any) => {
      removeFileAry.value.push(item.id)
    })
    if (imgFileList.value.length > 0) {
      deleteAttachment()
    }
  }
  uploadEl.value.submit()
  // 旧代码 this.$store.state.hasLoading = false，删除
}

defineExpose({ init, submitFile, handleBack })

// 旧 props.uploadRef 字符串 ref 已废弃（模板 :ref 改为函数式）；父组件 Avatar.vue 需按 ref 调用 init
</script>

<style lang="scss" scoped>
.avatar {
  width: 100%;
  height: 100%;
}
:deep(.el-form-item__content) {
  line-height: 0;
}
:deep(.el-upload-list--picture-card .el-upload-list__item) {
  margin: 0 8px 0 0;
}
:deep(.el-upload--picture-card) {
  width: 128px;
  height: 128px;
}
:deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 128px;
  height: 128px;
}
.limit {
  :deep(.el-upload--picture-card) {
    display: none;
  }
}
</style>
