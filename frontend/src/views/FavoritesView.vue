<template>
  <div>
    <h1 class="page-title">我的收藏</h1>
    <div class="page-sub">收藏的已上架漫剧</div>
    <div v-if="list.length" class="card-grid">
      <DramaCard v-for="d in list" :key="d.id" :drama="d" />
    </div>
    <div v-else class="empty">还没有收藏，去漫剧库逛逛吧</div>
    <div class="pagination-wrap">
      <el-pagination v-if="total > size" background layout="prev, pager, next" :total="total" :page-size="size"
                     :current-page="page + 1" @current-change="onPage" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import DramaCard from '../components/DramaCard.vue'
import { myApi } from '../api'

const list = ref([])
const total = ref(0)
const page = ref(0)
const size = 12

async function load() {
  const { data } = await myApi.favorites({ page: page.value, size })
  list.value = data.content || []
  total.value = data.total || 0
}

function onPage(p) {
  page.value = p - 1
  load()
}

onMounted(load)
</script>
