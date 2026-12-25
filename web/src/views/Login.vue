<template>
  <div class="auth-page">
    <el-card class="auth-card">
      <h2 class="title">校园二手交易平台</h2>
      <p class="sub">请选择登录身份</p>

      <el-radio-group v-model="form.accountType" class="role-group">
        <el-radio-button value="USER">普通用户</el-radio-button>
        <el-radio-button value="ADMIN">管理员</el-radio-button>
      </el-radio-group>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        size="large"
        @keyup.enter="onSubmit"
      >
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            placeholder="密码"
            prefix-icon="Lock"
          />
        </el-form-item>
        <el-button type="primary" class="submit" :loading="loading" @click="onSubmit">
          登 录
        </el-button>
      </el-form>

      <div class="links">
        <span>没有账号？</span>
        <el-link type="primary" @click="$router.push('/register')">注册普通用户</el-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api/auth'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const formRef = ref()
const loading = ref(false)

// accountType 对应后端 LoginRequest.accountType（USER / ADMIN）
const form = reactive({
  username: '',
  password: '',
  accountType: 'USER'
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function onSubmit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const res = await login({ ...form })
    store.setLogin(res.data)
    ElMessage.success('登录成功')
    // 按角色分流：管理员进后台，普通用户回来源页或首页
    if (form.accountType === 'ADMIN') {
      router.push('/admin')
    } else {
      router.push(route.query.redirect || '/')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e0f0ff 0%, #f5f7fa 100%);
}

.auth-card {
  width: 400px;
  padding: 12px 16px;
}

.title {
  margin: 0;
  text-align: center;
  color: #303133;
}

.sub {
  text-align: center;
  color: #909399;
  font-size: 13px;
}

.role-group {
  display: flex;
  justify-content: center;
  width: 100%;
  margin-bottom: 20px;
}

.submit {
  width: 100%;
}

.links {
  margin-top: 16px;
  text-align: center;
  font-size: 13px;
  color: #909399;
}
</style>
