<template>
  <div class="app-container">
    <div class="filter-container">
      <el-button class="filter-item" :icon="Download" type="primary" plain @click="templateDownload">
        {{ $t('table.templateDownload') }}
      </el-button>
      <el-upload
        class="upload"
        action="system/eximport/import"
        :headers="headers"
        list-type="picture"
        :show-file-list="false"
        :before-upload="beforeUpload"
        :on-success="uploadSuccess"
        :on-error="uploadError"
        :on-progress="uploadProgress"
      >
        <el-button class="filter-item" :icon="UploadFilled" type="success" plain>
          {{ $t('table.import') }}
        </el-button>
      </el-upload>
      <el-button class="filter-item" :icon="Download" type="info" plain @click="exportExcel">
        {{ $t('table.export') }}
      </el-button>
    </div>
    <el-table
      ref="tableRef"
      :key="tableKey"
      v-loading="loading"
      :data="list"
      border
      fit
      style="width: 100%;"
    >
      <el-table-column :label="$t('table.eximport.field1')" prop="field1" :show-overflow-tooltip="true" align="center">
        <template #default="scope">
          <span>{{ scope.row.field1 }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('table.eximport.field2')" prop="field2" :show-overflow-tooltip="true" align="center">
        <template #default="scope">
          <span>{{ scope.row.field2 }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('table.eximport.field3')" prop="field3" :show-overflow-tooltip="true" align="center">
        <template #default="scope">
          <span>{{ scope.row.field3 }}</span>
        </template>
      </el-table-column>
      <el-table-column :label="$t('table.eximport.createTime')" prop="createTime" :show-overflow-tooltip="true" align="center">
        <template #default="scope">
          <span>{{ scope.row.createTime }}</span>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" v-model:page="pagination.num" v-model:limit="pagination.size" :total="total" @pagination="fetch" />
    <result
      :dialog-visible="dialogVisible"
      :data="data"
      :error="error"
      :time="time"
      @close="closeDialog"
    />
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：Excel 导入导出页（迁移自 Vue 2 ExImport；按钮图标迁 EP，NProgress 进度保留）
 */
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, UploadFilled } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import request from '@/utils/request'
import { getToken } from '@/utils/auth'
import { getFileType } from '@/utils/index'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import Pagination from '@/components/Pagination/index.vue'
import Result from './Result.vue'

const { t } = useI18n()

const dialogVisible = ref(false)
const tableKey = ref(0)
const loading = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const pagination = reactive({
  size: 10,
  num: 1
})
const headers = {
  Authorization: `bearer ${getToken()}`
}
const data = ref<any[]>([])
const error = ref<any[]>([])
const time = ref('0 ms')

const tableRef = ref<any>(null)

onMounted(() => {
  fetch()
})

function closeDialog() {
  dialogVisible.value = false
}

function templateDownload() {
  request.download('system/eximport/template', {}, 'excel_import_template.xlsx')
}

function exportExcel() {
  request.download('system/eximport/excel', {
    pageSize: pagination.size,
    pageNum: pagination.num
  }, `export_${new Date().getTime()}.xlsx`)
}

function beforeUpload(file: any) {
  const type = getFileType(file.name)
  if (type !== 'xlsx') {
    ElMessage({
      message: t('tips.onlySupportXlsx'),
      type: 'error'
    })
    return false
  } else {
    return true
  }
}

function uploadError() {
  ElMessage({
    message: t('tips.uploadFailed'),
    type: 'error'
  })
  NProgress.done()
}

function uploadSuccess(response: any) {
  const res = response.data
  data.value = res.data
  error.value = res.error
  time.value = res.time
  NProgress.done()
  fetch()
  dialogVisible.value = true
}

function uploadProgress() {
  NProgress.start()
}

function fetch(params: Record<string, any> = {}) {
  loading.value = true
  params.pageSize = pagination.size
  params.pageNum = pagination.num
  request.get('system/eximport', { ...params }).then((r) => {
    const res = r.data.data
    total.value = res.total
    list.value = res.rows
    loading.value = false
  })
}
</script>

<style lang="scss" scoped>
  .upload {
    display: inline-block;
  }
</style>
