<template>
  <div class="app-container">
    <el-form
      ref="formRef"
      :model="msgsCenterInfo"
      :rules="rules"
      label-position="right"
      label-width="100px"
      status-icon
    >
      <el-row>
        <el-col :span="8">
          <el-form-item :label="$t('table.msgs.title')" prop="msgsCenterInfoDTO.title">
            <el-input
              v-model="msgsCenterInfo.msgsCenterInfoDTO.title"
              :disabled="type==='view'"
              :maxlength="255"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item :label="$t('table.msgs.bizType')" prop="msgsCenterInfoDTO.bizType">
            <el-select
              v-model="msgsCenterInfo.msgsCenterInfoDTO.bizType.code"
              :disabled="type==='view'"
              clearable
              placeholder
              style="width:100%"
              value
            >
              <el-option
                v-for="(item, key, index) in enums.MsgsBizType"
                :key="index"
                :label="item"
                :value="key"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item :label="$t('table.msgs.bizId')" prop="msgsCenterInfoDTO.bizId">
            <el-input
              v-model="msgsCenterInfo.msgsCenterInfoDTO.bizId"
              :disabled="type==='view'"
              :maxlength="255"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="8">
          <el-form-item
            :label="$t('table.msgs.msgsCenterType')"
            prop="msgsCenterInfoDTO.msgsCenterType"
          >
            <el-select
              v-model="msgsCenterInfo.msgsCenterInfoDTO.msgsCenterType.code"
              :disabled="type==='view'"
              placeholder
              style="width:100%"
              value
              @change="msgsCenterTypeChange"
            >
              <el-option
                v-for="(item, key, index) in enums.MsgsCenterType"
                :key="index"
                :label="item"
                :value="key"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item v-show="type!=='view'" label="接收类型" prop="msgsCenterInfoDTO.receiveType">
            <el-radio-group
              v-model="msgsCenterInfo.receiveType"
              :disabled="type==='view' || disabledReceiveType"
            >
              <el-radio-button value="user">用户</el-radio-button>
              <el-radio-button value="role">角色</el-radio-button>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item
            v-if="msgsCenterInfo.receiveType==='user'"
            v-show="type!=='view'"
            label="接收用户"
            prop="userIdList"
          >
            <el-select
              v-model="msgsCenterInfo.userIdList"
              :disabled="type==='view' || disabledReceiveType"
              collapse-tags
              multiple
              placeholder
              style="width:100%"
              value
              @change="userSelect"
            >
              <el-option
                v-for="item in allUserList"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item v-else v-show="type!=='view'" label="接收角色" prop="roleCodeList">
            <el-select
              v-model="msgsCenterInfo.roleCodeList"
              :disabled="type==='view' || disabledReceiveType"
              collapse-tags
              multiple
              placeholder
              style="width:100%"
              value
              @change="roleSelect"
            >
              <el-option
                v-for="item in allRoleList"
                :key="item.code"
                :label="item.name"
                :value="item.code"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row>
        <el-col :span="8">
          <el-form-item :label="$t('table.msgs.author')" prop="msgsCenterInfoDTO.author">
            <el-input
              v-model="msgsCenterInfo.msgsCenterInfoDTO.author"
              :disabled="type==='view'"
              :maxlength="255"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item :label="$t('table.msgs.handlerUrl')" prop="msgsCenterInfoDTO.handlerUrl">
            <el-input
              v-model="msgsCenterInfo.msgsCenterInfoDTO.handlerUrl"
              :disabled="type==='view'"
              :maxlength="255"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item
            :label="$t('table.msgs.isSingleHandle')"
            prop="msgsCenterInfoDTO.isSingleHandle"
          >
            <el-radio-group
              v-model="msgsCenterInfo.msgsCenterInfoDTO.isSingleHandle"
              :disabled="type==='view'"
            >
              <el-radio-button :value="true">{{ $t('common.yes') }}</el-radio-button>
              <el-radio-button :value="false">{{ $t('common.no') }}</el-radio-button>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>
      <!-- Tinymce 组件为 Vue 2 选项式实现：内部取 $store.getters.language（Pinia 迁移后 getters 不存在）
           且 emit('input') 与 Vue 3 的 v-model（update:modelValue）不通，项目也未安装 tinymce npm 包。
           按迁移口径：富文本区域降级为 textarea，仍绑同一变量 msgsCenterInfo.msgsCenterInfoDTO.content，
           提交字段与原实现一致。Tinymce 组件文件本身不动。 -->
      <el-form-item prop="msgsCenterInfoDTO.content" style="margin-bottom: 30px;">
        <el-input
          v-model="msgsCenterInfo.msgsCenterInfoDTO.content"
          type="textarea"
          :rows="12"
          :disabled="type==='view'"
        />
      </el-form-item>
    </el-form>
    <div class="dialog-footer">
      <el-button
        v-show="type!=='view'"
        :disabled="disabled"
        plain
        type="primary"
        @click="submitForm(false)"
      >发送</el-button>
    </div>
  </div>
</template>
<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：发送消息页（迁移自 Vue 2 Options API；富文本区降级为 textarea）
 */
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import msgsApi from '@/api/Msgs.js'
import roleApi from '@/api/Role.js'
import userApi from '@/api/User.js'
import { useCommonStore } from '@/store/modules/common'

interface EnumOption {
  code: string
}

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const commonStore = useCommonStore()

const formRef = ref<FormInstance>()

const allUserList = ref<{ id: string; name: string }[]>([])
const allRoleList = ref<{ code: string; name: string }[]>([])
const oldChooseUserIdList: string[][] = [[]]
const oldChooseRoleIdList: string[][] = [[]]
const type = ref('add')
const disabled = ref(false)
const disabledReceiveType = ref(false)

const msgsCenterInfo = reactive(initMsgsCenterInfo())

const rules = reactive<FormRules>({
  'msgsCenterInfoDTO.title': [
    {
      required: true,
      message: t('rules.require'),
      trigger: 'blur'
    },
    {
      min: 1,
      max: 255,
      message: '长度在 1 到 255 个字符',
      trigger: 'blur'
    }
  ],
  'msgsCenterInfoDTO.content': [
    {
      required: true,
      message: t('rules.require'),
      trigger: 'blur'
    },
    {
      min: 1,
      max: 65535,
      message: '长度在 1 到 65535 个字符',
      trigger: 'blur'
    }
  ],
  'msgsCenterInfoDTO.msgsCenterType': {
    required: true,
    message: t('rules.require'),
    trigger: 'change'
  },
  roleCodeList: {
    validator: (_rule: any, _value: any, callback: (message?: string | Error) => void) => {
      if (
        msgsCenterInfo.receiveType === 'role' &&
        msgsCenterInfo.msgsCenterInfoDTO.msgsCenterType.code !==
          'PUBLICITY' &&
        msgsCenterInfo.roleCodeList.length <= 0
      ) {
        callback('请选择角色')
      } else {
        callback()
      }
    },
    trigger: 'blur'
  },
  userIdList: {
    validator: (_rule: any, _value: any, callback: (message?: string | Error) => void) => {
      if (
        msgsCenterInfo.receiveType === 'user' &&
        msgsCenterInfo.msgsCenterInfoDTO.msgsCenterType.code !==
          'PUBLICITY' &&
        msgsCenterInfo.userIdList.length <= 0
      ) {
        callback('请选择用户')
      } else {
        callback()
      }
    },
    trigger: 'blur'
  },
  'msgsCenterInfoDTO.handlerUrl': {
    min: 1,
    max: 255,
    message: '长度在 1 到 255 个字符',
    trigger: 'blur'
  }
})

const enums = computed(() => commonStore.enums)

function initMsgsCenterInfo() {
  return {
    userIdList: [] as string[],
    roleCodeList: [] as string[],
    receiveType: 'user',
    msgsCenterInfoDTO: {
      id: '',
      bizId: '',
      bizType: {
        code: ''
      } as EnumOption,
      msgsCenterType: {
        code: ''
      } as EnumOption,
      title: '',
      content: '',
      author: '',
      handlerUrl: '',
      handlerParams: '',
      isSingleHandle: true
    }
  }
}

// 原组件 watch $route：进入该路由时重新加载
watch(route, () => {
  if (route.path === '/msgs/sendMsgs') {
    loadMsgs()
    loadUserList()
    loadRoleList()
  }
})

// mounted 等价
loadMsgs()
loadUserList()
loadRoleList()

function loadMsgs() {
  const queryType = route.query.type as string | undefined
  const id = route.query.id as string | undefined
  type.value = queryType || 'add'
  if (queryType === 'view') {
    msgsApi.get(id as string).then((response: any) => {
      const res = response.data
      if (res.isSuccess) {
        Object.assign(msgsCenterInfo.msgsCenterInfoDTO, res.data)
        if (msgsCenterInfo.msgsCenterInfoDTO.bizType === null) {
          msgsCenterInfo.msgsCenterInfoDTO.bizType = { code: '' }
        }
        if (msgsCenterInfo.msgsCenterInfoDTO.msgsCenterType === null) {
          msgsCenterInfo.msgsCenterInfoDTO.msgsCenterType = { code: '' }
        }
      }
    })
  } else {
    reset()
  }
}

function loadUserList() {
  userApi.page({ current: 1, size: 10000 }).then((response: any) => {
    const res = response.data
    if (res.isSuccess) {
      if (res.data.records.length > 0) {
        allUserList.value = [
          { id: '-1', name: '全选' },
          ...res.data.records
        ]
      }
    }
  })
}

function loadRoleList() {
  roleApi.page({ current: 1, size: 10000 }).then((response: any) => {
    const res = response.data
    if (res.isSuccess) {
      if (res.data.records.length > 0) {
        allRoleList.value = [
          { code: '-1', name: '全选' },
          ...res.data.records
        ]
      }
    }
  })
}

function msgsCenterTypeChange(select: string) {
  if (select === 'PUBLICITY') {
    disabledReceiveType.value = true
  } else {
    disabledReceiveType.value = false
  }
}

function userSelect(val: string[]) {
  //保留所有值
  const allValues = allUserList.value.map(item => item.id)

  // 用来储存上一次的值，可以进行对比
  const oldVal =
    oldChooseUserIdList.length === 1 ? [] : oldChooseUserIdList[1]

  // 若是全部选择
  if (val.includes('-1')) {
    msgsCenterInfo.userIdList = allValues
  }

  // 取消全部选中  上次有 当前没有 表示取消全选
  if (oldVal.includes('-1') && !val.includes('-1')) {
    msgsCenterInfo.userIdList = []
  }

  // 点击非全部选中  需要排除全部选中 以及 当前点击的选项
  // 新老数据都有全部选中
  if (oldVal.includes('-1') && val.includes('-1')) {
    const index = val.indexOf('-1')
    val.splice(index, 1) // 排除全选选项
    msgsCenterInfo.userIdList = val
  }

  //全选未选 但是其他选项全部选上 则全选选上 上次和当前 都没有全选
  if (!oldVal.includes('-1') && !val.includes('-1')) {
    if (val.length === allValues.length - 1) {
      msgsCenterInfo.userIdList = ['-1'].concat(val)
    }
  }

  //储存当前最后的结果 作为下次的老数据
  oldChooseUserIdList[1] = msgsCenterInfo.userIdList
}

function roleSelect(val: string[]) {
  //保留所有值
  const allValues = allRoleList.value.map(item => item.code)

  // 用来储存上一次的值，可以进行对比
  const oldVal =
    oldChooseRoleIdList.length === 1 ? [] : oldChooseRoleIdList[1]

  // 若是全部选择
  if (val.includes('-1')) {
    msgsCenterInfo.roleCodeList = allValues
  }

  // 取消全部选中  上次有 当前没有 表示取消全选
  if (oldVal.includes('-1') && !val.includes('-1')) {
    msgsCenterInfo.roleCodeList = []
  }

  // 点击非全部选中  需要排除全部选中 以及 当前点击的选项
  // 新老数据都有全部选中
  if (oldVal.includes('-1') && val.includes('-1')) {
    const index = val.indexOf('-1')
    val.splice(index, 1) // 排除全选选项
    msgsCenterInfo.roleCodeList = val
  }

  //全选未选 但是其他选项全部选上 则全选选上 上次和当前 都没有全选
  if (!oldVal.includes('-1') && !val.includes('-1')) {
    if (val.length === allValues.length - 1) {
      msgsCenterInfo.roleCodeList = ['-1'].concat(val)
    }
  }

  //储存当前最后的结果 作为下次的老数据
  oldChooseRoleIdList[1] = msgsCenterInfo.roleCodeList
}

function reset() {
  // 先清除校验，再清除表单，不然有奇怪的bug
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.assign(msgsCenterInfo, initMsgsCenterInfo())
  // 原实现用 setTimeout 清空 Tinymce 编辑器内容；降级为 textarea 后由 v-model 自动重置，
  // 内容与提交字段（content）与原实现一致，故不再需要定时器。
}

function submitForm(draft: boolean) {
  // EP 的 validate 回调（FormValidateCallback）不接收返回值，非法时直接不提交
  formRef.value?.validate(valid => {
    if (valid) {
      editSubmit(draft)
    }
  })
}

function editSubmit(draft: boolean) {
  if (type.value === 'edit') {
    update()
  } else {
    save()
  }
}

function save() {
  disabled.value = true
  msgsApi.save(msgsCenterInfo).then((response: any) => {
    disabled.value = false
    const res = response.data
    if (res.isSuccess) {
      ElMessage({
        message: t('tips.createSuccess'),
        type: 'success'
      })
      reset()
      router.push('/msgs/myMsgs')
    }
  })
}

function update() {
  disabled.value = true
  // 迁移注：Msgs API 当前未提供 update 方法（原实现调用 msgsApi.update(vm.msgs)，vm.msgs 未定义），
  // 此处按“迁移不改逻辑”保留调用并放宽类型；edit 保存链路需业务侧补 API。
  const vm = msgsCenterInfo as any
  ;(msgsApi as any).update(vm.msgs).then((response: any) => {
    disabled.value = false
    const res = response.data
    if (res.isSuccess) {
      ElMessage({
        message: t('tips.createSuccess'),
        type: 'success'
      })
      reset()
      router.push('/msgs/myMsgs')
    }
  })
}
</script>
<style lang="scss" scoped>
</style>
