<template>
  <div class="page" v-loading="loading">
    <el-card v-if="order" shadow="never">
      <template #header>
        <div class="header">
          <span>订单详情</span>
          <el-tag :type="ORDER_STATUS_TAG[order.status]" size="large">{{ ORDER_STATUS[order.status] }}</el-tag>
        </div>
      </template>

      <!-- 商品快照 -->
      <div class="goods-summary" @click="$router.push(`/goods/${order.goodsId}`)">
        <el-image :src="order.goodsImage" fit="cover" class="thumb" />
        <div>
          <div class="title">{{ order.goodsTitle }}</div>
          <div class="price">¥{{ order.price }}</div>
        </div>
      </div>

      <el-descriptions :column="2" border class="desc">
        <el-descriptions-item label="订单号" :span="2">{{ order.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="买家">用户 #{{ order.buyerId }}</el-descriptions-item>
        <el-descriptions-item label="卖家">用户 #{{ order.sellerId }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ order.addressSnapshot?.receiverName }}（{{ order.addressSnapshot?.receiverPhone }}）</el-descriptions-item>
        <el-descriptions-item label="收货地址">
          {{ [order.addressSnapshot?.province, order.addressSnapshot?.city, order.addressSnapshot?.district].filter(Boolean).join(' ') }}
          {{ order.addressSnapshot?.detailAddress }}
        </el-descriptions-item>
        <el-descriptions-item label="买家留言" :span="2">{{ order.remark || '无' }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ formatTime(order.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ formatTime(order.payTime) }}</el-descriptions-item>
        <el-descriptions-item label="发货时间">{{ formatTime(order.shipTime) }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ formatTime(order.finishTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="order.cancelTime" label="取消时间" :span="2">{{ formatTime(order.cancelTime) }}</el-descriptions-item>
      </el-descriptions>

      <!-- 按身份和状态显示操作 -->
      <div class="actions">
        <template v-if="isBuyer">
          <el-button v-if="order.status === 0" type="success" @click="onPay">去支付</el-button>
          <el-button v-if="order.status === 0" type="danger" @click="onCancel">取消订单</el-button>
          <el-button v-if="order.status === 2" type="success" @click="onConfirmReceipt">确认收货</el-button>
        </template>
        <el-button v-if="isSeller && order.status === 1" type="warning" @click="onShip">发货</el-button>
        <el-button @click="$router.back()">返回</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderDetail, payOrder, cancelOrder, shipOrder, confirmReceipt } from '@/api/order'
import { useUserStore } from '@/store/user'
import { ORDER_STATUS, ORDER_STATUS_TAG, formatTime } from '@/utils/dict'

const route = useRoute()
const store = useUserStore()

const order = ref(null)
const loading = ref(false)
const orderId = route.params.id

/** 当前登录用户是买家还是卖家（决定能操作哪些按钮） */
const isBuyer = computed(() => store.userInfo?.id === order.value?.buyerId)
const isSeller = computed(() => store.userInfo?.id === order.value?.sellerId)

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await getOrderDetail(orderId)
    order.value = res.data
  } finally {
    loading.value = false
  }
}

async function onPay() {
  await ElMessageBox.confirm(`确认支付 ¥${order.value.price} 吗？（模拟支付）`, '支付', { type: 'info' })
  await payOrder(orderId)
  ElMessage.success('支付成功')
  load()
}

async function onCancel() {
  await ElMessageBox.confirm('确定取消该订单吗？', '提示', { type: 'warning' })
  await cancelOrder(orderId)
  ElMessage.success('订单已取消')
  load()
}

async function onShip() {
  await ElMessageBox.confirm('确认发货吗？（模拟发货）', '发货', { type: 'info' })
  await shipOrder(orderId)
  ElMessage.success('已发货')
  load()
}

async function onConfirmReceipt() {
  await ElMessageBox.confirm('确认已收到货吗？确认后订单完成。', '确认收货', { type: 'info' })
  await confirmReceipt(orderId)
  ElMessage.success('已确认收货，交易完成')
  load()
}
</script>

<style scoped>
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.goods-summary {
  display: flex;
  gap: 16px;
  align-items: center;
  cursor: pointer;
  margin-bottom: 20px;
}

.thumb {
  width: 80px;
  height: 80px;
  border-radius: 6px;
}

.title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 6px;
}

.price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: 700;
}

.desc {
  margin-bottom: 20px;
}

.actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}
</style>
