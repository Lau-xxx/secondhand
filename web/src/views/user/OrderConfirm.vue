<template>
  <div class="page" v-loading="loading">
    <el-card v-if="goods" shadow="never">
      <template #header>确认订单</template>

      <!-- 商品信息 -->
      <div class="goods-summary">
        <el-image :src="goods.images?.[0]" fit="cover" class="thumb" />
        <div class="goods-info">
          <div class="title">{{ goods.title }}</div>
          <div class="price">¥{{ goods.price }}</div>
        </div>
      </div>

      <el-divider content-position="left">选择收货地址</el-divider>

      <!-- 地址选择 -->
      <template v-if="addresses.length">
        <el-radio-group v-model="addressId" class="address-list">
          <el-radio v-for="a in addresses" :key="a.id" :value="a.id" class="address-item" border>
            <div class="address-content">
              <div>
                <b>{{ a.receiverName }}</b>
                <span class="phone">{{ a.receiverPhone }}</span>
                <el-tag v-if="a.isDefault === 1" type="success" size="small">默认</el-tag>
              </div>
              <div class="addr-text">
                {{ [a.province, a.city, a.district].filter(Boolean).join(' ') }} {{ a.detailAddress }}
              </div>
            </div>
          </el-radio>
        </el-radio-group>
      </template>
      <el-alert v-else type="warning" :closable="false" show-icon class="no-address">
        <template #title>
          你还没有收货地址，请先
          <el-link type="primary" @click="$router.push('/my/address')">添加收货地址</el-link>
          后再下单
        </template>
      </el-alert>

      <el-divider content-position="left">买家留言</el-divider>
      <el-input
        v-model="remark"
        type="textarea"
        :rows="3"
        maxlength="255"
        show-word-limit
        placeholder="选填，给卖家留言"
        class="remark"
      />

      <!-- 提交栏 -->
      <div class="submit-bar">
        <span class="total">应付金额：<b>¥{{ goods.price }}</b></span>
        <el-button type="primary" size="large" :disabled="!addressId" :loading="submitting" @click="onSubmit">
          提交订单
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getGoodsDetail } from '@/api/goods'
import { listAddresses } from '@/api/address'
import { createOrder } from '@/api/order'

const route = useRoute()
const router = useRouter()

const goods = ref(null)
const addresses = ref([])
const addressId = ref(null)
const remark = ref('')
const loading = ref(false)
const submitting = ref(false)

const goodsId = route.params.goodsId

onMounted(async () => {
  loading.value = true
  try {
    const [g, a] = await Promise.all([getGoodsDetail(goodsId), listAddresses()])
    goods.value = g.data
    addresses.value = a.data || []
    // 优先选中默认地址，否则选第一条
    const def = addresses.value.find(x => x.isDefault === 1)
    addressId.value = def?.id ?? addresses.value[0]?.id ?? null
  } finally {
    loading.value = false
  }
})

async function onSubmit() {
  submitting.value = true
  try {
    const res = await createOrder({ goodsId: Number(goodsId), addressId: addressId.value, remark: remark.value || undefined })
    ElMessage.success('下单成功，请尽快支付')
    router.replace(`/order/${res.data.id}`)
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.goods-summary {
  display: flex;
  gap: 16px;
  align-items: center;
}

.thumb {
  width: 96px;
  height: 96px;
  border-radius: 6px;
}

.title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
}

.price {
  color: #f56c6c;
  font-size: 20px;
  font-weight: 700;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 100%;
}

.address-item {
  width: 100%;
  height: auto;
  padding: 12px;
  margin-right: 0 !important;
}

.address-content {
  white-space: normal;
}

.phone {
  margin: 0 8px;
  color: #606266;
}

.addr-text {
  margin-top: 6px;
  color: #606266;
  font-size: 13px;
}

.no-address {
  margin-bottom: 8px;
}

.remark {
  max-width: 600px;
}

.submit-bar {
  margin-top: 24px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 20px;
}

.total {
  color: #606266;
}

.total b {
  color: #f56c6c;
  font-size: 22px;
}
</style>
