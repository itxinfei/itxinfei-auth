/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：账号 store（vuex account 模块迁 Pinia：token/refresh/用户/权限/动态路由）
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import db from '@/utils/localstorage'

export const useUserStore = defineStore('account', () => {
  const accessToken = ref<string>(db.get('ACCESS_TOKEN', ''))
  const refreshToken = ref<string>(db.get('REFRESH_TOKEN', ''))
  const token = ref<string>(db.get('TOKEN', ''))
  const tenant = ref<string>(db.get('TENANT', ''))
  const expireTime = ref<number>(db.get('EXPIRE_TIME', 0))
  const user = ref<any>(db.get('USER'))
  const permissions = ref<any[]>(db.get('PERMISSIONS') || [])
  const routes = ref<any[]>(db.get('USER_ROUTER') || [])

  function setAccessToken(val: string) {
    db.save('ACCESS_TOKEN', val)
    accessToken.value = val
  }
  function setRefreshToken(val: string) {
    db.save('REFRESH_TOKEN', val)
    refreshToken.value = val
  }
  function setToken(val: string) {
    db.save('TOKEN', val)
    token.value = val
  }
  function setTenant(val: string) {
    db.save('TENANT', val)
    tenant.value = val
  }
  function setExpireTime(val: number) {
    db.save('EXPIRE_TIME', val)
    expireTime.value = val
  }
  function setUser(val: any) {
    db.save('USER', val)
    user.value = val
  }
  function setPermissions(val: any[]) {
    db.save('PERMISSIONS', val)
    permissions.value = val
  }
  function setRoutes(val: any[]) {
    db.save('USER_ROUTER', val)
    routes.value = val
  }

  return {
    accessToken,
    refreshToken,
    token,
    tenant,
    expireTime,
    user,
    permissions,
    routes,
    setAccessToken,
    setRefreshToken,
    setToken,
    setTenant,
    setExpireTime,
    setUser,
    setPermissions,
    setRoutes
  }
})
