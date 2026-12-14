/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：公共字典 store（vuex common 模块迁 Pinia：系统枚举）
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import db from '@/utils/localstorage'

export const useCommonStore = defineStore('common', () => {
  const enums = ref<any>(db.get('ENUMS'))

  function setEnums(val: any) {
    db.save('ENUMS', val)
    enums.value = val
  }

  return { enums, setEnums }
})
