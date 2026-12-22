<template>
  <el-container class="app-shell" v-if="!isAuthPage">
    <el-header class="app-header">
      <div class="brand" @click="$router.push('/items')">
        <span class="brand-icon">🛒</span>
        <span class="brand-name">校园集市</span>
        <span class="brand-sub">Campus Market</span>
      </div>
      <el-menu :default-active="$route.path" mode="horizontal" :router="true" class="nav-menu" :ellipsis="false">
        <el-menu-item index="/items">闲置广场</el-menu-item>
        <el-menu-item index="/mine" v-if="store.isLogin">个人中心</el-menu-item>
        <el-menu-item index="/admin" v-if="store.isAdmin">后台管理</el-menu-item>
      </el-menu>
      <div class="header-right">
        <template v-if="store.isLogin">
          <!-- 站内通知铃铛：有未读消息时显示红点数字 -->
          <el-badge :value="unread" :hidden="unread === 0" :max="99" class="bell-badge">
            <el-button circle text class="bell-btn" title="消息通知" @click="goNotify">
              <el-icon :size="19"><Bell /></el-icon>
            </el-button>
          </el-badge>
          <el-dropdown @command="onCommand">
            <span class="user-chip">
              <el-avatar :size="32" style="background:#409eff">{{ store.user?.nickname?.charAt(0) || 'U' }}</el-avatar>
              <span class="user-name">{{ store.user?.nickname }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="mine">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="primary" size="small" @click="$router.push('/login')">登录</el-button>
          <el-button size="small" @click="$router.push('/register')">注册</el-button>
        </template>
      </div>
    </el-header>
    <el-main class="app-main"><router-view /></el-main>
    <el-footer class="app-footer">校园集市 · 柠檬学院计算机学院 JavaEE 企业级开发课程设计 · Spring Boot 4 + Vue 3</el-footer>
  </el-container>
  <router-view v-else />
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Bell } from '@element-plus/icons-vue'
import api from './api'
import { useUserStore } from './stores/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const isAuthPage = computed(() => route.path === '/login' || route.path === '/register')

// ===== 未读通知数（顶栏铃铛红点） =====
const unread = ref(0)
async function refreshUnread() {
  if (!store.isLogin) { unread.value = 0; return }
  try {
    const r = await api.get('/notifications/unread-count')
    unread.value = r.data.count || 0
  } catch (e) { /* 静默失败，不打扰用户 */ }
}
let timer = null
onMounted(() => {
  refreshUnread()
  timer = setInterval(refreshUnread, 30000)   // 每 30 秒轮询一次未读数
})
onUnmounted(() => { if (timer) clearInterval(timer) })
watch(() => route.path, () => refreshUnread())   // 切页面时也刷新一下

function goNotify() {
  router.push({ path: '/mine', query: { tab: 'notify' } })
}

function onCommand(cmd) {
  if (cmd === 'logout') { store.logout(); router.push('/items') }
  else if (cmd === 'mine') router.push('/mine')
}
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: "Helvetica Neue", "PingFang SC", "Microsoft YaHei", sans-serif; background: #f5f7fa; color: #303133; }
.app-shell { min-height: 100vh; }
.app-header { display: flex; align-items: center; gap: 24px; background: #fff; box-shadow: 0 1px 6px rgba(0,0,0,.06); padding: 0 32px; height: 64px; position: sticky; top: 0; z-index: 20; }
.brand { display: flex; align-items: center; gap: 8px; cursor: pointer; white-space: nowrap; }
.brand-icon { font-size: 24px; }
.brand-name { font-size: 20px; font-weight: 700; color: #409eff; }
.brand-sub { font-size: 11px; color: #909399; border-left: 1px solid #dcdfe6; padding-left: 8px; }
.nav-menu { flex: 1; border-bottom: none !important; }
.nav-menu .el-menu-item { font-size: 15px; }
.header-right { display: flex; align-items: center; gap: 10px; }
.bell-btn { color: #606266; }
.bell-badge { margin-right: 4px; }
.user-chip { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.user-name { font-size: 14px; }
.app-main { padding: 24px 32px; min-height: calc(100vh - 112px); }
.app-footer { text-align: center; color: #909399; font-size: 12px; padding: 16px; background: #fff; }
.page-card { background: #fff; border-radius: 10px; padding: 24px; box-shadow: 0 2px 12px rgba(0,0,0,.05); }
.stat-card { text-align: center; padding: 18px 0; }
.stat-num { font-size: 30px; font-weight: 700; color: #409eff; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
.item-img { width: 100%; height: 120px; object-fit: cover; border-radius: 6px; background: #f0f2f5; }
</style>
