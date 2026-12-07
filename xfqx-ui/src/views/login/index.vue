<template>
  <div class="login-container">
    <section class="login-brand">
      <div class="brand-line">
        <span class="brand-glyph">QX</span>
        <span class="brand-text">
          <b>心飞权限</b>
          <i>XFQX ACCESS</i>
        </span>
      </div>
      <h1>用户、角色、菜单、数据范围，一套底座</h1>
      <p>网关统一鉴权，业务服务只认透传身份；新业务接进来只配菜单和接口。</p>
      <ul class="brand-points">
        <li>四级权限粒度：菜单、按钮、接口、数据范围</li>
        <li>令牌短周期 + 续期，登出即进黑名单</li>
        <li>登录、授权变更、越权拒绝三类日志分开留痕</li>
      </ul>
    </section>

    <el-form
      ref="loginFormRef"
      :model="loginForm"
      :rules="rules"
      autocomplete="off"
      class="login-form"
      label-position="left"
    >
      <div class="title-container">
        <span class="form-title">登录控制台</span>
        <span class="form-sub">演示环境 · 账号已预填</span>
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
          <span v-if="isDemo" class="code-demo">免验证码</span>
          <img v-else :src="imageCode" alt="验证码" class="code-image" @click="getCodeImage" />
        </el-form-item>
        <el-button
          :loading="loading"
          class="login-btn"
          type="primary"
          @click.prevent="handleLogin"
        >{{ $t("login.logIn") }}</el-button>
      </span>
      <span class="login-footer">© 2026 心飞软件 · 心飞权限 XFQX</span>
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
const isDemo = import.meta.env.VITE_DEMO === 'true'
const login = reactive({ type: 'up' })
const loginForm = reactive({
  // 演示站预填 admin / 123456（验证码在演示环境不校验）
  account: isDemo ? 'admin' : '',
  password: isDemo ? '123456' : '',
  tenant: '0000',
  code: isDemo ? '1234' : ''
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
// 分栏登录：左侧项目品牌，右侧表单；两侧各自独立居中
.login-container {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(380px, 460px);
  width: 100%;
  min-height: 100vh;

  .login-brand {
    display: flex;
    flex-direction: column;
    justify-content: center;
    gap: 18px;
    padding: 64px 8vw;
    background: #1f2733;
    color: #e5e7eb;

    .brand-line {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 8px;
    }

    .brand-glyph {
      display: grid;
      place-items: center;
      width: 44px;
      height: 44px;
      border-radius: 8px;
      background: #d92e2c;
      color: #fff;
      font: 600 16px/1 ui-monospace, monospace;
      letter-spacing: 0.04em;
    }

    .brand-text {
      display: flex;
      flex-direction: column;
      gap: 2px;

      b {
        font-size: 18px;
        font-weight: 600;
        color: #f9fafb;
      }

      i {
        font: 11px/1 ui-monospace, monospace;
        font-style: normal;
        letter-spacing: 0.16em;
        color: #9ca3af;
      }
    }

    h1 {
      margin: 0;
      font-size: 28px;
      line-height: 1.35;
      font-weight: 600;
      color: #fff;
      max-width: 520px;
    }

    p {
      margin: 0;
      max-width: 520px;
      font-size: 14px;
      line-height: 1.8;
      color: #b6bec9;
    }

    .brand-points {
      margin: 8px 0 0;
      padding: 0;
      list-style: none;
      display: grid;
      gap: 10px;

      li {
        position: relative;
        padding-left: 16px;
        font-size: 13px;
        color: #9ca3af;

        &::before {
          content: '';
          position: absolute;
          left: 0;
          top: 8px;
          width: 6px;
          height: 6px;
          border-radius: 50%;
          background: #d92e2c;
        }
      }
    }
  }

  .login-form {
    display: flex;
    flex-direction: column;
    justify-content: center;
    padding: 48px 56px;
    background: #fff;

    .title-container {
      display: flex;
      flex-direction: column;
      gap: 6px;
      margin-bottom: 26px;

      .form-title {
        font-size: 20px;
        font-weight: 600;
        color: #1f2733;
      }

      .form-sub {
        font-size: 12px;
        color: #9ca3af;
      }
    }

    .code-input {
      display: flex;
      gap: 8px;
      width: 100%;
      align-items: center;

      .el-input {
        flex: 1;
      }
    }

    .code-demo {
      height: 40px;
      display: inline-flex;
      align-items: center;
      padding: 0 10px;
      border: 1px dashed #d1d5db;
      border-radius: 4px;
      color: #9ca3af;
      font-size: 12px;
      white-space: nowrap;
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
    margin-top: 18px;
    text-align: center;
    color: #9ca3af;
    font-size: 12px;
  }
}

@media screen and (max-width: 900px) {
  .login-container {
    grid-template-columns: 1fr;

    .login-brand {
      padding: 32px 24px;
    }

    .login-form {
      padding: 32px 24px 48px;
      max-width: 460px;
      margin: 0 auto;
      width: 100%;
    }
  }
}
</style>
