<template>
  <article class="drama-card">
    <router-link :to="`/dramas/${drama.id}`" class="cover">
      <img :src="coverOf(drama.coverUrl)" :alt="drama.title" loading="lazy" />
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
import { coverOf } from '../utils/format'

defineProps({
  drama: { type: Object, required: true }
})
</script>
