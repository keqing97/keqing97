<template>
  <div>
    <h1 class="page-title">数据看板</h1>
    <div class="page-sub">平台核心业务指标可视化（ECharts）</div>

    <div class="stat-cards">
      <div class="stat-card"><span>在架漫剧</span><strong>{{ overview.dramaCount || 0 }}</strong></div>
      <div class="stat-card"><span>剧集总数</span><strong>{{ overview.episodeCount || 0 }}</strong></div>
      <div class="stat-card"><span>累计播放量</span><strong>{{ formatCount(overview.totalPlayCount) }}</strong></div>
      <div class="stat-card"><span>注册用户</span><strong>{{ overview.userCount || 0 }}</strong></div>
      <div class="stat-card"><span>待审核</span><strong>{{ overview.pendingCount || 0 }}</strong></div>
      <div class="stat-card"><span>覆盖分类</span><strong>{{ overview.categoryCount || 0 }}</strong></div>
    </div>

    <div class="chart-grid">
      <div class="chart-box" ref="pieRef"></div>
      <div class="chart-box" ref="barRef"></div>
      <div class="chart-box wide" ref="lineRef"></div>
    </div>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import * as echarts from 'echarts'
import { statsApi } from '../api'
import { formatCount } from '../utils/format'

const overview = reactive({})
const pieRef = ref()
const barRef = ref()
const lineRef = ref()
const charts = []
const textColor = '#475569'
const gridLine = '#e2e8f0'
const tooltip = {
  backgroundColor: '#ffffff',
  borderColor: '#e2e8f0',
  textStyle: { color: '#0f172a' }
}

function pieOption(stats) {
  return {
    color: ['#2563eb', '#3b82f6', '#60a5fa', '#93c5fd', '#1d4ed8', '#38bdf8', '#818cf8'],
    tooltip: { ...tooltip, trigger: 'item', formatter: '{b}: {c} 部 ({d}%)' },
    legend: { textStyle: { color: textColor }, bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['38%', '68%'],
      center: ['50%', '46%'],
      itemStyle: { borderRadius: 6, borderColor: '#ffffff', borderWidth: 2 },
      label: { color: textColor, formatter: '{b} {c} 部' },
      data: stats.map((s) => ({ name: s.category, value: s.total }))
    }]
  }
}

function barOption(top) {
  return {
    tooltip: { ...tooltip, trigger: 'axis' },
    grid: { left: 78, right: 20, top: 30, bottom: 70 },
    xAxis: {
      type: 'category',
      data: top.map((t) => t.title),
      axisLabel: { color: textColor, rotate: 30, interval: 0 },
      axisLine: { lineStyle: { color: gridLine } }
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        color: textColor,
        formatter: (value) => (value >= 10000 ? (value / 10000).toFixed(0) + '万' : value)
      },
      splitLine: { lineStyle: { color: gridLine } }
    },
    series: [{
      type: 'bar',
      data: top.map((t) => t.playCount),
      barMaxWidth: 26,
      itemStyle: {
        borderRadius: [6, 6, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#60a5fa' },
          { offset: 1, color: '#2563eb' }
        ])
      }
    }]
  }
}

function lineOption(trend) {
  return {
    tooltip: { ...tooltip, trigger: 'axis' },
    grid: { left: 40, right: 24, top: 30, bottom: 40 },
    xAxis: {
      type: 'category',
      data: trend.map((t) => t.date),
      axisLabel: { color: textColor },
      axisLine: { lineStyle: { color: gridLine } }
    },
    yAxis: { type: 'value', minInterval: 1, axisLabel: { color: textColor }, splitLine: { lineStyle: { color: gridLine } } },
    series: [{
      type: 'line',
      smooth: true,
      symbolSize: 8,
      data: trend.map((t) => t.count),
      lineStyle: { color: '#2563eb', width: 3 },
      itemStyle: { color: '#3b82f6' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(37, 99, 235, 0.28)' },
          { offset: 1, color: 'rgba(37, 99, 235, 0.02)' }
        ])
      }
    }]
  }
}

function mount(el, option) {
  if (!el) return
  const chart = echarts.init(el)
  chart.setOption(option)
  charts.push(chart)
}

function onResize() {
  charts.forEach((chart) => chart.resize())
}

onMounted(async () => {
  const [ov, category, top, trend] = await Promise.all([
    statsApi.overview(),
    statsApi.category(),
    statsApi.top(10),
    statsApi.trend(7)
  ])
  Object.assign(overview, ov.data || {})
  mount(pieRef.value, pieOption(category.data || []))
  mount(barRef.value, barOption(top.data || []))
  mount(lineRef.value, lineOption(trend.data || []))
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  charts.forEach((chart) => chart.dispose())
})
</script>
