<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>{{ isEdit ? '编辑商品' : '发布商品' }}</template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="90px"
        class="form"
      >
        <el-form-item label="商品标题" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="一句话说明你的闲置" />
        </el-form-item>

        <el-form-item label="商品分类" prop="typeId">
          <el-select v-model="form.typeId" placeholder="选择分类" class="w240">
            <el-option v-for="t in types" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>

        <el-form-item label="商品图片" prop="images">
          <ImagesUpload v-model="form.images" :limit="9" />
        </el-form-item>

        <el-form-item label="售价" prop="price">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" class="w240" controls-position="right" />
        </el-form-item>

        <el-form-item label="原价" prop="originalPrice">
          <el-input-number v-model="form.originalPrice" :min="0.01" :precision="2" class="w240" controls-position="right" />
        </el-form-item>

        <el-form-item label="成色" prop="conditionLevel">
          <el-radio-group v-model="form.conditionLevel">
            <el-radio v-for="(label, value) in CONDITION_LEVEL" :key="value" :value="Number(value)">
              {{ label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="所在地">
          <div class="region">
            <el-input v-model="form.province" placeholder="省份" class="w160" />
            <el-input v-model="form.city" placeholder="城市" class="w160" />
            <el-input v-model="form.district" placeholder="区县" class="w160" />
          </div>
        </el-form-item>

        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="5"
            maxlength="5000"
            show-word-limit
            placeholder="介绍一下商品的来源、使用情况、出手原因等"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="onSubmit">
            {{ isEdit ? '保存修改' : '立即发布' }}
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createGoods, getGoodsForEdit, updateGoods } from '@/api/goods'
import { listTypes } from '@/api/common'
import { CONDITION_LEVEL } from '@/utils/dict'
import ImagesUpload from '@/components/ImagesUpload.vue'

const route = useRoute()
const router = useRouter()

// 路由 /goods/edit/:id 带 id 即编辑模式，/goods/publish 为发布模式
const isEdit = computed(() => !!route.params.id)

const formRef = ref()
const submitting = ref(false)
const types = ref([])

// 表单字段与后端 GoodsSaveRequest 一一对应
// 用工厂函数生成初始值，保证每次重置都拿到全新对象（避免 images 数组共享引用）
function makeInitialForm() {
  return {
    typeId: null,
    title: '',
    description: '',
    price: null,
    originalPrice: null,
    images: [],
    conditionLevel: 2,
    province: '',
    city: '',
    district: ''
  }
}

const form = reactive(makeInitialForm())

const rules = {
  title: [
    { required: true, message: '请输入商品标题', trigger: 'blur' },
    { max: 100, message: '商品标题不能超过100个字符', trigger: 'blur' }
  ],
  typeId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  images: [
    {
      validator: (rule, value, callback) => {
        if (!value || !value.length) callback(new Error('至少上传一张商品图片'))
        else callback()
      },
      trigger: 'change'
    }
  ],
  price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  conditionLevel: [{ required: true, message: '请选择成色', trigger: 'change' }],
  description: [{ max: 5000, message: '商品描述不能超过5000个字符', trigger: 'blur' }]
}

onMounted(() => {
  listTypes().then(res => { types.value = res.data || [] })
  initForm()
})

// 「发布商品」/goods/publish 和「编辑商品」/goods/edit/:id 复用同一组件，
// 路由切换时组件不会重新挂载（onMounted 只执行一次），
// 需监听 id 变化：进入编辑回显商品数据，回到发布则清空表单
watch(() => route.params.id, initForm)

/**
 * 初始化表单
 * 编辑模式：根据路由 id 回显商品数据；发布模式：重置为空白表单
 */
async function initForm() {
  if (isEdit.value) {
    const res = await getGoodsForEdit(route.params.id)
    const g = res.data
    Object.assign(form, {
      typeId: g.typeId,
      title: g.title,
      description: g.description,
      price: g.price,
      originalPrice: g.originalPrice,
      images: g.images || [],
      conditionLevel: g.conditionLevel,
      province: g.province || '',
      city: g.city || '',
      district: g.district || ''
    })
  } else {
    Object.assign(form, makeInitialForm())
    formRef.value?.clearValidate()
  }
}

async function onSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateGoods(route.params.id, { ...form })
      ElMessage.success('修改成功')
    } else {
      await createGoods({ ...form })
      ElMessage.success('发布成功')
    }
    router.push('/my/goods')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.form {
  max-width: 720px;
}

.w240 { width: 240px; }
.w160 { width: 160px; }

.region {
  display: flex;
  gap: 12px;
}
</style>
