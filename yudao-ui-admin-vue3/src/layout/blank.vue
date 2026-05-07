<template>
  <div class="mobile-layout">
    <router-view />
  </div>
</template>

<script setup lang="ts">
defineOptions({ name: 'MobileLayout' })
</script>

<style scoped lang="scss">
.mobile-layout {
  width: 100%;
  min-height: 100vh;
  background: #f5f5f5;
}
</style>
