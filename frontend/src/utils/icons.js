/** 后端菜单 icon 字符串 -> Element Plus 图标组件名 */
export const iconMap = {
  setting: 'Setting',
  user: 'User',
  peoples: 'UserFilled',
  'tree-table': 'Grid',
  dict: 'Notebook',
  log: 'Document',
  edit: 'Edit',
  parking: 'MapLocation',
  'map-location': 'MapLocation',
  building: 'OfficeBuilding',
  guide: 'Guide',
  grid: 'Grid',
  monitor: 'Monitor',
  switch: 'SwitchButton',
  warning: 'Warning',
  car: 'Van',
  lock: 'Lock',
  post: 'Postcard',
  money: 'Money',
  form: 'Tickets',
  list: 'List',
  pay: 'Wallet',
  refund: 'RefreshLeft',
  navigation: 'Compass',
  search: 'Search',
  location: 'Location',
  bug: 'WarningFilled',
  unlock: 'Unlock',
  ticket: 'Tickets',
  chart: 'DataAnalysis',
  dashboard: 'Odometer',
  'bar-chart': 'Histogram',
  fullscreen: 'FullScreen'
}

export function resolveIcon(icon) {
  if (!icon) return ''
  return iconMap[icon] || 'Menu'
}
