<template>
  <div class="app-shell">
    <NavBar />
    <main class="page-main">
      <router-view />
    </main>
    <footer class="site-footer">
      <div class="footer-inner">
        <span>漫剧星球 · AI 漫剧平台</span>
        <span>Spring Boot 4.1.3 · Java 21 · MySQL 8 · Vue 3 + Vite + Element Plus</span>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import NavBar from './components/NavBar.vue'
import { useAuthStore } from './stores/auth'

const auth = useAuthStore()
onMounted(() => {
  if (auth.isLogin) auth.fetchMe()
})
</script>
