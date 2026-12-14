<template>
  <el-dialog
    :close-on-click-modal="false"
    :close-on-press-escape="true"
    :title="title"
    :type="type"
    v-model="isVisible"
    :width="width"
    top="50px"
  >
    <el-form ref="formRef" :model="user" :rules="rules" label-position="right" label-width="100px">
      <el-form-item :label="$t('table.user.account')" prop="account">
        <el-input v-model="user.account" :readonly="type === 'add' ? false : 'readonly'" />
      </el-form-item>
      <el-form-item :label="$t('table.user.name')" prop="name">
        <el-input v-model="user.name" />
      </el-form-item>
      <el-form-item v-show="type === 'add'" :label="$t('table.user.password')" prop="password">
        <el-tooltip
          :content="$t('tips.defaultPassword')"
          class="item"
          effect="dark"
          placement="top-start"
        >
          <el-input type="password" value="123456" />
        </el-tooltip>
      </el-form-item>
      <el-form-item :label="$t('table.user.avatar')" prop="avatar">
        <imgUpload
          ref="imgFileRef"
          :accept="accept"
          :accept-size="2*1024*1024"
          :auto-upload="true"
          :data="user.avatar"
          :file-list="imgFileList"
          :show-file-list="false"
          list-type="picture-card"
          @setId="setIdAndSubmit"
        >
          <el-icon><Plus /></el-icon>
        </imgUpload>
      </el-form-item>
      <el-form-item :label="$t('table.user.orgId')" prop="orgId">
        <!-- vue-treeselect 无 Vue 3 版，按迁移规则降级为扁平 el-select：v-model 仍绑 orgId，标签为层级路径 -->
        <el-select
          v-model="user.orgId"
          :placeholder="$t('common.clear')"
          clearable
          filterable
          style="width:100%"
        >
          <el-option
            v-for="item in orgOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item :label="$t('table.user.stationId')" prop="orgId">
        <el-select
          v-model="user.stationId"
          :loading="remoteStationLoading"
          :multiple="false"
          filterable
          placeholder="请输入关键词"
        >
          <el-option
            v-for="item in stationList"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item :label="$t('table.user.email')" prop="email">
        <el-input v-model="user.email" />
      </el-form-item>
      <el-form-item :label="$t('table.user.mobile')" prop="mobile">
        <el-input v-model="user.mobile" />
      </el-form-item>
      <el-form-item :label="$t('table.user.sex')" prop="sex">
        <el-select v-model="user.sex.code" placeholder style="width:100%">
          <el-option
            v-for="(item, key) in enums.Sex"
            :key="key"
            :label="item"
            :value="key"
          />
        </el-select>
      </el-form-item>
      <el-form-item :label="$t('table.user.status')" prop="status">
        <el-radio-group v-model="user.status">
          <el-radio :value="true">{{ $t('common.status.valid') }}</el-radio>
          <el-radio :value="false">{{ $t('common.status.invalid') }}</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item :label="$t('table.user.workDescribe')" prop="workDescribe">
        <el-input v-model="user.workDescribe" />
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
 * 描述：用户新增/编辑弹窗（迁移自 Vue 2 UserEdit；头像上传、组织树降级、账号查重）
 * 注：imgUpload 组件（src/components/itxinfei-auth/imgUpload.vue）仍为 Vue 2 存量，本批不改，import 保留
 */
import { ref, reactive, computed, watch, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { validMobile } from '@/utils/my-validate'
import imgUpload from '@/components/itxinfei-auth/imgUpload.vue'
import userApi from '@/api/User.js'
import stationApi from '@/api/Station.js'
import orgApi from '@/api/Org.js'
import request from '@/utils/request'
import { useCommonStore } from '@/store/modules/common'

const { t } = useI18n()
const commonStore = useCommonStore()

// require(动态路径) 迁 import.meta.glob，与 user/Index.vue、profile/Avatar.vue 同口径
const avatarModules = import.meta.glob('@/assets/avatar/*')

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

const accept = 'image/jpeg, image/gif, image/png'
const remoteStationLoading = ref(false)
const user = reactive<Record<string, any>>(initUser())
const screenWidth = ref(0)
const width = ref(initWidth())
const orgList = ref<any[]>([])
const stationList = ref<any[]>([])
const imgFileList = ref<any[]>([])
const imgFileData = reactive({
  bizId: '',
  bizType: 'USER_AVATAR'
})
// 图片文件总数
const imgFileTotal = ref(0)
// 上传成功数
const successNum = ref(0)

const formRef = ref<any>(null)
const imgFileRef = ref<any>(null)

const isVisible = computed<boolean>({
  get: () => props.dialogVisible,
  set: () => {
    close()
    reset()
  }
})

const enums = computed(() => commonStore.enums)

const title = computed(() => {
  return props.type === 'add'
    ? t('common.add')
    : t('common.edit')
})

// org 树降级为扁平选项：值为 orgId，标签为层级路径（与 vue-treeselect 的 v-model 口径一致）
function flattenOrgs(list: any[], parent = ''): any[] {
  const result: any[] = []
  list.forEach((node) => {
    const label = parent ? `${parent} / ${node.name}` : node.name
    result.push({ value: node.id, label })
    if (node.children && node.children.length) {
      result.push(...flattenOrgs(node.children, label))
    }
  })
  return result
}
const orgOptions = computed(() => flattenOrgs(orgList.value))

const rules = {
  username: [
    {
      required: true,
      message: t('rules.require'),
      trigger: 'blur'
    },
    {
      min: 4,
      max: 10,
      message: t('rules.range4to10'),
      trigger: 'blur'
    },
    {
      validator: (_rule: any, value: string, callback: (e?: Error | string) => void) => {
        if (!user.userId) {
          request.get(`system/user/check/${value}`).then((response: any) => {
            const res = response.data
            if (!res.data) {
              callback(t('rules.usernameExist'))
            } else {
              callback()
            }
          })
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  email: {
    type: 'email',
    message: t('rules.email'),
    trigger: 'blur'
  },
  mobile: {
    validator: (_rule: any, value: string, callback: (e?: Error | string) => void) => {
      if (value !== '' && !validMobile(value)) {
        callback(t('rules.mobile'))
      } else {
        callback()
      }
    },
    trigger: 'blur'
  },
  roleId: {
    required: true,
    message: t('rules.require'),
    trigger: 'change'
  },
  sex: {
    required: true,
    message: t('rules.require'),
    trigger: 'change'
  },
  status: {
    required: true,
    message: t('rules.require'),
    trigger: 'blur'
  }
}

function initUser() {
  return {
    id: '',
    account: '',
    name: '',
    orgId: null,
    stationId: null,
    email: '',
    mobile: '',
    sex: {
      code: 'N'
    },
    status: true,
    avatar: '',
    workDescribe: '',
    password: '123456'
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

// watch 的字符串简写 'user.orgId' 迁为 getter 形式
watch(
  () => user.orgId,
  (node) => {
    loadStation(node)
  }
)

function loadStation(orgId: any) {
  if (orgId) {
    stationApi.page({ orgId: orgId, status: true }).then((response: any) => {
      const res = response.data
      stationList.value = res.data.records
    })
  } else {
    stationList.value = []
  }
}

function setIdAndSubmit(bizId: string, url: string) {
  successNum.value += 1
  imgFileData.bizId = bizId
  user.avatar = url
  user.id = bizId

  if (successNum.value === imgFileTotal.value) {
    // vuex global hasLoading 已随迁移移除，保留计数口径仅作占位
    successNum.value = 0
    imgFileTotal.value = 0
  }
}

function setUser(val: any, orgs: any[]) {
  if (val) {
    Object.assign(user, { ...val })
  }
  orgList.value = orgs
  imgFileData.bizId = user['id']
  nextTick(() => {
    imgFileRef.value?.init({
      bizId: user['id'],
      bizType: imgFileData.bizType,
      imageUrl: myAvatar(user['avatar']),
      isSingle: true,
      isDetail: false
    })
  })
}

function myAvatar(avatar: string) {
  if (!avatar) {
    const file = Object.keys(avatarModules).find((f) => f.endsWith('/default.jpg'))
    return file ? (avatarModules[file] as any) : ''
  }
  if (avatar.startsWith('http://') || avatar.startsWith('https://')) {
    return avatar
  }
  const file = Object.keys(avatarModules).find((f) => f.endsWith(`/${avatar}`))
  return file ? (avatarModules[file] as any) : ''
}

function close() {
  emit('close')
}

function reset() {
  // 先清除校验，再清除表单，不然有奇怪的bug
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.keys(user).forEach((k) => delete user[k])
  Object.assign(user, initUser())
  imgFileData.bizId = ''
  imgFileRef.value?.init({
    bizId: '',
    bizType: '',
    imageUrl: '',
    isSingle: true,
    isDetail: false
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
  if (props.type === 'add') {
    save()
  } else {
    update()
  }
}

function save() {
  userApi.save(user).then((response: any) => {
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
  userApi.update(user).then((response: any) => {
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

function onResize() {
  width.value = initWidth()
}

onMounted(() => {
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
})

defineExpose({ setIdAndSubmit, setUser })
</script>
<style lang="scss" scoped>
</style>
