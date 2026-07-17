<template>
  <van-tabbar :model-value="active" :placeholder="false" active-color="#a64d08" inactive-color="#6f5f52" @change="onChange">
    <van-tabbar-item icon="calendar-o" name="/mobile/activity/list">活动</van-tabbar-item>
    <van-tabbar-item icon="fire-o" name="/mobile/buddhism">佛事</van-tabbar-item>
    <van-tabbar-item icon="bookmark-o" name="/mobile/training">学修</van-tabbar-item>
    <van-tabbar-item icon="friends-o" name="/mobile/recruit">招募</van-tabbar-item>
    <van-tabbar-item icon="contact" name="/mobile/profile">我的</van-tabbar-item>
  </van-tabbar>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { isMobileTokenValid } from '@/utils/mobile-auth'

defineOptions({ name: 'MobileTabbar' })

defineProps<{
  active: string
}>()

const router = useRouter()

const onChange = (name: string) => {
  if (name === '/mobile/profile' && !isMobileTokenValid()) {
    router.push('/mobile/user/login?redirect=' + encodeURIComponent('/mobile/profile'))
    return
  }
  router.push(name)
}
</script>

<style scoped lang="scss">
:deep(.van-tabbar) {
  position: fixed !important;
  right: 0 !important;
  bottom: 0 !important;
  left: 0 !important;
  z-index: 100 !important;
  height: 59px;
  background: #fffdfa;
  border-top: 1px solid #eee5d8;
  box-shadow: none;
}

:deep(.van-tabbar-item) {
  font-size: 11px;
  color: #6f5f52;
}

:deep(.van-tabbar-item__icon) {
  margin-bottom: 3px;
  font-size: 20px;
}

:deep(.van-tabbar-item--active) {
  color: #a64d08;
  background: transparent;

  .van-tabbar-item__text {
    font-weight: 700;
  }
}

@media (width >= 480px) {
  :deep(.van-tabbar) {
    right: 50%;
    left: 50%;
    width: min(420px, 100vw);
    transform: translateX(-50%);
  }
}
</style>
