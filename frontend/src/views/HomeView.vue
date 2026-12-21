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
          <el-button type="primary" plain size="large" round @click="adVisible = true">广告招商</el-button>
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

    <el-dialog v-model="adVisible" width="min(480px, 92vw)" align-center class="ad-dialog">
      <template #header>
        <div class="ad-head">
          <span class="ad-badge">AD</span>
          <div>
            <strong>广告招商</strong>
            <small>BRAND PARTNERSHIP</small>
          </div>
        </div>
      </template>
      <div class="ad-body">
        <p>欢迎品牌方与内容合作伙伴联系「漫剧星球」，洽谈广告投放与联合推广。</p>
        <div class="ad-contact">
          <a class="ad-contact-row" href="mailto:ads@aidrama.example">
            <span class="ad-icon"><el-icon><Message /></el-icon></span>
            <span class="ad-info">
              <small>商务邮箱</small>
              <b>ads@aidrama.example</b>
            </span>
          </a>
          <a class="ad-contact-row" href="tel:13800000000">
            <span class="ad-icon"><el-icon><Phone /></el-icon></span>
            <span class="ad-info">
              <small>招商电话</small>
              <b>138-0000-0000</b>
            </span>
          </a>
        </div>
        <p class="ad-note">以上联系方式为虚拟示例，仅用于平台功能演示。</p>
      </div>
      <template #footer>
        <el-button type="primary" round @click="adVisible = false">我知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Message, Phone } from '@element-plus/icons-vue'
import DramaCard from '../components/DramaCard.vue'
import { dramaApi, statsApi } from '../api'
import { useAuthStore } from '../stores/auth'
import { coverOf, formatCount } from '../utils/format'

const router = useRouter()
const auth = useAuthStore()
const overview = reactive({})
const hot = ref([])
const latest = ref([])
const adVisible = ref(false)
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

<style scoped>
.ad-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ad-badge {
  width: 42px;
  height: 42px;
  border-radius: 13px;
  display: grid;
  place-items: center;
  font-size: 13px;
  font-weight: 800;
  letter-spacing: 1px;
  color: #fff;
  background: linear-gradient(135deg, #2563eb, #60a5fa);
  box-shadow: 0 8px 18px rgba(37, 99, 235, 0.25);
}

.ad-head strong {
  display: block;
  font-size: 20px;
  color: #0f172a;
}

.ad-head small {
  display: block;
  margin-top: 2px;
  font-size: 10px;
  letter-spacing: 2px;
  color: #94a3b8;
}

.ad-body > p:first-child {
  margin: 0 0 16px;
  color: #475569;
  font-size: 14px;
  line-height: 1.8;
}

.ad-contact {
  display: grid;
  gap: 10px;
}

.ad-contact-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border: 1px solid #dbe7fb;
  border-radius: 14px;
  background: linear-gradient(135deg, #f8fbff, #eef6ff);
  text-decoration: none;
  transition: border-color 0.2s, transform 0.2s;
}

.ad-contact-row:hover {
  border-color: #93c5fd;
  transform: translateY(-1px);
}

.ad-icon {
  width: 38px;
  height: 38px;
  flex: none;
  border-radius: 11px;
  display: grid;
  place-items: center;
  background: #fff;
  color: #2563eb;
  font-size: 19px;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.1);
}

.ad-info small {
  display: block;
  margin-bottom: 2px;
  font-size: 12px;
  color: #64748b;
}

.ad-info b {
  font-size: 15px;
  letter-spacing: 0.3px;
  color: #0f172a;
}

.ad-contact-row:hover .ad-info b {
  color: #2563eb;
}

.ad-note {
  margin: 14px 0 0;
  font-size: 12px;
  color: #94a3b8;
}
</style>
