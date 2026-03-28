<template>
  <div class="login-page">
    <div class="bg-elements">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
      <div class="circle circle-4"></div>
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
      <div class="dots dots-1"></div>
      <div class="dots dots-2"></div>
    </div>
    <div class="login-container">
      <div class="login-box">
        <div class="logo-section">
          <div class="logo-icon">🛒</div>
          <h1>用户注册</h1>
          <p>创建新账户，开始购物之旅</p>
        </div>
        <el-form :model="form" class="login-form">
          <el-form-item>
            <el-input 
              v-model="form.username" 
              placeholder="请输入用户名" 
              size="large" 
              prefix-icon="User"
              class="custom-input"
            />
          </el-form-item>
          <el-form-item>
            <el-input 
              v-model="form.password" 
              type="password" 
              placeholder="请输入密码" 
              size="large" 
              prefix-icon="Lock" 
              show-password
              class="custom-input"
            />
          </el-form-item>
          <el-form-item>
            <el-input 
              v-model="form.nickname" 
              placeholder="请输入昵称" 
              size="large"
              class="custom-input"
            />
          </el-form-item>
          <el-form-item>
            <el-input 
              v-model="form.phone" 
              placeholder="请输入手机号" 
              size="large"
              class="custom-input"
            />
          </el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            @click="handleRegister" 
            :loading="loading"
            class="login-btn"
          >
            注 册
          </el-button>
          <div class="link">
            <span>已有账户？</span>
            <router-link to="/login">立即登录</router-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '../api'

const router = useRouter()
const form = ref({ username: '', password: '', nickname: '', phone: '' })
const loading = ref(false)

const handleRegister = async () => {
  if (!form.value.username || !form.value.password) { ElMessage.warning('请填写必要信息'); return }
  loading.value = true
  try {
    const { data } = await register(form.value)
    if (data.code === 200) { ElMessage.success('注册成功，请登录'); router.push('/login') }
    else ElMessage.error(data.msg)
  } catch (e) { ElMessage.error('注册失败') }
  loading.value = false
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 50%, #f0f4ff 100%);
  position: relative;
  overflow: hidden;
}
.bg-elements {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
}
.circle {
  position: absolute;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(233, 69, 96, 0.15) 0%, transparent 70%);
  animation: float 20s ease-in-out infinite;
}
.circle-1 {
  width: 400px;
  height: 400px;
  top: -100px;
  right: -50px;
  animation-duration: 25s;
}
.circle-2 {
  width: 300px;
  height: 300px;
  bottom: -50px;
  left: -50px;
  background: radial-gradient(circle, rgba(233, 69, 96, 0.12) 0%, transparent 70%);
  animation-duration: 20s;
  animation-direction: reverse;
}
.circle-3 {
  width: 200px;
  height: 200px;
  top: 20%;
  left: 10%;
  background: radial-gradient(circle, rgba(233, 69, 96, 0.1) 0%, transparent 70%);
  animation-duration: 15s;
}
.circle-4 {
  width: 250px;
  height: 250px;
  bottom: 30%;
  right: 15%;
  background: radial-gradient(circle, rgba(233, 69, 96, 0.08) 0%, transparent 70%);
  animation-duration: 18s;
  animation-direction: reverse;
}
.shape {
  position: absolute;
  opacity: 0.1;
  animation: float 15s ease-in-out infinite;
}
.shape-1 {
  width: 150px;
  height: 150px;
  top: 15%;
  right: 20%;
  background: linear-gradient(135deg, #e94560, #ff6b6b);
  clip-path: polygon(50% 0%, 0% 100%, 100% 100%);
  animation-duration: 12s;
}
.shape-2 {
  width: 120px;
  height: 120px;
  bottom: 20%;
  left: 15%;
  background: linear-gradient(135deg, #e94560, #ff6b6b);
  clip-path: polygon(30% 0%, 70% 0%, 100% 30%, 100% 70%, 70% 100%, 30% 100%, 0% 70%, 0% 30%);
  animation-duration: 10s;
  animation-direction: reverse;
}
.shape-3 {
  width: 100px;
  height: 100px;
  top: 60%;
  right: 30%;
  background: linear-gradient(135deg, #e94560, #ff6b6b);
  clip-path: polygon(50% 0%, 100% 50%, 50% 100%, 0% 50%);
  animation-duration: 14s;
}
.dots {
  position: absolute;
  background-image: radial-gradient(circle, rgba(233, 69, 96, 0.3) 2px, transparent 2px);
  background-size: 30px 30px;
  opacity: 0.3;
  animation: float 18s ease-in-out infinite;
}
.dots-1 {
  width: 200px;
  height: 200px;
  top: 10%;
  left: 5%;
  animation-duration: 16s;
}
.dots-2 {
  width: 150px;
  height: 150px;
  bottom: 15%;
  right: 10%;
  animation-duration: 12s;
  animation-direction: reverse;
}
@keyframes float {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  33% { transform: translate(20px, -20px) rotate(3deg); }
  66% { transform: translate(-15px, 15px) rotate(-3deg); }
}
.login-container {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 440px;
  padding: 20px;
}
.login-box {
  background: #ffffff;
  padding: 48px 40px;
  border-radius: 20px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.8);
}
.logo-section {
  text-align: center;
  margin-bottom: 40px;
}
.logo-icon {
  font-size: 48px;
  margin-bottom: 16px;
  display: inline-block;
  animation: bounce 2s ease-in-out infinite;
}
@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}
.login-box h1 {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 12px;
  color: #e94560;
  letter-spacing: -0.5px;
}
.login-box p {
  color: #666;
  font-size: 14px;
  margin: 0;
}
.login-form {
  margin-top: 32px;
}
.login-form :deep(.el-form-item) {
  margin-bottom: 20px;
}
.login-form :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: all 0.3s;
}
.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(233, 69, 96, 0.15);
}
.login-form :deep(.el-input.is-focus .el-input__wrapper) {
  box-shadow: 0 4px 12px rgba(233, 69, 96, 0.2);
  border-color: #e94560;
}
.login-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 10px;
  margin-top: 8px;
  box-shadow: 0 4px 12px rgba(233, 69, 96, 0.3);
  transition: all 0.3s;
}
.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(233, 69, 96, 0.4);
}
.link {
  text-align: center;
  margin-top: 24px;
  color: #999;
  font-size: 14px;
}
.link a {
  color: #e94560;
  text-decoration: none;
  font-weight: 500;
  margin-left: 4px;
  transition: all 0.2s;
}
.link a:hover {
  color: #ff6b6b;
  text-decoration: underline;
}
</style>
