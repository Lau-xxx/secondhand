<template>
  <div class="page">
    <!-- 筛选栏 -->
    <el-card shadow="never" class="filter-card">
      <div class="filter-bar">
        <el-input
          v-model="query.keyword"
          placeholder="搜索商品标题"
          clearable
          class="w200"
          @keyup.enter="onSearch"
        />
        <el-select v-model="query.typeId" placeholder="商品分类" clearable class="w160" @change="onSearch">
          <el-option v-for="t in types" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
        <el-select v-model="query.conditionLevel" placeholder="成色" clearable class="w140" @change="onSearch">
          <el-option v-for="(label, value) in CONDITION_LEVEL" :key="value" :label="label" :value="Number(value)" />
        </el-select>
        <el-input-number v-model="query.priceMin" :min="0" :precision="2" placeholder="最低价" class="w140" controls-position="right" />
        <span class="sep">-</span>
        <el-input-number v-model="query.priceMax" :min="0" :precision="2" placeholder="最高价" class="w140" controls-position="right" />
        <el-select v-model="query.sort" class="w140" @change="onSearch">
          <el-option label="最新发布" value="newest" />
          <el-option label="价格从低到高" value="priceAsc" />
          <el-option label="价格从高到低" value="priceDesc" />
        </el-select>
        <el-button type="primary" @click="onSearch">查询</el-button>
        <el-button @click="onReset">重置</el-button>
      </div>
    </el-card>

    <!-- 商品网格 -->
    <div v-if="goodsList.length" class="goods-grid section">
      <GoodsCard v-for="g in goodsList" :key="g.id" :goods="g" />
    </div>
    <el-empty v-else-if="!loading" description="没有找到符合条件的商品" class="section" />

    <!-- 分页 -->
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { pageGoods } from '@/api/goods'
import { listTypes } from '@/api/common'
import { CONDITION_LEVEL, cleanParams } from '@/utils/dict'
import GoodsCard from '@/components/GoodsCard.vue'

const route = useRoute()

const types = ref([])
const goodsList = ref([])
const total = ref(0)
const loading = ref(false)

// 查询条件与后端 GoodsQueryRequest 字段一一对应
const query = reactive({
  keyword: '',
  typeId: null,
  conditionLevel: null,
  priceMin: null,
  priceMax: null,
  sort: 'newest',
  page: 1,
  size: 12
})

/** 从 URL query 同步筛选条件（首页分类/搜索框跳转过来时用） */
function syncFromRoute() {
  query.keyword = route.query.keyword || ''
  query.typeId = route.query.typeId ? Number(route.query.typeId) : null
  query.page = 1
}

watch(() => route.query, () => {
  syncFromRoute()
  load()
})

onMounted(async () => {
  syncFromRoute()
  listTypes().then(res => { types.value = res.data || [] })
  load()
})

async function load() {
  loading.value = true
  try {
    const res = await pageGoods(cleanParams(query))
    goodsList.value = res.data.records || []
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
    keyword: '', typeId: null, conditionLevel: null,
    priceMin: null, priceMax: null, sort: 'newest', page: 1
  })
  load()
}
</script>

<style scoped>
.filter-card {
  margin-top: 0;
}

.w200 { width: 200px; }
.w160 { width: 160px; }
.w140 { width: 140px; }

.sep {
  color: #909399;
}
</style>
