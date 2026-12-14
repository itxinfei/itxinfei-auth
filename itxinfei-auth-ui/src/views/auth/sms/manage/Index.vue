<template>
  <div class="app-container">
    <div class="filter-container">
      <el-input
        v-model="queryParams.templateId"
        :placeholder="$t('table.smsTask.templateId')"
        class="filter-item search-item"
      />
      <el-input
        v-model="queryParams.topic"
        :placeholder="$t('table.smsTask.topic')"
        class="filter-item search-item"
      />
      <el-input
        v-model="queryParams.content"
        :placeholder="$t('table.smsTask.content')"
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
      <el-button class="filter-item" plain type="primary" @click="search">{{ $t('table.search') }}</el-button>
      <el-button class="filter-item" plain type="warning" @click="reset">{{ $t('table.reset') }}</el-button>
      <el-dropdown
        v-has-any-permission="['sms:manage:add','sms:manage:delete','sms:manage:export']"
        class="filter-item"
        trigger="click"
      >
        <el-button>
          {{ $t('table.more') }}
          <i class="el-icon-arrow-down el-icon--right" />
        </el-button>
        <template #dropdown>
            <el-dropdown-menu>
          <router-link :to="{path:'/sms/manage/edit',query: {type: 'add'}}">
            <el-dropdown-item v-has-permission="['sms:manage:add']">{{ $t('table.add') }}</el-dropdown-item>
          </router-link>
          <el-dropdown-item
            v-has-permission="['sms:manage:delete']"
            @click="batchDelete"
          >{{ $t("table.delete") }}</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['sms:manage:export']"
            @click="exportExcel"
          >{{ $t("table.export") }}</el-dropdown-item>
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
      @filter-change="filterChange"
      @selection-change="onSelectChange"
      @sort-change="sortChange"
    >
      <el-table-column align="center" type="selection" width="40px" />
      <el-table-column
        :label="$t('table.smsTask.templateId')"
        :show-overflow-tooltip="true"
        align="center"
        prop="templateId"
        width="100px"
      >
        <template #default="scope">
          <span>{{ scope.row.templateId }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.smsTask.receiver')"
        :show-overflow-tooltip="true"
        align="center"
        prop="receiver"
      >
        <template #default="scope">
          <span>{{ scope.row.receiver }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.smsTask.topic')"
        :show-overflow-tooltip="true"
        align="center"
        width="100px"
      >
        <template #default="scope">
          <span>{{ scope.row.topic }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.smsTask.content')"
        :show-overflow-tooltip="true"
        align="center"
      >
        <template #default="scope">
          <span>{{ scope.row.content }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :filter-multiple="false"
        :filters="statusFilters"
        :label="$t('table.smsTask.status')"
        :show-overflow-tooltip="true"
        class-name="status-col"
        column-key="status"
        width="100px"
      >
        <template #default="scope">
          <span v-if="scope.row.sendTime">
            <el-tooltip
              :content="'发送时间: '+ scope.row.sendTime"
              class="item"
              effect="dark"
              placement="top"
            >
              <el-tag :type="statusFilter(scope.row.status)">{{ scope.row.status.desc }}</el-tag>
            </el-tooltip>
          </span>
          <span v-else>
            <el-tag :type="statusFilter(scope.row.status)">{{ scope.row.status.desc }}</el-tag>
          </span>
        </template>
      </el-table-column>
      <el-table-column
        :filter-multiple="false"
        :filters="[{ text: $t('common.yes'), value: 'true' }, { text: $t('common.no'), value: 'false' }]"
        :label="$t('table.smsTask.draft')"
        align="center"
        column-key="draft"
        prop="draft"
        width="100px"
      >
        <template #default="scope">
          <span>
            <el-tag :type="scope.row.draft?'danger':'success'">{{ scope.row.draft ? '是' : '否' }}</el-tag>
          </span>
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
        <template #default="{row}">
          <i
            v-hasPermission="['sms:manage:view']"
            class="el-icon-view table-operation"
            style="color: #2db7f5;"
            @click="view(row)"
          />
          <i
            v-show="row.draft"
            v-hasPermission="['sms:manage:update']"
            class="el-icon-edit table-operation"
            style="color: #2db7f5;"
            @click="edit(row)"
          />
          <i
            v-hasPermission="['sms:manage:copy']"
            class="el-icon-copy-document table-operation"
            style="color: #909399;"
            @click="copy(row)"
          />
          <i
            v-hasPermission="['sms:manage:delete']"
            class="el-icon-delete table-operation"
            style="color: #f50;"
            @click="singleDelete(row)"
          />
          <el-link
            v-has-no-permission="['sms:manage:update','sms:manage:delete','sms:manage:copy','sms:manage:view']"
            class="no-perm"
          >{{ $t("tips.noPermission") }}</el-link>
        </template>
      </el-table-column>
    </el-table>
    <pagination
      v-show="tableData.total>0"
      v-model:limit="pagination.size"
      v-model:page="pagination.current"
      :total="Number(tableData.total)"
      @pagination="fetch"
    />
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：短信发送任务管理列表页（迁移自 Vue 2 Options API 到组合式 API）
 */
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination/index.vue'
import smsTaskApi from '@/api/SmsTask.js'
import { converEnum } from '@/utils/utils'
import { useCommonStore } from '@/store/modules/common'

interface SmsTaskRow {
  id: string | number
  templateId: string
  receiver: string
  topic: string
  content: string
  draft: boolean
  status: { code: string; desc: string }
  sendTime: string | null
  createTime: string
}

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const commonStore = useCommonStore()

const tableRef = ref<any>(null)
const tableKey = ref(0)
const queryParams = reactive<Record<string, any>>({})
const sort = reactive<Record<string, any>>({})
const selection = ref<SmsTaskRow[]>([])
const loading = ref(false)
const tableData = reactive<{ total: number; records: SmsTaskRow[] }>({ total: 0, records: [] })
const pagination = reactive({ size: 10, current: 1 })

const statusFilters = computed(() => converEnum(commonStore.enums.TaskStatus))

// 原 filters.statusFilter（模板管道 {{ x | statusFilter }}）迁移为函数调用
function statusFilter(status?: { code?: string }): 'danger' | 'success' | 'error' {
  const map: Record<string, 'danger' | 'success' | 'error'> = {
    WAITING: 'danger',
    SUCCESS: 'success',
    FAIL: 'error'
  }
  return map[status?.code || ''] || 'success'
}

// 原组件 watch $route 重新查询
watch(route, () => {
  fetch()
})

// created/mounted 等价
fetch()

function onSelectChange(selectionRows: SmsTaskRow[]) {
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

function exportExcel() {
  ElMessage({
    message: '待完善',
    type: 'warning'
  })
}

function clearSelections() {
  tableRef.value?.clearSelection()
}

function deleteTasks(ids: (string | number)[]) {
  smsTaskApi.delete({ ids: ids }).then((response: any) => {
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

function singleDelete(row: SmsTaskRow) {
  tableRef.value?.toggleRowSelection(row, true)
  batchDelete()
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
      deleteTasks(ids)
    })
    .catch(() => {
      clearSelections()
    })
}

function copy(row: SmsTaskRow) {
  router.push({
    path: '/sms/manage/edit',
    query: {
      id: row.id,
      type: 'copy'
    }
  })
}

function view(row: SmsTaskRow) {
  router.push({
    path: '/sms/manage/edit',
    query: {
      id: row.id,
      type: 'view'
    }
  })
}

function edit(row: SmsTaskRow) {
  router.push({
    path: '/sms/manage/edit',
    query: {
      id: row.id,
      type: 'edit'
    }
  })
}

function fetch(params: Record<string, any> = {}) {
  loading.value = true
  params.size = pagination.size
  params.current = pagination.current
  if (queryParams.timeRange) {
    params.startCreateTime = queryParams.timeRange[0]
    params.endCreateTime = queryParams.timeRange[1]
  }
  smsTaskApi.page(params).then((response: any) => {
    const res = response.data
    loading.value = false
    if (res.isError) {
      return
    }
    Object.assign(tableData, res.data)
  })
}

function sortChange(val: { prop: string; order: string | null }) {
  sort.field = val.prop
  sort.order = val.order
  search()
}

function filterChange(filters: Record<string, any[]>) {
  for (const key in filters) {
    queryParams[key] = filters[key][0]
  }
  search()
}
</script>
<style lang="scss" scoped>
</style>
