<template>
  <div class="mobile-layout">
    <router-view v-slot="{ Component, route: currentRoute }">
      <keep-alive :include="cachedViews">
        <component :is="Component" :key="currentRoute.fullPath" />
      </keep-alive>
    </router-view>
  </div>
</template>

<script setup lang="ts">
defineOptions({ name: 'MobileLayout' })

// 需要缓存的移动端组件名称（对应 defineOptions 中的 name）
const cachedViews = ['MobileCourseList']
</script>

<style scoped lang="scss">
.mobile-layout {
  width: 100%;
  min-height: 100vh;
  background: #f5f5f5;
}
</style>
