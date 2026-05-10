import axios from 'axios'

export const API_BASE_URL = 'http://localhost:8080'

const http = axios.create({
  baseURL: API_BASE_URL,
  timeout: 120000
})

/**
 * 解析后端统一响应。
 *
 * @param {import('axios').AxiosResponse} response Axios 响应
 * @returns {object} 后端响应数据
 */
function unwrapResponse(response) {
  const response_data = response.data
  if (response_data.code !== 0) {
    throw new Error(response_data.msg || '请求失败')
  }
  return response_data
}

/**
 * 上传 PDF 文件。
 *
 * @param {File} file PDF 文件
 * @returns {Promise<object>} 上传结果
 */
export function uploadPdf(file) {
  const form_data = new FormData()
  form_data.append('file', file)
  return http.post('/api/pdf/upload', form_data, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  }).then(unwrapResponse)
}

/**
 * 请求压缩 PDF。
 *
 * @param {object} params 压缩参数
 * @param {string} params.fileId 文件 ID
 * @param {number} params.targetSizeMb 目标 MB 大小
 * @param {string} params.mode 压缩模式
 * @returns {Promise<object>} 压缩结果
 */
export function compressPdf(params) {
  return http.post('/api/pdf/compress', params).then(unwrapResponse)
}

/**
 * 拼接后端下载地址。
 *
 * @param {string} downloadUrl 下载路径
 * @returns {string} 完整下载地址
 */
export function buildDownloadUrl(downloadUrl) {
  return `${API_BASE_URL}${downloadUrl}`
}
