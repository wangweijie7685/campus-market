<template>
  <div class="page-card">
    <el-tabs v-model="tab">
      <el-tab-pane label="我发布的" name="published">
        <el-table :data="published" border stripe style="width:100%">
          <el-table-column label="商品标题" prop="title" min-width="200" />
          <el-table-column label="分类" prop="categoryName" width="120" />
          <el-table-column label="价格" width="100"><template #default="{row}"><span class="price">¥{{row.price}}</span></template></el-table-column>
          <el-table-column label="状态" width="100"><template #default="{row}"><el-tag size="small" :type="row.status==='ON_SALE'?'success':'info'">{{row.status}}</el-tag></template></el-table-column>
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
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'
const tab = ref('published'), published = ref([]), orders = ref([]), received = ref([])
async function load() {
  const [a,b,c] = await Promise.all([api.get('/items',{params:{sellerId:JSON.parse(localStorage.getItem('cm_user')).userId,size:50}}), api.get('/orders/mine'), api.get('/orders/received')])
  published.value = a.data.list; orders.value = b.data; received.value = c.data
}
async function setOrder(row, status) { await api.put('/orders/'+row.id+'/status',null,{params:{status}}); ElMessage.success('操作成功'); load() }
onMounted(load)
</script>

<style scoped>
.price { color:#f56c6c; font-weight:700; }
</style>
