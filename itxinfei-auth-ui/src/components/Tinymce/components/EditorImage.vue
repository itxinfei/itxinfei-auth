<template>
  <div class="upload-container">
    <el-button
      :style="{ background: color, borderColor: color }"
      icon="upload"
      size="small"
      type="primary"
      @click="dialogVisible = true"
    >
      upload
    </el-button>
    <el-dialog v-model="dialogVisible">
      <el-upload
        :multiple="true"
        :file-list="fileList"
        :show-file-list="true"
        :on-remove="handleRemove"
        :on-success="handleSuccess"
        :before-upload="beforeUpload"
        class="editor-slide-upload"
        action="https://httpbin.org/post"
        list-type="picture-card"
      >
        <el-button size="small" type="primary">Click upload</el-button>
      </el-upload>
      <el-button @click="dialogVisible = false">Cancel</el-button>
      <el-button type="primary" @click="handleSubmit">Confirm</el-button>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：Tinymce 图片上传按钮（迁移自 Vue 2 EditorImage；:visible.sync → v-model，$message → ElMessage）
 */
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const props = withDefaults(
  defineProps<{ color?: string }>(),
  { color: '#1890ff' }
)
const emit = defineEmits<{ (e: 'successCBK', arr: any[]): void }>()

const dialogVisible = ref(false)
const listObj = ref<Record<string, any>>({})
const fileList = ref<any[]>([])

function checkAllSuccess() {
  return Object.values(listObj.value).every((item) => item.hasSuccess)
}

function handleSubmit() {
  const arr = Object.values(listObj.value)
  if (!checkAllSuccess()) {
    ElMessage(
      'Please wait for all images to be uploaded successfully. If there is a network problem, please refresh the page and upload again!'
    )
    return
  }
  emit('successCBK', arr)
  listObj.value = {}
  fileList.value = []
  dialogVisible.value = false
}

function handleSuccess(response: any, file: any) {
  const uid = file.uid
  const objKeyArr = Object.keys(listObj.value)
  for (let i = 0, len = objKeyArr.length; i < len; i++) {
    if (listObj.value[objKeyArr[i]].uid === uid) {
      listObj.value[objKeyArr[i]].url = response.files.file
      listObj.value[objKeyArr[i]].hasSuccess = true
      return
    }
  }
}

function handleRemove(file: any) {
  const uid = file.uid
  const objKeyArr = Object.keys(listObj.value)
  for (let i = 0, len = objKeyArr.length; i < len; i++) {
    if (listObj.value[objKeyArr[i]].uid === uid) {
      delete listObj.value[objKeyArr[i]]
      return
    }
  }
}

function beforeUpload(file: any) {
  const _URL = window.URL || (window as any).webkitURL
  const fileName = file.uid
  listObj.value[fileName] = {}
  return new Promise((resolve) => {
    const img = new Image()
    img.src = _URL.createObjectURL(file)
    img.onload = () => {
      listObj.value[fileName] = {
        hasSuccess: false,
        uid: file.uid,
        width: img.width,
        height: img.height
      }
    }
    resolve(true)
  })
}
</script>

<style lang="scss" scoped>
.editor-slide-upload {
  margin-bottom: var(--space-5);
  :deep(.el-upload--picture-card) {
    width: 100%;
  }
}
</style>
