<template>
  <article class="drama-card">
    <router-link :to="`/dramas/${drama.id}`" class="cover">
      <img :src="coverOf(drama.coverUrl)" :alt="drama.title" loading="lazy" />
      <span class="card-tag">{{ drama.category }}</span>
      <span v-if="showStatus" class="card-status">
        <el-tag :type="statusType(drama.status)" size="small" effect="light">{{ statusLabel(drama.status) }}</el-tag>
      </span>
      <span class="card-play">▶ {{ formatCount(drama.playCount) }}</span>
    </router-link>
    <div class="card-body">
      <router-link :to="`/dramas/${drama.id}`" class="card-title">{{ drama.title }}</router-link>
      <div class="card-meta">
        <span>{{ drama.totalEpisodes || 0 }} 集 · {{ drama.authorName || '未知作者' }}</span>
        <span v-if="drama.rating" class="score">★ {{ drama.rating }}</span>
      </div>
    </div>
  </article>
</template>

<script setup>
import { coverOf, formatCount, statusLabel, statusType } from '../utils/format'

defineProps({
  drama: { type: Object, required: true },
  showStatus: { type: Boolean, default: false }
})
</script>
