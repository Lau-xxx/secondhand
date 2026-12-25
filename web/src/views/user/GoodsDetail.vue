<template>
  <div class="page" v-loading="loading">
    <!-- 左上角返回控件：优先回退到来源页（保留列表筛选状态），无来源时回全部商品 -->
    <div class="back-bar">
      <el-button link :icon="ArrowLeft" class="back-btn" @click="onBack">返回</el-button>
    </div>
    <el-card v-if="goods" shadow="never">
      <div class="detail">
        <!-- 左侧图片 -->
        <div class="left">
          <el-carousel v-if="goods.images?.length" height="400px" indicator-position="outside" :interval="6000">
          <el-carousel-item v-for="(img, i) in goods.images" :key="i">
              <el-image :src="img" fit="contain" class="goods-img" :preview-src-list="goods.images" :initial-index="i" preview-teleported />
            </el-carousel-item>
          </el-carousel>
          <div v-else class="no-img">暂无图片</div>
        </div>

        <!-- 右侧信息 -->
        <div class="right">
          <h2 class="title">{{ goods.title }}</h2>
          <div class="price-row">
            <span class="price">¥{{ goods.price }}</span>
            <span v-if="goods.originalPrice" class="origin">原价 ¥{{ goods.originalPrice }}</span>
            <el-tag :type="GOODS_STATUS_TAG[goods.status]">{{ GOODS_STATUS[goods.status] }}</el-tag>
          </div>

          <el-descriptions :column="1" border class="desc">
            <el-descriptions-item label="成色">{{ CONDITION_LEVEL[goods.conditionLevel] }}</el-descriptions-item>
            <el-descriptions-item label="所在地">
              {{ [goods.province, goods.city, goods.district].filter(Boolean).join(' ') || '未填写' }}
            </el-descriptions-item>
            <el-descriptions-item label="浏览 / 想要">{{ goods.viewCount }} / {{ goods.wantCount }}</el-descriptions-item>
            <el-descriptions-item label="发布时间">{{ formatTime(goods.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="卖家">用户 #{{ goods.userId }}</el-descriptions-item>
          </el-descriptions>

          <!-- 操作按钮 -->
          <div class="actions">
            <template v-if="isOwner">
              <el-button type="primary" @click="$router.push(`/goods/edit/${goods.id}`)">编辑商品</el-button>
              <el-button v-if="goods.status === 0" type="warning" @click="onOffShelf">下架</el-button>
            </template>
            <template v-else>
              <el-button :icon="ChatDotRound" @click="onContactSeller">联系卖家</el-button>
              <el-button :type="collected ? 'warning' : 'default'" @click="onToggleCollect">
                {{ collected ? '已收藏（点击取消）' : '收藏' }}
              </el-button>
              <el-button
                type="primary"
                :disabled="goods.status !== 0"
                @click="onBuy"
              >
                {{ goods.status === 0 ? '立即购买' : GOODS_STATUS[goods.status] }}
              </el-button>
            </template>
          </div>
        </div>
      </div>

      <!-- 商品描述 -->
      <el-divider content-position="left">商品描述</el-divider>
      <div class="description">{{ goods.description || '卖家没有填写描述' }}</div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, ChatDotRound } from '@element-plus/icons-vue'
import { getGoodsDetail, updateGoodsStatus } from '@/api/goods'
import { addCollect, cancelCollect, checkCollect } from '@/api/collect'
import { startChat } from '@/api/chat'
import { useUserStore } from '@/store/user'
import { CONDITION_LEVEL, GOODS_STATUS, GOODS_STATUS_TAG, formatTime } from '@/utils/dict'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const goods = ref(null)
const collected = ref(false)
const loading = ref(false)

const goodsId = route.params.id
/** 是否本人发布的商品 */
const isOwner = computed(() => store.userInfo?.id === goods.value?.userId)

/**
 * 返回上一页。
 * 从列表页点进来时用 router.back()，可以保留列表的筛选条件和页码；
 * 直接粘贴链接进来的（无历史记录）则回全部商品页。
 */
function onBack() {
  if (window.history.state?.back) {
    router.back()
  } else {
    router.push('/goods')
  }
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getGoodsDetail(goodsId)
    goods.value = res.data
    // 只有普通用户登录时才查收藏状态
    if (store.isLogin && store.accountType === 'USER') {
      const c = await checkCollect(goodsId)
      collected.value = c.data.collected
    }
  } finally {
    loading.value = false
  }
})

/** 收藏 / 取消收藏切换 */
async function onToggleCollect() {
  if (!requireUserLogin()) return
  if (collected.value) {
    await cancelCollect(goodsId)
    collected.value = false
    ElMessage.success('已取消收藏')
  } else {
    await addCollect(goodsId)
    collected.value = true
    ElMessage.success('收藏成功')
  }
}

/** 立即购买 → 确认订单页 */
function onBuy() {
  if (!requireUserLogin()) return
  router.push(`/order/confirm/${goodsId}`)
}

/** 联系卖家：发起（或复用）聊天会话，跳转到聊天页并打开该会话 */
async function onContactSeller() {
  if (!requireUserLogin()) return
  const res = await startChat({ goodsId: goods.value.id })
  router.push({ path: '/chat', query: { peerId: res.data.peerId } })
}

/** 本人商品下架 */
async function onOffShelf() {
  await ElMessageBox.confirm('确定下架该商品吗？下架后其他用户将看不到。', '提示', { type: 'warning' })
  await updateGoodsStatus(goodsId, 2)
  ElMessage.success('已下架')
  goods.value.status = 2
}

/** 校验普通用户登录态，未登录跳登录页 */
function requireUserLogin() {
  if (!store.isLogin) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return false
  }
  if (store.accountType !== 'USER') {
    ElMessage.warning('管理员账号无法进行该操作')
    return false
  }
  return true
}
</script>

<style scoped>
.back-bar {
  margin-bottom: 8px;
}

.back-btn {
  font-size: 15px;
  color: var(--el-text-color-regular);
}

.back-btn:hover {
  color: var(--el-color-primary);
}

.detail {
  display: flex;
  gap: 24px;
}

.left {
  width: 480px;
  flex-shrink: 0;
}

.goods-img {
  width: 100%;
  height: 400px;
}

.no-img {
  height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  color: #909399;
}

.right {
  flex: 1;
}

.title {
  margin: 0 0 12px;
  font-size: 22px;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 16px;
}

.price {
  color: #f56c6c;
  font-size: 28px;
  font-weight: 700;
}

.origin {
  color: #c0c4cc;
  text-decoration: line-through;
}

.desc {
  margin-bottom: 20px;
}

.actions {
  display: flex;
  gap: 12px;
}

.description {
  white-space: pre-wrap;
  color: #606266;
  line-height: 1.8;
}
</style>
