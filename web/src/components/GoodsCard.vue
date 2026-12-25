<template>
  <el-card class="goods-card" shadow="hover" :body-style="{ padding: '0' }" @click="goDetail">
    <el-image :src="cover" fit="cover" class="cover">
      <template #error>
        <div class="cover-error">暂无图片</div>
      </template>
    </el-image>
    <div class="info">
      <div class="title" :title="goods.title">{{ goods.title }}</div>
      <div class="price-row">
        <span class="price">¥{{ goods.price }}</span>
        <span v-if="goods.originalPrice" class="origin">¥{{ goods.originalPrice }}</span>
      </div>
      <div class="meta">
        <el-tag size="small" type="info">{{ conditionText }}</el-tag>
        <span v-if="location" class="loc">{{ location }}</span>
        <span class="view">浏览 {{ goods.viewCount ?? 0 }}</span>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { CONDITION_LEVEL } from '@/utils/dict'

/**
 * 商品卡片：封面图、标题、价格、成色、地区、浏览量。
 * 点击跳商品详情页。
 */
const props = defineProps({
  goods: { type: Object, required: true }
})

const router = useRouter()

const cover = computed(() => props.goods.images?.[0] || '')
const conditionText = computed(() => CONDITION_LEVEL[props.goods.conditionLevel] || '其他')
const location = computed(() =>
  [props.goods.province, props.goods.city].filter(Boolean).join(' ')
)

function goDetail() {
  router.push(`/goods/${props.goods.id}`)
}
</script>

<style scoped>
.goods-card {
  cursor: pointer;
  overflow: hidden;
}

.cover {
  width: 100%;
  height: 180px;
  display: block;
}

.cover-error {
  width: 100%;
  height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  color: #909399;
}

.info {
  padding: 10px 12px 12px;
}

.title {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.price-row {
  margin-top: 6px;
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: 700;
}

.origin {
  color: #c0c4cc;
  font-size: 12px;
  text-decoration: line-through;
}

.meta {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #909399;
}

.loc {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.view {
  margin-left: auto;
  white-space: nowrap;
}
</style>
