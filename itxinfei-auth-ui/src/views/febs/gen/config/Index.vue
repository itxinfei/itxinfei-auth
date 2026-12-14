<template>
  <div class="app-container">
    <el-form ref="formRef" :model="config" :rules="rules" label-position="right" label-width="150px">
      <el-form-item :label="$t('table.gen.config.author')" prop="author">
        <el-input v-model="config.author" />
      </el-form-item>
      <el-form-item :label="$t('table.gen.config.basePackage')" prop="basePackage">
        <el-input v-model="config.basePackage" />
      </el-form-item>
      <el-form-item :label="$t('table.gen.config.entityPackage')" prop="entityPackage">
        <el-input v-model="config.entityPackage" />
      </el-form-item>
      <el-form-item :label="$t('table.gen.config.mapperPackage')" prop="mapperPackage">
        <el-input v-model="config.mapperPackage" />
      </el-form-item>
      <el-form-item :label="$t('table.gen.config.mapperXmlPackage')" prop="mapperXmlPackage">
        <el-input v-model="config.mapperXmlPackage" />
      </el-form-item>
      <el-form-item :label="$t('table.gen.config.servicePackage')" prop="servicePackage">
        <el-input v-model="config.servicePackage" />
      </el-form-item>
      <el-form-item :label="$t('table.gen.config.serviceImplPackage')" prop="serviceImplPackage">
        <el-input v-model="config.serviceImplPackage" />
      </el-form-item>
      <el-form-item :label="$t('table.gen.config.controllerPackage')" prop="controllerPackage">
        <el-input v-model="config.controllerPackage" />
      </el-form-item>
      <el-form-item :label="$t('table.gen.config.isTrim')" prop="isTrim">
        <el-radio-group v-model="config.isTrim">
          <el-radio label="1">{{ $t('common.yes') }}</el-radio>
          <el-radio label="0">{{ $t('common.no') }}</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item v-show="config.isTrim === '1'" :label="$t('table.gen.config.trimValue')" prop="trimValue">
        <el-input v-model="config.trimValue" />
      </el-form-item>
      <el-form-item v-has-permission="['gen:config:update']">
        <el-button type="primary" plain @click="submit">{{ $t('common.edit') }}</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：代码生成器配置页（迁移自 Vue 2 GeneratorConfig；配置加载与保存接口不变）
 */
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useI18n } from 'vue-i18n'
import request from '@/utils/request'

const { t } = useI18n()

const config = reactive<Record<string, any>>(initConfig())

const rules = {
  author: [
    { required: true, message: t('rules.require'), trigger: 'blur' },
    { max: 20, message: t('rules.noMoreThan20'), trigger: 'blur' }
  ],
  basePackage: [
    { required: true, message: t('rules.require'), trigger: 'blur' },
    { max: 50, message: t('rules.noMoreThan50'), trigger: 'blur' }
  ],
  entityPackage: [
    { required: true, message: t('rules.require'), trigger: 'blur' },
    { max: 20, message: t('rules.noMoreThan20'), trigger: 'blur' }
  ],
  mapperPackage: [
    { required: true, message: t('rules.require'), trigger: 'blur' },
    { max: 20, message: t('rules.noMoreThan20'), trigger: 'blur' }
  ],
  mapperXmlPackage: [
    { required: true, message: t('rules.require'), trigger: 'blur' },
    { max: 20, message: t('rules.noMoreThan20'), trigger: 'blur' }
  ],
  servicePackage: [
    { required: true, message: t('rules.require'), trigger: 'blur' },
    { max: 20, message: t('rules.noMoreThan20'), trigger: 'blur' }
  ],
  serviceImplPackage: [
    { required: true, message: t('rules.require'), trigger: 'blur' },
    { max: 20, message: t('rules.noMoreThan20'), trigger: 'blur' }
  ],
  controllerPackage: [
    { required: true, message: t('rules.require'), trigger: 'blur' },
    { max: 20, message: t('rules.noMoreThan20'), trigger: 'blur' }
  ],
  trimValue: [
    {
      validator: (rule: any, value: string, callback: (e?: Error | string) => void) => {
        if (config.isTrim === '1' && !value.trim().length) {
          callback(t('rules.require'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    },
    { max: 10, message: t('rules.noMoreThan10'), trigger: 'blur' }
  ]
}

const formRef = ref<any>(null)

onMounted(() => {
  getConfig()
})

function initConfig() {
  return {
    id: '',
    author: '',
    basePackage: '',
    entityPackage: '',
    mapperPackage: '',
    mapperXmlPackage: '',
    servicePackage: '',
    serviceImplPackage: '',
    controllerPackage: '',
    isTrim: '',
    trimValue: ''
  }
}

function getConfig() {
  request.get('system/generatorConfig').then((r) => {
    const data = r.data.data
    Object.keys(config).forEach((k) => {
      delete (config as any)[k]
    })
    Object.assign(config, { ...data })
  })
}

function submit() {
  formRef.value?.validate((valid: boolean) => {
    if (valid) {
      request.post('system/generatorConfig', { ...config }).then(() => {
        ElMessage({
          message: t('tips.updateSuccess'),
          type: 'success'
        })
      })
    }
  })
}
</script>
