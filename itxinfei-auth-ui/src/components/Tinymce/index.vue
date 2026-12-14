<template>
  <div :class="{ fullscreen: fullscreen }" :style="{ width: containerWidth }" class="tinymce-container">
    <textarea :id="tinymceId" class="tinymce-textarea" />
    <div class="editor-custom-btn-container">
      <editorImage class="editor-upload-btn" color="#1890ff" @successCBK="imageSuccessCBK" />
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：富文本编辑器（迁移自 Vue 2 Tinymce；tinymce CDN 加载方案保留；v-model 改 modelValue/update:modelValue）
 */
import { ref, computed, watch, onMounted, onBeforeUnmount, onActivated, onDeactivated, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import editorImage from './components/EditorImage.vue'
import plugins from './plugins'
import toolbar from './toolbar'
import load from './dynamicLoadScript'
import { useSettingStore } from '@/store/modules/setting'

// why use this cdn, detail see https://github.com/PanJiaChen/tinymce-all-in-one
const tinymceCDN =
  'https://cdn.jsdelivr.net/npm/tinymce-all-in-one@4.9.3/tinymce.min.js'

const props = withDefaults(
  defineProps<{
    id?: string
    modelValue?: string
    toolbar?: string[]
    menubar?: string
    height?: number | string
    width?: number | string
  }>(),
  {
    id: () =>
      'vue-tinymce-' +
      +new Date() +
      ((Math.random() * 1000).toFixed(0) + ''),
    modelValue: '',
    toolbar: () => [],
    menubar: 'file edit insert view format table',
    height: 360,
    width: 'auto'
  }
)

const emit = defineEmits<{
  'update:modelValue': [val: string]
}>()

const settingStore = useSettingStore()

const hasChange = ref(false)
const hasInit = ref(false)
const tinymceId = props.id
const fullscreen = ref(false)
const languageTypeList = {
  en: 'en',
  zh: 'zh_CN',
  es: 'es_MX',
  ja: 'ja'
}

const language = computed(() => languageTypeList[settingStore.language as string])
const containerWidth = computed(() => {
  const width = props.width
  if (/^[\d]+(\.[\d]+)?$/.test(width as string)) {
    // matches `100`, `'100'`
    return `${width}px`
  }
  return width as string
})

watch(
  () => props.modelValue,
  (val) => {
    if (!hasChange.value && hasInit.value) {
      nextTick(() =>
        (window as any).tinymce.get(tinymceId).setContent(val || '')
      )
    }
  }
)
watch(language, () => {
  destroyTinymce()
  nextTick(() => initTinymce())
})

function init() {
  // dynamic load tinymce from cdn
  load(tinymceCDN, (err) => {
    if (err) {
      ElMessage.error(err.message)
      return
    }
    initTinymce()
  })
}

function initTinymce() {
  (window as any).tinymce.init({
    language: language.value,
    selector: `#${tinymceId}`,
    height: props.height as number,
    body_class: 'panel-body ',
    object_resizing: false,
    toolbar: (props.toolbar as string[]).length > 0 ? props.toolbar : toolbar,
    menubar: props.menubar,
    plugins: plugins,
    end_container_on_empty_block: true,
    powerpaste_word_import: 'clean',
    code_dialog_height: 450,
    code_dialog_width: 1000,
    advlist_bullet_styles: 'square',
    advlist_number_styles: 'default',
    imagetools_cors_hosts: ['www.tinymce.com', 'codepen.io'],
    default_link_target: '_blank',
    link_title: false,
    nonbreaking_force_tab: true,
    init_instance_callback: (editor: any) => {
      if (props.modelValue) {
        editor.setContent(props.modelValue)
      }
      hasInit.value = true
      editor.on('NodeChange Change KeyUp SetContent', () => {
        hasChange.value = true
        emit('update:modelValue', editor.getContent())
      })
    },
    setup(editor: any) {
      editor.on('FullscreenStateChanged', (e: any) => {
        fullscreen.value = e.state
      })
    }
  })
}

function destroyTinymce() {
  const tinymce = (window as any).tinymce.get(tinymceId)
  if (fullscreen.value) {
    tinymce.execCommand('mceFullScreen')
  }
  if (tinymce) {
    tinymce.destroy()
  }
}

function setContent(value: string) {
  (window as any).tinymce.get(tinymceId).setContent(value || '')
}

function getContent() {
  return (window as any).tinymce.get(tinymceId).getContent()
}

function imageSuccessCBK(arr: any[]) {
  arr.forEach((v) => {
    (window as any).tinymce
      .get(tinymceId)
      .insertContent(`<img class="wscnph" src="${v.url}" >`)
  })
}

onMounted(() => init())
onActivated(() => {
  if ((window as any).tinymce) {
    initTinymce()
  }
})
onDeactivated(() => destroyTinymce())
onBeforeUnmount(() => destroyTinymce())

defineExpose({ setContent, getContent })
</script>

<style scoped>
.tinymce-container {
  position: relative;
  line-height: normal;
}
.tinymce-container :deep(.mce-fullscreen) {
  z-index: 10000;
}
.tinymce-textarea {
  visibility: hidden;
  z-index: -1;
}
.editor-custom-btn-container {
  position: absolute;
  right: 4px;
  top: 4px;
}
.fullscreen .editor-custom-btn-container {
  z-index: 10000;
  position: fixed;
}
.editor-upload-btn {
  display: inline-block;
}
</style>
