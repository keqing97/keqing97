import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  { path: '/', name: 'home', component: () => import('../views/HomeView.vue') },
  { path: '/dramas', name: 'dramas', component: () => import('../views/DramaListView.vue') },
  { path: '/dramas/:id', name: 'drama-detail', component: () => import('../views/DramaDetailView.vue') },
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue'), meta: { guest: true } },
  { path: '/register', name: 'register', component: () => import('../views/RegisterView.vue'), meta: { guest: true } },
  { path: '/dashboard', name: 'dashboard', component: () => import('../views/DashboardView.vue') },
  { path: '/my/dramas', name: 'my-dramas', component: () => import('../views/MyDramasView.vue'), meta: { requiresAuth: true } },
  { path: '/my/favorites', name: 'my-favorites', component: () => import('../views/FavoritesView.vue'), meta: { requiresAuth: true } },
  { path: '/my/dramas/new', name: 'drama-create', component: () => import('../views/DramaFormView.vue'), meta: { requiresAuth: true } },
  { path: '/my/dramas/:id/edit', name: 'drama-edit', component: () => import('../views/DramaFormView.vue'), meta: { requiresAuth: true } },
  { path: '/my/dramas/:id/episodes', name: 'episode-manage', component: () => import('../views/EpisodeManageView.vue'), meta: { requiresAuth: true } },
  { path: '/admin/audit', name: 'admin-audit', component: () => import('../views/AdminAuditView.vue'), meta: { requiresAdmin: true } },
  { path: '/admin/users', name: 'admin-users', component: () => import('../views/AdminUsersView.vue'), meta: { requiresAdmin: true } },
  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('../views/NotFoundView.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isLogin) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAdmin && !auth.isAdmin) {
    return { name: 'home' }
  }
  if (to.meta.guest && auth.isLogin) {
    return { name: 'home' }
  }
  return true
})

export default router
