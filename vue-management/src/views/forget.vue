<template>
  <div class="form-container">
    <el-card class="form-card">
      <h2 style="text-align: center; margin-bottom: 30px;">忘记密码</h2>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="auto" class="form">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        <el-form-item label="验证码" prop="captcha">
          <el-input v-model="form.captcha" placeholder="请输入验证码" style="width: 70%; margin-right: 20px;"></el-input>
          <el-button type="primary" @click="getCaptcha" :disabled="captchaDisabled">
            {{ captchaText }}
          </el-button>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" show-password placeholder="请输入新密码"></el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" show-password placeholder="请再次输入新密码"></el-input>
        </el-form-item>
        <el-form-item class="btn-container">
          <el-button type="primary" @click="resetPassword">重置密码</el-button>
          <el-button @click="goToLogin" style="margin-left: 20px;">返回登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from "vue-router";
import { post } from '../api/api.js';
import { ElNotification } from 'element-plus';

const router = useRouter();
const formRef = ref();
const captchaDisabled = ref(false);
const captchaText = ref('获取验证码');
const countdown = ref(60);

const form = reactive({
  username: '',
  email: '',
  captcha: '',
  newPassword: '',
  confirmPassword: ''
});

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  captcha: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (value !== form.newPassword) {
          callback(new Error('两次输入的密码不一致'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ]
};

// 获取验证码
const getCaptcha = async () => {
  if (!form.username || !form.email) {
    ElNotification({
      title: 'Error',
      message: '请输入用户名和邮箱',
      type: 'error',
    });
    return;
  }

  try {
    // 修改为/forgot/getCaptcha
    const data = await post("/forgot/getCaptcha", {
      username: form.username,
      email: form.email
    });

    if (data.code == 200) {
      ElNotification({
        title: 'Success',
        message: data.message || '验证码已发送至您的邮箱',
        type: 'success',
      });
      
      // 启动倒计时
      startCountdown();
    } else {
      ElNotification({
        title: 'Error',
        message: data.message || '获取验证码失败',
        type: 'error',
      });
    }
  } catch (error) {
    ElNotification({
      title: 'Error',
      message: '获取验证码失败: ' + error.message,
      type: 'error',
    });
  }
};

// 倒计时功能
const startCountdown = () => {
  captchaDisabled.value = true;
  
  const timer = setInterval(() => {
    if (countdown.value > 0) {
      captchaText.value = `${countdown.value}秒后重新获取`;
      countdown.value--;
    } else {
      captchaText.value = '获取验证码';
      captchaDisabled.value = false;
      countdown.value = 60;
      clearInterval(timer);
    }
  }, 1000);
};

// 重置密码
const resetPassword = async () => {
  formRef.value.validate(async (valid) => {
    if (!valid) {
      ElNotification({
        title: 'Error',
        message: '请正确填写表单信息',
        type: 'error',
      });
      return;
    }

    try {
      const data = await post("/forgot/resetPassword", {
        username: form.username,
        email: form.email,
        captcha: form.captcha,
        newPassword: form.newPassword
      });

      if (data.code == 200) {
        ElNotification({
          title: 'Success',
          message: data.message || '密码重置成功',
          type: 'success',
        });
        
        // 重置成功后跳转到登录页面
        setTimeout(() => {
          router.push('/login');
        }, 1000);
      } else {
        ElNotification({
          title: 'Error',
          message: data.message || '密码重置失败',
          type: 'error',
        });
      }
    } catch (error) {
      ElNotification({
        title: 'Error',
        message: '密码重置失败: ' + error.message,
        type: 'error',
      });
    }
  });
};

// 返回登录页面
const goToLogin = () => {
  router.push('/login');
};
</script>

<style scoped>
/* 背景图片和整体美化 */
.form-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: url('@/assets/images/login-bg.png') no-repeat center center fixed;
  background-size: cover;
  font-family: 'Arial', sans-serif;
}

/* 表单卡片样式，背景半透明 */
.form-card {
  width: 600px;
  padding: 30px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.85);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(0, 0, 0, 0.1);
}

/* 表单样式 */
.form {
  width: 100%;
  color: #333;
}

/* 输入框和按钮样式 */
.el-input, .el-button {
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 每个表单项之间的间距 */
.el-form-item {
  margin-bottom: 20px;
}

/* 输入框样式 */
.el-input {
  width: 100%;
  font-size: 16px;
  padding: 12px;
  border: 1px solid #ddd;
  background-color: #f9f9f9;
  color: #555;
}

/* 按钮样式 */
.el-button {
  height: 45px;
  background-color: #4a90e2;
  color: white;
  border: none;
  font-size: 16px;
  transition: background-color 0.3s ease, transform 0.3s ease;
}

.el-button:hover {
  background-color: #357ab7;
  transform: translateY(-3px);
}

/* 按钮容器 */
.btn-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

/* 输入框的聚焦效果 */
.el-input.is-focus {
  border-color: #4a90e2;
  box-shadow: 0 0 5px rgba(74, 144, 226, 0.5);
}

/* 表单标签样式 */
.el-form-item__label {
  font-size: 16px;
  font-weight: bold;
  color: #444;
}

/* 美化表单容器的边框和阴影 */
.el-card {
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

/* 调整表单卡片间距 */
.el-form {
  margin-top: 20px;
}

.el-card {
  background: #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
</style>