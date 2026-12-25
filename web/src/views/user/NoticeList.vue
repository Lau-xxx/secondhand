<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>平台公告</template>

      <div v-if="list.length">
        <div
          v-for="n in list"
          :key="n.id"
          class="notice-item"
          @click="$router.push(`/notice/${n.id}`)"
        >
          <el-tag v-if="n.isTop === 1" type="danger" size="small">置顶</el-tag>
          <span class="title">{{ n.title }}</span>
          <span class="time">{{ formatTime(n.createTime) }}</span>
        </div>
      </div>
      <el-empty v-else description="暂无公告" />
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { listPublishedNotices } from '@/api/common'
import { formatTime } from '@/utils/dict'

const list = ref([])

onMounted(async () => {
  const res = await listPublishedNotices()
  list.value = res.data || []
})
</script>

<style scoped>
.notice-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 8px;
  cursor: pointer;
  border-bottom: 1px solid #ebeef5;
}

.notice-item:last-child {
  border-bottom: none;
}

.notice-item:hover .title {
  color: #409eff;
}

.title {
  flex: 1;
  font-size: 15px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.time {
  color: #909399;
  font-size: 13px;
}
</style>
