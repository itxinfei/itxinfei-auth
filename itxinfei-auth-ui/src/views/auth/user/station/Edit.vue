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
    <el-form ref="formRef" :model="station" :rules="rules" label-position="right" label-width="100px">
      <el-form-item :label="$t('table.station.name')" prop="name">
        <el-input v-model="station.name" />
      </el-form-item>
      <el-form-item :label="$t('table.station.orgId')" prop="orgId">
        <!-- vue-treeselect 无 Vue 3 版，按迁移规则降级为扁平 el-select：v-model 仍绑 orgId，标签为层级路径 -->
        <el-select
          v-model="station.orgId"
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
      <el-form-item :label="$t('table.station.status')" prop="status">
        <el-radio-group v-model="station.status">
          <el-radio :value="true">{{ $t('common.status.valid') }}</el-radio>
          <el-radio :value="false">{{ $t('common.status.invalid') }}</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item :label="$t('table.station.describe')" prop="describe">
        <el-input v-model="station.describe" />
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
 * 描述：岗位新增/编辑弹窗（迁移自 Vue 2 StationEdit；组织树降级为扁平 el-select）
 */
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { useI18n } from 'vue-i18n'
import stationApi from '@/api/Station.js'

const { t } = useI18n()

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

const station = reactive<Record<string, any>>(initStation())
const screenWidth = ref(0)
const width = ref(initWidth())
const orgList = ref<any[]>([])

const formRef = ref<any>(null)

const isVisible = computed<boolean>({
  get: () => props.dialogVisible,
  set: () => {
    close()
    reset()
  }
})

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
  name: [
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
    },
    {
      validator: (_rule: any, _value: string, callback: (e?: Error | string) => void) => {
        callback()
      },
      trigger: 'blur'
    }
  ],
  status: {
    required: true,
    message: t('rules.require'),
    trigger: 'blur'
  }
}

function initStation() {
  return {
    id: '',
    name: '',
    orgId: null,
    status: true,
    describe: ''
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

function setStation(val: any, orgs: any[]) {
  orgList.value = orgs
  if (val) {
    Object.assign(station, { ...val })
  }
}

function close() {
  emit('close')
}

function reset() {
  // 先清除校验，再清除表单，不然有奇怪的bug
  formRef.value?.clearValidate()
  formRef.value?.resetFields()
  Object.keys(station).forEach((k) => delete station[k])
  Object.assign(station, initStation())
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
  stationApi.save(station).then((response: any) => {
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
  stationApi.update(station).then((response: any) => {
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

defineExpose({ setStation })
</script>
<style lang="scss" scoped>
</style>
