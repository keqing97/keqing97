<template>
  <div class="auth-wrap">
    <h1>登录漫剧星球</h1>
    <p class="page-sub">登录后可以投稿、收藏与查看审核进度</p>
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="submit">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="请输入用户名" autocomplete="username" />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input v-model="form.password" type="password" show-password placeholder="请输入密码"
                  autocomplete="current-password" @keyup.enter="submit" />
      </el-form-item>
      <el-button type="primary" :loading="loading" style="width: 100%" size="large" @click="submit">登录</el-button>
    </el-form>
    <div style="margin-top: 14px; text-align: center; font-size: 13px">
      还没有账号？<router-link to="/register" style="color: var(--brand)">立即注册</router-link>
    </div>
    <div class="auth-tip">
      演示账号：管理员 <b>admin / Admin@123</b>；普通用户 <b>2024001 / Test@1234</b>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await auth.login(form)
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/')
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}
</script>
