<template>
  <el-upload
    v-model:file-list="fileList"
    list-type="picture-card"
    :limit="limit"
    multiple
    accept=".jpg,.jpeg,.png,.webp"
    :http-request="doUpload"
    :on-remove="onRemove"
    :on-exceed="onExceed"
  >
    <el-icon><Plus /></el-icon>
  </el-upload>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadImage } from '@/api/upload'

/**
 * 多图上传组件（商品图片用，最多 9 张）。
 * v-model 绑定图片 URL 字符串数组。
 */
const props = defineProps({
  modelValue: { type: Array, default: () => [] },
  limit: { type: Number, default: 9 }
})
const emit = defineEmits(['update:modelValue'])

// 编辑场景下把已有 URL 转成 el-upload 的文件列表项
const fileList = ref(props.modelValue.map((url, i) => ({ name: `image-${i}`, url })))

/** 自定义上传：成功后把后端返回的 URL 写到对应文件项上 */
async function doUpload({ file, onSuccess, onError }) {
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('单张图片不能超过 5MB')
    onError(new Error('图片过大'))
    return
  }
  try {
    const res = await uploadImage(file)
    const item = fileList.value.find(f => f.uid === file.uid)
    if (item) item.url = res.data.url
    emitUrls()
    onSuccess(res.data)
  } catch (e) {
    onError(e)
  }
}

function onRemove() {
  emitUrls()
}

function onExceed() {
  ElMessage.warning(`最多上传 ${props.limit} 张图片`)
}

/** 把文件列表里的 URL 同步给父组件 */
function emitUrls() {
  emit('update:modelValue', fileList.value.map(f => f.url).filter(Boolean))
}
</script>
