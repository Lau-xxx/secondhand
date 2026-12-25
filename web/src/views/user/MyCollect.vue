<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>我的收藏</template>

      <div v-if="list.length" class="collect-grid" v-loading="loading">
        <el-card v-for="item in list" :key="item.id" shadow="hover" :body-style="{ padding: '0' }">
          <!-- 商品还存在 -->
          <template v-if="item.goods">
            <el-image :src="item.goods.images?.[0]" fit="cover" class="cover" @click="$router.push(`/goods/${item.goodsId}`)">
              <template #error><div class="cover-error">暂无图片</div></template>
            </el-image>
            <div class="info">
              <div class="title" @click="$router.push(`/goods/${item.goodsId}`)">{{ item.goods.title }}</div>
              <div class="row">
                <span class="price">¥{{ item.goods.price }}</span>
                <el-tag size="small" :type="GOODS_STATUS_TAG[item.goods.status]">{{ GOODS_STATUS[item.goods.status] }}</el-tag>
              </div>
              <div class="row footer-row">
                <span class="time">收藏于 {{ formatTime(item.createTime) }}</span>
                <el-button link type="danger" @click="onCancel(item)">取消收藏</el-button>
              </div>
            </div>
          </template>
          <!-- 商品已被删除 -->
          <template v-else>
            <div class="deleted">
              <span>商品已删除或不存在</span>
              <el-button link type="danger" @click="onCancel(item)">移除记录</el-button>
            </div>
          </template>
        </el-card>
      </div>
      <el-empty v-else description="还没有收藏任何商品" />

      <div class="pager">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          v-model:current-page="query.page"
          :page-size="query.size"
          @current-change="load"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { pageMyCollects, cancelCollect } from '@/api/collect'
import { GOODS_STATUS, GOODS_STATUS_TAG, formatTime } from '@/utils/dict'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 12 })

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await pageMyCollects(query)
    list.value = res.data.records || []
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function onCancel(item) {
  await cancelCollect(item.goodsId)
  ElMessage.success('已取消收藏')
  load()
}
</script>

<style scoped>
.collect-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

@media (max-width: 1000px) {
  .collect-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

.cover {
  width: 100%;
  height: 160px;
  cursor: pointer;
  display: block;
}

.cover-error {
  width: 100%;
  height: 160px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  color: #909399;
}

.info {
  padding: 10px 12px;
}

.title {
  font-size: 14px;
  cursor: pointer;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.title:hover {
  color: #409eff;
}

.row {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.price {
  color: #f56c6c;
  font-weight: 700;
  font-size: 17px;
}

.footer-row {
  justify-content: space-between;
}

.time {
  color: #909399;
  font-size: 12px;
}

.deleted {
  height: 220px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: #909399;
}
</style>
