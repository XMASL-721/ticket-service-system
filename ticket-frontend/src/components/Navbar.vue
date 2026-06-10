<template>
  <nav class="navbar">
    <div class="navbar-inner">
      <!-- Logo -->
      <router-link to="/" class="logo">
        <span class="logo-icon">🎫</span>
        <span class="logo-text">票务平台</span>
      </router-link>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchText"
          placeholder="搜索演出、艺人、场馆"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button @click="handleSearch">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>

      <!-- 右侧操作区 -->
      <div class="navbar-actions">
        <template v-if="userStore.isLoggedIn">
          <router-link to="/orders" class="nav-link">
            <el-icon><List /></el-icon>
            <span>我的订单</span>
          </router-link>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userStore.user?.avatar">
                {{ userStore.username?.charAt(0)?.toUpperCase() }}
              </el-avatar>
              <span class="username">{{ userStore.username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <router-link to="/login" class="nav-link login-link">登录</router-link>
          <router-link to="/register" class="nav-link register-link">注册</router-link>
        </template>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, List } from '@element-plus/icons-vue'
import { logout as logoutApi } from '../api/auth'

const router = useRouter()
const userStore = useUserStore()
const searchText = ref('')

function handleSearch() {
  if (searchText.value.trim()) {
    ElMessage.info('搜索功能开发中...')
  }
}

async function handleCommand(command) {
  switch (command) {
    case 'profile':
      router.push('/user')
      break
    case 'orders':
      router.push('/orders')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await logoutApi()
      } catch (e) {
        // 用户取消或服务异常都继续执行本地退出
      }
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/')
      break
  }
}
</script>

<style scoped>
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 64px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  z-index: 1000;
}

.navbar-inner {
  max-width: 1200px;
  height: 100%;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  gap: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: 700;
  color: #409eff;
  white-space: nowrap;
}

.logo-icon {
  font-size: 28px;
}

.search-bar {
  flex: 1;
  max-width: 400px;
}

.navbar-actions {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-left: auto;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #666;
  font-size: 14px;
  cursor: pointer;
  transition: color 0.3s;
}

.nav-link:hover {
  color: #409eff;
}

.login-link {
  color: #409eff;
  font-weight: 500;
}

.register-link {
  color: #fff;
  background: #409eff;
  padding: 6px 16px;
  border-radius: 4px;
}

.register-link:hover {
  color: #fff;
  background: #66b1ff;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.username {
  font-size: 14px;
  color: #333;
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
