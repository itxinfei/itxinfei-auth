<template>
  <el-card style="margin-bottom:20px;">
    <template #header>
      <div class="clearfix">
        <span>{{ $t('common.aboutMe') }}</span>
      </div>
    </template>
    <div class="user-profile">
      <div class="box-center">
        <pan-thumb :height="'100px'" :hoverable="false" :image="avatar" :width="'100px'">
          <el-link
            class="change-avatar"
            type="primary"
            @click="openAvatar"
          >{{ $t('common.changeAvatar') }}</el-link>
        </pan-thumb>
      </div>
      <div class="box-center">
        <div class="user-name text-center">{{ user.name }}</div>
        <div class="user-role text-center text-muted">
          <span>{{ user.email ? user.email : $t('common.noEmail') }}</span> ·
          <span>{{ user.mobile ? user.mobile : $t('common.noMobile') }}</span>
        </div>
      </div>
    </div>
    <div class="user-bio">
      <div class="user-education user-bio-section">
        <div class="user-bio-section-header">
          <el-icon><Tickets /></el-icon>
          <span>{{ $t('table.user.workDescribe') }}</span>
        </div>
        <div class="user-bio-section-body">
          <div class="text-muted">{{ user.workDescribe ? user.workDescribe: $t('tips.nothing') }}</div>
        </div>
      </div>
      <div class="user-education user-bio-section">
        <div class="user-bio-section-header">
          <el-icon><Connection /></el-icon>
          <span>{{ $t('table.user.social') }}</span>
        </div>
        <div class="user-bio-section-body">
          <div class="text-muted">
            <template v-for="(l, index) in logo" :key="index">
              <div class="logo-wrapper">
                <img
                  v-if="l.bind"
                  :class="{ 'radius': l.radius }"
                  :src="resolveLogo(l.img)"
                  :title="$t('common.unbind')"
                  alt=""
                  @click="unbind(l.name)"
                />
                <img
                  v-else
                  :class="{ 'radius': l.radius }"
                  :src="resolveLogo(l.img)"
                  :title="$t('common.bind')"
                  alt=""
                  class="unbind"
                  @click="bind(l.name)"
                />
              </div>
            </template>
          </div>
        </div>
      </div>
    </div>
    <avatar
      ref="myAvatar"
      :dialog-visible="dialogVisible"
      @close="dialogVisible = false"
      @success="changeSuccess"
    />
  </el-card>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：个人资料卡片（迁移自 Vue 2 UserCard；require 改 import.meta.glob，$get/$delete 改 request 模块）
 */
import { ref, computed, onBeforeUnmount } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Tickets, Connection } from '@element-plus/icons-vue'
import PanThumb from '@/components/PanThumb/index.vue'
import Avatar from './Avatar.vue'
import request from '@/utils/request'
import { useUserStore } from '@/store/modules/account'

const { t } = useI18n()
const userStore = useUserStore()

const myAvatar = ref<any>(null)
const dialogVisible = ref(false)
const socialLoginUrl = `${import.meta.env.VITE_APP_BASE_API}/authority/social/login`
const logo = ref([
  { img: 'gitee.png', name: 'gitee', bind: false, radius: true },
  { img: 'github.png', name: 'github', bind: false, radius: true },
  {
    img: 'tencent_cloud.png',
    name: 'tencent_cloud',
    bind: false,
    radius: true
  },
  { img: 'qq.png', name: 'qq', bind: false, radius: false },
  { img: 'dingtalk.png', name: 'dingtalk', bind: false, radius: true },
  { img: 'microsoft.png', name: 'microsoft', bind: false, radius: false }
])
const oauthType = ref('')
const page = {
  width: window.screen.width * 0.5,
  height: window.screen.height * 0.5
}

const user = computed(() => userStore.user || {})

const avatarModules = import.meta.glob('@/assets/avatar/*')
const logoModules = import.meta.glob('@/assets/logo/*')

const avatar = computed(() => {
  const avatarVal = user.value.avatar
  if (!avatarVal) {
    const file = Object.keys(avatarModules).find((f) => f.endsWith('/default.jpg'))
    return file ? (avatarModules[file] as any) : ''
  }
  if (avatarVal.startsWith('http://') || avatarVal.startsWith('https://')) {
    return avatarVal
  }
  const file = Object.keys(avatarModules).find((f) => f.endsWith(`/${avatarVal}`))
  return file ? (avatarModules[file] as any) : ''
})

function openAvatar() {
  dialogVisible.value = true
  debugger
  myAvatar.value?.init()
}

function changeSuccess(avatar: string) {
  dialogVisible.value = false
  ElMessage({
    message: t('tips.updateSuccess'),
    type: 'success'
  })
  user.value.avatar = avatar
  userStore.setUser(user.value)
}

function resolveLogo(logo: string) {
  const file = Object.keys(logoModules).find((f) => f.endsWith(`/${logo}`))
  return file ? (logoModules[file] as any) : ''
}

function findUserConnections() {
  request.get(`auth/social/connections/${user.value.username}`).then((r: any) => {
    const data = r.data.data
    data.forEach((d: any) => {
      logo.value.forEach((l) => {
        if (l.name === d.providerName.toLowerCase()) {
          l.bind = true
        }
      })
    })
  })
}

function bind(name: string) {
  ElMessage({
    message: '待完善',
    type: 'warning'
  })
  console.log(name)
  oauthType.value = name
  // const url = `${socialLoginUrl}/${name}/bind`
  // window.open(url, 'newWindow', `height=${page.height}, width=${page.width}, top=10%, left=10%, toolbar=no, menubar=no, scrollbars=no, resizable=no,location=no, status=no`)
  // window.addEventListener('message', resolveBindResult, false)
}

function resolveBindResult(e: MessageEvent) {
  const data = e.data.data
  data.token = null
  // request.post('auth/social/bind', {
  //   ...data,
  //   bindUsername: user.value.username
  // }).then((r) => {
  //   logo.value.forEach((l) => {
  //     if (l.name === oauthType.value) {
  //       l.bind = true
  //     }
  //   })
  //   ElMessage({
  //     message: t('common.bindSuccess'),
  //     type: 'success'
  //   })
  // })
}

function unbind(name: string) {
  ElMessageBox.confirm(t('common.confirmUnbind'), t('common.tips'), {
    confirmButtonText: t('common.confirm'),
    cancelButtonText: t('common.cancel'),
    type: 'warning'
  })
    .then(() => {
      request.delete('auth/social/unbind', {
        bindUsername: user.value.username,
        oauthType: name
      }).then(() => {
        logo.value.forEach((l) => {
          if (l.name === name) {
            l.bind = false
          }
        })
        ElMessage({
          message: t('common.unbindSuccess'),
          type: 'success'
        })
      })
    })
    .catch(() => {})
}

onBeforeUnmount(() => {
  window.removeEventListener('message', resolveBindResult)
})
</script>

<style lang="scss" scoped>
.box-center {
  margin: 0 auto;
  display: table;
}

.text-muted {
  color: #777;
}

.user-profile {
  .user-name {
    font-weight: bold;
  }

  .box-center {
    padding-top: 10px;
  }

  .user-role {
    padding-top: 10px;
    font-weight: 400;
    font-size: 14px;
  }

  .box-social {
    padding-top: 30px;

    .el-table {
      border-top: 1px solid #dfe6ec;
    }
  }

  .user-follow {
    padding-top: 20px;
  }
}

.user-bio {
  margin-top: 20px;
  color: #606266;

  span {
    padding-left: 4px;
  }
  .logo-wrapper {
    display: inline-block;
    margin: 10px 0;
    img {
      width: 1.4rem;
      display: inline-block;
      margin: 0 0.6rem;
      cursor: pointer;
      &.unbind {
        -webkit-filter: grayscale(100%);
        -moz-filter: grayscale(100%);
        -o-filter: grayscale(100%);
        filter: grayscale(100%);
      }
      &.radius {
        border-radius: 50%;
      }
    }
  }
  .user-bio-section {
    font-size: 14px;
    padding: 15px 0;

    .user-bio-section-header {
      border-bottom: 1px solid #dfe6ec;
      padding-bottom: 10px;
      margin-bottom: 10px;
      font-weight: bold;
    }
  }
}
</style>
