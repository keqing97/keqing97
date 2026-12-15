<template>
  <div>
    <div class="section-head" style="margin-top: 6px">
      <h1 class="page-title" style="margin: 0">我的作品</h1>
      <el-button type="primary" @click="router.push('/my/dramas/new')">＋ 投稿新漫剧</el-button>
    </div>
    <div class="page-sub">作品提交后需管理员审核，通过后才会出现在漫剧库</div>

    <div class="toolbar">
      <el-input v-model="filters.keyword" placeholder="按标题搜索" clearable style="width: 220px" @keyup.enter="search" />
      <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 150px">
        <el-option v-for="(item, key) in statusMap" :key="key" :label="item.label" :value="key" />
      </el-select>
      <el-button type="primary" @click="search">筛选</el-button>
    </div>

    <div class="panel" style="padding: 8px 12px 12px">
      <el-table :data="list" style="width: 100%" empty-text="还没有作品，点击右上角开始投稿吧">
        <el-table-column label="封面" width="72">
          <template #default="{ row }">
            <img :src="coverOf(row.coverUrl)" :alt="row.title"
                 style="width: 44px; aspect-ratio: 3/4; object-fit: cover; border-radius: 6px" />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="漫剧名称" min-width="160" />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalEpisodes" label="集数" width="70" />
        <el-table-column label="播放量" width="100">
          <template #default="{ row }">{{ formatCount(row.playCount) }}</template>
        </el-table-column>
        <el-table-column label="更新时间" width="150">
          <template #default="{ row }">{{ formatDateTime(row.updatedAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="router.push(`/dramas/${row.id}`)">查看</el-button>
            <el-button link type="primary" @click="router.push(`/my/dramas/${row.id}/edit`)">编辑</el-button>
            <el-button link type="primary" @click="router.push(`/my/dramas/${row.id}/episodes`)">剧集</el-button>
            <el-button v-if="['REJECTED', 'OFFLINE'].includes(row.status)" link type="success"
                       @click="resubmit(row)">重提</el-button>
            <el-button v-if="row.status === 'APPROVED'" link type="warning" @click="offline(row)">下架</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrap">
      <el-pagination background layout="prev, pager, next, total" :total="total" :page-size="size"
                     :current-page="page + 1" @current-change="onPage" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { dramaApi, myApi } from '../api'
import {
  coverOf, formatCount, formatDateTime, statusLabel, statusMap, statusType
} from '../utils/format'

const router = useRouter()
const filters = reactive({ keyword: '', status: '' })
const list = ref([])
const total = ref(0)
const page = ref(0)
const size = 10

async function load() {
  const { data } = await myApi.dramas({
    keyword: filters.keyword || undefined,
    status: filters.status || undefined,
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

async function offline(row) {
  await ElMessageBox.confirm(`确定下架《${row.title}》吗？`, '提示', { type: 'warning' })
  await dramaApi.offline(row.id)
  ElMessage.success('已下架')
  load()
}

async function resubmit(row) {
  await dramaApi.resubmit(row.id)
  ElMessage.success('已重新提交审核')
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除《${row.title}》及其全部剧集吗？`, '删除确认', { type: 'warning' })
  await dramaApi.remove(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
