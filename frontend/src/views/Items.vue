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
      <!-- 搜索 / 筛选 / 排序 工具栏 -->
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索闲置商品标题 / 描述" clearable style="width:200px" prefix-icon="Search" @keyup.enter="doSearch" />
        <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width:118px" @change="doSearch">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width:110px" @change="doSearch">
          <el-option label="在售" value="ON_SALE" />
          <el-option label="待审核" value="PENDING" />
          <el-option label="已售出" value="SOLD" />
        </el-select>
        <el-select v-model="query.sort" style="width:130px" @change="doSearch">
          <el-option label="最新发布" value="latest" />
          <el-option label="价格从低到高" value="price_asc" />
          <el-option label="价格从高到低" value="price_desc" />
        </el-select>
        <el-input-number v-model="query.minPrice" :min="0" :controls="false" placeholder="最低价" style="width:86px" @change="doSearch" />
        <span class="range-sep">—</span>
        <el-input-number v-model="query.maxPrice" :min="0" :controls="false" placeholder="最高价" style="width:86px" @change="doSearch" />
        <el-button type="primary" icon="Search" @click="doSearch">查询</el-button>
        <el-button icon="Refresh" @click="reset">重置</el-button>
        <div style="flex:1"></div>
        <el-button type="success" icon="Plus" @click="openCreate" v-if="store.isLogin">发布闲置商品</el-button>
        <el-button type="warning" icon="ShoppingCart" @click="$router.push('/mine')" v-if="store.isLogin">我的订单</el-button>
      </div>

      <!-- 热门搜索词（点击直接搜） -->
      <div class="hot-row" v-if="hotKeywords.length">
        <span class="hot-label">🔥 热门搜索：</span>
        <el-tag v-for="h in hotKeywords" :key="h.keyword" size="small" effect="plain" round class="hot-tag" @click="clickHot(h.keyword)">{{ h.keyword }}</el-tag>
      </div>

      <el-table :data="items" v-loading="loading" style="width:100%;margin-top:14px" border stripe>
        <el-table-column label="商品" min-width="230">
          <template #default="{ row }">
            <div class="item-cell">
              <img v-if="row.imageUrl" :src="row.imageUrl" class="thumb-img" />
              <div v-else class="thumb">{{ row.title?.charAt(0) }}</div>
              <div>
                <div class="item-title">{{ row.title }}</div>
                <div class="item-desc">{{ row.description }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="分类" width="100" prop="categoryName" />
        <el-table-column label="成色" width="84" prop="condition" />
        <el-table-column label="价格" width="100" sortable prop="price">
          <template #default="{ row }"><span class="price">¥{{ row.price }}</span></template>
        </el-table-column>
        <el-table-column label="发布人" width="100" prop="sellerName" />
        <el-table-column label="状态" width="92">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openDetail(row)">详情</el-button>
            <el-button link type="primary" size="small" @click="orderItem(row)" v-if="store.isLogin && row.sellerId !== store.user?.userId && row.status==='ON_SALE'">预约</el-button>
            <el-button v-if="store.isLogin" link :type="isFav(row.id) ? 'warning' : 'info'" size="small" @click="toggleFav(row)">{{ isFav(row.id) ? '★ 已收藏' : '☆ 收藏' }}</el-button>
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
    <el-dialog v-model="dialog" :title="editing ? '编辑闲置商品' : '发布闲置商品'" width="540px" @opened="formRef?.clearValidate()">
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
        <el-form-item label="商品图片">
          <div class="upload-line">
            <el-upload :action="uploadUrl" :headers="uploadHeaders" :show-file-list="false"
                       :on-success="onUploadSuccess" :on-error="onUploadError" accept="image/*">
              <el-button size="small" icon="Upload">上传图片</el-button>
            </el-upload>
            <img v-if="form.imageUrl" :src="form.imageUrl" class="upload-preview" />
            <el-button v-if="form.imageUrl" link type="danger" size="small" @click="form.imageUrl=''">移除</el-button>
            <span class="upload-tip">jpg/png/gif/webp，≤5MB</span>
          </div>
        </el-form-item>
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

    <!-- 详情弹窗：图片 + 收藏 + 留言评论 -->
    <el-dialog v-model="detailDialog" title="商品详情" width="560px">
      <template v-if="current">
        <div class="detail-cover">
          <!-- 点击图片可全屏放大预览（Element Plus 图片预览） -->
          <el-image v-if="current.imageUrl" :src="current.imageUrl" :preview-src-list="[current.imageUrl]"
                    fit="cover" class="detail-img" preview-teleported hide-on-click-modal />
          <div v-else class="detail-thumb">{{ current.title?.charAt(0) }}</div>
        </div>
        <div class="detail-head">
          <h3 style="margin:0">{{ current.title }}</h3>
          <span class="price" style="font-size:22px">¥{{ current.price }}</span>
        </div>
        <div class="detail-meta">
          <el-tag size="small" type="info">{{ current.categoryName }}</el-tag>
          <el-tag size="small" type="info">{{ current.condition }}</el-tag>
          <el-tag size="small" :type="statusType(current.status)">{{ statusText(current.status) }}</el-tag>
        </div>
        <p><b>发布人：</b>{{ current.sellerName }} &nbsp; <b>发布时间：</b>{{ current.createTime }}</p>
        <p style="margin-top:8px;color:#606266;line-height:1.7">{{ current.description }}</p>
        <div style="margin-top:10px" v-if="store.isLogin">
          <el-button :type="isFav(current.id) ? 'warning' : 'default'" size="small" plain @click="toggleFav(current)">
            {{ isFav(current.id) ? '★ 已收藏（点击取消）' : '☆ 收藏该商品' }}
          </el-button>
        </div>

        <el-divider content-position="left">留言评论（{{ comments.length }}）</el-divider>
        <div class="comment-list">
          <div v-if="!comments.length" class="comment-empty">还没有人留言，来抢个沙发～</div>
          <div v-for="c in comments" :key="c.id" class="comment-item">
            <el-avatar :size="28" style="background:#409eff;flex-shrink:0">{{ (c.nickname || c.username || '?').charAt(0) }}</el-avatar>
            <div class="comment-body">
              <div class="comment-meta"><b>{{ c.nickname || c.username }}</b><span>{{ (c.createTime || '').replace('T', ' ').slice(0, 16) }}</span></div>
              <div class="comment-text">{{ c.content }}</div>
            </div>
          </div>
        </div>
        <div class="comment-box" v-if="store.isLogin">
          <el-input v-model="commentText" type="textarea" :rows="2" maxlength="200" show-word-limit placeholder="说点什么…（最多 200 字）" />
          <el-button type="primary" size="small" style="margin-top:8px" :loading="commentSaving" @click="submitComment">发表留言</el-button>
        </div>
        <div v-else class="comment-empty" style="margin-top:8px">登录后即可留言</div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, computed, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import api from '../api'
import { useUserStore } from '../stores/user'

const store = useUserStore()
const router = useRouter()
const formRef = ref()

// ===== 页面状态：每个变量单独声明，方便逐行看懂 =====
const loading = ref(false)        // 列表是否在加载
const saving = ref(false)         // 表单是否正在保存
const dialog = ref(false)         // 发布/编辑弹窗是否打开
const detailDialog = ref(false)   // 商品详情弹窗是否打开
const editing = ref(false)        // true=编辑，false=新增

const items = ref([])       // 当前页显示的商品数组
const categories = ref([])  // 分类下拉的选项
const total = ref(0)        // 符合条件的商品总数（用于分页）
const current = ref(null)   // 详情弹窗里正在看的商品
const stats = reactive({ onSale: 0, mine: 0, pending: 0, deals: 0 })

// ===== 收藏 / 留言 / 热搜 状态 =====
const favoriteIds = ref([])     // 当前用户收藏的商品 id 列表
const hotKeywords = ref([])     // 热门搜索词
const comments = ref([])        // 详情弹窗里当前商品的留言
const commentText = ref('')     // 留言输入框内容
const commentSaving = ref(false)

const form = reactive({ id: null, title: '', categoryId: null, price: 0, condition: '', description: '', imageUrl: '', status: 'ON_SALE' })
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

// ========== 搜索 / 筛选 / 分页 ==========
const query = reactive({
  keyword: '',       // 关键字：匹配商品标题或描述
  categoryId: null,  // 分类 ID：null 表示"全部分类"
  status: '',        // 商品状态：'' 表示"全部状态"
  sort: 'latest',    // 排序：latest 最新 / price_asc 价格升序 / price_desc 价格降序
  minPrice: null,    // 最低价（空=不限）
  maxPrice: null,    // 最高价（空=不限）
  page: 1,           // 当前页码（页面从 1 开始）
  size: 8            // 每页显示条数
})

/** 真正发请求的函数：把 query 里的条件传给后端，拿回商品列表 */
async function load() {
  loading.value = true
  try {
    const params = { ...query, page: query.page - 1 }   // 页面页码 1 开始 → 后端 0 开始
    const r = await api.get('/items', { params })
    items.value = r.data.list
    total.value = r.data.total
  } finally {
    loading.value = false
  }
}

/** 点"查询"、回车、切换筛选/排序：先回第 1 页，再查 */
function doSearch() {
  query.page = 1
  load()
}

/** 点"重置"：清空全部条件，回到第 1 页 */
function reset() {
  query.keyword = ''
  query.categoryId = null
  query.status = ''
  query.sort = 'latest'
  query.minPrice = null
  query.maxPrice = null
  query.page = 1
  load()
}

/** 点热门搜索词：把词填进搜索框直接查 */
function clickHot(kw) {
  query.keyword = kw
  doSearch()
}

async function loadMeta() {
  const [c, s, h] = await Promise.all([
    api.get('/categories'), api.get('/items/stats'), api.get('/items/hot-keywords')
  ])
  categories.value = c.data
  Object.assign(stats, s.data)
  hotKeywords.value = h.data
}

// ========== 收藏 ==========
async function loadFavIds() {
  if (!store.isLogin) { favoriteIds.value = []; return }
  try { favoriteIds.value = (await api.get('/favorites/ids')).data } catch (e) { favoriteIds.value = [] }
}
function isFav(id) { return favoriteIds.value.includes(id) }
async function toggleFav(item) {
  if (!store.isLogin) { ElMessage.warning('请先登录后再收藏'); router.push('/login'); return }
  const r = await api.post('/favorites/' + item.id)
  if (r.data.favorited) {
    favoriteIds.value.unshift(item.id)
    ElMessage.success('已加入收藏，可在个人中心「我的收藏」查看')
  } else {
    favoriteIds.value = favoriteIds.value.filter(x => x !== item.id)
    ElMessage.info('已取消收藏')
  }
}

// ========== 详情 / 留言 ==========
async function loadComments(itemId) {
  comments.value = []
  try { comments.value = (await api.get('/items/' + itemId + '/comments')).data } catch (e) {}
}
function openDetail(row) {
  current.value = row
  detailDialog.value = true
  loadComments(row.id)
}
async function submitComment() {
  if (!commentText.value.trim()) { ElMessage.warning('先写点内容吧'); return }
  commentSaving.value = true
  try {
    await api.post('/items/' + current.value.id + '/comments', { content: commentText.value })
    commentText.value = ''
    await loadComments(current.value.id)
    ElMessage.success('留言成功')
  } finally { commentSaving.value = false }
}

// ========== 图片上传 ==========
const uploadUrl = '/api/upload/image'
const uploadHeaders = computed(() => ({ Authorization: 'Bearer ' + (localStorage.getItem('cm_token') || '') }))
function onUploadSuccess(res) {
  if (res && res.code === 0) { form.imageUrl = res.data.url; ElMessage.success('图片上传成功') }
  else ElMessage.error(res?.message || '上传失败')
}
function onUploadError() { ElMessage.error('上传失败，请重试') }

function statusText(s) { return { PENDING:'待审核', ON_SALE:'在售', SOLD:'已售出', OFF_SHELF:'已下架' }[s] || s }
function statusType(s) { return { PENDING:'warning', ON_SALE:'success', SOLD:'info', OFF_SHELF:'danger' }[s] || 'info' }
function openCreate() {
  editing.value = false
  Object.assign(form, { id:null, title:'', categoryId:null, price:0, condition:'', description:'', imageUrl:'', status:'ON_SALE' })
  dialog.value = true
  // 打开弹窗时清掉上一次残留的校验红字，避免出现“已选分类却仍提示请选择分类”
  nextTick(() => formRef.value?.clearValidate())
}
function openEdit(row) {
  editing.value = true
  Object.assign(form, { id:row.id, title:row.title, categoryId:row.categoryId, price:Number(row.price), condition:row.condition, description:row.description, imageUrl:row.imageUrl, status:row.status })
  dialog.value = true
  nextTick(() => formRef.value?.clearValidate())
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
async function orderItem(row) {
  await api.post('/orders', null, { params: { itemId: row.id } })
  ElMessage.success('预约成功，请在个人中心查看订单')
  load()
}
onMounted(() => { loadMeta(); load(); loadFavIds() })
</script>

<style scoped>
.stat-row { margin-bottom: 16px; }
.toolbar { display: flex; gap: 10px; align-items: center; flex-wrap: wrap; }
.range-sep { color: #c0c4cc; }
.hot-row { display: flex; align-items: center; gap: 8px; margin-top: 12px; flex-wrap: wrap; }
.hot-label { font-size: 13px; color: #909399; }
.hot-tag { cursor: pointer; }
.item-cell { display: flex; gap: 12px; align-items: center; }
.thumb { width: 48px; height: 48px; border-radius: 8px; background: linear-gradient(135deg,#e0e7ff,#c7d2fe); color: #4f46e5; font-size: 22px; font-weight: 700; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.thumb-img { width: 48px; height: 48px; border-radius: 8px; object-fit: cover; flex-shrink: 0; border: 1px solid #ebeef5; }
.item-title { font-weight: 600; color: #303133; }
.item-desc { font-size: 12px; color: #909399; max-width: 160px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-top: 4px; }
.price { color: #f56c6c; font-weight: 700; font-size: 15px; }
.pager { display: flex; justify-content: flex-end; margin-top: 18px; }
.detail-cover { display: flex; justify-content: center; }
.detail-img { width: 400px; height: 260px; border-radius: 10px; cursor: zoom-in; }
.detail-thumb { width: 100%; height: 200px; border-radius: 10px; background: linear-gradient(135deg,#e0e7ff,#c7d2fe); color: #4f46e5; font-size: 80px; font-weight: 700; display: flex; align-items: center; justify-content: center; }
.detail-head { display: flex; justify-content: space-between; align-items: center; margin-top: 12px; }
.detail-meta { display: flex; gap: 8px; margin: 8px 0; }
.comment-list { max-height: 220px; overflow-y: auto; }
.comment-item { display: flex; gap: 10px; padding: 8px 0; border-bottom: 1px dashed #ebeef5; }
.comment-body { flex: 1; }
.comment-meta { display: flex; gap: 8px; align-items: baseline; font-size: 13px; color: #303133; }
.comment-meta span { font-size: 12px; color: #909399; }
.comment-text { font-size: 13px; color: #606266; margin-top: 2px; line-height: 1.6; word-break: break-word; }
.comment-empty { color: #909399; font-size: 13px; text-align: center; padding: 10px 0; }
.comment-box { margin-top: 10px; }
.upload-line { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
.upload-preview { width: 54px; height: 54px; object-fit: cover; border-radius: 6px; border: 1px solid #ebeef5; }
.upload-tip { font-size: 12px; color: #909399; }
</style>
