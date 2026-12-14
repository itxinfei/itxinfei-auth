/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：localStorage 包装（迁移自 Vue 2 utils/localstorage.js，键名不变）
 */
const db = {
  save(key: string, value: any) {
    localStorage.setItem(key, JSON.stringify(value))
  },
  get(key: string, defaultValue: any = {}) {
    return JSON.parse(localStorage.getItem(key)) || defaultValue
  },
  remove(key: string) {
    localStorage.removeItem(key)
  },
  clear() {
    localStorage.clear()
  }
}

export default db
