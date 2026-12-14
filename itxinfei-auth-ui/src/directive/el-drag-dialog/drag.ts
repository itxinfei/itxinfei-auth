/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：弹窗拖拽指令（迁移自 Vue 2 bind→mounted；vnode.child.$emit 改 __vueParentComponent.emit）
 */
export default {
  mounted(el: HTMLElement) {
    const dialogHeaderEl = el.querySelector('.el-dialog__header') as HTMLElement
    const dragDom = el.querySelector('.el-dialog') as HTMLElement
    if (!dialogHeaderEl || !dragDom) return
    dialogHeaderEl.style.cssText += ';cursor:move;'
    dragDom.style.cssText += ';top:0px;'

    dialogHeaderEl.onmousedown = (e: MouseEvent) => {
      const disX = e.clientX - dialogHeaderEl.offsetLeft
      const disY = e.clientY - dialogHeaderEl.offsetTop

      const dragDomWidth = dragDom.offsetWidth
      const dragDomHeight = dragDom.offsetHeight

      const screenWidth = document.body.clientWidth
      const screenHeight = document.body.clientHeight

      const minDragDomLeft = dragDom.offsetLeft
      const maxDragDomLeft = screenWidth - dragDom.offsetLeft - dragDomWidth

      const minDragDomTop = dragDom.offsetTop
      const maxDragDomTop = screenHeight - dragDom.offsetTop - dragDomHeight

      let styL = getComputedStyle(dragDom).left
      let styT = getComputedStyle(dragDom).top

      if (styL.includes('%')) {
        styL = String(
          (document.body.clientWidth * Number(styL.replace('%', ''))) / 100
        )
        styT = String(
          (document.body.clientHeight * Number(styT.replace('%', ''))) / 100
        )
      } else {
        styL = styL.replace('px', '')
        styT = styT.replace('px', '')
      }

      document.onmousemove = function(e: MouseEvent) {
        let left = e.clientX - disX
        let top = e.clientY - disY

        if (-left > minDragDomLeft) {
          left = -minDragDomLeft
        } else if (left > maxDragDomLeft) {
          left = maxDragDomLeft
        }

        if (-top > minDragDomTop) {
          top = -minDragDomTop
        } else if (top > maxDragDomTop) {
          top = maxDragDomTop
        }

        dragDom.style.cssText += `;left:${left + Number(styL)}px;top:${top + Number(styT)}px;`

        // emit onDrag event
        ;(el as any).__vueParentComponent?.emit('dragDialog')
      }

      document.onmouseup = function() {
        document.onmousemove = null
        document.onmouseup = null
      }
    }
  }
}
