<template>
  <el-card shadow="never">
    <!-- 筛选工具栏 -->
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="按分类名搜索" clearable class="w220" @keyup.enter="onSearch" />
      <el-select v-model="query.status" placeholder="状态" clearable class="w140" @change="onSearch">
        <el-option label="显示" :value="0" />
        <el-option label="隐藏" :value="1" />
      </el-select>
      <el-button type="primary" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
      <div class="spacer" />
      <el-button type="primary" @click="onAdd">新增分类</el-button>
      <el-button type="danger" :disabled="!selection.length" @click="onBatchDelete">批量删除</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe @selection-change="selection = $event">
      <el-table-column type="selection" width="50" />
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="图标" width="80">
        <template #default="{ row }">
          <el-image v-if="row.icon" :src="row.icon" fit="cover" class="type-icon" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="分类名称" min-width="160" />
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="TYPE_STATUS_TAG[row.status]" size="small">{{ TYPE_STATUS[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="165">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="onEdit(row)">编辑</el-button>
          <el-button link :type="row.status === 0 ? 'warning' : 'success'" @click="onToggleStatus(row)">
            {{ row.status === 0 ? '隐藏' : '显示' }}
          </el-button>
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

    <!-- 新增 / 编辑分类对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '新增分类'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="分类图标">
          <ImageUpload v-model="form.icon" />
        </el-form-item>
        <el-form-item label="排序值" prop="sort">
          <el-input-number v-model="form.sort" :min="0" controls-position="right" />
          <span class="sort-tip">数值越小越靠前</span>
        </el-form-item>
        <el-form-item label="显示状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">显示</el-radio>
            <el-radio :value="1">隐藏</el-radio>
          </el-radio-group>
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
import { pageAdminTypes, createType, updateType, batchDeleteTypes, updateTypeStatus } from '@/api/admin'
import { TYPE_STATUS, TYPE_STATUS_TAG, formatTime, cleanParams } from '@/utils/dict'
import ImageUpload from '@/components/ImageUpload.vue'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const selection = ref([])

const query = reactive({ keyword: '', status: null, page: 1, size: 10 })

const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref()

// 表单字段与后端 TypeSaveRequest 一一对应
const form = reactive({ id: null, name: '', icon: '', sort: 0, status: 0 })

const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { max: 50, message: '分类名称不能超过50个字符', trigger: 'blur' }
  ],
  sort: [{ required: true, message: '请输入排序值', trigger: 'blur' }]
}

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await pageAdminTypes(cleanParams(query))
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
  Object.assign(query, { keyword: '', status: null, page: 1 })
  load()
}

function onAdd() {
  Object.assign(form, { id: null, name: '', icon: '', sort: 0, status: 0 })
  dialogVisible.value = true
}

function onEdit(row) {
  Object.assign(form, { id: row.id, name: row.name, icon: row.icon || '', sort: row.sort, status: row.status })
  dialogVisible.value = true
}

async function onSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const data = { name: form.name, icon: form.icon || undefined, sort: form.sort, status: form.status }
    if (form.id) {
      await updateType(form.id, data)
    } else {
      await createType(data)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

/** 显示 / 隐藏切换 */
async function onToggleStatus(row) {
  await updateTypeStatus(row.id, row.status === 0 ? 1 : 0)
  ElMessage.success(row.status === 0 ? '已隐藏' : '已显示')
  load()
}

/** 删除：后端只提供批量接口，删一条时 ids 只传一个 */
async function onDelete(row) {
  await ElMessageBox.confirm(`确定删除分类「${row.name}」吗？`, '警告', { type: 'warning' })
  await batchDeleteTypes([row.id])
  ElMessage.success('已删除')
  load()
}

async function onBatchDelete() {
  await ElMessageBox.confirm(`确定删除选中的 ${selection.value.length} 个分类吗？`, '警告', { type: 'warning' })
  await batchDeleteTypes(selection.value.map(x => x.id))
  ElMessage.success('已批量删除')
  load()
}
</script>

<style scoped>
.w220 { width: 220px; }
.w140 { width: 140px; }
.spacer { flex: 1; }

.type-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
}

.sort-tip {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}
</style>
