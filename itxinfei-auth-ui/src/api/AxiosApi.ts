/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：HTTP 请求通道（迁移自 Vue 2 AxiosApi.js：token/tenant 头 + isError 分发；与 request.ts 的 form-urlencoded 通道并存）
 */
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import db from '@/utils/localstorage'

// 请求添加条件，如token
axios.interceptors.request.use(
  (config) => {
    config.headers.token = db.get('TOKEN', '')
    config.headers.tenant = db.get('TENANT', '')
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 接口返回处理
axios.interceptors.response.use(
  (response) => {
    return response
  },
  (error) => {
    return Promise.reject(error)
  }
)

function handleError(error: any, reject: (reason?: any) => void) {
  if (error.code === 'ECONNABORTED') {
    ElMessage({
      message: '请求超时'
    })
  } else if (error.response && error.response.data) {
    ElMessage({
      message: error.response.data
    })
  } else if (error.message) {
    ElMessage({
      message: error.message
    })
  }
  reject(error)
}

function handleSuccess(res: any, resolve: (value?: any) => void) {
  if (res.data.isError) {
    // 未登录
    if (res.data.code === 40001) {
      ElMessageBox.alert(res.data.msg, '提醒', {
        confirmButtonText: '确定',
        callback: () => {
          window.location.hash = '/login'
        }
      })
    } else {
      ElMessage.error(res.data.msg)
    }
  }
  resolve(res)
}

// http请求
const httpServer = (opts: any) => {
  // 公共参数
  const publicParams = {
    ts: Date.now()
  }

  // http默认配置
  const method = opts.method.toUpperCase()
  const httpDefaultOpts: any = {
    method,
    baseURL: import.meta.env.VITE_APP_PROD_REQUEST_DOMAIN_PREFIX + import.meta.env.VITE_APP_BASE_API,
    url: opts.url,
    responseType: opts.responseType || '',
    timeout: 20000
  }

  const dataRequest = ['PUT', 'POST', 'PATCH']
  if (dataRequest.includes(method)) {
    httpDefaultOpts.data = opts.data || {}
  } else {
    httpDefaultOpts.params = {
      ...publicParams,
      ...(opts.data || {})
    }
  }

  // formData转换
  if (opts.formData) {
    httpDefaultOpts.transformRequest = [
      (data: any) => {
        const formData = new FormData()
        if (data) {
          Object.entries(data).forEach((item) => {
            formData.append(item[0], item[1] as any)
          })
        }
        return formData
      }
    ]
  }

  const promise = new Promise((resolve, reject) => {
    axios(httpDefaultOpts)
      .then((response) => {
        handleSuccess(response, resolve)
      })
      .catch((error) => {
        handleError(error, reject)
      })
  })
  return promise
}

export default httpServer
