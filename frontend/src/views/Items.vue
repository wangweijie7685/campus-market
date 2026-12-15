<template>
  <div>
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6"><div class="page-card stat-card"><div class="stat-num">{{ stats.onSale }}</div><div class="stat-label">在售商品</div></div></el-col>
      <el-col :span="6"><div class="page-card stat-card"><div class="stat-num" style="color:#67c23a">{{ stats.mine }}</div><div class="stat-label">我发布的</div></div></el-col>
      <el-col :span="6"><div class="page-card stat-card"><div class="stat-num" style="color:#e6a23c">{{ stats.pending }}</div><div class="stat-label">待审核</div></div></el-col>
      <el-col :span="6"><div class="page-card stat-card"><div class="stat-num" style="color:#f56c6c">{{ stats.deals }}</div><div class="stat-label">累计成交</div></div></el-col>
    </el-row>

    <div class="page-card">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索闲置商品标题 / 描述" clearable style="width:280px" prefix-icon="Search" @keyup.enter="doSearch" />
        <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width:150px" @change="doSearch">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width:140px" @change="doSearch">
          <el-option label="在售" value="ON_SALE" />
          <el-option label="待审核" value="PENDING" />
          <el-option label="已售出" value="SOLD" />
        </el-select>
        <el-button type="primary" icon="Search" @click="doSearch">查询</el-button>
        <el-button icon="Refresh" @click="reset">重置</el-button>
        <div style="flex:1"></div>
        <el-button type="success" icon="Plus" @click="openCreate" v-if="store.isLogin">发布闲置商品</el-button>
        <el-button type="warning" icon="ShoppingCart" @click="$router.push('/mine')" v-if="store.isLogin">我的订单</el-button>
      </div>

      <el-table :data="items" v-loading="loading" style="width:100%;margin-top:16px" border stripe>
        <el-table-column label="商品" min-width="220">
          <template #default="{ row }">
            <div class="item-cell">
              <div class="thumb">{{ row.title?.charAt(0) }}</div>
              <div>
                <div class="item-title">{{ row.title }}</div>
                <div class="item-desc">{{ row.description }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="分类" width="110" prop="categoryName" />
        <el-table-column label="成色" width="90" prop="condition" />
        <el-table-column label="价格" width="100" sortable prop="price">
          <template #default="{ row }"><span class="price">¥{{ row.price }}</span></template>
        </el-table-column>
        <el-table-column label="发布人" width="110" prop="sellerName" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openDetail(row)">详情</el-button>
            <el-button link type="primary" size="small" @click="orderItem(row)" v-if="store.isLogin && row.sellerId !== store.user?.userId && row.status==='ON_SALE'">预约</el-button>
            <template v-if="store.isLogin && (row.sellerId === store.user?.userId || store.isAdmin)">
              <el-button link type="warning" size="small" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, sizes, prev, pager, next, jumper"
          :total="total" v-model:current-page="query.page" v-model:page-size="query.size"
          :page-sizes="[5,8,12,20]" @current-change="load" @size-change="load" />
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialog" :title="editing ? '编辑闲置商品' : '发布闲置商品'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title"><el-input v-model="form.title" placeholder="例如：Java 程序设计教材" /></el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width:100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price"><el-input-number v-model="form.price" :min="0" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="成色"><el-select v-model="form.condition" placeholder="请选择成色" style="width:100%">
          <el-option label="全新" value="全新" /><el-option label="九成新" value="九成新" />
          <el-option label="八成新" value="八成新" /><el-option label="七成新" value="七成新" />
        </el-select></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" placeholder="补充商品状况、交易方式等" /></el-form-item>
        <el-form-item label="图片地址"><el-input v-model="form.imageUrl" placeholder="可填图片 URL（选填）" /></el-form-item>
        <el-form-item label="状态" v-if="editing && store.isAdmin">
          <el-select v-model="form.status" style="width:100%">
            <el-option label="待审核" value="PENDING" /><el-option label="在售" value="ON_SALE" />
            <el-option label="已售出" value="SOLD" /><el-option label="已下架" value="OFF_SHELF" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog=false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailDialog" title="商品详情" width="480px">
      <template v-if="current">
        <div class="detail-thumb">{{ current.title?.charAt(0) }}</div>
        <h3 style="margin:12px 0">{{ current.title }}</h3>
        <p><b>价格：</b><span class="price">¥{{ current.price }}</span></p>
        <p><b>分类：</b>{{ current.categoryName }} &nbsp; <b>成色：</b>{{ current.condition }}</p>
        <p><b>发布人：</b>{{ current.sellerName }} &nbsp; <b>发布时间：</b>{{ current.createTime }}</p>
        <p style="margin-top:10px"><b>描述：</b></p>
        <p style="color:#606266;line-height:1.7">{{ current.description }}</p>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'
import { useUserStore } from '../stores/user'
const store = useUserStore()
const formRef = ref()

// ===== 页面状态：每个变量单独声明，方便逐行看懂 =====
const loading = ref(false)       // 列表是否在加载
const saving = ref(false)        // 表单是否正在保存
const dialog = ref(false)        // 发布/编辑弹窗是否打开
const detailDialog = ref(false)  // 商品详情弹窗是否打开
const editing = ref(false)       // true=编辑，false=新增

const items = ref([])       // 当前页显示的商品数组
const categories = ref([])  // 分类下拉的选项
const total = ref(0)        // 符合条件的商品总数（用于分页）
const current = ref(null)   // 详情弹窗里正在看的商品
const stats = reactive({ onSale: 0, mine: 0, pending: 0, deals: 0 })
const form = reactive({ id: null, title: '', categoryId: null, price: 0, condition: '', description: '', imageUrl: '', status: 'ON_SALE' })
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

// ========== 搜索 / 筛选 / 分页 ==========
// 查询条件都放在 query 里，页面上每个输入框通过 v-model 直接改它
const query = reactive({
  keyword: '',      // 关键字：匹配商品标题或描述
  categoryId: null, // 分类 ID：null 表示"全部分类"
  status: '',       // 商品状态：'' 表示"全部状态"
  page: 1,          // 当前页码（页面从 1 开始）
  size: 8           // 每页显示条数
})

/**
 * 真正发请求的函数：把 query 里的条件传给后端，拿回商品列表。
 * 所有"重新查一次"的场景（点查询、切换下拉框、翻页、增删改后）都调用它。
 */
async function load() {
  loading.value = true
  try {
    // 页面页码从 1 开始，后端 Spring Data 的页码从 0 开始，所以这里要减 1
    const params = { ...query, page: query.page - 1 }
    const r = await api.get('/items', { params })
    items.value = r.data.list   // 当前页的商品
    total.value = r.data.total  // 总条数，分页条用它算总页数
  } finally {
    loading.value = false
  }
}

/** 点"查询"按钮 / 回车 / 切换下拉框：先回到第 1 页，再查（避免停在第 3 页却只剩 1 页数据的尴尬） */
function doSearch() {
  query.page = 1
  load()
}

/** 点"重置"：清空全部条件，回到第 1 页 */
function reset() {
  query.keyword = ''
  query.categoryId = null
  query.status = ''
  query.page = 1
  load()
}

async function loadMeta() {
  // 分类下拉和顶部统计卡片的数据，各自独立加载，用 Promise.all 一起等
  const [c, s] = await Promise.all([api.get('/categories'), api.get('/items/stats')])
  categories.value = c.data
  Object.assign(stats, s.data)
}
function statusText(s) { return { PENDING:'待审核', ON_SALE:'在售', SOLD:'已售出', OFF_SHELF:'已下架' }[s] || s }
function statusType(s) { return { PENDING:'warning', ON_SALE:'success', SOLD:'info', OFF_SHELF:'danger' }[s] || 'info' }
function openCreate() {
  editing.value = false
  Object.assign(form, { id:null, title:'', categoryId:null, price:0, condition:'', description:'', imageUrl:'', status:'ON_SALE' })
  dialog.value = true
}
function openEdit(row) {
  editing.value = true
  Object.assign(form, { id:row.id, title:row.title, categoryId:row.categoryId, price:Number(row.price), condition:row.condition, description:row.description, imageUrl:row.imageUrl, status:row.status })
  dialog.value = true
}
async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = { title:form.title, categoryId:form.categoryId, price:form.price, condition:form.condition, description:form.description, imageUrl:form.imageUrl, status:form.status }
    if (editing.value) await api.put('/items/'+form.id, payload)
    else await api.post('/items', payload)
    ElMessage.success(editing.value ? '修改成功' : '发布成功')
    dialog.value = false
    load(); loadMeta()
  } finally { saving.value = false }
}
async function remove(row) {
  await ElMessageBox.confirm(`确认删除「${row.title}」吗？删除后不可恢复。`, '删除确认', { type:'warning' })
  await api.delete('/items/'+row.id)
  ElMessage.success('删除成功')
  load(); loadMeta()
}
function openDetail(row) { current.value = row; detailDialog.value = true }
async function orderItem(row) {
  await api.post('/orders', null, { params: { itemId: row.id } })
  ElMessage.success('预约成功，请在个人中心查看订单')
  load()
}
onMounted(() => { loadMeta(); load() })
</script>

<style scoped>
.stat-row { margin-bottom: 16px; }
.toolbar { display: flex; gap: 10px; align-items: center; flex-wrap: wrap; }
.item-cell { display: flex; gap: 12px; align-items: center; }
.thumb { width: 48px; height: 48px; border-radius: 8px; background: linear-gradient(135deg,#e0e7ff,#c7d2fe); color: #4f46e5; font-size: 22px; font-weight: 700; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.item-title { font-weight: 600; color: #303133; }
.item-desc { font-size: 12px; color: #909399; max-width: 160px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-top: 4px; }
.price { color: #f56c6c; font-weight: 700; font-size: 15px; }
.pager { display: flex; justify-content: flex-end; margin-top: 18px; }
.detail-thumb { height: 200px; border-radius: 10px; background: linear-gradient(135deg,#e0e7ff,#c7d2fe); color: #4f46e5; font-size: 80px; font-weight: 700; display: flex; align-items: center; justify-content: center; }
</style>
