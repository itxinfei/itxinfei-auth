<template>
  <div class="app-container">
    <el-form
      ref="formRef"
      :model="smsTask"
      :rules="rules"
      label-position="right"
      label-width="100px"
      status-icon
    >
      <el-row>
        <el-col :sm="12" :xs="24" style="margin-top: 10px;">
          <el-form-item :label="$t('table.smsTask.templateId')" prop="templateId">
            <el-select
              v-model="smsTask.templateId"
              :disabled="type==='view'"
              :multiple="false"
              filterable
              placeholder="请输入关键词"
              style="width:300px;"
              @change="changeTemplate"
            >
              <el-option
                v-for="item in smsTemplateList"
                :key="item.id"
                :label="item.name + '('+item.customCode+')'"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :sm="12" :xs="24" style="margin-top: 10px;">
          <el-form-item v-show="type==='view'" :label="$t('table.smsTask.status')" prop="status">
            <el-tag
              :disabled="type==='view'"
              :type="statusFilter(smsTask.status)"
            >{{ smsTask.status.desc }}</el-tag>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item :label="$t('table.smsTask.receiver')" prop="receiver">
        <el-tag
          v-for="tag in receiverList"
          :key="tag"
          :closable="type!=='view'"
          :disable-transitions="false"
          @close="handleClose(tag)"
        >{{ tag }}</el-tag>
        <el-input
          v-if="receiverVisible"
          ref="saveTagInputRef"
          v-model="receiver"
          :disabled="type==='view'"
          class="input-new-tag"
          @blur="handleInputConfirm"
          @keyup.enter="handleInputConfirm"
        />
        <el-button v-else :disabled="type==='view'" class="button-new-tag" @click="showInput">添加</el-button>
      </el-form-item>
      <el-form-item :label="$t('table.smsTask.topic')" prop="topic">
        <el-input v-model="smsTask.topic" :disabled="type==='view'" />
      </el-form-item>
      <el-form-item :label="$t('table.smsTask.content')" prop="content2">
        <el-row class="message">
          <el-col :sm="12" :xs="24" style="margin-top: 10px;">
            <el-form-item
              v-for="(item, key, index) in smsTask.templateParam"
              :key="index"
              :label="key"
              prop="content"
            >
              <el-input
                :disabled="type==='view'"
                :value="item"
                maxlength="255"
                @input="(value)=>{templateCode(value,key)}"
              />
            </el-form-item>
          </el-col>
          <el-col :sm="12" :xs="24" style="margin-top: 10px;">
            <el-form-item label="预览：">
              <div class="article" v-html="smsTask.content" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form-item>
      <el-row>
        <el-col :sm="12" :xs="24" style="margin-top: 10px;">
          <el-form-item label="定时发送" prop="sendTime">
            <el-radio-group v-model="timing" :disabled="type==='view'" size="medium">
              <el-radio-button :label="false">否</el-radio-button>
              <el-radio-button :label="true">是</el-radio-button>
            </el-radio-group>
            <el-date-picker
              v-show="timing"
              v-model="smsTask.sendTime"
              :disabled="type==='view'"
              :picker-options="pickerOptions"
              align="right"
              format="yyyy-MM-dd HH:mm:ss"
              placeholder="选择发送时间"
              style="margin-left:20px"
              type="datetime"
              value-format="yyyy-MM-dd HH:mm:ss"
            />
          </el-form-item>
        </el-col>
        <el-col :sm="12" :xs="24" style="margin-top: 10px;">
          <el-form-item v-show="type==='view'" label="是否草稿" prop="draft">
            <el-radio-group v-model="smsTask.draft" :disabled="type==='view'" size="medium">
              <el-radio-button :label="false">否</el-radio-button>
              <el-radio-button :label="true">是</el-radio-button>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <div class="dialog-footer">
      <el-button
        v-show="type!=='view'"
        :disabled="disabled"
        plain
        type="primary"
        @click="submitForm(false)"
      >立即发送</el-button>
      <el-button
        v-show="type!=='view'"
        :disabled="disabled"
        plain
        type="warning"
        @click="submitForm(true)"
      >存草稿</el-button>
    </div>
    <aside v-show="type!=='view'" class="tips">
      模板提示：
      <p>1.长度不超过500字，单条短信超过70字后，按67字/条分多条计费；</p>
      <p>2.短信模板内容不能包含【】符号。</p>
    </aside>
    <div v-show="type==='view'">
      <send-status-index ref="statusListRef" :dialog-visible="dialog.isVisible" />
    </div>
  </div>
</template>
<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：短信发送任务编辑页（迁移自 Vue 2 Options API；含模板参数替换与定时发送）
 */
import { reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import smsTemplateApi from '@/api/SmsTemplate.js'
import smsTaskApi from '@/api/SmsTask.js'
import { validMobile } from '@/utils/my-validate'
import SendStatusIndex from './SendStatusIndex.vue'

interface SmsTemplate {
  id: string | number
  name: string
  customCode: string
  content: string
  templateParams: string | Record<string, string>
  providerType: { code: string }
}

interface SmsTaskData {
  id?: string | number
  templateId: string | number
  receiver: string
  topic: string
  templateParam: Record<string, string>
  // 原实现从接口数据展开进 smsTask 后读取该字段解析模板参数
  templateParams?: string
  sendTime: string | null
  content: string
  draft: boolean
  status: { code: string; desc: string }
}

const { t } = useI18n()
const route = useRoute()
const router = useRouter()

// 原 filters.statusFilter（模板管道 {{ x | statusFilter }}）迁移为函数调用
function statusFilter(status: { code: string }): 'danger' | 'success' | 'error' {
  const map = {
    WAITING: 'danger',
    SUCCESS: 'success',
    FAIL: 'error'
  }
  return map[status.code] || 'success'
}

const formRef = ref<FormInstance>()
const statusListRef = ref<InstanceType<typeof SendStatusIndex>>()
const saveTagInputRef = ref<any>(null)

const dialog = reactive({ isVisible: false })
const type = ref('add')
const smsTask = reactive<SmsTaskData>(initSmsTask())
const smsTemplateList = ref<SmsTemplate[]>([])
const receiverList = ref<string[]>([])
const receiverVisible = ref(false)
const receiver = ref('')
const timing = ref(false)
const disabled = ref(false)
const smsTemplate = ref<SmsTemplate | null>(null)

const pickerOptions = {
  shortcuts: [
    {
      text: '一小时后',
      onClick(picker: any) {
        const date = new Date()
        date.setTime(date.getTime() + 3600 * 1000 * 1)
        picker.$emit('pick', date)
      }
    },
    {
      text: '明天',
      onClick(picker: any) {
        const date = new Date()
        date.setTime(date.getTime() + 3600 * 1000 * 24)
        picker.$emit('pick', date)
      }
    },
    {
      text: '一周后',
      onClick(picker: any) {
        const date = new Date()
        date.setTime(date.getTime() + 3600 * 1000 * 24 * 7)
        picker.$emit('pick', date)
      }
    }
  ]
}

const rules = reactive<FormRules>({
  topic: [
    {
      required: true,
      message: t('rules.require'),
      trigger: 'blur'
    },
    {
      min: 1,
      max: 255,
      message: t('rules.range4to10'),
      trigger: 'blur'
    }
  ],
  templateId: {
    required: true,
    message: t('rules.require'),
    trigger: 'blur'
  },
  sendTime: {
    validator: (_rule: any, _value: any, callback: (message?: string | Error) => void) => {
      if (timing.value) {
        if (smsTask.sendTime) {
          callback()
        } else {
          callback('请选择发送日期')
        }
      } else {
        callback()
      }
    },
    trigger: 'change'
  }
})

function initSmsTask(): SmsTaskData {
  return {
    templateId: '',
    receiver: '',
    topic: '',
    templateParam: {},
    sendTime: null,
    content: '',
    draft: false,
    status: {
      code: '',
      desc: ''
    }
  }
}

// 原组件 watch $route
watch(route, () => {
  if (route.path === '/sms/manage') {
    initSmsTemplateList()
    loadSendStatus()
  }
})

// mounted 等价；原注释说明顺序不能变：先加载模板列表，再加载任务
initSmsTemplateList()

function loadSendStatus() {
  const queryType = route.query.type as string | undefined
  const id = route.query.id as string | undefined
  if (queryType === 'view') {
    statusListRef.value?.setTaskId(id as string)
  }
}

async function initSmsTemplateList() {
  await smsTemplateApi.page({ current: 1, size: 10000 }).then((response: any) => {
    const res = response.data
    if (res.isSuccess) {
      smsTemplateList.value = res.data.records
    }
  })
  await loadSmsTask() // 顺序不能变
}

async function loadSmsTask() {
  const queryType = route.query.type as string | undefined
  const id = route.query.id as string | undefined
  type.value = queryType || 'add'
  if (queryType) {
    // 切换到别的页面时，无需重置表单
    reset()
  }
  if (queryType === 'view') {
    disabled.value = true
  } else {
    disabled.value = false
  }

  if (id) {
    await smsTaskApi.get(id as string).then((response: any) => {
      const res = response.data
      Object.assign(smsTask, res.data)
      if (queryType !== 'edit') {
        smsTask.templateId = ''
        smsTask.id = ''
      }
      changeTemplate(smsTask.templateId)
      receiverList.value = smsTask.receiver.split(',')

      if (smsTask.templateParams) {
        smsTask.templateParam = JSON.parse(smsTask.templateParams)
      }
      smsTask.content = res.data.content
      if (smsTask.sendTime) {
        timing.value = true
      } else {
        timing.value = false
      }

      smsTemplate.value = smsTemplateList.value.find(
        item => item.id === smsTask.templateId
      )
    })
  }
}

function changeTemplate(id: string | number) {
  if (id) {
    //遍历模板添加文本框
    for (const item of smsTemplateList.value) {
      if (item.id === id) {
        let templateParam: Record<string, string> = {}
        if (typeof item.templateParams == 'string') {
          templateParam = JSON.parse(item.templateParams)
        } else {
          templateParam = item.templateParams
        }

        for (const prop in templateParam) {
          templateParam[prop] = ''
        }
        smsTemplate.value = item
        if (type.value !== 'view') {
          smsTask.templateParam = templateParam
        }
        break
      }
    }
    changeContent()
  }
}

//模板文本框输入内容
function templateCode(val: string, key: string) {
  smsTask.templateParam[key] = val
  changeContent()
}

//短信内容处理
function changeContent() {
  if (!smsTemplate.value) {
    return
  }
  const providerType = smsTemplate.value.providerType.code
  let content = smsTemplate.value.content

  for (const key in smsTask.templateParam) {
    let strs = ''
    if (providerType == 'TENCENT') {
      strs = '{' + key + '}'
    } else {
      strs = '${' + key + '}'
    }
    if (smsTask.templateParam[key]) {
      content = content.replace(strs, smsTask.templateParam[key])
    }
  }
  if (type.value !== 'view') {
    smsTask.content = content
  }
}

function reset() {
  // 先清除校验，再清除表单，不然有奇怪的bug
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.assign(smsTask, initSmsTask())
  receiverList.value = []
}

function submitForm(draft: boolean) {
  if (
    smsTask.templateParam &&
    Object.keys(smsTask.templateParam).length > 0
  ) {
    let flag = false
    for (const key in smsTask.templateParam) {
      if (!smsTask.templateParam[key]) {
        flag = true
        break
      }
    }
    if (flag) {
      ElMessage({
        message: '发送内容不能为空',
        type: 'error'
      })
      return
    }
  } else {
    ElMessage({
      message: '发送内容不能为空',
      type: 'error'
    })
    return
  }

  // EP 的 validate 回调（FormValidateCallback）不接收返回值，非法时直接不提交
  formRef.value?.validate(valid => {
    if (valid) {
      editSubmit(draft)
    }
  })
}

function editSubmit(draft: boolean) {
  smsTask.draft = draft
  smsTask.receiver = receiverList.value.join(',')
  if (!timing.value) {
    smsTask.sendTime = null
  }
  if (type.value === 'edit') {
    update()
  } else {
    save()
  }
}

function save() {
  disabled.value = true
  smsTaskApi.save(smsTask).then((response: any) => {
    disabled.value = false
    const res = response.data
    if (res.isSuccess) {
      ElMessage({
        message: t('tips.createSuccess'),
        type: 'success'
      })
      reset()
      router.push('/sms/manage')
    }
  })
}

function update() {
  disabled.value = true
  smsTaskApi.update(smsTask).then((response: any) => {
    disabled.value = false
    const res = response.data
    if (res.isSuccess) {
      ElMessage({
        message: t('tips.createSuccess'),
        type: 'success'
      })
      reset()
      router.push('/sms/manage')
    }
  })
}

function handleClose(tag: string) {
  receiverList.value.splice(receiverList.value.indexOf(tag), 1)
}

function showInput() {
  receiverVisible.value = true
  // 原实现 this.$refs.saveTagInput.$refs.input.focus()；EP 的 el-input 暴露 focus() 方法
  setTimeout(() => {
    saveTagInputRef.value?.focus()
  })
}

function handleInputConfirm() {
  const inputValue = receiver.value
  if (inputValue) {
    if (!validMobile(inputValue)) {
      ElMessage({
        message: '该手机号不合法',
        type: 'error'
      })
      saveTagInputRef.value?.focus()
      return
    }

    if (receiverList.value.indexOf(inputValue) === -1) {
      receiverList.value.push(inputValue)
      receiverVisible.value = false
      receiver.value = ''
    } else {
      ElMessage({
        message: '该账号已经存在',
        type: 'error'
      })
      saveTagInputRef.value?.focus()
    }
  } else {
    receiverVisible.value = false
  }
}
</script>
<style lang="scss" scoped>
.el-tag {
  margin-right: 10px;
}
.button-new-tag {
  margin-left: 10px;
  height: 32px;
  line-height: 30px;
  padding-top: 0;
  padding-bottom: 0;
}
.input-new-tag {
  width: 120px;
  vertical-align: bottom;
}
.message {
  border: 1px solid #ddd;
  padding-bottom: 10px;
}
aside {
  margin-top: 10px;
  margin-bottom: 0;
}
.tips {
  border: 1px solid #ddd;
  margin-left: 18px;
}
.tips p {
  text-indent: 20px;
  padding: 0;
  margin: 0px;
}
.article {
  font-size: 12px;
  height: auto;
}
</style>
