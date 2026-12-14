<template>
  <div class="app-container">
    <div class="filter-container">
      <el-input
        v-model="queryParams.title"
        :placeholder="$t('table.msgs.title')"
        class="filter-item search-item"
      />
      <el-input
        v-model="queryParams.content"
        :placeholder="$t('table.msgs.content')"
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
        v-has-any-permission="['msgs:add', 'msgs:delete', 'msgs:export']"
        class="filter-item"
        trigger="click"
      >
        <el-button>
          {{ $t("table.more") }}
          <i class="el-icon-arrow-down el-icon--right" />
        </el-button>
        <template #dropdown>
            <el-dropdown-menu>
          <router-link :to="{ path: '/msgs/sendMsgs', query: { type: 'add' } }">
            <el-dropdown-item v-has-permission="['msgs:add']">{{ $t("table.add") }}</el-dropdown-item>
          </router-link>
          <el-dropdown-item
            v-has-permission="['msgs:delete']"
            @click="batchDelete"
          >{{ $t("table.delete") }}</el-dropdown-item>
          <el-dropdown-item v-has-permission="['msgs:mark']" @click="batchMark">标记已读</el-dropdown-item>
          <el-dropdown-item
            v-has-permission="['msgs:export']"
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
        :label="$t('table.msgs.title')"
        :show-overflow-tooltip="true"
        align="center"
        prop="templateId"
      >
        <template #default="scope">
          <span>{{ scope.row.title }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.msgs.content')"
        :show-overflow-tooltip="true"
        align="center"
        prop="receiver"
      >
        <template #default="scope">
          <span>{{ scope.row.content }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="$t('table.msgs.author')"
        :show-overflow-tooltip="true"
        align="center"
        width="100px"
      >
        <template #default="scope">
          <span>{{ scope.row.author }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :filter-multiple="false"
        :filters="bizTypeFilters"
        :label="$t('table.msgs.bizType')"
        :show-overflow-tooltip="true"
        align="center"
        column-key="bizType"
        width="100px"
      >
        <template #default="scope">
          <span>{{ scope.row.bizType ? scope.row.bizType.desc : "" }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :filter-multiple="false"
        :filters="msgsCenterTypeFilters"
        :label="$t('table.msgs.msgsCenterType')"
        :show-overflow-tooltip="true"
        class-name="status-col"
        column-key="msgsCenterType"
        width="100px"
      >
        <template #default="scope">
          <span>{{ scope.row.msgsCenterType ? scope.row.msgsCenterType.desc: scope.row.msgsCenterType }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :filter-multiple="false"
        :filters="[
          { text: '已读', value: 'true' },
          { text: '未读', value: 'false' }
        ]"
        :label="$t('table.msgs.isRead')"
        align="center"
        column-key="isRead"
        prop="isRead"
        width="100px"
      >
        <template #default="scope">
          <span>
            <el-tag :type="scope.row.isRead ? 'success' : 'danger'">{{ scope.row.isRead ? "已读" : "未读" }}</el-tag>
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
        <template #default="{ row }">
          <i
            v-hasPermission="['msgs:view']"
            class="el-icon-view table-operation"
            style="color: #2db7f5;"
            @click="view(row)"
          />
          <i
            v-hasPermission="['msgs:delete']"
            class="el-icon-delete table-operation"
            style="color: #f50;"
            @click="singleDelete(row)"
          />
          <el-link
            v-has-no-permission="['msgs:view', 'msgs:delete']"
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
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：我的消息列表页（迁移自 Vue 2 Options API 到组合式 API）
 */
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination/index.vue'
import msgsApi from '@/api/Msgs.js'
import { converEnum } from '@/utils/utils'
import { useCommonStore } from '@/store/modules/common'

interface MsgsCenterInfoRow {
  id: string | number
  title: string
  content: string
  author: string
  bizType: { desc: string } | null
  msgsCenterType: { desc: string } | null
  isRead: boolean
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
const selection = ref<MsgsCenterInfoRow[]>([])
const loading = ref(false)
const tableData = reactive<{ total: number; records: MsgsCenterInfoRow[] }>({ total: 0, records: [] })
const pagination = reactive({ size: 10, current: 1 })

const msgsCenterTypeFilters = computed(() => converEnum(commonStore.enums.MsgsCenterType))
const bizTypeFilters = computed(() => converEnum(commonStore.enums.MsgsBizType))

// 原组件 watch $route 重新查询
watch(route, () => {
  fetch()
})

// created/mounted 等价：setup 顶层执行
fetch()

function onSelectChange(selectionRows: MsgsCenterInfoRow[]) {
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

function singleDelete(row: MsgsCenterInfoRow) {
  tableRef.value?.toggleRowSelection(row, true)
  batchDelete()
}

function clearSelections() {
  tableRef.value?.clearSelection()
}

function deleteMsgs(ids: (string | number)[]) {
  msgsApi.delete({ ids: ids }).then((response: any) => {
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
      deleteMsgs(ids)
    })
    .catch(() => {
      clearSelections()
    })
}

function mark(ids: (string | number)[], callback?: (ids: (string | number)[]) => void) {
  msgsApi.mark({ msgCenterIds: ids }).then((response: any) => {
    const res = response.data
    if (typeof callback === 'function') {
      callback(ids)
    }
  })
}

function batchMark() {
  if (!selection.value.length) {
    ElMessage({
      message: t('tips.noDataSelected'),
      type: 'warning'
    })
    return
  }
  ElMessageBox.confirm('确认全部标记为已读吗？', t('common.tips'), {
    confirmButtonText: t('common.confirm'),
    cancelButtonText: t('common.cancel'),
    type: 'warning'
  })
    .then(() => {
      const ids: (string | number)[] = []
      selection.value.forEach(u => {
        ids.push(u.id)
      })
      mark(ids)
    })
    .catch(() => {
      clearSelections()
    })
}

function view(row: MsgsCenterInfoRow) {
  if (row.isRead) {
    router.push({
      path: '/msgs/sendMsgs',
      query: {
        id: row.id,
        type: 'view'
      }
    })
  } else {
    mark([row.id], ids => {
      router.push({
        path: '/msgs/sendMsgs',
        query: {
          id: row.id,
          type: 'view'
        }
      })
    })
  }
}

function fetch(params: Record<string, any> = {}) {
  loading.value = true
  params.size = pagination.size
  params.current = pagination.current
  if (queryParams.timeRange) {
    params.startCreateTime = queryParams.timeRange[0]
    params.endCreateTime = queryParams.timeRange[1]
  }
  msgsApi.page(params).then((response: any) => {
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
<style lang="scss" scoped></style>
