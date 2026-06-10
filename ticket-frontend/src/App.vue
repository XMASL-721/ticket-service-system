<template>
  <div id="app">
    <Navbar v-if="showNavbar" />
    <div class="main-container" :class="{ 'with-navbar': showNavbar }">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import Navbar from './components/Navbar.vue'

const route = useRoute()

// 登录/注册页面不显示导航栏
const hideNavbarRoutes = ['/login', '/register']
const showNavbar = computed(() => {
  return !hideNavbarRoutes.includes(route.path)
})
</script>

<style scoped>
.main-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}
.with-navbar {
  padding-top: 64px;
}
</style>
