<template>
  <div>
    <section class="hero">
      <div>
        <span class="eyebrow">AI 生成 · 竖屏漫剧 · 创作与审核一站式</span>
        <h1>把脑洞做成<em>漫剧</em><br />一集一分钟，刷到停不下来</h1>
        <p>
          漫剧星球是一个 AI 漫剧在线平台：作者投稿自己的作品，经平台审核后上架；
          读者按分类追更、按热度挑选，收藏喜欢的漫剧。
        </p>
        <div class="hero-actions">
          <el-button type="primary" size="large" round @click="router.push('/dramas')">开始追剧</el-button>
          <el-button size="large" round @click="router.push(auth.isLogin ? '/my/dramas/new' : '/login')">投稿上架</el-button>
        </div>
        <div class="hero-stats">
          <div><strong>{{ overview.dramaCount || 0 }}</strong><span>在架漫剧</span></div>
          <div><strong>{{ overview.episodeCount || 0 }}</strong><span>剧集总数</span></div>
          <div><strong>{{ formatCount(overview.totalPlayCount) }}</strong><span>累计播放</span></div>
        </div>
      </div>
      <div class="hero-posters">
        <img v-for="d in hot.slice(0, 3)" :key="d.id" :src="coverOf(d.coverUrl)" :alt="d.title"
             style="cursor: pointer" @click="router.push(`/dramas/${d.id}`)" />
      </div>
    </section>

    <section class="section">
      <div class="section-head">
        <h2>按分类找剧</h2>
        <router-link to="/dramas" class="more">全部漫剧 ›</router-link>
      </div>
      <div class="toolbar" style="margin: 0">
        <el-check-tag v-for="c in categories" :key="c" :checked="false"
                      @change="router.push({ path: '/dramas', query: { category: c } })">{{ c }}</el-check-tag>
      </div>
    </section>

    <section class="section">
      <div class="section-head">
        <h2>本周热播榜</h2>
        <router-link :to="{ path: '/dramas', query: { sort: 'hot' } }" class="more">查看完整榜单 ›</router-link>
      </div>
      <div v-if="hot.length" class="card-grid">
        <DramaCard v-for="d in hot.slice(0, 8)" :key="d.id" :drama="d" />
      </div>
      <div v-else class="empty">暂无上架作品</div>
    </section>

    <section class="section">
      <div class="section-head">
        <h2>最新上线</h2>
        <router-link :to="{ path: '/dramas', query: { sort: 'new' } }" class="more">按上线时间浏览 ›</router-link>
      </div>
      <div v-if="latest.length" class="card-grid">
        <DramaCard v-for="d in latest" :key="d.id" :drama="d" />
      </div>
      <div v-else class="empty">暂无上架作品</div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import DramaCard from '../components/DramaCard.vue'
import { dramaApi, statsApi } from '../api'
import { useAuthStore } from '../stores/auth'
import { coverOf, formatCount } from '../utils/format'

const router = useRouter()
const auth = useAuthStore()
const overview = reactive({})
const hot = ref([])
const latest = ref([])
const categories = ['都市脑洞', '古风穿越', '悬疑推理', '甜宠恋爱', '热血玄幻', '科幻末世']

onMounted(async () => {
  try {
    const [stats, hotRes, newRes] = await Promise.all([
      statsApi.overview(),
      dramaApi.page({ sort: 'hot', size: 8, page: 0 }),
      dramaApi.page({ sort: 'new', size: 4, page: 0 })
    ])
    Object.assign(overview, stats.data || {})
    hot.value = hotRes.data?.content || []
    latest.value = newRes.data?.content || []
  } catch (e) {
    // 错误已由拦截器提示
  }
})
</script>
