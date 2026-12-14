/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：国际化（vue-i18n 7 迁 11 legacy 模式；词条文件 en.js/zh.js 内容原样保留）
 */
import { createI18n } from 'vue-i18n'
import db from '@/utils/localstorage'
import en from './en'
import zh from './zh'

// 迁移期兼容：存量 Vue i18n 文案仍嵌在 .js 语言包里，legacy:false 下直接当消息使用
const messages: Record<string, any> = { en, zh }

export function getLanguage() {
  const chooseLanguage = db.get('LANGUAGE', '')
  if (chooseLanguage) return chooseLanguage
  const language = (navigator.language || (navigator as any).browserLanguage || '').toLowerCase()
  const locales = Object.keys(messages)
  for (const locale of locales) {
    if (language.indexOf(locale) > -1) {
      return locale
    }
  }
  return 'zh'
}

export const i18n = createI18n({
  legacy: false,
  locale: getLanguage(),
  fallbackLocale: 'zh',
  messages
})

export default i18n
