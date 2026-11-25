/**
 * 前端数据导出工具 - 导出为CSV格式
 */

/**
 * 导出数据为CSV文件并下载
 * @param {Array} data - 数据数组
 * @param {Array} headers - 表头配置 [{key, label}]
 * @param {string} filename - 文件名（不含扩展名）
 */
export function exportToCSV(data, headers, filename) {
  if (!data || !data.length) {
    return false
  }

  const BOM = '\uFEFF'
  const headerRow = headers.map(h => escapeCSV(h.label)).join(',')
  const rows = data.map(row =>
    headers.map(h => escapeCSV(row[h.key] ?? '')).join(',')
  )
  const csv = BOM + headerRow + '\n' + rows.join('\n')

  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `${filename}.csv`
  link.click()
  URL.revokeObjectURL(url)
  return true
}

function escapeCSV(value) {
  const str = String(value)
  if (str.includes(',') || str.includes('"') || str.includes('\n')) {
    return '"' + str.replace(/"/g, '""') + '"'
  }
  return str
}
