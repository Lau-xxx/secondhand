<template>
  <el-card shadow="never">
    <!-- 筛选工具栏 -->
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="按标题搜索" clearable class="w220" @keyup.enter="onSearch" />
      <el-select v-model="query.status" placeholder="状态" clearable class="w140" @change="onSearch">
        <el-option label="草稿" :value="0" />
        <el-option label="已发布" :value="1" />
      </el-select>
      <el-button type="primary" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
      <div class="spacer" />
      <el-button type="primary" @click="onAdd">新增公告</el-button>
      <el-button type="danger" :disabled="!selection.length" @click="onBatchDelete">批量删除</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe @selection-change="selection = $event">
      <el-table-column type="selection" width="50" />
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
      <el-table-column label="置顶" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.isTop === 1" type="danger" size="small">置顶</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="NOTICE_STATUS_TAG[row.status]" size="small">{{ NOTICE_STATUS[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="165">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="修改时间" width="165">
        <template #default="{ row }">{{ formatTime(row.updateTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="onEdit(row)">编辑</el-button>
          <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="onTogglePublish(row)">
            {{ row.status === 1 ? '取消发布' : '发布' }}
          </el-button>
          <el-button link :type="row.isTop === 1 ? 'info' : 'danger'" @click="onToggleTop(row)">
            {{ row.isTop === 1 ? '取消置顶' : '置顶' }}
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

    <!-- 新增 / 编辑公告对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑公告' : '新增公告'" width="640px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" />
        </el-form-item>
        <el-form-item label="是否置顶" prop="isTop">
          <el-radio-group v-model="form.isTop">
            <el-radio :value="0">否</el-radio>
            <el-radio :value="1">是</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">草稿</el-radio>
            <el-radio :value="1">发布</el-radio>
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
import {
  pageAdminNotices, createNotice, updateNotice, deleteNotice,
  batchDeleteNotices, toggleNoticePublish, updateNoticeTop
} from '@/api/admin'
import { NOTICE_STATUS, NOTICE_STATUS_TAG, formatTime, cleanParams } from '@/utils/dict'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const selection = ref([])

const query = reactive({ keyword: '', status: null, page: 1, size: 10 })

const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref()

// 表单字段与后端 NoticeSaveRequest 一一对应（id 仅用于区分编辑）
const form = reactive({ id: null, title: '', content: '', isTop: 0, status: 0 })

const rules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { max: 100, message: '公告标题不能超过100个字符', trigger: 'blur' }
  ],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await pageAdminNotices(cleanParams(query))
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
  Object.assign(form, { id: null, title: '', content: '', isTop: 0, status: 0 })
  dialogVisible.value = true
}

function onEdit(row) {
  Object.assign(form, { id: row.id, title: row.title, content: row.content, isTop: row.isTop, status: row.status })
  dialogVisible.value = true
}

async function onSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const data = { title: form.title, content: form.content, isTop: form.isTop, status: form.status }
    if (form.id) {
      await updateNotice(form.id, data)
    } else {
      await createNotice(data)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

/** 发布 / 取消发布切换（后端接口直接切换状态，无需传参） */
async function onTogglePublish(row) {
  await toggleNoticePublish(row.id)
  ElMessage.success(row.status === 1 ? '已取消发布' : '已发布')
  load()
}

/** 置顶 / 取消置顶 */
async function onToggleTop(row) {
  await updateNoticeTop(row.id, row.isTop === 1 ? 0 : 1)
  ElMessage.success(row.isTop === 1 ? '已取消置顶' : '已置顶')
  load()
}

async function onDelete(row) {
  await ElMessageBox.confirm(`确定删除公告「${row.title}」吗？`, '警告', { type: 'warning' })
  await deleteNotice(row.id)
  ElMessage.success('已删除')
  load()
}

async function onBatchDelete() {
  await ElMessageBox.confirm(`确定删除选中的 ${selection.value.length} 条公告吗？`, '警告', { type: 'warning' })
  await batchDeleteNotices(selection.value.map(x => x.id))
  ElMessage.success('已批量删除')
  load()
}
</script>

<style scoped>
.w220 { width: 220px; }
.w140 { width: 140px; }
.spacer { flex: 1; }
</style>
