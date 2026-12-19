<template>
  <header class="site-header">
    <div class="nav-inner">
      <router-link to="/" class="brand">
        <span class="brand-mark"><img src="/logo.svg" alt="漫剧星球二次元女孩图标" /></span>
        <span class="brand-text">漫剧星球<small>AI DRAMA STUDIO</small></span>
      </router-link>

      <nav class="nav-links">
        <router-link to="/" :class="{ active: route.path === '/' }">首页</router-link>
        <router-link to="/dramas" :class="{ active: route.path.startsWith('/dramas') }">漫剧库</router-link>
        <router-link to="/dashboard" :class="{ active: route.path === '/dashboard' }">数据看板</router-link>
      </nav>

      <div class="nav-right">
        <template v-if="!auth.isLogin">
          <el-button text @click="router.push('/login')">登录</el-button>
          <el-button type="primary" round @click="router.push('/register')">注册</el-button>
        </template>
        <template v-else>
          <el-button type="primary" round @click="router.push('/my/dramas/new')">＋ 投稿</el-button>
          <el-dropdown trigger="click" @command="onCommand">
            <span class="user-chip">
              <el-avatar :size="28">{{ (auth.user?.nickname || auth.user?.username || 'U').slice(0, 1) }}</el-avatar>
              <span>{{ auth.user?.nickname || auth.user?.username }}</span>
              <el-tag v-if="auth.isAdmin" size="small" type="primary" effect="light">管理员</el-tag>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="my-dramas">我的作品</el-dropdown-item>
                <el-dropdown-item command="favorites">我的收藏</el-dropdown-item>
                <el-dropdown-item v-if="auth.isAdmin" command="admin-audit" divided>审核台</el-dropdown-item>
                <el-dropdown-item v-if="auth.isAdmin" command="admin-users">用户管理</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

function onCommand(command) {
  if (command === 'logout') {
    auth.logout()
    ElMessage.success('已退出登录')
    router.push('/')
    return
  }
  if (command === 'my-dramas') router.push('/my/dramas')
  if (command === 'favorites') router.push('/my/favorites')
  if (command === 'admin-audit') router.push('/admin/audit')
  if (command === 'admin-users') router.push('/admin/users')
}
</script>
