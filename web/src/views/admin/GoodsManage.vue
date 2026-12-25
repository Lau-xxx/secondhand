<template>
  <el-card shadow="never">
    <!-- 筛选工具栏 -->
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="按标题搜索" clearable class="w180" @keyup.enter="onSearch" />
      <el-select v-model="query.typeId" placeholder="分类" clearable class="w140" @change="onSearch">
        <el-option v-for="t in types" :key="t.id" :label="t.name" :value="t.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable class="w120" @change="onSearch">
        <el-option v-for="(label, value) in GOODS_STATUS" :key="value" :label="label" :value="Number(value)" />
      </el-select>
      <el-select v-model="query.offShelfSource" placeholder="下架来源" clearable class="w140" @change="onSearch">
        <el-option label="用户下架" :value="1" />
        <el-option label="管理员下架" :value="2" />
      </el-select>
      <el-select v-model="query.conditionLevel" placeholder="成色" clearable class="w120" @change="onSearch">
        <el-option v-for="(label, value) in CONDITION_LEVEL" :key="value" :label="label" :value="Number(value)" />
      </el-select>
      <el-input-number v-model="query.priceMin" :min="0" :precision="2" placeholder="最低价" class="w130" controls-position="right" />
      <el-input-number v-model="query.priceMax" :min="0" :precision="2" placeholder="最高价" class="w130" controls-position="right" />
      <el-input-number v-model="query.userId" :min="1" placeholder="发布者ID" class="w130" controls-position="right" />
      <el-button type="primary" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="商品" min-width="220">
        <template #default="{ row }">
          <div class="goods-cell">
            <el-image :src="row.images?.[0]" fit="cover" class="thumb" />
            <span class="goods-title" @click="$router.push(`/goods/${row.id}`)">{{ row.title }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="售价" width="90">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column label="成色" width="90">
        <template #default="{ row }">{{ CONDITION_LEVEL[row.conditionLevel] }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="GOODS_STATUS_TAG[row.status]" size="small">{{ GOODS_STATUS[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="下架来源" width="110">
        <template #default="{ row }">
          {{ row.status === 2 ? OFF_SHELF_SOURCE[row.offShelfSource] : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="浏览/想要" width="95">
        <template #default="{ row }">{{ row.viewCount }} / {{ row.wantCount }}</template>
      </el-table-column>
      <el-table-column label="发布者" width="90">
        <template #default="{ row }">#{{ row.userId }}</template>
      </el-table-column>
      <el-table-column label="发布时间" width="165">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="110" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" link type="danger" @click="onOffShelf(row)">强制下架</el-button>
          <span v-else>-</span>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next"
        :total="total"
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :page-sizes="[10, 20, 50]"
        @current-change="load"
        @size-change="onSearch"
      />
    </div>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageAdminGoods, offShelfGoods } from '@/api/admin'
import { listTypes } from '@/api/common'
import { GOODS_STATUS, GOODS_STATUS_TAG, OFF_SHELF_SOURCE, CONDITION_LEVEL, formatTime, cleanParams } from '@/utils/dict'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const types = ref([])

// 查询条件与后端 GoodsQueryRequest 字段一一对应（管理员可全字段筛选）
const query = reactive({
  keyword: '',
  typeId: null,
  userId: null,
  status: null,
  offShelfSource: null,
  priceMin: null,
  priceMax: null,
  conditionLevel: null,
  sort: 'newest',
  page: 1,
  size: 10
})

onMounted(() => {
  listTypes().then(res => { types.value = res.data || [] })
  load()
})

async function load() {
  loading.value = true
  try {
    const res = await pageAdminGoods(cleanParams(query))
    list.value = res.data.records || []
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function onSearch() {
  query.page = 1
  load()
}

function onReset() {
  Object.assign(query, {
    keyword: '', typeId: null, userId: null, status: null,
    offShelfSource: null, priceMin: null, priceMax: null, conditionLevel: null,
    sort: 'newest', page: 1
  })
  load()
}

/** 管理员强制下架 */
async function onOffShelf(row) {
  await ElMessageBox.confirm(
    `确定强制下架「${row.title}」吗？下架来源将标记为"管理员下架"，用户无法自行恢复。`,
    '警告',
    { type: 'warning' }
  )
  await offShelfGoods(row.id)
  ElMessage.success('已强制下架')
  load()
}
</script>

<style scoped>
.w180 { width: 180px; }
.w140 { width: 140px; }
.w130 { width: 130px; }
.w120 { width: 120px; }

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
</style>
