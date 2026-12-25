<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>{{ mode === 'buy' ? '我买到的' : '我卖出的' }}</template>

      <!-- 状态筛选 -->
      <el-tabs v-model="statusTab" @tab-change="onTabChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane v-for="(label, value) in ORDER_STATUS" :key="value" :label="label" :name="value" />
      </el-tabs>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column label="商品" min-width="220">
          <template #default="{ row }">
            <div class="goods-cell" @click="goDetail(row)">
              <el-image :src="row.goodsImage" fit="cover" class="thumb" />
              <span class="goods-title">{{ row.goodsTitle }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="订单号" width="180">
          <template #default="{ row }">{{ row.orderNo }}</template>
        </el-table-column>
        <el-table-column label="成交价" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="ORDER_STATUS_TAG[row.status]">{{ ORDER_STATUS[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="goDetail(row)">详情</el-button>
            <!-- 买家操作 -->
            <template v-if="mode === 'buy'">
              <el-button v-if="row.status === 0" link type="success" @click="onPay(row)">去支付</el-button>
              <el-button v-if="row.status === 0" link type="danger" @click="onCancel(row)">取消订单</el-button>
              <el-button v-if="row.status === 2" link type="success" @click="onConfirmReceipt(row)">确认收货</el-button>
            </template>
            <!-- 卖家操作 -->
            <el-button v-if="mode === 'sell' && row.status === 1" link type="warning" @click="onShip(row)">发货</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无订单" />
        </template>
      </el-table>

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
import { onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageBuyOrders, pageSellOrders, payOrder, cancelOrder, shipOrder, confirmReceipt } from '@/api/order'
import { ORDER_STATUS, ORDER_STATUS_TAG, formatTime, cleanParams } from '@/utils/dict'

/**
 * 买卖双方订单列表共用组件。
 * mode = 'buy' 我买到的 / 'sell' 我卖出的，由路由 props 传入。
 */
const props = defineProps({
  mode: { type: String, required: true }
})

const router = useRouter()

const list = ref([])
const total = ref(0)
const loading = ref(false)
const statusTab = ref('all')
const query = reactive({ status: null, page: 1, size: 10 })

onMounted(load)

// 「我买到的」和「我卖出的」复用同一组件，切换时不会重新挂载，
// 需监听 mode 变化，重置筛选条件并重新加载对应身份的订单
watch(() => props.mode, () => {
  statusTab.value = 'all'
  query.status = null
  query.page = 1
  load()
})

async function load() {
  loading.value = true
  try {
    const api = props.mode === 'buy' ? pageBuyOrders : pageSellOrders
    const res = await api(cleanParams(query))
    list.value = res.data.records || []
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function onTabChange(name) {
  query.status = name === 'all' ? null : Number(name)
  query.page = 1
  load()
}

function goDetail(row) {
  router.push(`/order/${row.id}`)
}

/** 模拟支付 */
async function onPay(row) {
  await ElMessageBox.confirm(`确认支付 ¥${row.price} 吗？（模拟支付）`, '支付', { type: 'info' })
  await payOrder(row.id)
  ElMessage.success('支付成功')
  load()
}

/** 取消订单（仅待付款） */
async function onCancel(row) {
  await ElMessageBox.confirm('确定取消该订单吗？', '提示', { type: 'warning' })
  await cancelOrder(row.id)
  ElMessage.success('订单已取消')
  load()
}

/** 卖家发货 */
async function onShip(row) {
  await ElMessageBox.confirm('确认发货吗？（模拟发货）', '发货', { type: 'info' })
  await shipOrder(row.id)
  ElMessage.success('已发货')
  load()
}

/** 买家确认收货 */
async function onConfirmReceipt(row) {
  await ElMessageBox.confirm('确认已收到货吗？确认后订单完成。', '确认收货', { type: 'info' })
  await confirmReceipt(row.id)
  ElMessage.success('已确认收货，交易完成')
  load()
}
</script>

<style scoped>
.goods-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.thumb {
  width: 48px;
  height: 48px;
  border-radius: 4px;
  flex-shrink: 0;
}

.goods-title {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.goods-cell:hover .goods-title {
  color: #409eff;
}
</style>
