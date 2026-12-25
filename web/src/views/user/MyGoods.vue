<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <span>我的发布</span>
          <el-button type="primary" @click="$router.push('/goods/publish')">发布新商品</el-button>
        </div>
      </template>

      <!-- 状态筛选 -->
      <el-tabs v-model="statusTab" @tab-change="onTabChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="在售" name="0" />
        <el-tab-pane label="已售出" name="1" />
        <el-tab-pane label="已下架" name="2" />
      </el-tabs>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column label="商品" min-width="240">
          <template #default="{ row }">
            <div class="goods-cell">
              <el-image :src="row.images?.[0]" fit="cover" class="thumb" />
              <span class="goods-title" @click="$router.push(`/goods/${row.id}`)">{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="售价" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="GOODS_STATUS_TAG[row.status]">{{ GOODS_STATUS[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下架来源" width="110">
          <template #default="{ row }">
            {{ row.status === 2 ? OFF_SHELF_SOURCE[row.offShelfSource] : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="浏览/想要" width="100">
          <template #default="{ row }">{{ row.viewCount }} / {{ row.wantCount }}</template>
        </el-table-column>
        <el-table-column label="发布时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status !== 1" link type="primary" @click="$router.push(`/goods/edit/${row.id}`)">编辑</el-button>
            <el-button v-if="row.status === 0" link type="warning" @click="onOffShelf(row)">下架</el-button>
            <el-button v-if="row.status === 2 && row.offShelfSource === 1" link type="success" @click="onOnShelf(row)">重新上架</el-button>
            <el-button v-if="row.status !== 1" link type="danger" @click="onDelete(row)">删除</el-button>
            <span v-if="row.status === 1" class="done-text">交易已完成</span>
          </template>
        </el-table-column>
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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageMyGoods, updateGoodsStatus, deleteGoods } from '@/api/goods'
import { GOODS_STATUS, GOODS_STATUS_TAG, OFF_SHELF_SOURCE, formatTime, cleanParams } from '@/utils/dict'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const statusTab = ref('all')

const query = reactive({ status: null, page: 1, size: 10 })

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await pageMyGoods(cleanParams(query))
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

/** 下架（在售 → 已下架） */
async function onOffShelf(row) {
  await ElMessageBox.confirm(`确定下架「${row.title}」吗？`, '提示', { type: 'warning' })
  await updateGoodsStatus(row.id, 2)
  ElMessage.success('已下架')
  load()
}

/** 重新上架（仅用户自己下架的可以） */
async function onOnShelf(row) {
  await updateGoodsStatus(row.id, 0)
  ElMessage.success('已重新上架')
  load()
}

/** 删除（逻辑删除） */
async function onDelete(row) {
  await ElMessageBox.confirm(`确定删除「${row.title}」吗？删除后不可恢复。`, '警告', { type: 'warning' })
  await deleteGoods(row.id)
  ElMessage.success('已删除')
  load()
}
</script>

<style scoped>
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.goods-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.thumb {
  width: 48px;
  height: 48px;
  border-radius: 4px;
  flex-shrink: 0;
}

.goods-title {
  cursor: pointer;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.goods-title:hover {
  color: #409eff;
}

.done-text {
  color: #909399;
  font-size: 12px;
}
</style>
