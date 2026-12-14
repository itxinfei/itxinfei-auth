/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：多页签 store（vuex tagsView 模块迁 Pinia，保留 Promise 风格 actions 语义）
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface TagView {
  name?: string
  path: string
  meta?: any
  title?: string
}

export const useTagsViewStore = defineStore('tagsView', () => {
  const visitedViews = ref<TagView[]>([])
  const cachedViews = ref<string[]>([])

  function addVisitedView(view: TagView) {
    if (visitedViews.value.some((v) => v.path === view.path)) return
    visitedViews.value.push(
      Object.assign({}, view, {
        title: (view.meta && view.meta.title) || 'no-name'
      })
    )
  }
  function addCachedView(view: any) {
    if (cachedViews.value.includes(view.name)) return
    if (!view.meta || !view.meta.noCache) {
      cachedViews.value.push(view.name)
    }
  }
  function delVisitedView(view: TagView) {
    for (const [i, v] of visitedViews.value.entries()) {
      if (v.path === view.path) {
        visitedViews.value.splice(i, 1)
        break
      }
    }
  }
  function delCachedView(view: any) {
    const i = cachedViews.value.indexOf(view.name)
    if (i > -1) cachedViews.value.splice(i, 1)
  }
  function delOthersVisitedViews(view: TagView) {
    visitedViews.value = visitedViews.value.filter(
      (v) => (v.meta && v.meta.affix) || v.path === view.path
    )
  }
  function delOthersCachedViews(view: any) {
    const i = cachedViews.value.indexOf(view.name)
    if (i > -1) cachedViews.value = cachedViews.value.slice(i, i + 1)
  }
  function delAllVisitedViews() {
    // keep affix tags
    const affixTags = visitedViews.value.filter((tag) => tag.meta && tag.meta.affix)
    visitedViews.value = affixTags
  }
  function delAllCachedViews() {
    cachedViews.value = []
  }
  function updateVisitedView(view: TagView) {
    for (let v of visitedViews.value) {
      if (v.path === view.path) {
        v = Object.assign(v, view)
        break
      }
    }
  }

  // vuex actions 均为 Promise 风格，存量组件 .then(...) 调用保持兼容
  function addView(view: any) {
    addVisitedView(view)
    addCachedView(view)
  }
  function delView(view: any) {
    return new Promise((resolve) => {
      delVisitedView(view)
      delCachedView(view)
      resolve({
        visitedViews: [...visitedViews.value],
        cachedViews: [...cachedViews.value]
      })
    })
  }
  function delOthersViews(view: any) {
    return new Promise((resolve) => {
      delOthersVisitedViews(view)
      delOthersCachedViews(view)
      resolve({
        visitedViews: [...visitedViews.value],
        cachedViews: [...cachedViews.value]
      })
    })
  }
  function delAllViews(view: any) {
    return new Promise((resolve) => {
      delAllVisitedViews()
      delAllCachedViews()
      resolve({
        visitedViews: [...visitedViews.value],
        cachedViews: [...cachedViews.value]
      })
    })
  }

  return {
    visitedViews,
    cachedViews,
    addView,
    addVisitedView,
    addCachedView,
    delView,
    delVisitedView,
    delCachedView,
    delOthersViews,
    delOthersVisitedViews,
    delOthersCachedViews,
    delAllViews,
    delAllVisitedViews,
    delAllCachedViews,
    updateVisitedView
  }
})
