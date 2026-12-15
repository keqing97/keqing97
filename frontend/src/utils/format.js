export const statusMap = {
  PENDING: { label: '待审核', type: 'warning' },
  APPROVED: { label: '已上架', type: 'success' },
  REJECTED: { label: '已驳回', type: 'danger' },
  OFFLINE: { label: '已下架', type: 'info' }
}

export function statusLabel(status) {
  return statusMap[status]?.label || status
}

export function statusType(status) {
  return statusMap[status]?.type || 'info'
}

export function coverOf(url) {
  return url || '/covers/placeholder.svg'
}

export function formatCount(value) {
  const n = Number(value || 0)
  if (n >= 100000000) return (n / 100000000).toFixed(1) + ' 亿'
  if (n >= 10000) return (n / 10000).toFixed(1) + ' 万'
  return String(n)
}

export function formatDate(value) {
  if (!value) return '—'
  return String(value).slice(0, 10)
}

export function formatDateTime(value) {
  if (!value) return '—'
  return String(value).replace('T', ' ').slice(0, 16)
}
