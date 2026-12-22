<template>
  <div>
    <!-- 顶部指标卡（数据来自 /api/admin/dashboard） -->
    <el-row :gutter="16" style="margin-bottom:16px" v-if="cards">
      <el-col :span="6"><div class="page-card stat-card"><div class="stat-num">{{ cards.users }}</div><div class="stat-label">注册用户</div></div></el-col>
      <el-col :span="6"><div class="page-card stat-card"><div class="stat-num" style="color:#67c23a">{{ cards.items }}</div><div class="stat-label">商品总数</div></div></el-col>
      <el-col :span="6"><div class="page-card stat-card"><div class="stat-num" style="color:#e6a23c">{{ cards.orders }}</div><div class="stat-label">预约订单</div></div></el-col>
      <el-col :span="6"><div class="page-card stat-card"><div class="stat-num" style="color:#f56c6c">¥{{ cards.gmv }}</div><div class="stat-label">累计成交金额</div></div></el-col>
    </el-row>

    <div class="page-card">
      <el-tabs v-model="tab" @tab-change="onTabChange">
        <!-- ========== 数据看板 ========== -->
        <el-tab-pane label="📊 数据看板" name="dashboard">
          <div class="mini-stats" v-if="cards">
            <span>在售商品 <b>{{ cards.onSale }}</b></span>
            <span>待审核 <b>{{ cards.pending }}</b></span>
            <span>成交订单 <b>{{ cards.deals }}</b> 笔</span>
            <span>收藏数 <b>{{ cards.favorites }}</b></span>
            <span>留言数 <b>{{ cards.comments }}</b></span>
          </div>
          <el-row :gutter="16">
            <el-col :span="12"><div ref="pieRef" class="chart"></div></el-col>
            <el-col :span="12"><div ref="statusRef" class="chart"></div></el-col>
          </el-row>
          <el-row :gutter="16" style="margin-top:8px">
            <el-col :span="14"><div ref="trendRef" class="chart"></div></el-col>
            <el-col :span="10"><div ref="barRef" class="chart"></div></el-col>
          </el-row>
        </el-tab-pane>

        <!-- ========== 商品审核 ========== -->
        <el-tab-pane label="商品审核" name="audit">
          <div class="tab-toolbar">
            <el-button type="primary" plain icon="Download" @click="exportCsv">导出商品清单 CSV</el-button>
          </div>
          <el-table :data="pendingItems" border stripe style="width:100%">
            <el-table-column label="图片" width="72">
              <template #default="{row}">
                <img v-if="row.imageUrl" :src="row.imageUrl" class="admin-thumb" />
                <div v-else class="admin-thumb admin-ph">{{ row.title?.charAt(0) }}</div>
              </template>
            </el-table-column>
            <el-table-column label="商品标题" prop="title" min-width="200" />
            <el-table-column label="发布人" prop="sellerName" width="120" />
            <el-table-column label="价格" width="100"><template #default="{row}"><span class="price">¥{{row.price}}</span></template></el-table-column>
            <el-table-column label="状态" width="100"><template #default="{row}"><el-tag type="warning" size="small">{{row.status}}</el-tag></template></el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="{row}">
                <el-button link type="success" size="small" @click="approve(row,'ON_SALE')">审核通过</el-button>
                <el-button link type="danger" size="small" @click="approve(row,'OFF_SHELF')">驳回下架</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- ========== 用户管理 ========== -->
        <el-tab-pane label="用户管理" name="users">
          <el-table :data="users" border stripe style="width:100%">
            <el-table-column label="学号/账号" prop="username" width="140" />
            <el-table-column label="昵称" prop="nickname" width="140" />
            <el-table-column label="角色" prop="role" width="120"><template #default="{row}"><el-tag :type="row.role==='ADMIN'?'danger':'info'" size="small">{{row.role}}</el-tag></template></el-table-column>
            <el-table-column label="状态" prop="status" width="120" />
          </el-table>
        </el-tab-pane>

        <!-- ========== 订单管理 ========== -->
        <el-tab-pane label="订单管理" name="orders">
          <el-table :data="orders" border stripe style="width:100%">
            <el-table-column label="订单号" prop="id" width="80" />
            <el-table-column label="商品" prop="itemTitle" min-width="180" />
            <el-table-column label="买家" prop="buyerName" width="120" />
            <el-table-column label="卖家" prop="sellerName" width="120" />
            <el-table-column label="价格" width="100"><template #default="{row}"><span class="price">¥{{row.price}}</span></template></el-table-column>
            <el-table-column label="状态" width="110"><template #default="{row}"><el-tag size="small" :type="row.status==='DONE'?'success':(row.status==='CANCELLED'?'info':'warning')">{{row.status}}</el-tag></template></el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- ========== 操作日志（AOP 自动记录） ========== -->
        <el-tab-pane label="操作日志" name="logs">
          <el-table :data="logs" border stripe style="width:100%">
            <el-table-column label="时间" width="170"><template #default="{row}">{{ (row.createTime||'').replace('T',' ').slice(0,19) }}</template></el-table-column>
            <el-table-column label="操作人" prop="username" width="110" />
            <el-table-column label="模块" prop="module" width="80" />
            <el-table-column label="动作" prop="action" width="130" />
            <el-table-column label="参数摘要" prop="detail" min-width="220" show-overflow-tooltip />
            <el-table-column label="IP" prop="ip" width="120" />
            <el-table-column label="耗时" width="80"><template #default="{row}">{{ row.costMs }} ms</template></el-table-column>
            <el-table-column label="结果" width="76"><template #default="{row}"><el-tag size="small" :type="row.success?'success':'danger'">{{ row.success?'成功':'失败' }}</el-tag></template></el-table-column>
          </el-table>
          <div style="display:flex;justify-content:flex-end;margin-top:14px">
            <el-pagination background layout="total, prev, pager, next" :total="logTotal" v-model:current-page="logPage" :page-size="10" @current-change="loadLogs" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import api from '../api'

const tab = ref('dashboard')
const stats = ref({ onSale: 0, pending: 0 })
const users = ref([])
const orders = ref([])
const pendingItems = ref([])
const cards = ref(null)
const dash = ref(null)

// 操作日志
const logs = ref([])
const logTotal = ref(0)
const logPage = ref(1)

// ECharts 容器
const pieRef = ref()
const statusRef = ref()
const trendRef = ref()
const barRef = ref()
let charts = []

async function load() {
  const [d, u, o, p] = await Promise.all([
    api.get('/admin/dashboard'),
    api.get('/admin/users'),
    api.get('/orders/all'),
    api.get('/items', { params: { status: 'PENDING', size: 50 } })
  ])
  dash.value = d.data
  cards.value = d.data.cards
  stats.value = { onSale: d.data.cards.onSale, pending: d.data.cards.pending }
  users.value = u.data
  orders.value = o.data
  pendingItems.value = p.data.list
  await nextTick()
  renderCharts()
}

// ========== ECharts 图表 ==========
function disposeCharts() {
  charts.forEach(c => c.dispose())
  charts = []
}
function resizeCharts() { charts.forEach(c => c.resize()) }

function renderCharts() {
  if (!dash.value || !pieRef.value) return
  disposeCharts()
  const d = dash.value
  const palette = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#8e7cc3', '#36cfc9', '#f78fb3']

  // 1) 分类商品分布 —— 环形饼图
  const pie = echarts.init(pieRef.value)
  pie.setOption({
    title: { text: '商品分类分布', left: 'center', top: 6, textStyle: { fontSize: 15 } },
    tooltip: { trigger: 'item', formatter: '{b}：{c} 件（{d}%）' },
    legend: { bottom: 0, itemWidth: 12, itemHeight: 12 },
    color: palette,
    series: [{
      type: 'pie', radius: ['40%', '66%'], center: ['50%', '50%'], avoidLabelOverlap: true,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { formatter: '{b}\n{c} 件', fontSize: 12 },
      data: d.categoryStats
    }]
  })

  // 2) 商品状态分布 —— 环形图
  const st = echarts.init(statusRef.value)
  st.setOption({
    title: { text: '商品状态分布', left: 'center', top: 6, textStyle: { fontSize: 15 } },
    tooltip: { trigger: 'item', formatter: '{b}：{c} 件（{d}%）' },
    legend: { bottom: 0, itemWidth: 12, itemHeight: 12 },
    color: ['#67c23a', '#e6a23c', '#909399', '#f56c6c'],
    series: [{
      type: 'pie', radius: ['48%', '70%'], center: ['50%', '50%'],
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { formatter: '{b}\n{d}%', fontSize: 12 },
      data: d.statusStats
    }]
  })

  // 3) 近 7 天发布 / 预约趋势 —— 折线图
  const trend = echarts.init(trendRef.value)
  trend.setOption({
    title: { text: '近 7 天发布 / 预约趋势', left: 'center', top: 6, textStyle: { fontSize: 15 } },
    tooltip: { trigger: 'axis' },
    legend: { bottom: 0, itemWidth: 14, itemHeight: 8 },
    grid: { left: 42, right: 22, top: 52, bottom: 42 },
    xAxis: { type: 'category', boundaryGap: false, data: d.trend.dates },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      { name: '新增商品', type: 'line', smooth: true, symbolSize: 7, data: d.trend.items,
        itemStyle: { color: '#409eff' }, lineStyle: { width: 3 }, areaStyle: { opacity: 0.12 } },
      { name: '新增预约', type: 'line', smooth: true, symbolSize: 7, data: d.trend.orders,
        itemStyle: { color: '#e6a23c' }, lineStyle: { width: 3 }, areaStyle: { opacity: 0.12 } }
    ]
  })

  // 4) 价格区间分布 —— 柱状图
  const bar = echarts.init(barRef.value)
  bar.setOption({
    title: { text: '价格区间分布（元）', left: 'center', top: 6, textStyle: { fontSize: 15 } },
    tooltip: { trigger: 'axis' },
    grid: { left: 42, right: 22, top: 52, bottom: 34 },
    xAxis: { type: 'category', data: d.priceStats.map(x => x.name) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      type: 'bar', barWidth: '46%', data: d.priceStats.map(x => x.value),
      itemStyle: { color: '#67c23a', borderRadius: [6, 6, 0, 0] },
      label: { show: true, position: 'top' }
    }]
  })

  charts = [pie, st, trend, bar]
}

function onTabChange(name) {
  if (name === 'dashboard') {
    nextTick(() => { if (charts.length) resizeCharts(); else renderCharts() })
  } else if (name === 'logs') {
    loadLogs()
  }
}

// ========== 操作日志 ==========
async function loadLogs() {
  const r = await api.get('/admin/logs', { params: { page: logPage.value - 1, size: 10 } })
  logs.value = r.data.list
  logTotal.value = r.data.total
}

// ========== 业务操作 ==========
async function approve(row, status) {
  await api.put('/items/' + row.id + '/status', null, { params: { status } })
  ElMessage.success('已处理')
  load()
}

async function exportCsv() {
  const blob = await api.get('/admin/export/items', { responseType: 'blob' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = '商品清单.csv'
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('已导出商品清单 CSV')
  loadLogs()
}

onMounted(() => {
  window.addEventListener('resize', resizeCharts)
  load()
  loadLogs()
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  disposeCharts()
})
</script>

<style scoped>
.price { color: #f56c6c; font-weight: 700; }
.admin-thumb { width: 46px; height: 46px; border-radius: 6px; object-fit: cover; border: 1px solid #ebeef5; display: block; }
.admin-ph { display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg,#e0e7ff,#c7d2fe); color: #4f46e5; font-weight: 700; }
.chart { height: 300px; width: 100%; }
.mini-stats { display: flex; gap: 22px; padding: 4px 4px 14px; color: #606266; font-size: 13px; }
.mini-stats b { color: #409eff; font-size: 15px; }
.tab-toolbar { display: flex; justify-content: flex-end; margin-bottom: 10px; }
</style>
