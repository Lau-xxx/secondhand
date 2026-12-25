<template>
  <div class="image-upload">
    <el-image
      v-if="modelValue"
      :src="modelValue"
      fit="cover"
      class="preview"
      :preview-src-list="[modelValue]"
      preview-teleported
    />
    <el-upload
      :show-file-list="false"
      accept=".jpg,.jpeg,.png,.webp"
      :http-request="doUpload"
    >
      <el-button :loading="uploading">{{ modelValue ? '更换图片' : '上传图片' }}</el-button>
    </el-upload>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadImage } from '@/api/upload'

/**
 * 单图上传组件（轮播图、分类图标用）。
 * v-model 绑定图片 URL 字符串。
 */
defineProps({
  modelValue: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue'])

const uploading = ref(false)

async function doUpload({ file }) {
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片不能超过 5MB')
    return
  }
  uploading.value = true
  try {
    const res = await uploadImage(file)
    emit('update:modelValue', res.data.url)
    ElMessage.success('上传成功')
  } finally {
    uploading.value = false
  }
}
</script>

<style scoped>
.image-upload {
  display: flex;
  align-items: center;
  gap: 12px;
}

.preview {
  width: 120px;
  height: 68px;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
}
</style>
