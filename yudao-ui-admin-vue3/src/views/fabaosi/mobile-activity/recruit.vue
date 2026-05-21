<template>
  <div class="mobile-recruit">
    <van-nav-bar title="招聘" />

    <main class="page-content">
      <section class="hero">
        <div class="hero-title">加入我们</div>
        <div class="hero-subtitle">发心护持 共建道场</div>
      </section>

      <section class="tabs-section">
        <van-tabs v-model:active="activeTab" class="recruit-tabs" :swipeable="false">
          <van-tab title="寺院招聘" name="recruit" />
          <van-tab title="志工招募" name="volunteer" />
        </van-tabs>
      </section>

      <section class="intro-block">
        <p v-if="activeTab === 'recruit'">
          法宝寺诚聘以下岗位，欢迎有志于护持佛教事业的同修加入。
        </p>
        <p v-else>
          长期志工是寺院运转的重要力量，欢迎发心的善信报名参与。
        </p>
      </section>

      <section v-if="activeTab === 'recruit'" class="list-section">
        <article v-for="item in recruitJobs" :key="item.id" class="job-card" @click="goToDetail(item)">
          <div class="job-head">
            <div>
              <h3 class="job-title">{{ item.title }}</h3>
              <div class="job-tags">
                <span v-for="tag in item.tags" :key="tag" class="job-tag">{{ tag }}</span>
              </div>
            </div>
            <span class="salary-tag">{{ item.salary }}</span>
          </div>

          <p class="job-desc">{{ item.desc }}</p>
        </article>
      </section>

      <section v-else class="list-section">
        <article v-for="item in volunteerJobs" :key="item.id" class="job-card" @click="goToVolunteerDetail(item)">
          <div class="job-head">
            <div>
              <h3 class="job-title">{{ item.title }}</h3>
            </div>
          </div>

          <div class="job-meta">
            <span v-if="item.department" class="job-department">{{ item.department }}</span>
            <span v-if="item.publishTime" class="job-date">{{ formatDate(item.publishTime) }}</span>
          </div>

          <p v-if="item.desc" class="job-desc">{{ item.desc }}</p>
        </article>

        <div v-if="volunteerJobs.length === 0" class="empty-state">
          <p>暂无志工招募信息</p>
        </div>
      </section>
    </main>

    <MobileTabbar active="/mobile/recruit" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { isMobileTokenValid } from '@/utils/mobile-auth'
import { MobileRecruitmentApi, MobileRecruitmentVO, MobileVolunteerRecruitVO } from '@/api/fabaosi/mobile-recruitment'
import MobileTabbar from './components/MobileTabbar.vue'

defineOptions({ name: 'MobileRecruit' })

const router = useRouter()
const activeTab = ref<'recruit' | 'volunteer'>('recruit')
const loading = ref(false)

// 从数据库加载的招聘数据
const dbRecruitJobs = ref<MobileRecruitmentVO[]>([])

// 招聘类型显示映射
const recruitTypeLabel: Record<string, string> = {
  FULL_TIME: '全职',
  PART_TIME: '兼职'
}

// 转换数据库数据为页面显示格式
const recruitJobs = computed(() => {
  return dbRecruitJobs.value.map(item => {
    const tags: string[] = []
    if (item.department) tags.push(item.department)
    if (item.recruitType) {
      tags.push(recruitTypeLabel[item.recruitType] || item.recruitType)
    }
    return {
      id: item.id,
      title: item.title,
      salary: item.salary || '面议',
      tags: tags.length > 0 ? tags : ['招聘'],
      desc: stripHtml(item.content || ''),
      rawContent: item.content || '',
      formId: item.formId
    }
  })
})

// 去除HTML标签获取纯文本
function stripHtml(html: string): string {
  if (!html) return ''
  return html.replace(/<[^>]+>/g, '').replace(/&nbsp;/g, ' ').trim()
}

// 格式化日期
function formatDate(dateStr: string): string {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

// 加载招聘数据
const loadRecruitData = async () => {
  loading.value = true
  try {
    dbRecruitJobs.value = await MobileRecruitmentApi.getPublicList()
  } catch (error) {
    console.error('加载招聘数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 数据库加载的志工招募数据
const dbVolunteerJobs = ref<MobileVolunteerRecruitVO[]>([])

// 志工招募列表(从数据库)
const volunteerJobs = computed(() => {
  return dbVolunteerJobs.value.map(item => ({
    id: item.id,
    title: item.title,
    department: item.department || '',
    publishTime: item.publishTime || '',
    content: item.content || '',
    formId: item.formId,
    desc: stripHtml(item.content || '').slice(0, 60) + (item.content && stripHtml(item.content).length > 60 ? '...' : '')
  }))
})

// 加载志工招募数据
const loadVolunteerData = async () => {
  try {
    dbVolunteerJobs.value = await MobileRecruitmentApi.getVolunteerPublicList()
  } catch (error) {
    console.error('加载志工招募数据失败:', error)
  }
}

// 切换tab时加载对应数据
watch(activeTab, (tab) => {
  if (tab === 'volunteer' && dbVolunteerJobs.value.length === 0) {
    loadVolunteerData()
  }
})

// 跳转到详情页(寺院招聘)
const goToDetail = (item: { id: number }) => {
  router.push(`/mobile/recruit/detail/${item.id}`)
}

// 点击志工招募跳转到志工详情页
const goToVolunteerDetail = (item: { id: number }) => {
  router.push(`/mobile/recruit/volunteer-detail/${item.id}`)
}

onMounted(() => {
  if (!isMobileTokenValid()) {
    router.push('/mobile/user/login?redirect=' + encodeURIComponent('/mobile/recruit'))
    return
  }
  loadRecruitData()
})
</script>

<style scoped lang="scss">
.mobile-recruit {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #fffdf8;
  color: #4d3324;
}

.page-content {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 72px;
}

.hero {
  padding: 38px 20px 34px;
  text-align: center;
  background: linear-gradient(180deg, #f0e1cd 0%, #f8efe5 100%);
}

.hero-title {
  font-size: 22px;
  font-weight: 600;
  color: #3f2718;
  letter-spacing: 0;
}

.hero-subtitle {
  margin-top: 8px;
  font-size: 14px;
  color: #8b6245;
}

.tabs-section {
  background: #fff;
  border-bottom: 1px solid #e8ddcf;
}

.recruit-tabs {
  :deep(.van-tabs__wrap) {
    height: 50px;
  }

  :deep(.van-tabs__nav) {
    background: #fff;
    padding: 0;
  }

  :deep(.van-tab) {
    font-size: 15px;
    color: #5e493c;
    transition: all 0.3s;
    position: relative;
    
    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 50%;
      transform: translateX(-50%);
      width: 0;
      height: 3px;
      background: #b15a0a;
      border-radius: 2px 2px 0 0;
      transition: width 0.3s;
    }
  }

  :deep(.van-tab--active) {
    color: #b15a0a;
    font-weight: 700;
    
    &::after {
      width: 80%;
    }
  }

  :deep(.van-tabs__line) {
    display: none;
  }
}

.intro-block {
  padding: 14px 16px 4px;
  font-size: 14px;
  line-height: 1.7;
  color: #6b584a;
}

.list-section {
  padding: 10px 14px 0;
}

.job-card {
  margin-bottom: 14px;
  padding: 16px 14px 14px;
  background: #fffdfa;
  border: 1px solid #e2d7ca;
  border-radius: 16px;
  box-shadow: 0 2px 10px rgba(86, 56, 32, 0.08);
}

.job-head {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  justify-content: space-between;
}

.job-title {
  margin: 0;
  font-size: 18px;
  line-height: 1.3;
  font-weight: 700;
  color: #2f1d14;
}

.job-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}

.job-tag {
  display: inline-flex;
  align-items: center;
  height: 22px;
  padding: 0 10px;
  border-radius: 999px;
  background: #f5eadf;
  color: #9a6b45;
  font-size: 12px;
}

.salary-tag {
  flex-shrink: 0;
  margin-top: 2px;
  color: #b55b08;
  font-size: 15px;
  font-weight: 700;
}

.job-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 13px;
  color: #8b735e;
}

.job-department {
  color: #9a6b45;
  font-weight: 600;
}

.job-date {
  flex-shrink: 0;
  color: #a08874;
  font-size: 12px;
}

.job-desc {
  margin: 14px 0 12px;
  font-size: 14px;
  line-height: 1.7;
  color: #6a5647;
}

.job-requirements {
  padding-top: 2px;
}

.requirements-title {
  margin-bottom: 6px;
  font-size: 13px;
  font-weight: 700;
  color: #3f2a1d;
}

.job-requirements ul {
  margin: 0;
  padding-left: 18px;
  color: #6e5847;
}

.job-requirements li {
  margin: 3px 0;
  font-size: 13px;
  line-height: 1.55;
}

.empty-state {
  padding: 40px 0;
  text-align: center;
  color: #a08874;
  font-size: 14px;
}

.grid-section {
  padding: 8px 14px 0;
}

.service-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.service-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  min-height: 114px;
  padding: 14px 12px 12px;
  border: 1px solid #e2d8cc;
  border-radius: 16px;
  background: #fffdfa;
  box-shadow: 0 2px 8px rgba(92, 62, 33, 0.06);
  color: #2c1b12;
  text-align: left;
}

.service-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  color: #2c241f;
}

.service-title {
  margin-top: 8px;
  font-size: 16px;
  font-weight: 700;
  color: #2f1d14;
}

.service-desc {
  margin-top: 6px;
  font-size: 12px;
  line-height: 1.5;
  color: #7c6658;
}

:deep(.van-nav-bar) {
  background: #fffdf8;
}

:deep(.van-nav-bar__title) {
  color: #3f2718;
  font-size: 18px;
  font-weight: 700;
}

:deep(.van-nav-bar__content) {
  height: 48px;
}

@media (min-width: 480px) {
  .page-content {
    padding-left: calc((100vw - 420px) / 2);
    padding-right: calc((100vw - 420px) / 2);
  }

  :deep(.van-nav-bar) {
    width: min(420px, 100vw);
    margin: 0 auto;
  }
}
</style>
