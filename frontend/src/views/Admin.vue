<template>
  <div>
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="6"><div class="page-card stat-card"><div class="stat-num">{{ stats.onSale }}</div><div class="stat-label">在售商品</div></div></el-col>
      <el-col :span="6"><div class="page-card stat-card"><div class="stat-num" style="color:#e6a23c">{{ stats.pending }}</div><div class="stat-label">待审核商品</div></div></el-col>
      <el-col :span="6"><div class="page-card stat-card"><div class="stat-num" style="color:#67c23a">{{ users.length }}</div><div class="stat-label">注册用户</div></div></el-col>
      <el-col :span="6"><div class="page-card stat-card"><div class="stat-num" style="color:#f56c6c">{{ orders.filter(o=>o.status==='DONE').length }}</div><div class="stat-label">累计成交订单</div></div></el-col>
    </el-row>
    <div class="page-card">
      <el-tabs v-model="tab">
        <el-tab-pane label="商品审核" name="audit">
          <el-table :data="pendingItems" border stripe style="width:100%">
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
        <el-tab-pane label="用户管理" name="users">
          <el-table :data="users" border stripe style="width:100%">
            <el-table-column label="学号/账号" prop="username" width="140" />
            <el-table-column label="昵称" prop="nickname" width="140" />
            <el-table-column label="角色" prop="role" width="120"><template #default="{row}"><el-tag :type="row.role==='ADMIN'?'danger':'info'" size="small">{{row.role}}</el-tag></template></el-table-column>
            <el-table-column label="状态" prop="status" width="120" />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="订单管理" name="orders">
          <el-table :data="orders" border stripe style="width:100%">
            <el-table-column label="订单号" prop="id" width="80" />
            <el-table-column label="商品" prop="itemTitle" min-width="180" />
            <el-table-column label="买家" prop="buyerName" width="120" />
            <el-table-column label="卖家" prop="sellerName" width="120" />
            <el-table-column label="价格" width="100"><template #default="{row}"><span class="price">¥{{row.price}}</span></template></el-table-column>
            <el-table-column label="状态" width="100"><template #default="{row}"><el-tag size="small" :type="row.status==='DONE'?'success':'warning'">{{row.status}}</el-tag></template></el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'
const tab=ref('audit'), stats=ref({onSale:0,pending:0}), users=ref([]), orders=ref([]), pendingItems=ref([])
async function load() {
  const [s,u,o,p] = await Promise.all([api.get('/items/stats'),api.get('/admin/users'),api.get('/orders/all'),api.get('/items',{params:{status:'PENDING',size:50}})])
  stats.value=s.data; users.value=u.data; orders.value=o.data; pendingItems.value=p.data.list
}
async function approve(row,status){ await api.put('/items/'+row.id+'/status',null,{params:{status}}); ElMessage.success('已处理'); load() }
onMounted(load)
</script>

<style scoped>
.price { color:#f56c6c; font-weight:700; }
</style>
