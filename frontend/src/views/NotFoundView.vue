<template>
  <div class="empty" style="margin-top: 60px">
    <div style="font-size: 64px; font-weight: 800; color: var(--brand)">404</div>
    <h2 style="color: var(--text)">页面不存在</h2>
    <p>你访问的地址没有对应的页面</p>
    <el-button type="primary" round @click="$router.push('/')">回到首页</el-button>
  </div>
</template>
