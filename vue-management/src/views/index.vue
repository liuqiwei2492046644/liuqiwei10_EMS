<template>
  <div class="common-layout">
    <el-container>
      <el-header class="header">
        <div class="header-content">
          <span>员工管理系统</span>
          <div class="user-info">
            <span v-if="user">欢迎，{{ user.username }}</span>
            <el-button type="primary" @click="logout" size="small">登出</el-button>
          </div>
        </div>
      </el-header>
      <el-container>
        <el-aside class="aside">
          <Aside/>
        </el-aside>
        <el-main class="main">
          <RouterView></RouterView>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import {RouterView, useRouter} from 'vue-router';
import Aside from '../components/Aside.vue'
import { ref, onMounted } from 'vue';
import { get } from '../api/api.js';

const router = useRouter();
const user = ref(null);

// 检查用户登录状态
const checkUserStatus = async () => {
  try {
    const token = localStorage.getItem('token');
    if (token) {
      const response = await get('/user/check-login');
      if (response.code === 200) {
        user.value = response.data;
        // 同时保存到localStorage
        localStorage.setItem('user', JSON.stringify(response.data));
      } else {
        // 如果未登录，清除信息并重定向到登录页面
        localStorage.removeItem('user');
        localStorage.removeItem('token');
        router.push('/login');
      }
    } else {
      // 如果未登录，重定向到登录页面
      router.push('/login');
    }
  } catch (error) {
    // 清除本地信息并跳转到登录页
    localStorage.removeItem('user');
    localStorage.removeItem('token');
    router.push('/login');
  }
};

onMounted(() => {
  // 检查用户是否已登录
  checkUserStatus();
  
  // 监听storage事件，当其他标签页登录或登出时同步状态
  window.addEventListener('storage', (e) => {
    if (e.key === 'user') {
      checkUserStatus();
    }
  });
});

const logout = async () => {
  try {
    // 调用后端登出接口
    await fetch('http://localhost:8080/user/logout', {
      method: 'POST',
      headers: {
        'Authorization': localStorage.getItem('token') || ''
      }
    });
  } catch (error) {
    console.error('Logout error:', error);
  }
  
  // 清除用户信息
  localStorage.removeItem('user');
  localStorage.removeItem('token');
  user.value = null;
  // 跳转到登录页面
  router.push('/login');
};
</script>

<style>
body {
  margin: 0;
  padding: 0;
  overflow: hidden;
}

.header {
  height: 60px;
  background-color: #409eff;
  color: white;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-content {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.aside {
  height: calc(100vh - 60px);
  width: 14%;
  background-color: rgb(84, 92, 100);
}

.main {
  height: calc(100vh - 60px);
  width: 86%;
  padding: 0;
}
</style>