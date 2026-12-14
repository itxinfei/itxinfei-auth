<template>
  <el-card class="iframe-card">
    <iframe ref="iframeRef" :src="src" class="iframe" scrolling="auto"></iframe>
  </el-card>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：外部页面嵌入（迁移自 Vue 2 iframe；hash 模式下 src 从 location.href 截取）
 */
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const iframeRef = ref<HTMLIFrameElement>()
const src = ref('')

function getUrlPath() {
  // 获取 iframe src 路径
  let url = decodeURIComponent(window.location.href)
  let urlH = ''
  if (window.location.port) {
    urlH =
      window.location.protocol +
      '//' +
      window.location.host +
      '/#'
  } else {
    urlH =
      window.location.protocol +
      '//' +
      window.location.hostname +
      '/#'
  }
  url = url.replace(urlH + '/myiframe/iframe?urlPath&src=', '')
  return url
}

function iframeInit() {
  const iframe = iframeRef.value
  if (!iframe) return
  const clientHeight =
    document.documentElement.clientHeight -
    ((screen as any) > 1 ? 200 : 130)
  iframe.style.height = `${clientHeight}px`
  iframe.onload = () => {}
}

function load() {
  src.value = getUrlPath()
  iframeInit()
  // 超时3s自动隐藏等待狂，加强用户体验
  let time = 3
  const timeFunc = setInterval(() => {
    time--
    if (time === 0) {
      clearInterval(timeFunc)
    }
  }, 1000)
}

watch(
  () => route.fullPath,
  () => load()
)

load()
</script>

<style lang="scss">
.iframe {
  width: 100%;
  height: 100%;
  border: 0;
  overflow: hidden;
}

.iframe-card {
  margin: 10px;
  height: calc(100vh - 60px);
}
</style>
