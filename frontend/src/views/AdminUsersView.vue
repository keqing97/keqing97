<template>
  <div>
    <h1 class="page-title">用户管理</h1>
    <div class="page-sub">平台注册用户列表</div>
    <div class="panel" style="padding: 8px 12px 12px">
      <el-table :data="list" empty-text="暂无用户">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column label="角色" width="110">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'">{{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
    </div>
    <div class="pagination-wrap">
      <el-pagination background layout="prev, pager, next, total" :total="total" :page-size="size"
                     :current-page="page + 1" @current-change="onPage" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { adminApi } from '../api'
import { formatDateTime } from '../utils/format'

const list = ref([])
const total = ref(0)
const page = ref(0)
const size = 10

async function load() {
  const { data } = await adminApi.users({ page: page.value, size })
  list.value = data.content || []
  total.value = data.total || 0
}

function onPage(p) {
  page.value = p - 1
  load()
}

onMounted(load)
</script>
