<template>
  <el-dialog
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    :title="$t('common.changeAvatar')"
    v-model="isVisible"
    :width="width"
    class="update-avatar"
    top="50px"
  >
    <el-tabs v-model="activeName" class="avatar-tabs">
      <el-tab-pane :label="$t('common.hthz')" name="first">
        <template v-for="(avatar, index) in hthz" :key="index">
          <div class="avatar-wrapper">
            <img :alt="$t('common.ctc')" :src="resolveAvatar(avatar)" @click="change(avatar)" />
          </div>
        </template>
      </el-tab-pane>
      <el-tab-pane :label="$t('common.al')" name="second">
        <template v-for="(avatar, index) in al" :key="index">
          <div class="avatar-wrapper">
            <img :alt="$t('common.ctc')" :src="resolveAvatar(avatar)" @click="change(avatar)" />
          </div>
        </template>
      </el-tab-pane>
      <el-tab-pane :label="$t('common.lm')" name="third">
        <template v-for="(avatar, index) in lm" :key="index">
          <div class="avatar-wrapper">
            <img :alt="$t('common.ctc')" :src="resolveAvatar(avatar)" @click="change(avatar)" />
          </div>
        </template>
      </el-tab-pane>
      <el-tab-pane label="上传" name="fourth">
        <imgUpload
          ref="imgFileRef"
          :auto-upload="true"
          :data="myAvatar"
          :show-file-list="false"
          list-type="picture-card"
          @set-id="setIdAndSubmit"
        >
          <el-icon><Plus /></el-icon>
        </imgUpload>
      </el-tab-pane>
    </el-tabs>
  </el-dialog>
</template>
<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：头像更换弹窗（迁移自 Vue 2 Avatar；require 改 import.meta.glob，dialog 可见性改 v-model）
 * 注：imgUpload 组件（src/components/itxinfei-auth/imgUpload.vue）仍为 Vue 2 存量，本批不改，import 保留
 */
import { ref, computed, onMounted, nextTick } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import imgUpload from '@/components/itxinfei-auth/imgUpload.vue'
import userApi from '@/api/User'
import { useUserStore } from '@/store/modules/account'

const { t } = useI18n()
const userStore = useUserStore()

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'success', avatar: string): void
}>()

const props = withDefaults(
  defineProps<{
    dialogVisible?: boolean
  }>(),
  {
    dialogVisible: false
  }
)

const hthz = [
  'default.jpg',
  '1d22f3e41d284f50b2c8fc32e0788698.jpeg',
  '2dd7a2d09fa94bf8b5c52e5318868b4d9.jpg',
  '2dd7a2d09fa94bf8b5c52e5318868b4df.jpg',
  '8f5b60ef00714a399ee544d331231820.jpeg',
  '17e420c250804efe904a09a33796d5a10.jpg',
  '17e420c250804efe904a09a33796d5a16.jpg',
  '87d8194bc9834e9f8f0228e9e530beb1.jpeg',
  '496b3ace787342f7954b7045b8b06804.jpeg',
  '595ba7b05f2e485eb50565a50cb6cc3c.jpeg',
  '964e40b005724165b8cf772355796c8c.jpeg',
  '5997fedcc7bd4cffbd350b40d1b5b987.jpg',
  '5997fedcc7bd4cffbd350b40d1b5b9824.jpg',
  'a3b10296862e40edb811418d64455d00.jpeg',
  'a43456282d684e0b9319cf332f8ac468.jpeg',
  'bba284ac05b041a8b8b0d1927868d5c9x.jpg',
  'c7c4ee7be3eb4e73a19887dc713505145.jpg',
  'ff698bb2d25c4d218b3256b46c706ece.jpeg'
]
const al = [
  'cnrhVkzwxjPwAaCfPbdc.png',
  'BiazfanxmamNRoxxVxka.png',
  'gaOngJwsRYRaVAuXXcmB.png',
  'WhxKECPNujWoWEFNdnJE.png',
  'ubnKSIfAJTxIgXOKlciN.png',
  'jZUIxmJycoymBprLOUbT.png'
]
const lm = [
  '19034103295190235.jpg',
  '20180414165920.jpg',
  '20180414170003.jpg',
  '20180414165927.jpg',
  '20180414165754.jpg',
  '20180414165815.jpg',
  '20180414165821.jpg',
  '20180414165827.jpg',
  '20180414165834.jpg',
  '20180414165840.jpg',
  '20180414165846.jpg',
  '20180414165855.jpg',
  '20180414165909.jpg',
  '20180414165914.jpg',
  '20180414165936.jpg',
  '20180414165942.jpg',
  '20180414165947.jpg',
  '20180414165955.jpg'
]

const imgFileRef = ref<any>(null)
const myAvatar = ref('')
const activeName = ref('first')
const screenWidth = ref(0)
const updating = ref(false)
const width = ref(initWidth())

const avatarModules = import.meta.glob('@/assets/avatar/*')

const isVisible = computed<boolean>({
  get() {
    return props.dialogVisible
  },
  set() {
    close()
  }
})

const user = computed(() => userStore.user || {})

function init() {
  let avatar = ''
  if (
    user.value.avatar &&
    (user.value.avatar.startsWith('http://') ||
      user.value.avatar.startsWith('https://'))
  ) {
    avatar = user.value.avatar
  }
  debugger

  nextTick(() => {
    imgFileRef.value?.init({
      bizId: '',
      bizType: 'USER_AVATAR',
      imageUrl: avatar,
      isSingle: true,
      isDetail: false
    })
  })
}

function setIdAndSubmit(bizId: string, url: string) {
  myAvatar.value = url
  change(url)
}

function resolveAvatar(avatar: string) {
  const file = Object.keys(avatarModules).find((f) => f.endsWith(`/${avatar}`))
  return file ? (avatarModules[file] as any) : ''
}

function change(avatar: string) {
  if (updating.value) {
    ElMessage({
      message: t('tips.updating'),
      type: 'warning'
    })
    return
  }
  updating.value = true

  userApi
    .avatar({ id: userStore.user.id, avatar })
    .then((response: any) => {
      const res = response.data
      if (res.isSuccess) {
        emit('success', avatar)
      }
      updating.value = false
    })
    .catch(() => {
      ElMessage({
        message: t('tips.updateFailed'),
        type: 'error'
      })
      updating.value = false
    })
}

function initWidth() {
  screenWidth.value = document.body.clientWidth
  if (screenWidth.value < 991) {
    return '90%'
  } else if (screenWidth.value < 1400) {
    return '55%'
  } else {
    return '820px'
  }
}

function close() {
  emit('close')
}

onMounted(() => {
  window.onresize = () => {
    return (() => {
      width.value = initWidth()
    })()
  }
})

defineExpose({ setIdAndSubmit })
</script>
<style lang="scss" scoped>
.update-avatar {
  padding: 0 1rem 1rem 1rem !important;
  .avatar-tabs {
    .avatar-wrapper {
      display: inline-block;
      img {
        width: 5rem;
        border-radius: 50%;
        display: inline-block;
        margin: 0.5rem;
        cursor: pointer;
      }
    }
  }
}
</style>
