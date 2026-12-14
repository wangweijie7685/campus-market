<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-logo">🛒</div>
      <h2>校园集市</h2>
      <p class="auth-sub">登录你的账号，开启闲置交易之旅</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0" class="auth-form" @keyup.enter="submit">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入学号 / 管理员账号" size="large" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="submit">登 录</el-button>
        </el-form-item>
      </el-form>
      <div class="auth-tip">
        演示账号：学生 <b>2024001</b> / 管理员 <b>admin01</b> ，密码统一 <b>Test@1234</b>
      </div>
      <div class="auth-link">还没有账号？<router-link to="/register">立即注册</router-link></div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
const router = useRouter(); const store = useUserStore()
const formRef = ref(); const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await store.login(form)
    ElMessage.success('登录成功')
    router.push(store.isAdmin ? '/admin' : '/items')
  } finally { loading.value = false }
}
</script>

<style scoped>
.auth-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.auth-card { width: 420px; background: #fff; border-radius: 16px; padding: 40px; box-shadow: 0 20px 60px rgba(0,0,0,.2); text-align: center; }
.auth-logo { font-size: 48px; }
.auth-card h2 { margin: 10px 0 4px; color: #303133; }
.auth-sub { color: #909399; font-size: 13px; margin-bottom: 28px; }
.auth-form { text-align: left; }
.auth-tip { background: #f4f4f5; border-radius: 6px; padding: 10px; font-size: 12px; color: #606266; line-height: 1.6; }
.auth-link { margin-top: 18px; font-size: 13px; color: #909399; }
.auth-link a { color: #409eff; }
</style>
