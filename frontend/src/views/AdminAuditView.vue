<template>
  <div>
    <h1 class="page-title">审核台</h1>
    <div class="page-sub">审核作者提交的漫剧，通过后即可在漫剧库展示</div>

    <div class="toolbar">
      <el-radio-group v-model="filters.status" @change="search">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="PENDING">待审核</el-radio-button>
        <el-radio-button value="APPROVED">已通过</el-radio-button>
        <el-radio-button value="REJECTED">已驳回</el-radio-button>
        <el-radio-button value="OFFLINE">已下架</el-radio-button>
      </el-radio-group>
      <el-input v-model="filters.keyword" placeholder="按标题搜索" clearable style="width: 200px" @keyup.enter="search" />
      <el-button type="primary" @click="search">查询</el-button>
    </div>

    <div class="panel" style="padding: 8px 12px 12px">
      <el-table :data="list" empty-text="暂无数据">
        <el-table-column label="封面" width="72">
          <template #default="{ row }">
            <img :src="coverOf(row.coverUrl)" style="width: 44px; aspect-ratio: 3/4; object-fit: cover; border-radius: 6px" />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="漫剧名称" min-width="150" />
        <el-table-column prop="authorName" label="作者" width="120" />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="router.push(`/dramas/${row.id}`)">查看</el-button>
            <template v-if="row.status === 'PENDING'">
              <el-button link type="success" @click="approve(row)">通过</el-button>
              <el-button link type="danger" @click="openReject(row)">驳回</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrap">
      <el-pagination background layout="prev, pager, next, total" :total="total" :page-size="size"
                     :current-page="page + 1" @current-change="onPage" />
    </div>

    <el-dialog v-model="rejectVisible" title="驳回作品" width="480px">
      <p style="color: var(--muted); margin-top: 0">作品：《{{ rejecting?.title }}》</p>
      <el-input v-model="rejectReason" type="textarea" :rows="4" maxlength="200" show-word-limit
                placeholder="请填写驳回原因，例如：封面与题材不符，请修改后重新提交" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" :loading="saving" @click="reject">确认驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '../api'
import { coverOf, formatDateTime, statusLabel, statusType } from '../utils/format'

const router = useRouter()
const filters = reactive({ status: 'PENDING', keyword: '' })
const list = ref([])
const total = ref(0)
const page = ref(0)
const size = 10
const saving = ref(false)
const rejectVisible = ref(false)
const rejecting = ref(null)
const rejectReason = ref('')

async function load() {
  const { data } = await adminApi.dramas({
    status: filters.status || undefined,
    keyword: filters.keyword || undefined,
    page: page.value,
    size
  })
  list.value = data.content || []
  total.value = data.total || 0
}

function search() {
  page.value = 0
  load()
}

function onPage(p) {
  page.value = p - 1
  load()
}

async function approve(row) {
  await ElMessageBox.confirm(`确认通过《${row.title}》并上架吗？`, '审核通过', { type: 'success' })
  await adminApi.approve(row.id, { remark: '审核通过' })
  ElMessage.success('已通过审核')
  load()
}

function openReject(row) {
  rejecting.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}

async function reject() {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请填写驳回原因')
    return
  }
  saving.value = true
  try {
    await adminApi.reject(rejecting.value.id, { reason: rejectReason.value.trim() })
    ElMessage.success('已驳回')
    rejectVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>
