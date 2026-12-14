/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：HTTP 请求层（迁移自 Vue 2 utils/request.js：form-urlencoded 主通道 + refresh token 自动续期）
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, getRefreshToken, getExpireTime } from '@/utils/auth'
import { useUserStore } from '@/store/modules/account'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 10000,
  responseType: 'json',
  validateStatus(status) {
    return status === 200
  }
})

const refresh_service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 10000,
  responseType: 'json',
  validateStatus(status) {
    return status === 200
  }
})

service.interceptors.request.use(
  async (config) => {
    let _config = config
    try {
      const expireTime = getExpireTime()
      if (expireTime) {
        const left = expireTime - new Date().getTime()
        const refreshToken = getRefreshToken()
        if (left < 5 * 60 * 1000 && refreshToken) {
          _config = await queryRefreshToken(_config, refreshToken)
        } else {
          if (getToken()) {
            _config.headers['Authorization'] = 'bearer ' + getToken()
          }
        }
      }
    } catch (e) {
      console.error(e)
    }
    return _config
  },
  (error) => {
    console.log(error)
    return Promise.reject(error)
  }
)

// response interceptor
service.interceptors.response.use(
  (config) => {
    return config
  },
  (error) => {
    if (error.response) {
      const errorMessage =
        error.response.data === null
          ? '系统内部异常，请联系网站管理员'
          : error.response.data.message
      switch (error.response.status) {
        case 404:
          ElMessage({
            message: '很抱歉，资源未找到',
            type: 'error',
            duration: 5 * 1000
          })
          break
        case 403:
          ElMessage({
            message: '很抱歉，您暂无该操作权限',
            type: 'error',
            duration: 5 * 1000
          })
          break
        case 401:
          ElMessage({
            message: '很抱歉，认证已失效，请重新登录',
            type: 'error',
            duration: 5 * 1000
          })
          break
        default:
          if (errorMessage) {
            ElMessage({
              message: errorMessage,
              type: 'error',
              duration: 5 * 1000
            })
          }
          break
      }
    }
    return Promise.reject(error)
  }
)

const request = {
  refresh(url: string, params: any) {
    params['grant_type'] = 'refresh_token'
    return refresh_service.post(url, params, {
      transformRequest: [(params) => tansParams(params)],
      headers: {
        Authorization: 'Basic ZmViczoxMjM0NTY='
      }
    })
  },
  login(url: string, params: any) {
    params['grant_type'] = 'password'
    return service.post(url, params, {
      transformRequest: [(params) => tansParams(params)],
      headers: {
        Authorization: 'Basic ZmViczoxMjM0NTY='
      }
    })
  },
  post(url: string, params: any) {
    return service.post(url, params, {
      transformRequest: [(params) => tansParams(params)],
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      }
    })
  },
  put(url: string, params: any) {
    return service.put(url, params, {
      transformRequest: [(params) => tansParams(params)],
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      }
    })
  },
  get(url: string, params?: any) {
    let _params = ''
    if (Object.is(params, undefined)) {
      _params = ''
    } else {
      _params = '?'
      for (const key in params) {
        if (Object.prototype.hasOwnProperty.call(params, key) && params[key] !== null) {
          _params += `${key}=${params[key]}&`
        }
      }
    }
    return service.get(`${url}${_params}`)
  },
  delete(url: string, params?: any) {
    let _params = ''
    if (Object.is(params, undefined)) {
      _params = ''
    } else {
      _params = '?'
      for (const key in params) {
        if (Object.prototype.hasOwnProperty.call(params, key) && params[key] !== null) {
          _params += `${key}=${params[key]}&`
        }
      }
    }
    return service.delete(`${url}${_params}`)
  },
  download(url: string, params: any, filename: string) {
    NProgress.start()
    return service
      .post(url, params, {
        transformRequest: [(params) => tansParams(params)],
        responseType: 'blob'
      })
      .then((r) => {
        const content = r.data
        const blob = new Blob([content])
        if ('download' in document.createElement('a')) {
          const elink = document.createElement('a')
          elink.download = filename
          elink.style.display = 'none'
          elink.href = URL.createObjectURL(blob)
          document.body.appendChild(elink)
          elink.click()
          URL.revokeObjectURL(elink.href)
          document.body.removeChild(elink)
        } else {
          ;(window.navigator as any).msSaveBlob(blob, filename)
        }
        NProgress.done()
      })
      .catch((r) => {
        console.error(r)
        NProgress.done()
        ElMessage({
          message: '下载失败',
          type: 'error',
          duration: 5 * 1000
        })
      })
  },
  upload(url: string, params: any) {
    return service.post(url, params, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}

function tansParams(params: any) {
  let result = ''
  Object.keys(params).forEach((key) => {
    if (!Object.is(params[key], undefined) && !Object.is(params[key], null)) {
      result += encodeURIComponent(key) + '=' + encodeURIComponent(params[key]) + '&'
    }
  })
  return result
}

async function queryRefreshToken(config: any, refreshToken: string) {
  const result = await request.refresh('authority/anno/login', {
    refresh_token: refreshToken
  })
  if (result.status === 200) {
    saveData(result.data)
    config.headers['Authorization'] = 'bearer ' + getToken()
  }
  return config
}

function saveData(data: any) {
  const userStore = useUserStore()
  userStore.setAccessToken(data.access_token)
  userStore.setRefreshToken(data.refresh_token)
  const current = new Date()
  const expireTime = current.setTime(current.getTime() + 1000 * data.expires_in)
  userStore.setExpireTime(expireTime)
}

export default request

// 演示模式需要拿到 axios 实例本体，把 adapter 换成假数据应答
export { service as requestInstance }
