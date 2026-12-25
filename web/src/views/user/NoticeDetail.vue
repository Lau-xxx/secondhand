<template>
  <div class="page" v-loading="loading">
    <el-card v-if="notice" shadow="never">
      <h2 class="title">
        <el-tag v-if="notice.isTop === 1" type="danger" size="small">置顶</el-tag>
        {{ notice.title }}
      </h2>
      <div class="meta">发布时间：{{ formatTime(notice.createTime) }}</div>
      <el-divider />
      <div class="content">{{ notice.content }}</div>
      <el-divider />
      <el-button @click="$router.back()">返回</el-button>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getNoticeDetail } from '@/api/common'
import { formatTime } from '@/utils/dict'

const route = useRoute()
const notice = ref(null)
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const res = await getNoticeDetail(route.params.id)
    notice.value = res.data
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.title {
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.meta {
  color: #909399;
  font-size: 13px;
  margin-top: 8px;
}

.content {
  white-space: pre-wrap;
  line-height: 1.9;
  color: #303133;
}
</style>
