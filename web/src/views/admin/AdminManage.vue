<template>
  <el-card shadow="never">
    <!-- 筛选工具栏 -->
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="用户名 / 昵称" clearable class="w180" @keyup.enter="onSearch" />
      <el-select v-model="query.role" placeholder="角色" clearable class="w110" @change="onSearch">
        <el-option label="管理员" value="admin" />
        <el-option label="超级管理员" value="super_admin" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable class="w100" @change="onSearch">
        <el-option label="正常" :value="0" />
        <el-option label="禁用" :value="1" />
      </el-select>
      <!-- 开始 / 结束日期各自独立选择，且互相限制：开始不能晚于结束，结束不能早于开始 -->
      <el-date-picker
        v-model="startDate"
        type="date"
        placeholder="创建开始日期"
        value-format="YYYY-MM-DD"
        class="w140"
        :disabled-date="disabledStartDate"
        @change="onSearch"
      />
      <span class="range-sep">至</span>
      <el-date-picker
        v-model="endDate"
        type="date"
        placeholder="创建结束日期"
        value-format="YYYY-MM-DD"
        class="w140"
        :disabled-date="disabledEndDate"
        @change="onSearch"
      />
      <el-button type="primary" @click="onSearch">查询</el-button>
      <el-button @click="onReset">重置</el-button>
      <div class="spacer" />
      <el-button type="primary" @click="onAdd">新增管理员</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="头像" width="70">
        <template #default="{ row }">
          <el-image v-if="row.avatar" :src="row.avatar" fit="cover" class="avatar" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="username" label="用户名" min-width="110">
        <template #default="{ row }">
          {{ row.username }}
          <el-tag v-if="row.id === store.userInfo?.id" size="small" type="info" class="self-tag">当前登录</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="昵称" min-width="110">
        <template #default="{ row }">{{ row.nickname || '-' }}</template>
      </el-table-column>
      <el-table-column label="角色" width="110">
        <template #default="{ row }">
          <el-tag :type="ADMIN_ROLE_TAG[row.role]" size="small">{{ ADMIN_ROLE[row.role] || row.role }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="ACCOUNT_STATUS_TAG[row.status]" size="small">{{ ACCOUNT_STATUS[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="最后登录" width="160">
        <template #default="{ row }">{{ formatTime(row.lastLoginTime) }}</template>
      </el-table-column>
      <el-table-column label="创建时间" width="160">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="300" fixed="right">
        <template #default="{ row }">
          <!-- 固定两行网格：第一行 详情/编辑/改角色/禁用，第二行 重置密码/删除；
               当前登录行不显示改角色/禁用/删除，用隐形占位保持按钮位置和其他行一致 -->
          <div class="ops">
            <el-button link type="primary" @click="onDetail(row)">详情</el-button>
            <el-button link type="primary" @click="onEdit(row)">编辑</el-button>
            <template v-if="row.id !== store.userInfo?.id">
              <el-button link type="warning" @click="onChangeRole(row)">
                {{ row.role === 'super_admin' ? '降为管理员' : '升为超管' }}
              </el-button>
              <el-button
                link
                :type="row.status === 0 ? 'warning' : 'success'"
                @click="onToggleStatus(row)"
              >
                {{ row.status === 0 ? '禁用' : '启用' }}
              </el-button>
            </template>
            <template v-else>
              <span class="op-placeholder" />
              <span class="op-placeholder" />
            </template>
            <el-button link type="warning" @click="onResetPassword(row)">重置密码</el-button>
            <el-button v-if="row.id !== store.userInfo?.id" link type="danger" @click="onDelete(row)">删除</el-button>
          </div>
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

    <!-- 管理员详情对话框 -->
    <el-dialog v-model="detailVisible" title="管理员详情" width="480px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="管理员编号">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ detail.username }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ detail.nickname || '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="ADMIN_ROLE_TAG[detail.role]" size="small">{{ ADMIN_ROLE[detail.role] || detail.role }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="ACCOUNT_STATUS_TAG[detail.status]" size="small">{{ ACCOUNT_STATUS[detail.status] }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="最后登录">{{ formatTime(detail.lastLoginTime) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(detail.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatTime(detail.updateTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 新增管理员对话框 -->
    <el-dialog v-model="addVisible" title="新增管理员" width="520px">
      <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="addForm.username" maxlength="20" placeholder="字母、数字、下划线，4~20位" />
        </el-form-item>
        <el-form-item label="初始密码" prop="password">
          <el-input v-model="addForm.password" type="password" show-password maxlength="64" placeholder="6~64个字符" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="addForm.confirmPassword" type="password" show-password maxlength="64" placeholder="再次输入初始密码" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="addForm.nickname" maxlength="50" show-word-limit placeholder="选填" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-radio-group v-model="addForm.role">
            <el-radio value="admin">管理员</el-radio>
            <el-radio value="super_admin">超级管理员</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="onSubmitAdd">创建</el-button>
      </template>
    </el-dialog>

    <!-- 编辑管理员资料对话框 -->
    <el-dialog v-model="dialogVisible" title="编辑管理员资料" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="用户名">
          <el-input :model-value="form.username" disabled />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" maxlength="50" show-word-limit placeholder="留空表示不修改" />
        </el-form-item>
        <el-form-item label="头像">
          <ImageUpload v-model="form.avatar" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="onSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 重置密码对话框 -->
    <el-dialog v-model="pwdVisible" :title="`重置密码 - ${pwdForm.username}`" width="460px">
      <el-alert type="warning" :closable="false" class="pwd-tip" title="重置成功后，该管理员的全部登录会话将失效，需使用新密码重新登录。" />
      <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="90px">
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password maxlength="64" placeholder="6~64个字符" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password maxlength="64" placeholder="再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="onSubmitPassword">确认重置</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  pageAdminAdmins, getAdminAdmin, createAdmin, updateAdmin,
  updateAdminRole, updateAdminStatus, resetAdminPassword, deleteAdmin
} from '@/api/admin'
import { ACCOUNT_STATUS, ACCOUNT_STATUS_TAG, ADMIN_ROLE, ADMIN_ROLE_TAG, formatTime, cleanParams } from '@/utils/dict'
import { useUserStore } from '@/store/user'
import ImageUpload from '@/components/ImageUpload.vue'

const store = useUserStore()

const list = ref([])
const total = ref(0)
const loading = ref(false)

const query = reactive({ keyword: '', role: null, status: null, page: 1, size: 10 })
// 创建时间的开始 / 结束日期（两个独立选择器，提交时拼成后端要的 LocalDateTime 格式）
const startDate = ref(null)
const endDate = ref(null)

/** 开始日期不能晚于已选的结束日期 */
function disabledStartDate(d) {
  return endDate.value ? d > new Date(endDate.value + 'T00:00:00') : false
}

/** 结束日期不能早于已选的开始日期 */
function disabledEndDate(d) {
  return startDate.value ? d < new Date(startDate.value + 'T00:00:00') : false
}

const detailVisible = ref(false)
const detail = ref({})

const submitting = ref(false)

/* ---- 新增 ---- */
const addVisible = ref(false)
const addFormRef = ref()
const addForm = reactive({ username: '', password: '', confirmPassword: '', nickname: '', role: 'admin' })

const addRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]{4,20}$/, message: '用户名只能包含字母、数字和下划线，长度为4到20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入初始密码', trigger: 'blur' },
    { min: 6, max: 64, message: '密码长度必须在6到64个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入初始密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== addForm.password) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

/* ---- 编辑资料 ---- */
const dialogVisible = ref(false)
const formRef = ref()
// 表单字段与后端 AdminUpdateRequest 对应（username 仅展示，不提交）
const form = reactive({ id: null, username: '', nickname: '', avatar: '' })

const rules = {
  nickname: [{ max: 50, message: '昵称长度不能超过50个字符', trigger: 'blur' }]
}

/* ---- 重置密码 ---- */
const pwdVisible = ref(false)
const pwdFormRef = ref()
const pwdForm = reactive({ id: null, username: '', newPassword: '', confirmPassword: '' })

const pwdRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 64, message: '密码长度必须在6到64个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.newPassword) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await pageAdminAdmins(buildParams())
    list.value = res.data.records || []
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

/** 组装查询参数：把开始 / 结束日期拼成后端 LocalDateTime 格式（ISO DATE_TIME） */
function buildParams() {
  const p = { ...query }
  if (startDate.value) p.createTimeStart = startDate.value + 'T00:00:00'
  if (endDate.value) p.createTimeEnd = endDate.value + 'T23:59:59'
  return cleanParams(p)
}

function onSearch() {
  query.page = 1
  load()
}

function onReset() {
  Object.assign(query, { keyword: '', role: null, status: null, page: 1 })
  startDate.value = null
  endDate.value = null
  load()
}

/** 详情：调 GET /admin/admin/{id} 拿最新数据展示 */
async function onDetail(row) {
  const res = await getAdminAdmin(row.id)
  detail.value = res.data
  detailVisible.value = true
}

/* ---- 新增 ---- */
function onAdd() {
  Object.assign(addForm, { username: '', password: '', confirmPassword: '', nickname: '', role: 'admin' })
  addVisible.value = true
}

async function onSubmitAdd() {
  await addFormRef.value.validate()
  submitting.value = true
  try {
    await createAdmin({
      username: addForm.username,
      password: addForm.password,
      confirmPassword: addForm.confirmPassword,
      nickname: addForm.nickname || undefined,
      role: addForm.role
    })
    ElMessage.success('创建成功')
    addVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

/* ---- 编辑资料 ---- */
function onEdit(row) {
  Object.assign(form, { id: row.id, username: row.username, nickname: row.nickname || '', avatar: row.avatar || '' })
  dialogVisible.value = true
}

async function onSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    // 空字符串不提交（后端字段均可选，留空表示不修改）
    await updateAdmin(form.id, cleanParams({ nickname: form.nickname, avatar: form.avatar }))
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

/* ---- 改角色（admin ↔ super_admin 互切，改后对方会话失效） ---- */
async function onChangeRole(row) {
  const target = row.role === 'super_admin' ? 'admin' : 'super_admin'
  await ElMessageBox.confirm(
    `确定将「${row.username}」的角色改为「${ADMIN_ROLE[target]}」吗？修改后其登录会话将立即失效。`,
    '修改角色',
    { type: 'warning' }
  )
  await updateAdminRole(row.id, target)
  ElMessage.success('角色已修改')
  load()
}

/* ---- 禁用 / 启用切换（禁用后对方会话失效） ---- */
async function onToggleStatus(row) {
  const target = row.status === 0 ? 1 : 0
  if (target === 1) {
    await ElMessageBox.confirm(`确定禁用管理员「${row.username}」吗？禁用后其登录会话将立即失效。`, '警告', { type: 'warning' })
  }
  await updateAdminStatus(row.id, target)
  ElMessage.success(target === 1 ? '已禁用' : '已启用')
  load()
}

/* ---- 重置密码 ---- */
function onResetPassword(row) {
  Object.assign(pwdForm, { id: row.id, username: row.username, newPassword: '', confirmPassword: '' })
  pwdVisible.value = true
}

async function onSubmitPassword() {
  await pwdFormRef.value.validate()
  submitting.value = true
  try {
    await resetAdminPassword(pwdForm.id, {
      newPassword: pwdForm.newPassword,
      confirmPassword: pwdForm.confirmPassword
    })
    ElMessage.success('密码已重置')
    pwdVisible.value = false
  } finally {
    submitting.value = false
  }
}

/* ---- 逻辑删除（后端限制：不能删自己、不能删最后一个正常超管） ---- */
async function onDelete(row) {
  await ElMessageBox.confirm(`确定删除管理员「${row.username}」吗？删除后不可恢复。`, '警告', { type: 'warning' })
  await deleteAdmin(row.id)
  ElMessage.success('已删除')
  load()
}
</script>

<style scoped>
.w180 { width: 180px; }
.w110 { width: 110px; }
.w100 { width: 100px; }
.w140 { width: 140px; }
.spacer { flex: 1; }

.range-sep {
  color: #909399;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
}

.self-tag {
  margin-left: 6px;
}

.pwd-tip {
  margin-bottom: 16px;
}

/* 操作列：两行网格，按钮位置固定，上下行自动对齐 */
.ops {
  display: grid;
  grid-template-columns: repeat(4, max-content);
  column-gap: 2px;
  justify-content: start;
}

.ops .el-button {
  margin: 0;
}

/* 当前登录行的隐形占位：保持网格坑位，按钮位置与其他行一致 */
.op-placeholder {
  visibility: hidden;
}
</style>
