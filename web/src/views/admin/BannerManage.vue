<template>
  <el-card shadow="never">
    <!-- 筛选工具栏 -->
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="按名称搜索" clearable class="w220" @keyup.enter="onSearch" />
      <el-button type="primary" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
      <div class="spacer" />
      <el-button type="primary" @click="onAdd">新增轮播图</el-button>
      <el-button type="danger" :disabled="!selection.length" @click="onBatchDelete">批量删除</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe @selection-change="selection = $event">
      <el-table-column type="selection" width="50" />
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="图片" width="220">
        <template #default="{ row }">
          <el-image :src="row.image" fit="cover" class="banner-preview" :preview-src-list="[row.image]" preview-teleported />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="名称" min-width="200" show-overflow-tooltip />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="onEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="onDelete(row)">删除</el-button>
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

    <!-- 新增 / 编辑轮播图对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑轮播图' : '新增轮播图'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" maxlength="255" placeholder="轮播图名称" />
        </el-form-item>
        <el-form-item label="图片" prop="image">
          <ImageUpload v-model="form.image" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="onSubmit">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageAdminBanners, createBanner, updateBanner, deleteBanner, batchDeleteBanners } from '@/api/admin'
import { cleanParams } from '@/utils/dict'
import ImageUpload from '@/components/ImageUpload.vue'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const selection = ref([])

const query = reactive({ keyword: '', page: 1, size: 10 })

const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref()

// 表单字段与后端 BannerSaveRequest 一一对应
const form = reactive({ id: null, name: '', image: '' })

const rules = {
  name: [{ required: true, message: '请输入轮播图名称', trigger: 'blur' }],
  image: [{ required: true, message: '请上传图片', trigger: 'change' }]
}

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await pageAdminBanners(cleanParams(query))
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
  Object.assign(query, { keyword: '', page: 1 })
  load()
}

function onAdd() {
  Object.assign(form, { id: null, name: '', image: '' })
  dialogVisible.value = true
}

function onEdit(row) {
  Object.assign(form, { id: row.id, name: row.name, image: row.image })
  dialogVisible.value = true
}

async function onSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const data = { name: form.name, image: form.image }
    if (form.id) {
      await updateBanner(form.id, data)
    } else {
      await createBanner(data)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

async function onDelete(row) {
  await ElMessageBox.confirm(`确定删除轮播图「${row.name}」吗？`, '警告', { type: 'warning' })
  await deleteBanner(row.id)
  ElMessage.success('已删除')
  load()
}

async function onBatchDelete() {
  await ElMessageBox.confirm(`确定删除选中的 ${selection.value.length} 张轮播图吗？`, '警告', { type: 'warning' })
  await batchDeleteBanners(selection.value.map(x => x.id))
  ElMessage.success('已批量删除')
  load()
}
</script>

<style scoped>
.w220 { width: 220px; }
.spacer { flex: 1; }

.banner-preview {
  width: 180px;
  height: 60px;
  border-radius: 4px;
}
</style>
