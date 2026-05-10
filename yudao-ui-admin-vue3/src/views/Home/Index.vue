<template>
  <div>
    <el-card shadow="never">
      <el-skeleton :loading="loading" animated>
        <div class="text-20px">
          {{ t('workplace.welcome') }} {{ username }} {{ t('workplace.happyDay') }}
        </div>
        <div class="mt-10px text-14px text-gray-500">
          {{ t('workplace.toady') }}，20℃ - 32℃！
        </div>
        <div class="mt-20px text-16px text-primary font-medium">
          请点击左侧菜单进行操作
        </div>
      </el-skeleton>
    </el-card>
  </div>
</template>
<script lang="ts" setup>
import { useUserStore } from '@/store/modules/user'

defineOptions({ name: 'Index' })

const { t } = useI18n()
const userStore = useUserStore()
const loading = ref(true)
const username = userStore.getUser.nickname

const getAllApi = async () => {
  loading.value = false
}

getAllApi()
</script>
