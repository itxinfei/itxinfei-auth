/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：SVG 图标名清单（require.context → import.meta.glob）
 */
const modules = import.meta.glob('/src/icons/svg/*.svg', {
  query: '?raw',
  import: 'default'
})

const re = /\/(.+)\.svg$/

const svgIcons = Object.keys(modules).map((i) => {
  return i.match(re)?.[1] || ''
})

export default svgIcons
