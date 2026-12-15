<template>
  <div>
    <h1 class="page-title">漫剧库</h1>
    <div class="page-sub">支持关键字模糊查询、分类筛选、排序与后端分页</div>

    <div class="toolbar">
      <el-input v-model="filters.keyword" placeholder="搜索漫剧名称，例如：星海" clearable style="width: 260px"
                @keyup.enter="search" />
      <el-select v-model="filters.category" placeholder="全部分类" clearable style="width: 150px">
        <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
      </el-select>
      <el-select v-model="filters.sort" style="width: 150px">
        <el-option label="按播放量" value="hot" />
        <el-option label="按上线时间" value="new" />
        <el-option label="按评分" value="rating" />
      </el-select>
      <el-button type="primary" @click="search">筛选</el-button>
      <el-button @click="reset">重置</el-button>
      <span style="margin-left: auto; color: var(--muted); font-size: 13px">共 {{ total }} 部</span>
    </div>

    <div v-if="list.length" class="card-grid">
      <DramaCard v-for="d in list" :key="d.id" :drama="d" />
    </div>
    <div v-else-if="!loading" class="empty">没有符合条件的漫剧，换个条件试试</div>

    <div class="pagination-wrap">
      <el-pagination background layout="prev, pager, next, total" :total="total" :page-size="size"
                     :current-page="page + 1" @current-change="onPage" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import DramaCard from '../components/DramaCard.vue'
import { dramaApi } from '../api'

const route = useRoute()
const categories = ['都市脑洞', '古风穿越', '悬疑推理', '甜宠恋爱', '热血玄幻', '科幻末世']
const filters = reactive({ keyword: '', category: '', sort: 'hot' })
const list = ref([])
const total = ref(0)
const page = ref(0)
const size = 12
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const { data } = await dramaApi.page({
      keyword: filters.keyword || undefined,
      category: filters.category || undefined,
      sort: filters.sort,
      page: page.value,
      size
    })
    list.value = data.content || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 0
  load()
}

function reset() {
  filters.keyword = ''
  filters.category = ''
  filters.sort = 'hot'
  page.value = 0
  load()
}

function onPage(p) {
  page.value = p - 1
  load()
}

function applyQuery() {
  filters.keyword = route.query.keyword || ''
  filters.category = route.query.category || ''
  filters.sort = route.query.sort || 'hot'
  page.value = 0
}

onMounted(() => {
  applyQuery()
  load()
})

watch(() => route.query, () => {
  if (route.path === '/dramas') {
    applyQuery()
    load()
  }
})
</script>
