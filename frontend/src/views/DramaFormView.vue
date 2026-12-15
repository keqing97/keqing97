<template>
  <div class="form-card">
    <h2>{{ isEdit ? '编辑漫剧' : '投稿新漫剧' }}</h2>
    <p class="form-hint">
      {{ isEdit ? '修改已上架 / 已驳回 / 已下架的作品后会重新进入待审核状态' : '提交后由管理员审核，通过后上架到漫剧库' }}
    </p>

    <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
      <el-form-item label="漫剧名称" prop="title">
        <el-input v-model="form.title" maxlength="60" show-word-limit placeholder="例如：星海拾荒者" />
      </el-form-item>
      <el-form-item label="分类" prop="category">
        <el-select v-model="form.category" placeholder="请选择分类" style="width: 220px">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
      </el-form-item>
      <el-form-item label="封面">
        <div class="cover-upload">
          <img class="cover-preview" :src="coverOf(form.coverUrl)" alt="封面预览" />
          <div>
            <el-upload :show-file-list="false" :http-request="uploadCover" accept="image/png,image/jpeg,image/gif,image/webp">
              <el-button :loading="uploading">上传封面</el-button>
            </el-upload>
            <div class="form-hint" style="margin: 8px 0 0">
              支持 png / jpg / gif / webp，最大 5MB；不上传则使用默认封面
            </div>
          </div>
        </div>
      </el-form-item>
      <el-form-item label="评分">
        <el-input-number v-model="form.rating" :min="0" :max="10" :step="0.1" :precision="1" />
        <span class="form-hint" style="margin-left: 12px">0-10 分，可不填</span>
      </el-form-item>
      <el-form-item label="上线日期">
        <el-date-picker v-model="form.releaseDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
      </el-form-item>
      <el-form-item label="剧情简介" prop="description">
        <el-input v-model="form.description" type="textarea" :rows="5" maxlength="500" show-word-limit
                  placeholder="一句话介绍世界观和看点" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="saving" @click="save">{{ isEdit ? '保存修改' : '提交审核' }}</el-button>
        <el-button @click="router.back()">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { dramaApi, fileApi } from '../api'
import { coverOf } from '../utils/format'

const route = useRoute()
const router = useRouter()
const categories = ['都市脑洞', '古风穿越', '悬疑推理', '甜宠恋爱', '热血玄幻', '科幻末世']
const formRef = ref()
const saving = ref(false)
const uploading = ref(false)
const isEdit = computed(() => !!route.params.id)
const form = reactive({
  title: '', category: '', coverUrl: '', description: '', rating: null, releaseDate: null
})
const rules = {
  title: [
    { required: true, message: '请输入漫剧名称', trigger: 'blur' },
    { max: 60, message: '不能超过 60 个字符', trigger: 'blur' }
  ],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

async function uploadCover({ file }) {
  uploading.value = true
  try {
    const { data } = await fileApi.upload(file)
    form.coverUrl = data.url
    ElMessage.success('封面上传成功')
  } finally {
    uploading.value = false
  }
}

async function save() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  const payload = {
    title: form.title,
    category: form.category,
    coverUrl: form.coverUrl || null,
    description: form.description || null,
    rating: form.rating === null || form.rating === '' ? null : form.rating,
    releaseDate: form.releaseDate || null
  }
  try {
    if (isEdit.value) {
      await dramaApi.update(route.params.id, payload)
      ElMessage.success('保存成功，作品已重新提交审核')
    } else {
      await dramaApi.create(payload)
      ElMessage.success('提交成功，请等待管理员审核')
    }
    router.push('/my/dramas')
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  if (!isEdit.value) return
  const { data } = await dramaApi.detail(route.params.id)
  const d = data.drama
  form.title = d.title
  form.category = d.category
  form.coverUrl = d.coverUrl || ''
  form.description = d.description || ''
  form.rating = d.rating
  form.releaseDate = d.releaseDate
})
</script>
