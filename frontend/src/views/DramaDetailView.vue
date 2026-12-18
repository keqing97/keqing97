<template>
  <div v-if="drama">
    <div class="detail-layout">
      <div>
        <img class="poster" :src="coverOf(drama.coverUrl)" :alt="drama.title" />
        <div class="poster-actions">
          <el-button type="primary" :disabled="drama.status !== 'APPROVED'" @click="play">▶ 播放一次</el-button>
          <el-button v-if="drama.status === 'APPROVED'" @click="toggleFavorite">
            {{ drama.favorited ? '已收藏' : '收藏' }}
          </el-button>
        </div>
      </div>

      <div>
        <div class="detail-head">
          <h1>{{ drama.title }}</h1>
          <el-tag>{{ drama.category }}</el-tag>
          <el-tag :type="statusType(drama.status)">{{ statusLabel(drama.status) }}</el-tag>
          <el-tag v-if="drama.rating" type="warning">★ {{ drama.rating }}</el-tag>
        </div>

        <p class="detail-desc">{{ drama.description || '这部漫剧还没有填写简介。' }}</p>

        <el-alert v-if="drama.status === 'REJECTED' && drama.rejectReason" type="error" :closable="false"
                  show-icon :title="'驳回原因：' + drama.rejectReason" style="margin-bottom: 16px" />
        <el-alert v-if="drama.status === 'PENDING'" type="warning" :closable="false" show-icon
                  title="作品已提交，正在等待管理员审核" style="margin-bottom: 16px" />

        <div class="facts">
          <div class="fact"><span>总集数</span><strong>{{ drama.totalEpisodes || 0 }} 集</strong></div>
          <div class="fact"><span>累计播放</span><strong>{{ formatCount(drama.playCount) }}</strong></div>
          <div class="fact"><span>上线日期</span><strong>{{ formatDate(drama.releaseDate) }}</strong></div>
          <div class="fact"><span>作者</span><strong>{{ drama.authorName }}</strong></div>
        </div>

        <div v-if="canManage" style="display: flex; gap: 10px; flex-wrap: wrap; margin-bottom: 20px">
          <el-button @click="router.push(`/my/dramas/${drama.id}/edit`)">编辑</el-button>
          <el-button @click="router.push(`/my/dramas/${drama.id}/episodes`)">管理剧集</el-button>
          <el-button v-if="drama.status === 'APPROVED'" type="warning" plain @click="offline">下架</el-button>
          <el-button v-if="['REJECTED', 'OFFLINE'].includes(drama.status)" type="success" plain @click="resubmit">
            重新提交审核
          </el-button>
          <el-button @click="openLogs">审核日志</el-button>
          <el-button type="danger" plain @click="remove">删除作品</el-button>
        </div>

        <div class="panel">
          <div class="section-head" style="margin-bottom: 12px">
            <h2 style="font-size: 17px">剧集列表</h2>
            <span class="more">{{ episodes.length }} 集</span>
          </div>
          <el-table :data="episodes" style="width: 100%" empty-text="还没有剧集">
            <el-table-column label="集数" width="90">
              <template #default="{ row }">第 {{ row.episodeNo }} 集</template>
            </el-table-column>
            <el-table-column prop="title" label="分集标题" />
            <el-table-column prop="durationText" label="时长" width="90" />
            <el-table-column label="播放量" width="110">
              <template #default="{ row }">{{ formatCount(row.playCount) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="170" v-if="drama.status === 'APPROVED'">
              <template #default="{ row }">
                <el-button link type="primary" @click="playEpisode(row)">播放 +1</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>

    <el-dialog v-model="logVisible" title="审核日志" width="560px">
    <el-timeline v-if="logs.length">
      <el-timeline-item v-for="log in logs" :key="log.id" :timestamp="formatDateTime(log.createdAt)" placement="top">
        <b>{{ actionText[log.action] || log.action }}</b>
        <span style="color: var(--muted); margin-left: 8px">{{ log.operatorName }}</span>
    <div v-if="log.remark" style="color: var(--muted); margin-top: 4px">{{ log.remark }}</div>
      </el-timeline-item>
    </el-timeline>
    <div v-else class="empty">暂无审核记录</div>
  </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { dramaApi, episodeApi } from '../api'
import { useAuthStore } from '../stores/auth'
import { coverOf, formatCount, formatDate, formatDateTime, statusLabel, statusType } from '../utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const drama = ref(null)
const episodes = ref([])
const logs = ref([])
const logVisible = ref(false)

const canManage = computed(() => {
  if (!drama.value || !auth.isLogin) return false
  return auth.isAdmin || auth.user?.id === drama.value.authorId
})

async function load() {
  const { data } = await dramaApi.detail(route.params.id)
  drama.value = data.drama
  episodes.value = data.episodes || []
}

function requireLogin() {
  if (auth.isLogin) return true
  ElMessage.warning('请先登录')
  router.push({ name: 'login', query: { redirect: route.fullPath } })
  return false
}

async function play() {
  if (!requireLogin()) return
  await dramaApi.play(drama.value.id)
  ElMessage.success('播放量 +1')
  await load()
}

async function playEpisode(ep) {
  if (!requireLogin()) return
  await episodeApi.play(ep.id)
  ElMessage.success(`第 ${ep.episodeNo} 集播放量 +1`)
  await load()
}

async function toggleFavorite() {
  if (!requireLogin()) return
  if (drama.value.favorited) {
    await dramaApi.unfavorite(drama.value.id)
    ElMessage.success('已取消收藏')
  } else {
    await dramaApi.favorite(drama.value.id)
    ElMessage.success('收藏成功')
  }
  await load()
}

async function offline() {
  await ElMessageBox.confirm('下架后作品将不再对外展示，确定下架吗？', '提示', { type: 'warning' })
  await dramaApi.offline(drama.value.id)
  ElMessage.success('已下架')
  await load()
}

async function resubmit() {
  await dramaApi.resubmit(drama.value.id)
  ElMessage.success('已重新提交审核')
  await load()
}

async function remove() {
  await ElMessageBox.confirm(`确定删除《${drama.value.title}》及其全部剧集吗？`, '删除确认', { type: 'warning' })
  await dramaApi.remove(drama.value.id)
  ElMessage.success('已删除')
  router.push('/my/dramas')
}

async function openLogs() {
  const { data } = await dramaApi.auditLogs(drama.value.id)
  logs.value = data || []
  logVisible.value = true
}

const actionText = { SUBMIT: '提交投稿', APPROVE: '审核通过', REJECT: '审核驳回', OFFLINE: '下架作品', RESUBMIT: '重新提交' }

onMounted(load)
</script>
