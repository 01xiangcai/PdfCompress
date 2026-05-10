<template>
  <main class="page-shell">
    <section class="hero-band">
      <div class="hero-content">
        <div class="title-area">
          <p class="eyebrow">PDF Compress Tool</p>
          <h1>PDF太大发不出去？一键压缩到指定大小。</h1>
          <p class="subtitle">上传 PDF，选择目标大小和压缩模式，完成后直接下载压缩文件。</p>
        </div>

        <div class="tool-layout">
          <section class="panel">
            <div class="panel-header">
              <h2>上传文件</h2>
              <el-tag type="info" effect="plain">最大 100MB</el-tag>
            </div>

            <el-upload
              class="upload-zone"
              drag
              action="#"
              accept=".pdf,application/pdf"
              :show-file-list="false"
              :auto-upload="false"
              :before-upload="beforeUpload"
              :on-change="handleFileChange"
            >
              <el-icon class="upload-icon"><UploadFilled /></el-icon>
              <div class="upload-text">拖拽 PDF 到这里，或点击选择文件</div>
            </el-upload>

            <div v-if="uploaded_file" class="file-info">
              <el-icon><Document /></el-icon>
              <div>
                <strong>{{ uploaded_file.originName }}</strong>
                <span>{{ uploaded_file.originSizeMb }} MB</span>
              </div>
            </div>
          </section>

          <section class="panel">
            <div class="panel-header">
              <h2>压缩设置</h2>
            </div>

            <div class="field-block">
              <label>目标大小</label>
              <el-segmented v-model="target_type" :options="target_options" />
              <el-input-number
                v-if="target_type === 'custom'"
                v-model="custom_target_mb"
                class="custom-input"
                :min="0.1"
                :max="100"
                :precision="1"
                :step="1"
                controls-position="right"
              />
            </div>

            <div class="field-block">
              <label>压缩模式</label>
              <el-radio-group v-model="compress_mode">
                <el-radio-button label="normal">普通压缩</el-radio-button>
                <el-radio-button label="high">高清压缩</el-radio-button>
              </el-radio-group>
            </div>

            <el-button
              class="compress-button"
              type="primary"
              size="large"
              :loading="compressing"
              :disabled="!uploaded_file || compressing"
              @click="handleCompress"
            >
              开始压缩
            </el-button>
          </section>
        </div>
      </div>
    </section>

    <section v-if="compress_result" class="result-band">
      <div class="result-content">
        <h2>压缩结果</h2>
        <div class="metrics">
          <div class="metric">
            <span>原大小</span>
            <strong>{{ uploaded_file.originSizeMb }} MB</strong>
          </div>
          <div class="metric">
            <span>压缩后</span>
            <strong>{{ compress_result.compressedSizeMb }} MB</strong>
          </div>
          <div class="metric">
            <span>压缩率</span>
            <strong>{{ compress_result.compressRate }}</strong>
          </div>
        </div>
        <el-alert
          v-if="result_message && result_message !== 'success'"
          class="result-alert"
          type="warning"
          :closable="false"
          :title="result_message"
        />
        <el-button type="success" size="large" :icon="Download" @click="downloadCompressed">
          下载压缩后的 PDF
        </el-button>
      </div>
    </section>
  </main>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, Download, UploadFilled } from '@element-plus/icons-vue'
import { buildDownloadUrl, compressPdf, uploadPdf } from '../api/pdf'

const MAX_FILE_SIZE = 100 * 1024 * 1024
const uploaded_file = ref(null)
const compress_result = ref(null)
const result_message = ref('')
const compressing = ref(false)
const target_type = ref(10)
const custom_target_mb = ref(10)
const compress_mode = ref('normal')
const target_options = [
  { label: '10MB', value: 10 },
  { label: '20MB', value: 20 },
  { label: '自定义', value: 'custom' }
]

const target_size_mb = computed(() => {
  return target_type.value === 'custom' ? custom_target_mb.value : target_type.value
})

/**
 * 上传前校验 PDF 类型和大小。
 *
 * @param {File} file 待上传文件
 * @returns {boolean} 是否允许上传
 */
function beforeUpload(file) {
  const is_pdf = file.type === 'application/pdf' || file.name.toLowerCase().endsWith('.pdf')
  if (!is_pdf) {
    ElMessage.error('只能上传 PDF 文件')
    return false
  }
  if (file.size > MAX_FILE_SIZE) {
    ElMessage.error('文件不能超过 100MB')
    return false
  }
  return true
}

/**
 * 选择文件后立即上传到后端。
 *
 * @param {object} uploadFile Element Plus 文件对象
 * @returns {Promise<void>} 无返回值
 */
async function handleFileChange(uploadFile) {
  const raw_file = uploadFile.raw
  if (!raw_file || !beforeUpload(raw_file)) {
    return
  }
  try {
    compress_result.value = null
    result_message.value = ''
    const response = await uploadPdf(raw_file)
    uploaded_file.value = response.data
    ElMessage.success('上传成功')
  } catch (error) {
    uploaded_file.value = null
    ElMessage.error(error.response?.data?.msg || error.message || '上传失败')
  }
}

/**
 * 调用后端执行 PDF 压缩。
 *
 * @returns {Promise<void>} 无返回值
 */
async function handleCompress() {
  if (!uploaded_file.value) {
    ElMessage.warning('请先上传 PDF 文件')
    return
  }
  if (!target_size_mb.value || target_size_mb.value <= 0) {
    ElMessage.warning('请输入有效目标大小')
    return
  }
  compressing.value = true
  try {
    const response = await compressPdf({
      fileId: uploaded_file.value.fileId,
      targetSizeMb: Number(target_size_mb.value),
      mode: compress_mode.value
    })
    compress_result.value = response.data
    result_message.value = response.msg
    ElMessage.success('压缩完成')
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || '压缩失败')
  } finally {
    compressing.value = false
  }
}

/**
 * 下载压缩后的 PDF 文件。
 *
 * @returns {void} 无返回值
 */
function downloadCompressed() {
  if (!compress_result.value) {
    return
  }
  window.location.href = buildDownloadUrl(compress_result.value.downloadUrl)
}
</script>

<style scoped>
.page-shell {
  min-height: 100vh;
}

.hero-band {
  padding: 56px 20px 36px;
  background: linear-gradient(135deg, #f7fbff 0%, #eef5f1 52%, #f6f8fb 100%);
}

.hero-content,
.result-content {
  width: min(1080px, 100%);
  margin: 0 auto;
}

.title-area {
  max-width: 760px;
  margin-bottom: 30px;
}

.eyebrow {
  margin: 0 0 10px;
  color: #0f766e;
  font-size: 14px;
  font-weight: 700;
}

h1,
h2,
p {
  margin-top: 0;
}

h1 {
  margin-bottom: 14px;
  color: #111827;
  font-size: 40px;
  line-height: 1.18;
}

.subtitle {
  margin-bottom: 0;
  color: #4b5563;
  font-size: 17px;
  line-height: 1.7;
}

.tool-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.08fr) minmax(320px, 0.92fr);
  gap: 18px;
}

.panel {
  padding: 22px;
  border: 1px solid #dfe7ef;
  border-radius: 8px;
  background: #ffffff;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 18px;
}

.panel-header h2,
.result-content h2 {
  margin-bottom: 0;
  color: #111827;
  font-size: 20px;
}

.upload-zone :deep(.el-upload-dragger) {
  display: flex;
  min-height: 220px;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
}

.upload-icon {
  color: #0f766e;
  font-size: 46px;
}

.upload-text {
  margin-top: 12px;
  color: #374151;
  font-size: 16px;
}

.file-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 16px;
  padding: 14px;
  border: 1px solid #d1fae5;
  border-radius: 8px;
  background: #f0fdf4;
}

.file-info strong,
.file-info span {
  display: block;
}

.file-info strong {
  max-width: 520px;
  overflow: hidden;
  color: #064e3b;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-info span {
  margin-top: 4px;
  color: #047857;
  font-size: 14px;
}

.field-block {
  display: grid;
  gap: 10px;
  margin-bottom: 22px;
}

.field-block label {
  color: #374151;
  font-weight: 700;
}

.custom-input {
  width: 180px;
}

.compress-button {
  width: 100%;
}

.result-band {
  padding: 28px 20px 60px;
}

.result-content {
  padding: 22px;
  border: 1px solid #dfe7ef;
  border-radius: 8px;
  background: #ffffff;
}

.metrics {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
  margin: 18px 0;
}

.metric {
  padding: 16px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fafafa;
}

.metric span {
  display: block;
  margin-bottom: 8px;
  color: #6b7280;
  font-size: 14px;
}

.metric strong {
  color: #111827;
  font-size: 24px;
}

.result-alert {
  margin-bottom: 18px;
}

@media (max-width: 760px) {
  .hero-band {
    padding-top: 34px;
  }

  h1 {
    font-size: 30px;
  }

  .tool-layout,
  .metrics {
    grid-template-columns: 1fr;
  }

  .panel {
    padding: 18px;
  }
}
</style>
