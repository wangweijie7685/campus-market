<template>
  <div class="page-card">
    <el-tabs v-model="tab">
      <el-tab-pane label="我发布的" name="published">
        <el-table :data="published" border stripe style="width:100%">
          <el-table-column label="商品" min-width="240">
            <template #default="{row}">
              <div class="item-cell">
                <img v-if="row.imageUrl" :src="row.imageUrl" class="mini-thumb" />
                <div v-else class="mini-thumb mini-ph">{{ row.title?.charAt(0) }}</div>
                <span class="item-name">{{ row.title }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="分类" prop="categoryName" width="120" />
          <el-table-column label="价格" width="100"><template #default="{row}"><span class="price">¥{{row.price}}</span></template></el-table-column>
          <el-table-column label="状态" width="100"><template #default="{row}"><el-tag size="small" :type="row.status==='ON_SALE'?'success':(row.status==='PENDING'?'warning':'info')">{{ statusText(row.status) }}</el-tag></template></el-table-column>
          <el-table-column label="发布时间" prop="createTime" width="180" />
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="我的订单（我购买的）" name="orders">
        <el-table :data="orders" border stripe style="width:100%">
          <el-table-column label="订单号" prop="id" width="80" />
          <el-table-column label="商品" prop="itemTitle" min-width="200" />
          <el-table-column label="卖家" prop="sellerName" width="120" />
          <el-table-column label="价格" width="100"><template #default="{row}"><span class="price">¥{{row.price}}</span></template></el-table-column>
          <el-table-column label="状态" width="100"><template #default="{row}"><el-tag size="small" :type="row.status==='DONE'?'success':'warning'">{{row.status}}</el-tag></template></el-table-column>
          <el-table-column label="下单时间" prop="createTime" width="180" />
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="收到的预约（我卖出的）" name="received">
        <el-table :data="received" border stripe style="width:100%">
          <el-table-column label="订单号" prop="id" width="80" />
          <el-table-column label="商品" prop="itemTitle" min-width="200" />
          <el-table-column label="买家" prop="buyerName" width="120" />
          <el-table-column label="价格" width="100"><template #default="{row}"><span class="price">¥{{row.price}}</span></template></el-table-column>
          <el-table-column label="状态" width="100"><template #default="{row}"><el-tag size="small" :type="row.status==='DONE'?'success':'warning'">{{row.status}}</el-tag></template></el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="{row}">
              <el-button link type="success" size="small" v-if="row.status!=='DONE'" @click="setOrder(row,'DONE')">标记完成</el-button>
              <el-button link type="danger" size="small" v-if="row.status!=='CANCELLED'" @click="setOrder(row,'CANCELLED')">取消</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 我的收藏 -->
      <el-tab-pane :label="'我的收藏（' + favorites.length + '）'" name="favorites">
        <el-table :data="favorites" border stripe style="width:100%">
          <el-table-column label="商品" min-width="240">
            <template #default="{row}">
              <div class="item-cell">
                <img v-if="row.imageUrl" :src="row.imageUrl" class="mini-thumb" />
                <div v-else class="mini-thumb mini-ph">{{ row.title?.charAt(0) }}</div>
                <span class="item-name">{{ row.title }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="分类" prop="categoryName" width="110" />
          <el-table-column label="价格" width="100"><template #default="{row}"><span class="price">¥{{row.price}}</span></template></el-table-column>
          <el-table-column label="发布人" prop="sellerName" width="110" />
          <el-table-column label="状态" width="100"><template #default="{row}"><el-tag size="small" :type="row.status==='ON_SALE'?'success':(row.status==='PENDING'?'warning':'info')">{{ statusText(row.status) }}</el-tag></template></el-table-column>
          <el-table-column label="操作" width="110">
            <template #default="{row}"><el-button link type="danger" size="small" @click="unfav(row)">取消收藏</el-button></template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 消息通知 -->
      <el-tab-pane label="消息通知" name="notify">
        <div class="notify-head">
          <span>共 {{ notifications.length }} 条消息，未读 {{ unreadCount }} 条</span>
          <el-button size="small" :disabled="!unreadCount" @click="readAll">全部标为已读</el-button>
        </div>
        <div v-if="!notifications.length" class="empty">暂无消息</div>
        <div v-for="n in notifications" :key="n.id" class="notify-item" :class="{ unread: !n.readFlag }" @click="readOne(n)">
          <div class="notify-top">
            <el-tag v-if="!n.readFlag" type="danger" size="small" effect="dark">未读</el-tag>
            <el-tag size="small" type="info">{{ typeText(n.type) }}</el-tag>
            <b>{{ n.title }}</b>
            <span class="notify-time">{{ (n.createTime || '').replace('T', ' ').slice(0, 16) }}</span>
          </div>
          <div class="notify-content">{{ n.content }}</div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../api'

const route = useRoute()
const tab = ref(route.query.tab === 'notify' ? 'notify' : 'published')

const published = ref([])
const orders = ref([])
const received = ref([])
const favorites = ref([])
const notifications = ref([])
const unreadCount = ref(0)

async function loadAll() {
  const uid = JSON.parse(localStorage.getItem('cm_user')).userId
  const [a, b, c, f, n] = await Promise.all([
    api.get('/items', { params: { sellerId: uid, size: 50 } }),
    api.get('/orders/mine'),
    api.get('/orders/received'),
    api.get('/favorites/mine'),
    api.get('/notifications')
  ])
  published.value = a.data.list
  orders.value = b.data
  received.value = c.data
  favorites.value = f.data
  notifications.value = n.data
  unreadCount.value = notifications.value.filter(x => !x.readFlag).length
}

async function setOrder(row, status) {
  await api.put('/orders/' + row.id + '/status', null, { params: { status } })
  ElMessage.success('操作成功')
  loadAll()
}

async function unfav(row) {
  await api.post('/favorites/' + row.id)
  ElMessage.success('已取消收藏')
  favorites.value = favorites.value.filter(x => x.id !== row.id)
}

async function readOne(n) {
  if (n.readFlag) return
  await api.put('/notifications/' + n.id + '/read')
  n.readFlag = true
  unreadCount.value = notifications.value.filter(x => !x.readFlag).length
}

async function readAll() {
  await api.put('/notifications/read-all')
  notifications.value.forEach(x => { x.readFlag = true })
  unreadCount.value = 0
  ElMessage.success('已全部标为已读')
}

function statusText(s) { return { PENDING: '待审核', ON_SALE: '在售', SOLD: '已售出', OFF_SHELF: '已下架' }[s] || s }
function typeText(t) { return { ORDER: '订单', COMMENT: '留言', AUDIT: '审核', SYSTEM: '系统' }[t] || '消息' }

onMounted(loadAll)
</script>

<style scoped>
.price { color: #f56c6c; font-weight: 700; }
.item-cell { display: flex; gap: 10px; align-items: center; }
.mini-thumb { width: 40px; height: 40px; border-radius: 6px; object-fit: cover; border: 1px solid #ebeef5; flex-shrink: 0; }
.mini-ph { display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg,#e0e7ff,#c7d2fe); color: #4f46e5; font-weight: 700; }
.item-name { font-weight: 600; }
.notify-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; color: #606266; font-size: 13px; }
.notify-item { border: 1px solid #ebeef5; border-radius: 8px; padding: 12px 14px; margin-bottom: 10px; cursor: pointer; transition: all .15s; }
.notify-item:hover { border-color: #c6e2ff; background: #f5f9ff; }
.notify-item.unread { border-left: 3px solid #f56c6c; background: #fffafa; }
.notify-top { display: flex; gap: 8px; align-items: center; font-size: 14px; }
.notify-time { margin-left: auto; font-size: 12px; color: #909399; }
.notify-content { margin-top: 6px; color: #606266; font-size: 13px; line-height: 1.6; }
.empty { text-align: center; color: #909399; padding: 30px 0; }
</style>
