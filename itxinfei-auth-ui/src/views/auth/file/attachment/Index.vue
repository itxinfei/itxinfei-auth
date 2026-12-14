<template>
  <div class="app-container">
    <div class="filter-container">
      <el-input
        v-model="queryParams.submittedFileName"
        :placeholder="$t('table.attachment.submittedFileName')"
        class="filter-item search-item"
      />
      <el-date-picker
        v-model="queryParams.timeRange"
        :range-separator="null"
        class="filter-item search-item date-range-item"
        end-placeholder="结束日期"
        format="yyyy-MM-dd HH:mm:ss"
        start-placeholder="开始日期"
        type="daterange"
        value-format="yyyy-MM-dd HH:mm:ss"
      />
      <el-button class="filter-item" plain type="primary" @click="search">{{ $t("table.search") }}</el-button>
      <el-button class="filter-item" plain type="warning" @click="reset">{{ $t("table.reset") }}</el-button>
      <el-dropdown
        v-has-any-permission="['file:add', 'file:delete', 'file:download']"
        class="filter-item"
        trigger="click"
      >
        <el-button>
          {{ $t("table.more") }}
          <i class="el-icon-arrow-down el-icon--right" />
        </el-button>
        <template #dropdown>
            <el-dropdown-menu>
          <el-dropdown-item
            v-has-permission="['file:add']"
            @click="upload"
          >{{ $t("table.upload") }}</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['file:delete']"
            @click="batchDelete"
          >{{ $t("table.delete") }}</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['file:download']"
            @click="batchDownload"
          >{{ $t("table.download") }}</el-dropdown-item>
        </el-dropdown-menu>
          </template>
      </el-dropdown>
    </div>

    <el-table
      :key="tableKey"
      ref="tableRef"
      v-loading="loading"
      :data="tableData.records"
      border
      fit
      style="width: 100%;"
      @selection-change="onSelectChange"
      @sort-change="sortChange"
    >
      <el-table-column align="center" type="selection" width="40px" />
      <el-table-column
        :label="$t('table.attachment.submittedFileName')"
        :show-overflow-tooltip="true"
        align="left"
        prop="submittedFileName"
      >
        <template #default="scope">
          <div @click="onView(scope.row)">
            <i :class="scope.row.icon" class="button-list" />
            <span>{{ scope.row.submittedFileName }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.attachment.dataType')"
        :show-overflow-tooltip="true"
        align="center"
        prop="dataType"
        width="100px"
      >
        <template #default="scope">
          <span>{{ scope.row.dataType.desc }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.attachment.bizType')"
        :show-overflow-tooltip="true"
        align="center"
        width="120px"
      >
        <template #default="scope">
          <span>{{ scope.row.bizType }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.attachment.bizId')"
        :show-overflow-tooltip="true"
        align="center"
        width="180px"
      >
        <template #default="scope">
          <span>{{ scope.row.bizId }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.attachment.size')"
        align="center"
        :show-overflow-tooltip="true"
        width="120px"
      >
        <template #default="scope">
          <span>{{ formatSize(scope.row) }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.createTime')"
        align="center"
        prop="createTime"
        sortable="custom"
        width="170px"
      >
        <template #default="scope">
          <span>{{ scope.row.createTime }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.operation')"
        align="center"
        class-name="small-padding fixed-width"
        width="100px"
      >
        <template #default="{ row }">
          <i
            v-hasPermission="['file:download']"
            class="el-icon-download table-operation"
            style="color: #f50;"
            @click="singleDownload(row)"
          />
          <i
            v-hasPermission="['file:delete']"
            class="el-icon-delete table-operation"
            style="color: #f50;"
            @click="singleDelete(row)"
          />
          <el-link
            v-has-no-permission="['file:update', 'file:delete']"
            class="no-perm"
          >{{ $t("tips.noPermission") }}</el-link>
        </template>
      </el-table-column>
    </el-table>
    <pagination
      v-show="tableData.total > 0"
      v-model:limit="pagination.size"
      v-model:page="pagination.current"
      :total="Number(tableData.total)"
      @pagination="fetch"
    />
    <attachment-edit
      ref="editRef"
      :dialog-visible="dialog.isVisible"
      :type="dialog.type"
      @close="editClose"
      @success="editSuccess"
    />
    <el-dialog v-model="dialogVisible">
      <img
        v-if="dialogImageUrl"
        :key="dialogImageUrl"
        :src="dialogImageUrl"
        alt="图片飞到火星了"
        height="500px"
        width="100%"
        @error="errorImage"
      />
      <span v-else>图片飞到火星了~</span>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：附件（文件）管理列表（迁移自 Vue 2 Options API；require 改 import.meta.glob，dialog 可见性改 v-model）
 */
import { reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination/index.vue'
import AttachmentEdit from './Edit.vue'
import attachmentApi from '@/api/Attachment.js'
import { renderSize } from '@/utils/utils'
import { onlinePreview } from '@/settings'

interface AttachmentRow {
  id: string | number
  submittedFileName: string
  icon?: string
  dataType?: { desc?: string }
  bizType?: string
  bizId?: string
  size?: number
  createTime?: string
  url?: string
  [key: string]: any
}

const { t } = useI18n()

const editRef = ref<any>(null)
const tableRef = ref<any>(null)
const tableKey = ref(0)
const queryParams = reactive<Record<string, any>>({})
const sort = reactive<Record<string, any>>({})
const selection = ref<AttachmentRow[]>([])
// 以下已修改
const loading = ref(false)
const tableData = reactive<{ records: AttachmentRow[]; total: number }>({ records: [], total: 0 })
const pagination = reactive({ size: 10, current: 1 })
const dialog = reactive({ isVisible: false, type: 'add' })
const dialogVisible = ref(false)
const dialogImageUrl = ref('')

// 原 require('@/assets/404_images/404_image.jpeg') → import.meta.glob（Vite 无 require）
const imageModules = import.meta.glob('@/assets/404_images/*')

// created/mounted 等价：setup 顶层执行
fetch()

function errorImage() {
  const img = event.target as HTMLImageElement
  img.src = resolveImage('404_image.jpeg')
  img.onerror = null //防止闪图
}

function resolveImage(name: string) {
  const file = Object.keys(imageModules).find((f) => f.endsWith(`/${name}`))
  return file ? (imageModules[file] as any) : ''
}

function formatSize(row: AttachmentRow) {
  return renderSize(row.size)
}

function filterStatus(value: any, row: AttachmentRow) {
  return row.status === value
}

function editClose() {
  dialog.isVisible = false
}

function editSuccess() {
  search()
}

function onSelectChange(selectionRows: AttachmentRow[]) {
  selection.value = selectionRows
}

function search() {
  fetch({
    ...queryParams,
    ...sort
  })
}

function reset() {
  Object.keys(queryParams).forEach(key => delete queryParams[key])
  Object.keys(sort).forEach(key => delete sort[key])
  tableRef.value?.clearSort()
  tableRef.value?.clearFilter()
  search()
}

function singleDownload(row: AttachmentRow) {
  tableRef.value?.toggleRowSelection(row, true)
  batchDownload()
}

function singleDelete(row: AttachmentRow) {
  tableRef.value?.toggleRowSelection(row, true)
  batchDelete()
}

function batchDownload() {
  if (!selection.value.length) {
    ElMessage({
      message: t('tips.noDataSelected'),
      type: 'warning'
    })
    return
  }
  ElMessageBox.confirm('确认下载吗？', t('common.tips'), {
    confirmButtonText: t('common.confirm'),
    cancelButtonText: t('common.cancel'),
    type: 'warning'
  })
    .then(() => {
      const ids: (string | number)[] = []
      selection.value.forEach(u => {
        ids.push(u.id)
      })
      download(ids)
    })
    .catch(() => {
      clearSelections()
    })
}

function batchDelete() {
  if (!selection.value.length) {
    ElMessage({
      message: t('tips.noDataSelected'),
      type: 'warning'
    })
    return
  }
  ElMessageBox.confirm(t('tips.confirmDelete'), t('common.tips'), {
    confirmButtonText: t('common.confirm'),
    cancelButtonText: t('common.cancel'),
    type: 'warning'
  })
    .then(() => {
      const ids: (string | number)[] = []
      selection.value.forEach(u => {
        ids.push(u.id)
      })
      deleteFiles(ids)
    })
    .catch(() => {
      clearSelections()
    })
}

function clearSelections() {
  tableRef.value?.clearSelection()
}

function download(ids: (string | number)[]) {
  attachmentApi.download({ ids: ids }).then((response: any) => {
    const res = response.data
    const type = res.type
    if (type.includes('application/json')) {
      let reader = new FileReader()
      reader.onload = e => {
        if (e.target.readyState === 2) {
          let data = JSON.parse(e.target.result as string)
          ElMessage({
            message: data.msg,
            type: 'warning'
          })
        }
      }
      reader.readAsText(res)
    } else {
      let disposition = response.headers['content-disposition']
      let fileName = '下载文件.zip'
      if (disposition) {
        let respcds = disposition.split(';')
        for (let i = 0; i < respcds.length; i++) {
          let header = respcds[i]
          if (header !== null && header !== '') {
            let headerValue = header.split('=')
            if (headerValue !== null && headerValue.length > 0) {
              if (headerValue[0].toLowerCase() === 'filename') {
                fileName = decodeURI(headerValue[1])
                break
              }
            }
          }
        }
      }
      let blob = new Blob([res])
      let link = document.createElement('a')
      link.href = window.URL.createObjectURL(blob)
      link.download = fileName
      link.click()
      window.URL.revokeObjectURL(link.href)
    }

    clearSelections()
  })
}

function deleteFiles(ids: (string | number)[]) {
  attachmentApi.delete({ ids: ids }).then((response: any) => {
    const res = response.data
    if (res.isSuccess) {
      ElMessage({
        message: t('tips.deleteSuccess'),
        type: 'success'
      })
    }
    search()
  })
}

function onView(row: AttachmentRow) {
  if (row.url) {
    window.open(onlinePreview + encodeURIComponent(row.url))
  }
}

function upload() {
  dialog.type = 'upload'
  dialog.isVisible = true
  editRef.value?.setAttachment(false)
}

function edit(row: AttachmentRow) {
  editRef.value?.setAttachment(row)
  dialog.type = 'edit'
  dialog.isVisible = true
}

function fetch(params: Record<string, any> = {}) {
  loading.value = true
  params.size = pagination.size
  params.current = pagination.current
  if (queryParams.timeRange) {
    params.startCreateTime = queryParams.timeRange[0]
    params.endCreateTime = queryParams.timeRange[1]
  }
  attachmentApi
    .page(params)
    .then((response: any) => {
      const res = response.data
      loading.value = false
      if (res.isSuccess) {
        tableData.total = res.data.total
        tableData.records = res.data.records
      }
    })
    .catch(() => {
      loading.value = false
    })
}

function sortChange(val: { prop: string; order: string | null }) {
  sort.field = val.prop
  sort.order = val.order
  search()
}
</script>
<style lang="scss" scoped>
.file-breadcrumb {
  margin: 10px 0px 20px;
}
.page {
  text-align: center;
  margin-top: 5px;
}
.button-list {
  margin-right: 10px;
  font-size: 20px !important;
  color: #22a2ed;
  vertical-align: middle;
}
.title {
  color: #777;
  font-size: 2em;
  border-bottom: 1px solid #e5e5e5;
}
</style>
