<template>
  <div v-if="drama">
    <div class="section-head" style="margin-top: 6px">
      <div>
        <h1 class="page-title" style="margin: 0">{{ drama.title }} · 剧集管理</h1>
        <div class="page-sub" style="margin: 6px 0 0">
          共 {{ episodes.length }} 集，增删剧集后会自动同步总集数
        </div>
      </div>
      <el-button type="primary" @click="openCreate">＋ 添加剧集</el-button>
    </div>

    <div class="panel" style="margin-top: 18px; padding: 8px 12px 12px">
      <el-table :data="episodes" empty-text="还没有剧集，点击右上角添加第一集">
        <el-table-column label="集数" width="90">
          <template #default="{ row }">第 {{ row.episodeNo }} 集</template>
        </el-table-column>
        <el-table-column prop="title" label="分集标题" />
        <el-table-column prop="durationText" label="时长" width="90" />
        <el-table-column label="播放量" width="110">
          <template #default="{ row }">{{ formatCount(row.playCount) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="230">
          <template #default="{ row }">
            <el-button link type="primary" @click="play(row)">播放 +1</el-button>
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" :title="editing ? '编辑剧集' : '添加剧集'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="集数" prop="episodeNo">
          <el-input-number v-model="form.episodeNo" :min="1" :max="500" />
        </el-form-item>
        <el-form-item label="分集标题" prop="title">
          <el-input v-model="form.title" maxlength="60" />
        </el-form-item>
        <el-form-item label="时长（秒）" prop="duration">
          <el-input-number v-model="form.duration" :min="10" :max="3600" />
        </el-form-item>
        <el-form-item label="播放地址">
          <el-input v-model="form.videoUrl" placeholder="选填，例如 https://.../ep01.mp4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { dramaApi, episodeApi } from '../api'
import { formatCount } from '../utils/format'

const route = useRoute()
const drama = ref(null)
const episodes = ref([])
const visible = ref(false)
const editing = ref(null)
const saving = ref(false)
const formRef = ref()
const form = reactive({ episodeNo: 1, title: '', duration: 120, videoUrl: '' })
const rules = {
  episodeNo: [{ required: true, message: '请输入集数', trigger: 'blur' }],
  title: [{ required: true, message: '请输入分集标题', trigger: 'blur' }],
  duration: [{ required: true, message: '请输入时长', trigger: 'blur' }]
}

async function load() {
  const { data } = await dramaApi.detail(route.params.id)
  drama.value = data.drama
  episodes.value = data.episodes || []
}

function resetForm() {
  const maxNo = episodes.value.reduce((m, e) => Math.max(m, e.episodeNo || 0), 0)
  Object.assign(form, { episodeNo: maxNo + 1, title: '', duration: 120, videoUrl: '' })
}

function openCreate() {
  editing.value = null
  resetForm()
  visible.value = true
}

function openEdit(row) {
  editing.value = row
  Object.assign(form, {
    episodeNo: row.episodeNo, title: row.title, duration: row.duration, videoUrl: row.videoUrl || ''
  })
  visible.value = true
}

async function save() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const payload = {
      episodeNo: form.episodeNo,
      title: form.title,
      duration: form.duration,
      videoUrl: form.videoUrl || null
    }
    if (editing.value) {
      await episodeApi.update(editing.value.id, payload)
      ElMessage.success('剧集已更新')
    } else {
      await episodeApi.create(route.params.id, payload)
      ElMessage.success('剧集已添加')
    }
    visible.value = false
    await load()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function play(row) {
  await episodeApi.play(row.id)
  ElMessage.success(`第 ${row.episodeNo} 集播放量 +1`)
  await load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除第 ${row.episodeNo} 集《${row.title}》吗？`, '删除确认', { type: 'warning' })
  await episodeApi.remove(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>
