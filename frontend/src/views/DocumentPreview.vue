<template>
  <div class="document-preview-page">
    <div class="preview-header">
      <div class="preview-header__main">
        <h2 class="preview-title">{{ displayName }}</h2>
        <div class="preview-subtitle">{{ previewLabel }}</div>
      </div>
      <el-button type="primary" @click="handleDownload">下载原文件</el-button>
    </div>

    <div v-loading="loading" class="preview-content">
      <el-empty v-if="!loading && errorMessage" :description="errorMessage" />

      <iframe
        v-else-if="previewMode === 'pdf'"
        class="preview-frame"
        :src="sourceUrl"
        title="PDF 预览"
      />

      <div v-else-if="previewMode === 'image'" class="preview-image-wrap">
        <img class="preview-image" :src="sourceUrl" :alt="displayName">
      </div>

      <div v-else-if="previewMode === 'docx'" class="preview-docx" v-html="docxHtml"></div>

      <el-empty
        v-else-if="!loading"
        description="当前文件类型暂不支持在线预览，请下载后查看。"
      />
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { useRoute } from 'vue-router'
import mammoth from 'mammoth'
import { downloadFile, previewFile } from '@/api/document'

const route = useRoute()

const loading = ref(true)
const errorMessage = ref('')
const docxHtml = ref('')
const objectUrl = ref('')

const filePath = computed(() => String(route.query.file || ''))
const displayName = computed(() => String(route.query.name || filePath.value || '文档预览'))
const extension = computed(() => {
  const value = filePath.value.split('.').pop() || ''
  return value.toLowerCase()
})
const sourceUrl = computed(() => (filePath.value ? previewFile(filePath.value) : ''))
const previewMode = computed(() => {
  if (['png', 'jpg', 'jpeg', 'gif', 'webp'].includes(extension.value)) return 'image'
  if (extension.value === 'pdf') return 'pdf'
  if (extension.value === 'docx') return 'docx'
  return 'unsupported'
})
const previewLabel = computed(() => {
  if (previewMode.value === 'docx') return 'Word 文档在线预览'
  if (previewMode.value === 'pdf') return 'PDF 在线预览'
  if (previewMode.value === 'image') return '图片在线预览'
  return '文件预览'
})

async function loadPreview() {
  if (!filePath.value) {
    loading.value = false
    errorMessage.value = '缺少文件信息，无法预览。'
    return
  }

  if (previewMode.value !== 'docx') {
    loading.value = false
    return
  }

  try {
    const response = await fetch(sourceUrl.value)
    if (!response.ok) {
      throw new Error('文件加载失败')
    }
    const arrayBuffer = await response.arrayBuffer()
    const result = await mammoth.convertToHtml({ arrayBuffer })
    docxHtml.value = result.value || '<p>文档内容为空</p>'
  } catch (error) {
    errorMessage.value = error?.message || '文档预览失败'
  } finally {
    loading.value = false
  }
}

function handleDownload() {
  if (!filePath.value) return
  window.open(downloadFile(filePath.value), '_blank')
}

onMounted(() => {
  loadPreview()
})

onBeforeUnmount(() => {
  if (objectUrl.value) {
    URL.revokeObjectURL(objectUrl.value)
  }
})
</script>

<style scoped>
.document-preview-page {
  min-height: 100vh;
  padding: 24px;
  background: #f5f7fa;
  box-sizing: border-box;
}

.preview-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.preview-title {
  margin: 0 0 6px;
  font-size: 24px;
  color: #1a3c6e;
}

.preview-subtitle {
  font-size: 13px;
  color: #7b8794;
}

.preview-content {
  min-height: calc(100vh - 120px);
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(26, 60, 110, 0.08);
  overflow: auto;
}

.preview-frame {
  width: 100%;
  min-height: calc(100vh - 120px);
  border: none;
}

.preview-image-wrap {
  display: flex;
  justify-content: center;
  padding: 24px;
}

.preview-image {
  max-width: 100%;
  height: auto;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.preview-docx {
  padding: 40px 56px;
  max-width: 860px;
  min-height: calc(100vh - 180px);
  margin: 24px auto;
  line-height: 1.9;
  color: #1f2937;
  background: #fff;
  box-sizing: border-box;
}

.preview-docx :deep(p) {
  margin: 0 0 1em;
}

.preview-docx :deep(img) {
  display: block;
  width: auto !important;
  max-width: min(100%, 680px);
  max-height: 70vh;
  height: auto !important;
  object-fit: contain;
  margin: 16px auto;
  border-radius: 8px;
  box-shadow: 0 8px 22px rgba(15, 23, 42, 0.08);
}

.preview-docx :deep(figure) {
  margin: 20px auto;
  text-align: center;
}

.preview-docx :deep(figcaption) {
  margin-top: 8px;
  font-size: 12px;
  color: #7b8794;
}

.preview-docx :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 1em;
}

.preview-docx :deep(td),
.preview-docx :deep(th) {
  border: 1px solid #d7deea;
  padding: 8px 10px;
}

@media (max-width: 768px) {
  .document-preview-page {
    padding: 16px;
  }

  .preview-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .preview-docx {
    padding: 24px 18px;
    margin: 12px;
  }

  .preview-docx :deep(img) {
    max-width: 100%;
    max-height: 50vh;
  }
}
</style>