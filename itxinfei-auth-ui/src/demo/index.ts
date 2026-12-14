/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：演示模式入口：接管两条 axios 通道，画水印与重置按钮，不连后端
 */
import axios from 'axios'
import type { AxiosAdapter, AxiosResponse } from 'axios'
import db from '@/utils/localstorage'
import { resolveDemo } from './mock'
import './demo.scss'

const wait = (ms: number) => new Promise<void>((resolve) => setTimeout(resolve, ms))

const demoAdapter: AxiosAdapter = async (config) => {
  await wait(70)
  const body = await resolveDemo(config.url || '', String(config.method || 'get'), config)
  const response: AxiosResponse = {
    data: body,
    status: 200,
    statusText: 'OK',
    headers: {},
    config: config as any
  }
  return response
}

function paintBadge() {
  document.title = document.title.replace(/\s·\s演示$/, '') + ' · 演示'

  const watermark = document.createElement('div')
  watermark.className = 'demo-watermark'
  watermark.setAttribute('aria-hidden', 'true')
  for (let i = 0; i < 36; i += 1) {
    const item = document.createElement('span')
    item.textContent = '演示环境 · 心飞软件'
    watermark.appendChild(item)
  }

  const reset = document.createElement('button')
  reset.type = 'button'
  reset.className = 'demo-reset'
  reset.textContent = '重置演示数据'
  reset.addEventListener('click', () => {
    if (!window.confirm('会清空你在演示站里做过的改动，恢复出厂样例，确定重置？')) return
    localStorage.clear()
    window.location.hash = '/login'
    window.location.reload()
  })

  document.body.append(watermark, reset)
}

/** 开启演示：接管请求、清掉旧会话，访客每次进来先落登录页（账号密码已预填） */
export async function installDemo() {
  axios.defaults.adapter = demoAdapter
  const { requestInstance } = await import('@/utils/request')
  requestInstance.defaults.adapter = demoAdapter
  db.remove('TOKEN')
  db.remove('USER')

  if (document.body) {
    paintBadge()
  } else {
    document.addEventListener('DOMContentLoaded', paintBadge, { once: true })
  }
}