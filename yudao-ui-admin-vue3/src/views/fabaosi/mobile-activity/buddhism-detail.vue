<template>
  <div class="buddhism-detail">
    <van-nav-bar :title="service.title || '佛事详情'" left-arrow @click-left="goBack" />

    <main class="detail-content" v-loading="loading">
      <section class="detail-hero">
        <span class="hero-icon">{{ getIcon(service) }}</span>
        <h1>{{ service.title }}</h1>
      </section>

      <section class="detail-card">
        <h2>佛事简介</h2>
        <p>{{ service.introduction || service.summary || '暂无介绍' }}</p>
      </section>

      <section v-if="benefitList.length" class="detail-card">
        <h2>功德利益</h2>
        <div class="benefit-grid">
          <span v-for="item in benefitList" :key="item">{{ item }}</span>
        </div>
      </section>

      <section v-if="processList.length" class="detail-card">
        <h2>参与流程</h2>
        <ol class="process-list">
          <li v-for="(item, index) in processList" :key="item">
            <span>{{ index + 1 }}</span>
            <p>{{ item }}</p>
          </li>
        </ol>
      </section>

      <section v-if="service.showFinance && service.financeInfo" class="detail-card finance-card">
        <h2>财务信息</h2>
        <div class="finance-contact">
          <div v-if="service.financeInfo.contactWechatQr" class="qr-box">
            <van-image :src="service.financeInfo.contactWechatQr" fit="cover" />
            <span>财务联系人微信</span>
          </div>
          <div class="contact-info">
            <p v-if="service.financeInfo.contactName">
              <b>联系人</b>
              <span>{{ service.financeInfo.contactName }}</span>
            </p>
            <p v-if="service.financeInfo.contactPhone">
              <b>联系电话</b>
              <a :href="`tel:${service.financeInfo.contactPhone}`">{{ service.financeInfo.contactPhone }}</a>
            </p>
          </div>
        </div>

        <div class="account-info">
          <p v-if="service.financeInfo.accountName">
            <b>户名</b>
            <span>{{ service.financeInfo.accountName }}</span>
          </p>
          <p v-if="service.financeInfo.bankCardNo">
            <b>卡号</b>
            <span>{{ service.financeInfo.bankCardNo }}</span>
          </p>
          <p v-if="service.financeInfo.bankName">
            <b>开户行</b>
            <span>{{ service.financeInfo.bankName }}</span>
          </p>
          <p v-if="service.financeInfo.bankAccountNo">
            <b>账号</b>
            <span>{{ service.financeInfo.bankAccountNo }}</span>
          </p>
        </div>

        <div v-if="service.financeInfo.corporateQr" class="corporate-qr">
          <van-image :src="service.financeInfo.corporateQr" fit="cover" />
          <span>对公收款码</span>
        </div>
      </section>
    </main>

    <MobileTabbar active="/mobile/buddhism" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { MobileBuddhismApi, MobileBuddhismVO } from '@/api/fabaosi/mobile-buddhism'
import MobileTabbar from './components/MobileTabbar.vue'

defineOptions({ name: 'MobileBuddhismDetail' })

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const service = ref<MobileBuddhismVO>({} as MobileBuddhismVO)

const iconMap: Record<string, string> = {
  pray: '🙏',
  deliver: '☸',
  meal: '🍚',
  temple: '🏛',
  statue: '🙏',
  print: '📿',
  release: '🕊',
  monk: '🧘',
  lamp: '🪔'
}

const splitLines = (value?: string) =>
  (value || '')
    .split(/\r?\n|,|，/)
    .map((item) => item.trim())
    .filter(Boolean)

const benefitList = computed(() => splitLines(service.value.benefits))
const processList = computed(() => splitLines(service.value.process))
const getIcon = (item: MobileBuddhismVO) => iconMap[item.icon || item.type] || '☸'

const loadDetail = async (id: number) => {
  if (!id) return
  loading.value = true
  try {
    service.value = await MobileBuddhismApi.getPublicDetail(id)
  } finally {
    loading.value = false
  }
}

const goBack = () => router.push('/mobile/buddhism')

onMounted(() => loadDetail(Number(route.params.id)))
watch(
  () => route.params.id,
  (id) => loadDetail(Number(id))
)
</script>

<style scoped lang="scss">
.buddhism-detail {
  min-height: 100vh;
  background: #f8f2e8;
  color: #2f2118;
}

.detail-content {
  height: calc(100vh - 46px);
  padding-bottom: 72px;
  overflow-y: auto;
}

.detail-hero {
  min-height: 146px;
  padding: 34px 18px 28px;
  text-align: center;
  background:
    radial-gradient(circle at 50% 10%, rgba(255, 255, 255, 0.74), transparent 34%),
    linear-gradient(135deg, #e9d5be 0%, #f6eadb 100%);

  .hero-icon {
    display: block;
    height: 44px;
    font-size: 40px;
    line-height: 1;
  }

  h1 {
    margin: 8px 0 0;
    font-size: 20px;
    font-weight: 700;
  }
}

.detail-card {
  margin: -20px 16px 36px;
  padding: 18px;
  background: #fffdfa;
  border: 1px solid #eadfce;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(80, 50, 25, 0.08);

  h2 {
    margin: 0 0 14px;
    font-size: 16px;
    font-weight: 700;
  }

  p {
    margin: 0;
    color: #6d5b4d;
    font-size: 14px;
    line-height: 1.9;
  }
}

.benefit-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;

  span {
    position: relative;
    min-height: 40px;
    padding: 11px 12px 11px 26px;
    border-radius: 10px;
    background: #f7f3ed;
    font-size: 14px;

    &::before {
      position: absolute;
      left: 12px;
      top: 18px;
      width: 5px;
      height: 5px;
      border-radius: 50%;
      background: #a75d16;
      content: '';
    }
  }
}

.process-list {
  margin: 0;
  padding: 0;
  list-style: none;

  li {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
  }

  span {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 22px;
    height: 22px;
    border-radius: 50%;
    background: #f5e7d8;
    color: #a75d16;
    font-size: 12px;
    font-weight: 700;
  }

  p {
    flex: 1;
    color: #6d5b4d;
    line-height: 1.5;
  }
}

.finance-card {
  margin-bottom: 18px;
}

.finance-contact {
  display: flex;
  gap: 14px;
  align-items: center;
}

.qr-box,
.corporate-qr {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #8a7869;
  font-size: 12px;

  :deep(.van-image) {
    width: 108px;
    height: 108px;
    overflow: hidden;
    border: 1px solid #eadfce;
    border-radius: 8px;
  }
}

.contact-info,
.account-info {
  min-width: 0;
  flex: 1;

  p {
    display: flex;
    justify-content: space-between;
    gap: 12px;
    padding: 9px 0;
    border-bottom: 1px solid #f0e5d8;
    line-height: 1.5;
  }

  b {
    flex: 0 0 68px;
    color: #8a7869;
    font-weight: 500;
  }

  span,
  a {
    min-width: 0;
    flex: 1;
    color: #2f2118;
    text-align: right;
    word-break: break-all;
  }
}

.account-info {
  margin-top: 12px;
}

.corporate-qr {
  margin-top: 16px;
}
</style>
