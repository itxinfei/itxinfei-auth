<template>
  <el-dialog
    :close-on-click-modal="false"
    :title="title"
    v-model="isVisible"
    :width="width"
    top="50px"
  >
    <el-form ref="formRef" :model="userRole" :rules="rules" label-position="right" label-width="100px">
      <el-form-item label="用户" prop="userIdList">
        <el-transfer
          v-model="userRole.userIdList"
          :data="userList"
          :filter-method="filterMethod"
          :props="{
            key: 'id',
            label: 'name'
          }"
          :render-content="renderFunc"
          :right-default-checked="userRole.userIdList"
          :titles="['全部用户', '已选用户']"
          filter-placeholder="用户名"
          filterable
          style="text-align: left; display: inline-block"
        />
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
 * 描述：角色成员分配弹窗（迁移自 Vue 2 UserRoleEdit；穿梭框渲染函数迁为 h()）
 */
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { h } from 'vue'
import { ElMessage } from 'element-plus'
import { useI18n } from 'vue-i18n'
import roleApi from '@/api/Role.js'
import userApi from '@/api/User.js'

const { t } = useI18n()

const props = withDefaults(defineProps<{
  dialogVisible?: boolean
}>(), {
  dialogVisible: false
})

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'success'): void
}>()

const userRole = reactive<Record<string, any>>(initUserRole())
const screenWidth = ref(0)
const width = ref(initWidth())
const userList = ref<any[]>([])
const userIdList = ref<any[]>([])
const disabled = ref(false)
const rules: Record<string, any> = {}

const formRef = ref<any>(null)

const isVisible = computed<boolean>({
  get: () => props.dialogVisible,
  set: () => {
    close()
    reset()
  }
})

const title = computed(() => '分配角色成员')

function initUserRole() {
  return {
    roleId: '',
    userIdList: []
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

// renderContent 的渲染函数：EP 2.x 移除了 renderContent 支持的 JSX，保留 h() 写法
function renderFunc(_h: typeof h, option: any) {
  return h(
    'span',
    {
      attrs: {
        title: option.account + ' - ' + option.name
      }
    },
    [option.account, ' - ', option.name]
  )
}

function onResize() {
  width.value = initWidth()
}

function initUserList() {
  userApi
    .page({ current: 1, size: 100000, status: true })
    .then((response: any) => {
      const res = response.data
      userList.value = res.data.records
    })
    .catch(() => {
      ElMessage({
        message: t('tips.getDataFail'),
        type: 'error'
      })
    })
}

function setUserRole(val: any) {
  userRole.roleId = val.id
  roleApi.findUserIdByRoleId(val.id).then((response: any) => {
    const res = response.data
    userRole.userIdList = res.data
  })
}

function close() {
  emit('close')
}

function reset() {
  // 先清除校验，再清除表单，不然有奇怪的bug
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.assign(userRole, initUserRole())
  disabled.value = false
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
  roleApi.saveUserRole(userRole).then((response: any) => {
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

function filterMethod(query: string, item: any) {
  return item.name.indexOf(query) > -1 || item.account.indexOf(query) > -1
}

onMounted(() => {
  initUserList()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
})

defineExpose({ setUserRole })
</script>

<style lang="scss" scoped>
</style>
