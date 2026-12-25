<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <span>收货地址</span>
          <el-button type="primary" @click="onAdd">新增地址</el-button>
        </div>
      </template>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="receiverName" label="收货人" width="110" />
        <el-table-column prop="receiverPhone" label="联系电话" width="140" />
        <el-table-column label="所在地区" min-width="200">
          <template #default="{ row }">
            {{ [row.province, row.city, row.district].filter(Boolean).join(' ') }}
          </template>
        </el-table-column>
        <el-table-column prop="detailAddress" label="详细地址" min-width="200" show-overflow-tooltip />
        <el-table-column label="默认" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.isDefault === 1" type="success" size="small">默认</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="onEdit(row)">编辑</el-button>
            <el-button v-if="row.isDefault !== 1" link type="success" @click="onSetDefault(row)">设为默认</el-button>
            <el-button link type="danger" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="还没有收货地址，点击右上角新增" />
        </template>
      </el-table>
    </el-card>

    <!-- 新增 / 编辑地址对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑地址' : '新增地址'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="form.receiverName" maxlength="50" />
        </el-form-item>
        <el-form-item label="联系电话" prop="receiverPhone">
          <el-input v-model="form.receiverPhone" maxlength="20" />
        </el-form-item>
        <el-form-item label="所在地区">
          <div class="region">
            <el-input v-model="form.province" placeholder="省份" />
            <el-input v-model="form.city" placeholder="城市" />
            <el-input v-model="form.district" placeholder="区县" />
          </div>
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input v-model="form.detailAddress" type="textarea" :rows="2" maxlength="255" placeholder="街道、楼栋、门牌号等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="onSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listAddresses, createAddress, updateAddress, setDefaultAddress, deleteAddress } from '@/api/address'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref()

// 表单字段与后端 AddressSaveRequest 一一对应（id 仅用于区分编辑）
const form = reactive({
  id: null,
  receiverName: '',
  receiverPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: ''
})

const rules = {
  receiverName: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  receiverPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^[0-9+\- ]{6,20}$/, message: '收货人电话格式不正确', trigger: 'blur' }
  ],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await listAddresses()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function onAdd() {
  Object.assign(form, { id: null, receiverName: '', receiverPhone: '', province: '', city: '', district: '', detailAddress: '' })
  dialogVisible.value = true
}

function onEdit(row) {
  Object.assign(form, row)
  dialogVisible.value = true
}

async function onSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const data = {
      receiverName: form.receiverName,
      receiverPhone: form.receiverPhone,
      province: form.province,
      city: form.city,
      district: form.district,
      detailAddress: form.detailAddress
    }
    if (form.id) {
      await updateAddress(form.id, data)
    } else {
      await createAddress(data)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

async function onSetDefault(row) {
  await setDefaultAddress(row.id)
  ElMessage.success('已设为默认地址')
  load()
}

async function onDelete(row) {
  await ElMessageBox.confirm('确定删除该地址吗？', '提示', { type: 'warning' })
  await deleteAddress(row.id)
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

.region {
  display: flex;
  gap: 8px;
  width: 100%;
}
</style>
