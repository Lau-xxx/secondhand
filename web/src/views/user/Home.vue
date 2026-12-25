<template>
  <div class="page">
    <!-- 轮播图 -->
    <el-carousel v-if="banners.length" height="320px" class="banner" :interval="6000">
    <el-carousel-item v-for="b in banners" :key="b.id">
        <el-image :src="b.image" fit="cover" class="banner-img" :alt="b.name" />
      </el-carousel-item>
    </el-carousel>
    <div v-else class="banner banner-placeholder">欢迎来到校园二手交易平台</div>

    <!-- 商品分类 -->
    <div class="section">
      <div class="section-title">商品分类</div>
      <div class="type-row">
        <div v-for="t in types" :key="t.id" class="type-item" @click="goType(t)">
          <el-image v-if="t.icon" :src="t.icon" fit="cover" class="type-icon" />
          <div v-else class="type-icon type-icon-default">{{ t.name.charAt(0) }}</div>
          <span class="type-name">{{ t.name }}</span>
        </div>
        <el-empty v-if="!types.length" description="暂无分类" :image-size="60" />
      </div>
    </div>

    <!-- 最新公告 -->
    <div v-if="notices.length" class="section">
      <div class="section-title">
        平台公告
        <el-link type="primary" @click="$router.push('/notice')">全部公告</el-link>
      </div>
      <el-card shadow="never">
        <div
          v-for="n in notices.slice(0, 3)"
          :key="n.id"
          class="notice-line"
          @click="$router.push(`/notice/${n.id}`)"
        >
          <el-tag v-if="n.isTop === 1" type="danger" size="small">置顶</el-tag>
          <span class="notice-title">{{ n.title }}</span>
          <span class="notice-time">{{ formatTime(n.createTime) }}</span>
        </div>
      </el-card>
    </div>

    <!-- 最新商品 -->
    <div class="section">
      <div class="section-title">
        最新发布
        <el-link type="primary" @click="$router.push('/goods')">查看更多</el-link>
      </div>
      <div v-if="goodsList.length" class="goods-grid">
        <GoodsCard v-for="g in goodsList" :key="g.id" :goods="g" />
      </div>
      <el-empty v-else description="暂无在售商品" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listBanners, listTypes, listPublishedNotices } from '@/api/common'
import { pageGoods } from '@/api/goods'
import { formatTime } from '@/utils/dict'
import GoodsCard from '@/components/GoodsCard.vue'

const router = useRouter()

const banners = ref([])
const types = ref([])
const notices = ref([])
const goodsList = ref([])

onMounted(async () => {
  // 四个接口互不依赖，并行请求
  const [b, t, n, g] = await Promise.all([
    listBanners(),
    listTypes(),
    listPublishedNotices(),
    pageGoods({ page: 1, size: 8, sort: 'newest' })
  ])
  banners.value = b.data || []
  types.value = t.data || []
  notices.value = n.data || []
  goodsList.value = g.data.records || []
})

/** 点击分类 → 跳商品列表页并按该分类筛选 */
function goType(t) {
  router.push({ path: '/goods', query: { typeId: t.id } })
}
</script>

<style scoped>
.banner {
  border-radius: 8px;
  overflow: hidden;
}

.banner-img {
  width: 100%;
  height: 320px;
}

.banner-placeholder {
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #409eff, #79bbff);
  color: #fff;
  font-size: 28px;
  font-weight: 700;
}

.type-row {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.type-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  width: 72px;
}

.type-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
}

.type-icon-default {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #ecf5ff;
  color: #409eff;
  font-size: 20px;
  font-weight: 600;
}

.type-name {
  font-size: 13px;
  color: #606266;
}

.notice-line {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  cursor: pointer;
  border-bottom: 1px dashed #ebeef5;
}

.notice-line:last-child {
  border-bottom: none;
}

.notice-line:hover .notice-title {
  color: #409eff;
}

.notice-title {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-time {
  color: #909399;
  font-size: 12px;
}
</style>
