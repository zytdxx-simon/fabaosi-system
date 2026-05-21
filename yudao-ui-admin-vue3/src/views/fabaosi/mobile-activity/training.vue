<template>
  <div class="mobile-training">
    <van-nav-bar title="培训" left-arrow @click-left="goBack" />
    <div class="page-content">
      <van-empty description="培训功能开发中" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { isMobileTokenValid } from '@/utils/mobile-auth'

defineOptions({ name: 'MobileTraining' })

const router = useRouter()

const goBack = () => {
  router.back()
}

// 检查移动端token
if (!isMobileTokenValid()) {
  router.push('/mobile/user/login?redirect=' + encodeURIComponent('/mobile/training'))
}
</script>

<style scoped lang="scss">
.mobile-training {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #fffdfa;
}

.page-content {
  flex: 1;
  overflow-y: auto;
}
</style>
