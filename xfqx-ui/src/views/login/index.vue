<template>
  <div class="login-container">
    <el-form
      ref="loginFormRef"
      :model="loginForm"
      :rules="rules"
      autocomplete="off"
      class="login-form"
      label-position="left"
    >
      <div class="title-container">
        <img src="/src/assets/brand/full-transparent.png" alt="" />
      </div>
      <span v-if="login.type === 'up'">
        <el-form-item v-show="isMultiTenant" prop="tenant">
          <el-input
            v-model="loginForm.tenant"
            :placeholder="$t('login.tenant')"
            autocomplete="off"
            name="tenant"
            :prefix-icon="User"
            type="text"
            class="form-item-width"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item prop="account">
          <el-input
            v-model="loginForm.account"
            :placeholder="$t('login.username')"
            autocomplete="off"
            name="account"
            :prefix-icon="User"
            type="text"
            class="form-item-width"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            :placeholder="$t('login.password')"
            :show-password="true"
            autocomplete="off"
            name="password"
            :prefix-icon="Key"
            type="password"
            class="form-item-width"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item class="code-input" prop="code">
          <el-input
            v-model="loginForm.code"
            :placeholder="$t('login.code')"
            autocomplete="off"
            name="code"
            :prefix-icon="Lock"
            type="text"
            class="form-item-width code-input"
            @keyup.enter="handleLogin"
          />
          <img :src="imageCode" alt="codeImage" class="code-image" @click="getCodeImage" />
        </el-form-item>
        <el-button
          :loading="loading"
          class="login-btn"
          type="primary"
          @click.prevent="handleLogin"
        >{{ $t("login.logIn") }}</el-button>
      </span>
      <span class="login-footer">© 2020 - 心飞物流集团</span>
    </el-form>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfqx
 * 描述：登录页（迁移自 Vue 2 login；验证码 base64、分隔布局保留）
 */
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Key, Lock } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import db from '@/utils/localstorage'
import { randomNum } from '@/utils/index'
import loginApi from '@/api/Login'
import commonApi from '@/api/Common'
import { useUserStore } from '@/store/modules/account'
import { useCommonStore } from '@/store/modules/common'

const { t } = useI18n()
const router = useRouter()
const userStore = useUserStore()

const isMultiTenant = import.meta.env.VITE_APP_IS_MULTI_TENANT === 'true'

// 是否启用多租户
const login = reactive({ type: 'up' })
const loginForm = reactive({
  account: '',
  password: '',
  tenant: '0000',
  code: ''
})
const rules = {
  account: [
    { required: true, message: t('rules.require'), trigger: 'blur' }
  ],
  tenant: [
    { required: true, message: t('rules.require'), trigger: 'blur' }
  ],
  password: [
    { required: true, message: t('rules.require'), trigger: 'blur' }
  ],
  code: [
    { required: true, message: t('rules.require'), trigger: 'blur' }
  ]
}

const loginFormRef = ref<any>(null)
const loading = ref(false)
const imageCode = ref('')
const randomId = randomNum(24, 16)

function getCodeImage() {
  loginApi.getCaptcha(randomId).then((response: any) => {
    const res = response.data
    if (res.byteLength <= 100) {
      ElMessage({ message: t('tips.systemError'), type: 'error' })
    }
    return (
      'data:image/png;base64,' +
      btoa(
        new Uint8Array(res).reduce((data, byte) => data + String.fromCharCode(byte), '')
      )
    )
  }).then((res: string) => {
    imageCode.value = res
  }).catch((e: any) => {
    if (e.toString().indexOf('429') !== -1) {
      ElMessage({ message: t('tips.tooManyRequest'), type: 'error' })
    } else {
      ElMessage({ message: t('tips.getCodeImageFailed'), type: 'error' })
    }
  })
}

function handleLogin() {
  loginFormRef.value.validate((valid: boolean) => {
    if (!valid) return
    loading.value = true
    loginForm['key'] = randomId
    loginApi.login(loginForm).then((response: any) => {
      const res = response.data
      if (res.isSuccess) {
        saveLoginData(res.data.token)
        saveUserInfo(res.data.user, res.data.permissionsList)
        loginSuccessCallback(res.data.user)
        loginApi.loginLog(res.data.user.account, t('tips.loginSuccess'))
        ElMessage({ message: t('tips.loginSuccess'), type: 'success' })
        loading.value = false
        router.push('/')
      } else {
        loading.value = false
        getCodeImage()
        userStore.setTenant(loginForm.tenant)
        loginApi.loginLog(loginForm.account, res.msg)
      }
    })
  })
}

function saveLoginData(token: any) {
  userStore.setTenant(loginForm.tenant)
  userStore.setToken(token.token)
  const current = new Date()
  const expireTime = current.setTime(current.getTime() + 1000 * token.expire)
  userStore.setExpireTime(expireTime)
}

function saveUserInfo(user: any, permissionsList: any[]) {
  userStore.setUser(user)
  userStore.setPermissions(permissionsList)
}

function loginSuccessCallback(_user: any) {
  // 登录成功后的回调：拉系统枚举缓存到 common store
  commonApi.dictionaryEnums().then((response: any) => {
    const res = response.data
    if (res.isSuccess) {
      useCommonStore().setEnums(res.data)
    }
  })
}
</script>

<style lang="scss" scoped>
// 分栏登录：左 65% 品牌，右表单；背景图只铺左栏（::before inset 0 35% 0 0）
.login-container {
  position: relative;
  display: grid;
  grid-template-columns: 65% 1fr;
  width: 100%;
  min-height: 100vh;

  &::before {
    content: '';
    position: absolute;
    inset: 0 35% 0 0;
    background: url('@/assets/background.png') center no-repeat;
    background-size: cover;
  }

  .login-form {
    position: relative;
    z-index: 1;
    grid-column: 2;
    place-self: center;
    width: 320px;
    min-height: 440px;
    padding: 36px;
    background: #fff;
    border-radius: 3px;

    .code-input {
      display: flex;
      gap: 8px;
      width: 100%;
      align-items: center;

      .el-input {
        flex: 1;
      }
    }

    .code-image {
      height: 40px;
      width: 110px;
      cursor: pointer;
      object-fit: contain;
    }

    .form-item-width {
      width: 100%;
    }

    .login-btn {
      width: 100%;
      margin-bottom: 14px;
      margin-top: 8px;
      background-image: linear-gradient(to right, #d92e2c, #f86e2b);
      border: 0;
    }
  }

  .login-footer {
    position: fixed;
    bottom: 1rem;
    width: 100%;
    text-align: center;
    color: white;
    font-size: 0.85rem;
    line-height: 1rem;
    height: 1rem;
  }
}

@media screen and (max-width: 970px) {
  .login-container {
    grid-template-columns: 1fr;

    &::before {
      inset: 0;
    }

    .login-form {
      grid-column: 1;
      max-width: 360px;
      margin: 0 auto;

      // 原品牌图 459×107 硬尺寸，窄屏会被单列顶出横向滚动
      .title-container img {
        max-width: 100%;
        height: auto;
      }
    }
  }
}
</style>
