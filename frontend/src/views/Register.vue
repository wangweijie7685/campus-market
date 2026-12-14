<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-logo">🛒</div>
      <h2>注册账号</h2>
      <p class="auth-sub">填写信息，加入校园集市</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0" class="auth-form">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入学号（作为登录账号）" size="large" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" size="large" prefix-icon="Avatar" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item prop="confirm">
          <el-input v-model="form.confirm" type="password" placeholder="请再次输入密码" size="large" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="submit">注 册</el-button>
        </el-form-item>
      </el-form>
      <div class="auth-link">已有账号？<router-link to="/login">去登录</router-link></div>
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
const form = reactive({ username: '', nickname: '', password: '', confirm: '' })
const rules = {
  username: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  confirm: [{ required: true, message: '请再次输入密码', trigger: 'blur' }, {
    validator: (r, v, cb) => v === form.password ? cb() : cb(new Error('两次密码不一致')), trigger: 'blur'
  }]
}
async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await store.register({ username: form.username, nickname: form.nickname, password: form.password })
    ElMessage.success('注册成功，已自动登录')
    router.push('/items')
  } finally { loading.value = false }
}
</script>

<style scoped>
.auth-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.auth-card { width: 420px; background: #fff; border-radius: 16px; padding: 40px; box-shadow: 0 20px 60px rgba(0,0,0,.2); text-align: center; }
.auth-logo { font-size: 48px; }
.auth-card h2 { margin: 10px 0 4px; }
.auth-sub { color: #909399; font-size: 13px; margin-bottom: 28px; }
.auth-form { text-align: left; }
.auth-link { margin-top: 18px; font-size: 13px; color: #909399; }
.auth-link a { color: #409eff; }
</style>
