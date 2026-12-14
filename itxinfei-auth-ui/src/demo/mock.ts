/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：演示模式假数据应答（不连后端；字段与 views 里 el-table 的 prop 一一对应）
 */
import type { AxiosRequestConfig } from 'axios'

type Row = Record<string, any>

const pad = (n: number) => String(n).padStart(2, '0')

function time(dayOffset: number, h = 9, m = 20) {
  const d = new Date()
  d.setDate(d.getDate() - dayOffset)
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(h)}:${pad(m)}:${pad((dayOffset * 7) % 60)}`
}

function id(prefix: string, i: number) {
  return `${prefix}${String(1000 + i)}`
}

/* ---------------- 账号与角色 ---------------- */

const ACCOUNT = {
  id: 'u1001',
  account: 'admin',
  name: '心飞管理员',
  avatar: '',
  sex: { code: '1', desc: '男' },
  phone: '138****6621',
  email: 'admin@itxinfei-auth.demo',
  orgName: '心飞软件 / 平台研发部',
  stationName: '平台架构师',
  status: { code: '1', desc: '启用' },
  createTime: time(420)
}

const PERMISSIONS = ['*:*:*']

const ROLES = [
  { id: 'r1', code: 'SUPER_ADMIN', name: '超级管理员', describe: '拥有全部菜单与接口权限，可管理租户', createTime: time(420), userCount: 3 },
  { id: 'r2', code: 'SYSTEM_ADMIN', name: '系统管理员', describe: '维护用户、机构、岗位与系统参数', createTime: time(389), userCount: 8 },
  { id: 'r3', code: 'SECURITY_AUDIT', name: '安全审计员', describe: '只读登录日志、操作日志与越权记录', createTime: time(356), userCount: 4 },
  { id: 'r4', code: 'APP_DEVELOPER', name: '应用开发者', describe: '注册应用、申请接口权限、查看调用量', createTime: time(301), userCount: 12 },
  { id: 'r5', code: 'DEPT_MANAGER', name: '部门主管', describe: '按部门范围查看本部门用户与数据', createTime: time(268), userCount: 21 },
  { id: 'r6', code: 'SMS_OPERATOR', name: '短信运营', describe: '维护短信模板与发送记录', createTime: time(214), userCount: 5 },
  { id: 'r7', code: 'FILE_ADMIN', name: '附件管理员', describe: '查看与清理业务附件', createTime: time(187), userCount: 2 },
  { id: 'r8', code: 'READONLY', name: '只读观察员', describe: '仅可查看列表与详情，无写操作', createTime: time(152), userCount: 17 },
  { id: 'r9', code: 'TENANT_OWNER', name: '租户管理员', describe: '租户内全量权限，不含跨租户操作', createTime: time(121), userCount: 6 },
  { id: 'r10', code: 'API_GATEWAY', name: '网关运维', describe: '限流规则、路由与服务注册管理', createTime: time(96), userCount: 4 },
  { id: 'r11', code: 'DATA_STEWARD', name: '数据管理员', describe: '字典、机构、岗位等基础数据维护', createTime: time(63), userCount: 9 },
  { id: 'r12', code: 'MESSAGE_ADMIN', name: '消息管理员', describe: '站内消息群发与已读统计', createTime: time(28), userCount: 3 }
]

/* ---------------- 菜单树（同时用于侧边栏路由） ---------------- */

const MENU_TREE = [
  { id: 'm1', parentId: '0', name: '工作台', code: 'dashboard', path: '/dashboard', icon: '', component: 'Layout', isEnable: true, isPublic: false, sortValue: 1, group: '工作台', describe: '登录后的首页看板', children: [
    { id: 'm101', parentId: 'm1', name: '工作台', code: 'dashboard:index', path: 'index', icon: '', component: 'dashboard/index', isEnable: true, isPublic: false, sortValue: 1, group: '工作台', describe: '指标卡与趋势图' }
  ] },
  { id: 'm2', parentId: '0', name: '用户中心', code: 'user', path: '/user', icon: '', component: 'Layout', isEnable: true, isPublic: false, sortValue: 2, group: '用户中心', describe: '用户、机构、岗位', children: [
    { id: 'm201', parentId: 'm2', name: '用户管理', code: 'user:list', path: 'user', icon: '', component: 'itxinfei-auth/user/user/Index', isEnable: true, isPublic: false, sortValue: 1, group: '用户中心', describe: '账号列表、分配角色、重置密码' },
    { id: 'm202', parentId: 'm2', name: '机构管理', code: 'org:list', path: 'org', icon: '', component: 'itxinfei-auth/user/org/Index', isEnable: true, isPublic: false, sortValue: 2, group: '用户中心', describe: '部门树维护' },
    { id: 'm203', parentId: 'm2', name: '岗位管理', code: 'station:list', path: 'station', icon: '', component: 'itxinfei-auth/user/station/Index', isEnable: true, isPublic: false, sortValue: 3, group: '用户中心', describe: '岗位维护' }
  ] },
  { id: 'm3', parentId: '0', name: '权限管理', code: 'auth', path: '/auth', icon: '', component: 'Layout', isEnable: true, isPublic: false, sortValue: 3, group: '权限管理', describe: '角色与菜单权限', children: [
    { id: 'm301', parentId: 'm3', name: '角色管理', code: 'role:list', path: 'role', icon: '', component: 'itxinfei-auth/auth/role/Index', isEnable: true, isPublic: false, sortValue: 1, group: '权限管理', describe: '角色、数据范围、绑定用户' },
    { id: 'm302', parentId: 'm3', name: '菜单权限', code: 'menu:list', path: 'menu', icon: '', component: 'itxinfei-auth/auth/menu/Index', isEnable: true, isPublic: false, sortValue: 2, group: '权限管理', describe: '菜单树、按钮、接口授权' }
  ] },
  { id: 'm4', parentId: '0', name: '基础数据', code: 'base', path: '/base', icon: '', component: 'Layout', isEnable: true, isPublic: false, sortValue: 4, group: '基础数据', describe: '字典与枚举', children: [
    { id: 'm401', parentId: 'm4', name: '字典管理', code: 'dict:list', path: 'dict', icon: '', component: 'itxinfei-auth/base/dict/Dictionary', isEnable: true, isPublic: false, sortValue: 1, group: '基础数据', describe: '字典分类维护' },
    { id: 'm402', parentId: 'm4', name: '字典项', code: 'dictItem:list', path: 'dictItem', icon: '', component: 'itxinfei-auth/base/dict/DictionaryItem', isEnable: true, isPublic: false, sortValue: 2, group: '基础数据', describe: '字典项维护' }
  ] },
  { id: 'm5', parentId: '0', name: '开发者工具', code: 'developer', path: '/developer', icon: '', component: 'Layout', isEnable: true, isPublic: false, sortValue: 5, group: '开发者工具', describe: '应用、接口、日志', children: [
    { id: 'm501', parentId: 'm5', name: '应用管理', code: 'app:list', path: 'application', icon: '', component: 'itxinfei-auth/developer/application/Index', isEnable: true, isPublic: false, sortValue: 1, group: '开发者工具', describe: '接入应用与密钥' },
    { id: 'm502', parentId: 'm5', name: '接口清单', code: 'api:list', path: 'systemApi', icon: '', component: 'itxinfei-auth/developer/systemApi/Index', isEnable: true, isPublic: false, sortValue: 2, group: '开发者工具', describe: '接口授权与开放状态' },
    { id: 'm503', parentId: 'm5', name: '登录日志', code: 'loginLog:list', path: 'loginLog', icon: '', component: 'itxinfei-auth/developer/loginLog/Index', isEnable: true, isPublic: false, sortValue: 3, group: '开发者工具', describe: '登录成功与失败记录' },
    { id: 'm504', parentId: 'm5', name: '操作日志', code: 'optLog:list', path: 'optLog', icon: '', component: 'itxinfei-auth/developer/optLog/Index', isEnable: true, isPublic: false, sortValue: 4, group: '开发者工具', describe: '写操作留痕' }
  ] },
  { id: 'm6', parentId: '0', name: '附件与消息', code: 'content', path: '/content', icon: '', component: 'Layout', isEnable: true, isPublic: false, sortValue: 6, group: '附件与消息', describe: '附件、消息、短信', children: [
    { id: 'm601', parentId: 'm6', name: '附件管理', code: 'attachment:list', path: 'attachment', icon: '', component: 'itxinfei-auth/file/attachment/Index', isEnable: true, isPublic: false, sortValue: 1, group: '附件与消息', describe: '上传记录与下载' },
    { id: 'm602', parentId: 'm6', name: '我的消息', code: 'msg:mine', path: 'myMsgs', icon: '', component: 'itxinfei-auth/msgs/myMsgs/Index', isEnable: true, isPublic: false, sortValue: 2, group: '附件与消息', describe: '站内消息收件箱' },
    { id: 'm603', parentId: 'm6', name: '发送消息', code: 'msg:send', path: 'sendMsgs', icon: '', component: 'itxinfei-auth/msgs/sendMsgs/Index', isEnable: true, isPublic: false, sortValue: 3, group: '附件与消息', describe: '按用户或角色群发' },
    { id: 'm604', parentId: 'm6', name: '短信模板', code: 'smsTemplate:list', path: 'smsTemplate', icon: '', component: 'itxinfei-auth/sms/template/Index', isEnable: true, isPublic: false, sortValue: 4, group: '附件与消息', describe: '渠道与模板维护' },
    { id: 'm605', parentId: 'm6', name: '短信记录', code: 'smsRecord:list', path: 'smsManage', icon: '', component: 'itxinfei-auth/sms/manage/Index', isEnable: true, isPublic: false, sortValue: 5, group: '附件与消息', describe: '发送状态与草稿' }
  ] }
]

/* ---------------- 列表数据 ---------------- */

const USERS = Array.from({ length: 14 }).map((_, i) => ({
  id: `u${1001 + i}`,
  account: i === 0 ? 'admin' : ['zhangwei', 'liyan', 'wangqiang', 'chenjing', 'liuyang', 'zhaomin', 'sunlu', 'zhouyu', 'wuxin', 'xuting', 'heming', 'guofan', 'mali'][i - 1],
  name: i === 0 ? '心飞管理员' : ['张伟', '李燕', '王强', '陈静', '刘洋', '赵敏', '孙璐', '周宇', '吴欣', '徐婷', '何明', '郭凡', '马丽'][i - 1],
  avatar: '',
  sex: { code: i % 3 === 0 ? '2' : '1', desc: i % 3 === 0 ? '女' : '男' },
  phone: `13${8 + (i % 2)}****${String(6600 + i * 7).slice(-4)}`,
  email: `user${i + 1}@itxinfei-auth.demo`,
  orgName: ['平台研发部', '产品设计部', '安全合规部', '客户成功部'][i % 4],
  stationName: ['平台架构师', '后端工程师', '前端工程师', '安全审计员', '产品经理'][i % 5],
  roleName: ROLES[i % ROLES.length].name,
  status: { code: i % 7 === 6 ? '0' : '1', desc: i % 7 === 6 ? '停用' : '启用' },
  createTime: time(400 - i * 17)
}))

const ORGS = [
  { id: 'o1', parentId: '0', name: '心飞软件', abbreviation: 'XFRJ', describe: '总部', status: { code: '1', desc: '启用' }, sortValue: 1 },
  { id: 'o2', parentId: 'o1', name: '平台研发部', abbreviation: 'PTYF', describe: '权限底座、网关与公共组件', status: { code: '1', desc: '启用' }, sortValue: 1 },
  { id: 'o3', parentId: 'o1', name: '产品设计部', abbreviation: 'CPSJ', describe: '后台交互与设计规范', status: { code: '1', desc: '启用' }, sortValue: 2 },
  { id: 'o4', parentId: 'o1', name: '安全合规部', abbreviation: 'AQHG', describe: '审计、等保与数据合规', status: { code: '1', desc: '启用' }, sortValue: 3 },
  { id: 'o5', parentId: 'o1', name: '客户成功部', abbreviation: 'KHCH', describe: '接入支持与培训', status: { code: '1', desc: '启用' }, sortValue: 4 },
  { id: 'o6', parentId: 'o1', name: '武汉交付中心', abbreviation: 'WHJF', describe: '华中区域交付', status: { code: '1', desc: '启用' }, sortValue: 5 },
  { id: 'o7', parentId: 'o2', name: '网关组', abbreviation: 'W G', describe: '网关、限流、鉴权链路', status: { code: '1', desc: '启用' }, sortValue: 1 },
  { id: 'o8', parentId: 'o2', name: '权限组', abbreviation: 'QXZ', describe: 'RBAC、数据范围', status: { code: '1', desc: '启用' }, sortValue: 2 },
  { id: 'o9', parentId: 'o2', name: '前端组', abbreviation: 'Q D', describe: '管理端与组件库', status: { code: '1', desc: '启用' }, sortValue: 3 },
  { id: 'o10', parentId: 'o6', name: '运维组', abbreviation: 'YWZ', describe: '发布与监控', status: { code: '0', desc: '停用' }, sortValue: 1 }
]

const STATIONS = ['平台架构师', '后端工程师', '前端工程师', '安全审计员', '产品经理', '测试工程师', '运维工程师', '项目经理', '数据管理员', '技术支持', 'UI 设计师', '解决方案顾问']
  .map((name, i) => ({
    id: id('s', i),
    name,
    describe: ['负责权限底座整体架构', '网关与服务端开发', '管理端页面开发', '权限审计与合规检查', '后台交互设计', '回归与自动化测试', '发布与监控', '接入项目交付', '字典与基础数据', '接入方答疑', '视觉与规范', '方案设计'][i],
    createTime: time(380 - i * 23)
  }))

const APIS = [
  ['USER_PAGE', '用户分页', '/authority/user/page', 'GET', 'authority-service'],
  ['ROLE_PAGE', '角色分页', '/authority/role/page', 'GET', 'authority-service'],
  ['ROLE_AUTH', '角色授权', '/authority/role/authority', 'PUT', 'authority-service'],
  ['MENU_TREE', '菜单树', '/authority/menu/tree', 'GET', 'authority-service'],
  ['ORG_TREE', '机构树', '/authority/org/tree', 'GET', 'authority-service'],
  ['LOGIN_LOG', '登录日志', '/authority/loginLog/page', 'GET', 'authority-service'],
  ['OPT_LOG', '操作日志', '/authority/optLog/page', 'GET', 'authority-service'],
  ['APP_PAGE', '应用分页', '/authority/application/page', 'GET', 'authority-service'],
  ['DICT_ENUM', '字典型枚举', '/gate/dictionary/enums', 'GET', 'gateway-service'],
  ['FILE_UPLOAD', '附件上传', '/file/attachment/upload', 'POST', 'file-service'],
  ['MSG_SEND', '消息群发', '/msgs/msgsCenterInfo', 'POST', 'msgs-service'],
  ['SMS_TEMPLATE', '短信模板', '/msgs/smsTemplate/page', 'GET', 'msgs-service']
].map((r, i) => ({
  id: id('api', i),
  code: r[0],
  name: r[1],
  describe: `${r[1]}接口，由网关统一鉴权后转发`,
  requestMethod: r[3],
  contentType: 'application/x-www-form-urlencoded',
  serviceId: r[4],
  path: r[2],
  status: { code: i % 9 === 8 ? '0' : '1', desc: i % 9 === 8 ? '停用' : '启用' },
  isAuth: i % 4 !== 3,
  isOpen: i % 5 === 0,
  className: `com.itxinfei-auth.web.controller.${r[0].split('_')[0].toLowerCase()}.Controller`
}))

const APPS = [
  ['itxinfei-auth-admin', '权限管理后台', 'https://itxinfei-auth.pages.dev'],
  ['itxinfei-logistics-admin', '物流管理后台', 'https://itxinfei-logistics.pages.dev'],
  ['itxinfei-takeout-admin', '外卖管理后台', 'https://itxinfei-takeout.pages.dev'],
  ['itxinfei-wms-admin', '仓储管理后台', 'https://itxinfei-wms.pages.dev'],
  ['itxinfei-housekeeping-admin', '家政管理后台', 'https://itxinfei-housekeeping.pages.dev'],
  ['itxinfei-onsite-merchant', '到店商户端', 'https://itxinfei-onsite.pages.dev'],
  ['itxinfei-news-admin', '台球管理后台', 'https://itxinfei-news.pages.dev'],
  ['itxinfei-catering-admin', '餐饮管理后台', 'https://itxinfei-catering.pages.dev'],
  ['itxinfei-health-admin', '健康管理后台', 'https://itxinfei-health.pages.dev'],
  ['itxinfei-finance-admin', '金融管理后台', 'https://itxinfei-finance.pages.dev'],
  ['itxinfei-eldercare-admin', '养老管理后台', 'https://itxinfei-eldercare.pages.dev'],
  ['itxinfei-callcenter-admin', '环境管理后台', 'https://itxinfei-callcenter.pages.dev']
].map((r, i) => ({
  id: id('app', i),
  appKey: `xf${String(100200 + i * 37)}`,
  name: r[1],
  className: r[0],
  website: r[2],
  appType: { code: i % 3 === 0 ? '2' : '1', desc: i % 3 === 0 ? '移动端' : 'Web 端' },
  status: { code: i % 8 === 7 ? '0' : '1', desc: i % 8 === 7 ? '停用' : '启用' },
  describe: `接入 ${r[0]}，走网关统一鉴权`
}))

const LOGIN_LOGS = Array.from({ length: 16 }).map((_, i) => ({
  id: id('ll', i),
  userName: USERS[i % USERS.length].account,
  requestIp: `192.168.20.${30 + i}`,
  browser: ['Chrome', 'Edge', 'Firefox', 'Safari'][i % 4],
  browserVersion: ['131.0', '130.0', '129.0', '18.1'][i % 4],
  operatingSystem: ['Windows 11', 'macOS 15', 'Windows 10', 'Ubuntu 24.04'][i % 4],
  location: ['湖北 武汉', '湖北 黄冈', '北京', '广东 深圳'][i % 4],
  createTime: time(i, 8 + (i % 10), 12 + (i % 40)),
  description: i % 6 === 5 ? '密码错误，已记入失败次数' : '登录成功'
}))

const OPT_LOGS = Array.from({ length: 15 }).map((_, i) => ({
  id: id('ol', i),
  userName: USERS[(i + 2) % USERS.length].account,
  requestUri: ['/authority/role/authority', '/authority/user', '/authority/menu', '/authority/org', '/file/attachment'][i % 5],
  httpMethod: ['PUT', 'POST', 'DELETE', 'POST', 'GET'][i % 5],
  requestIp: `192.168.20.${40 + i}`,
  description: ['保存角色授权', '新增用户', '删除菜单节点', '调整机构排序', '下载附件'][i % 5],
  type: { code: '1', desc: '写操作' },
  actionMethod: ['saveAuthority', 'addUser', 'removeMenu', 'sortOrg', 'download'][i % 5],
  startTime: time(i, 9 + (i % 8), 5 + i),
  consumingTime: 40 + i * 13,
  ua: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/131.0'
}))

const DICTS = Array.from({ length: 12 }).map((_, i) => {
  const codes = ['user_sex', 'user_status', 'role_type', 'menu_type', 'log_type', 'msg_type', 'sms_channel', 'file_type', 'app_type', 'org_status', 'station_level', 'audit_result']
  const names = ['用户性别', '用户状态', '角色类型', '菜单类型', '日志类型', '消息类型', '短信渠道', '附件类型', '应用类型', '机构状态', '岗位级别', '审计结果']
  return { id: id('d', i), code: codes[i], name: names[i], describe: `${names[i]}字典`, createTime: time(360 - i * 21) }
})

const DICT_ITEMS = Array.from({ length: 13 }).map((_, i) => ({
  id: id('di', i),
  code: `item_${i + 1}`,
  name: ['启用', '停用', '男', '女', '未知', 'Web 端', '移动端', '小程序', '成功', '失败', '待处理', '已撤回', '草稿'][i],
  value: String(i + 1),
  sortValue: i + 1,
  createTime: time(340 - i * 13)
}))

const FILES = Array.from({ length: 12 }).map((_, i) => ({
  id: id('f', i),
  submittedFileName: ['权限清单-2026Q4.xlsx', '组织架构图.png', '接口文档-v2.pdf', '登录日志导出.csv', '菜单授权截图.png', '网关限流配置.yml', '操作手册.docx', '审计报告.docx', '字典导入模板.xlsx', '附件清单.txt', '应用接入说明.pdf', '权限矩阵.xlsx'][i],
  dataType: ['xlsx', 'png', 'pdf', 'csv', 'png', 'yml', 'docx', 'docx', 'xlsx', 'txt', 'pdf', 'xlsx'][i],
  size: `${(0.4 + i * 0.7).toFixed(1)} MB`,
  createTime: time(120 - i * 9)
}))

const MSGS = Array.from({ length: 12 }).map((_, i) => ({
  id: id('m', i),
  templateId: `msg_${100 + i}`,
  receiver: 'admin',
  isRead: i % 3 === 0 ? '0' : '1',
  content: ['角色授权已更新', '新用户待审核', '登录异常提醒', '附件清理完成', '短信余额不足', '接口调用超出阈值'][i % 6],
  createTime: time(i + 1, 10, 5 + i)
}))

const SMS_TEMPLATES = Array.from({ length: 11 }).map((_, i) => ({
  id: id('tpl', i),
  providerType: ['aliyun', 'tencent', 'huawei'][i % 3],
  appId: `sms${100230 + i}`,
  appSecret: '******',
  name: ['登录验证码', '密码重置', '越权告警', '审批结果', '账号停用', '任务逾期', '短信余额', '接入申请', '权限变更', '安全提示', '周报推送'][i],
  customCode: `AUTH_${1001 + i}`,
  createTime: time(300 - i * 19)
}))

const SMS_RECORDS = Array.from({ length: 12 }).map((_, i) => ({
  id: id('sms', i),
  templateId: `AUTH_${1001 + (i % 11)}`,
  receiver: `138****${String(6600 + i * 11).slice(-4)}`,
  draft: i % 5 === 4 ? '1' : '0',
  // 列表用 status.code 决定状态徽标，缺这段会读到 undefined.code 抛错
  status: { code: ['SUCCESS', 'WAITING', 'FAIL'][i % 3], desc: ['发送成功', '待发送', '发送失败'][i % 3] },
  createTime: time(i, 11, 8 + i)
}))

const TENANTS = Array.from({ length: 10 }).map((_, i) => ({
  id: id('t', i),
  code: `TENANT_${1000 + i}`,
  name: ['心飞软件', '心飞物流', '心飞外卖', '心飞仓储', '心飞家政', '心飞到店', '心飞台球', '心飞餐饮'][i % 8],
  describe: '演示租户，非真实数据',
  createTime: time(280 - i * 17)
}))

/* ---------------- 应答工具 ---------------- */

function page(rows: Row[], cfg: AxiosRequestConfig) {
  const params: any = cfg.params || {}
  const size = Number(params.size || params.pageSize || 10)
  const current = Number(params.current || params.pageNum || params.page || 1)
  const start = (current - 1) * size
  const records = rows.slice(start, start + size)
  const body = { code: 200, msg: '', isSuccess: true, isError: false, records, total: rows.length, size, current, pages: Math.ceil(rows.length / size) }
  return { ...body, data: { records, total: rows.length, size, current, pages: Math.ceil(rows.length / size) } }
}

function list(rows: Row[]) {
  return { code: 200, msg: '', isSuccess: true, isError: false, data: rows, records: rows, total: rows.length }
}

function ok(data: any = null) {
  return { code: 200, msg: '操作成功（演示环境不写库）', isSuccess: true, isError: false, data }
}

async function captcha() {
  const code = String(Math.floor(1000 + Math.random() * 9000))
  const canvas = document.createElement('canvas')
  canvas.width = 110
  canvas.height = 40
  const ctx = canvas.getContext('2d') as CanvasRenderingContext2D
  ctx.fillStyle = '#f3f4f6'
  ctx.fillRect(0, 0, 110, 40)
  ctx.font = 'bold 24px "Courier New", monospace'
  ctx.fillStyle = '#c0392b'
  ctx.fillText(code, 16, 30)
  ctx.fillStyle = '#3681ff'
  ctx.fillText(code.slice(-2), 62, 28)
  // toDataURL 是同步的，无头环境比 toBlob 稳；再解成字节交给前端
  const base64 = canvas.toDataURL('image/png').split(',')[1]
  const bin = atob(base64)
  const bytes = new Uint8Array(bin.length)
  for (let i = 0; i < bin.length; i += 1) bytes[i] = bin.charCodeAt(i)
  return bytes.buffer
}

const DASHBOARD_VISIT = Array.from({ length: 12 }).map((_, i) => ({
  date: time(11 - i).slice(0, 10),
  count: 320 + ((i * 137) % 260),
  refused: 4 + (i % 5)
}))

/* ---------------- 路由 ---------------- */

function routes() {
  return MENU_TREE.map((m) => ({
    id: m.id,
    path: m.path,
    name: m.code,
    component: m.component,
    meta: { title: m.name, icon: m.icon },
    children: (m.children || []).map((c) => ({
      id: c.id,
      path: c.path,
      name: c.code,
      component: c.component,
      meta: { title: c.name, icon: c.icon }
    }))
  }))
}

/* ---------------- 分发 ---------------- */

export function resolveDemo(rawUrl: string, method: string, cfg: AxiosRequestConfig) {
  const url = rawUrl.replace(/^https?:\/\/[^/]+/, '').replace(/^\/api/, '').split('?')[0]
  const m = method.toLowerCase()

  if (url === '/authority/anno/captcha') return captcha()

  if (url === '/authority/anno/login') {
    return {
      code: 200,
      msg: '',
      isSuccess: true,
      data: {
        token: { token: 'demo-token-itxinfei-auth', expire: 7200 },
        user: ACCOUNT,
        permissionsList: PERMISSIONS
      }
    }
  }

  if (url === '/authority/menu/router') return routes()
  if (url === '/gate/dictionary/enums') return { code: 200, isSuccess: true, data: DICT_ENUMS }
  if (url === '/authority/dashboard/visit') return list(DASHBOARD_VISIT)

  if (m === 'get' || m === 'delete') {
    if (url === '/authority/menu/tree') return list(MENU_TREE)
    if (url === '/authority/org/tree') return list(ORGS)
    if (url === '/authority/user/page') return page(USERS, cfg)
    if (url === '/authority/role/page') return page(ROLES, cfg)
    if (url === '/authority/role/user') return page(USERS, cfg)
    if (url === '/authority/role/authority') return page(APIS, cfg)
    if (url === '/authority/resource/page') return page(APIS, cfg)
    if (url === '/authority/systemApi/page') return page(APIS, cfg)
    if (url === '/authority/application/page') return page(APPS, cfg)
    if (url === '/authority/loginLog/page') return page(LOGIN_LOGS, cfg)
    if (url === '/authority/optLog/page') return page(OPT_LOGS, cfg)
    if (url === '/authority/dictionary/page') return page(DICTS, cfg)
    if (url === '/authority/dictionaryItem/page') return page(DICT_ITEMS, cfg)
    if (url === '/authority/tenant/page') return page(TENANTS, cfg)
    if (url === '/authority/station/page') return page(STATIONS, cfg)
    if (url === '/file/attachment/page') return page(FILES, cfg)
    if (url === '/msgs/msgsCenterInfo/page') return page(MSGS, cfg)
    if (url === '/msgs/smsTemplate/page') return page(SMS_TEMPLATES, cfg)
    if (url === '/msgs/smsSendStatus/page') return page(SMS_RECORDS, cfg)
    if (url === '/msgs/smsTask/page') return page(SMS_RECORDS, cfg)
    if (url.startsWith('/authority/loginLog/anno/login/')) return ok(null)
    if (url.startsWith('/authority/role/check/')) return { code: 200, isSuccess: true, data: false }
    if (url === '/authority/common/generateId') return { code: 200, isSuccess: true, data: String(Date.now()) }
    return page([], cfg)
  }

  // 写操作统一回成功，刷新后数据回到出厂样例
  return ok(null)
}

const DICT_ENUMS: Record<string, any[]> = {
  user_sex: [{ code: '1', desc: '男' }, { code: '2', desc: '女' }],
  user_status: [{ code: '1', desc: '启用' }, { code: '0', desc: '停用' }],
  menu_type: [{ code: '1', desc: '目录' }, { code: '2', desc: '菜单' }, { code: '3', desc: '按钮' }],
  log_type: [{ code: '1', desc: '写操作' }, { code: '2', desc: '读操作' }],
  app_type: [{ code: '1', desc: 'Web 端' }, { code: '2', desc: '移动端' }]
}

export const demoStats = { users: USERS.length, roles: ROLES.length, apis: APIS.length, apps: APPS.length }