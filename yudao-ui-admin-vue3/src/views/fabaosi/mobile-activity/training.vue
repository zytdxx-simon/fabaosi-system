<template>
  <div class="mobile-training">
    <main class="page-content">
      <section class="hero">
        <h1>修学次第</h1>
        <p>从结缘到信仰，从学习到实修，从自利到利他</p>
      </section>

      <section class="path-card">
        <h2>修学路线</h2>
        <div class="path-steps">
          <template v-for="(step, index) in studyPath" :key="step.name">
            <div class="path-step">
              <span class="step-dot">{{ step.index }}</span>
              <span class="step-name">{{ step.name }}</span>
            </div>
            <van-icon v-if="index < studyPath.length - 1" class="step-arrow" name="arrow" />
          </template>
        </div>
      </section>

      <section class="course-list" v-loading="loading">
        <article
          v-for="course in courses"
          :key="course.id"
          class="course-card"
          :class="course.theme"
          @click="onViewDetail(course)"
        >
          <div class="course-main">
            <div class="course-copy">
              <h3>{{ course.title }}</h3>
              <p class="course-subtitle">{{ course.subtitle }}</p>
            </div>
            <div class="course-icon">
              <van-icon name="bookmark-o" />
            </div>
          </div>

          <p class="course-desc">{{ course.description }}</p>

          <div class="course-meta">
            <span v-if="course.duration">
              <van-icon name="clock-o" />
              {{ course.duration }}
            </span>
            <span v-if="course.schedule">
              <van-icon name="calendar-o" />
              {{ course.schedule }}
            </span>
            <span>
              <van-icon name="friends-o" />
              {{ course.currentParticipants || 0 }}人
            </span>
          </div>

          <div class="course-footer">
            <span class="level-tag">{{ course.level }}</span>
            <span v-if="submittedMap[course.id]" class="enrolled-tag">已报名</span>
            <button class="detail-button" type="button" @click.stop="onViewDetail(course)">
              查看详情
              <van-icon name="arrow" />
            </button>
          </div>
        </article>

        <div v-if="!loading && courses.length === 0" class="empty-tip">暂无学修课程</div>
      </section>

      <section class="notice-card">
        <strong>报名须知：</strong>
        <span>学修班实行阶梯制学习，建议从净缘班开始。特殊情况可联系客堂咨询。</span>
      </section>
    </main>

    <MobileTabbar active="/mobile/training" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import MobileTabbar from './components/MobileTabbar.vue'
import { MobileRecruitmentApi, type MobileTrainingVO } from '@/api/fabaosi/mobile-recruitment'

defineOptions({ name: 'MobileTraining' })

const router = useRouter()

const loading = ref(false)
const courses = ref<MobileTrainingVO[]>([])
const submittedMap = reactive<Record<number, boolean>>({})

const studyPath = [
  { index: 1, name: '净缘' },
  { index: 2, name: '净信' },
  { index: 3, name: '净行' },
  { index: 4, name: '净果' }
]

// 加载课程列表
const loadCourses = async () => {
  loading.value = true
  // 清空报名状态，避免缓存导致的状态错误
  Object.keys(submittedMap).forEach(key => delete submittedMap[Number(key)])
  try {
    courses.value = await MobileRecruitmentApi.getTrainingPublicList()
  } catch (error) {
    console.error('加载学修课程失败:', error)
  } finally {
    loading.value = false
  }
}

// 检查已报名状态
const checkSubmittedStatus = async () => {
  for (const course of courses.value) {
    if (course.formId) {
      try {
        const submitted = await MobileRecruitmentApi.checkSubmitted(course.formId, 'training', course.id)
        submittedMap[course.id] = submitted
      } catch {
        // 忽略检查失败
      }
    }
  }
}

// 查看详情
const onViewDetail = (course: MobileTrainingVO) => {
  router.push({
    name: 'MobileTrainingDetail',
    params: { id: course.id }
  })
}

onMounted(async () => {
  await loadCourses()
  checkSubmittedStatus()
})
</script>

<style scoped lang="scss">
.mobile-training {
  display: flex;
  height: 100vh;
  overflow: hidden;
  color: #1e130d;
  background: #fbf5e8;
  flex-direction: column;
}

.page-content {
  flex: 1;
  min-height: 0;
  padding-bottom: 74px;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
}

.hero {
  height: 147px;
  padding-top: 50px;
  text-align: center;
  background:
    linear-gradient(180deg, rgb(239 220 199 / 82%) 0%, rgb(249 238 222 / 92%) 100%),
    radial-gradient(circle at 15% 12%, rgb(255 255 255 / 70%), transparent 34%),
    #ead2b7;

  h1 { margin: 0; font-size: 18px; font-weight: 700; line-height: 25px; color: #2b1409; }
  p  { margin: 8px 18px 0; font-size: 13px; line-height: 20px; color: #80634e; }
}

.path-card {
  position: relative; z-index: 1;
  padding: 16px 15px 13px; margin: -22px 16px 15px;
  background: #fffefb; border: 1px solid #eee3d4; border-radius: 12px;
  box-shadow: 0 2px 6px rgb(73 47 27 / 16%);

  h2 {
    position: relative; padding-left: 11px; margin: 0 0 17px;
    font-size: 15px; font-weight: 700; line-height: 20px; color: #1f130d;
    &::before { position: absolute; top: 2px; left: 0; width: 3px; height: 15px; background: #a74f05; border-radius: 2px; content: ''; }
  }
}

.path-steps { display: grid; grid-template-columns: 1fr 18px 1fr 18px 1fr 18px 1fr; align-items: start; }
.path-step  { display: flex; align-items: center; min-width: 0; flex-direction: column; }

.step-dot {
  display: inline-flex; width: 37px; height: 37px;
  font-size: 14px; font-weight: 700; line-height: 1;
  color: #6f5f52; background: #f2ede5; border-radius: 50%;
  align-items: center; justify-content: center;
}

.step-name  { margin-top: 9px; font-size: 12px; line-height: 16px; color: #6c5b4d; }
.step-arrow { margin-top: 17px; font-size: 13px; color: #a9998a; }

.course-list { padding: 0 16px; }

.course-card {
  padding: 20px 17px 15px; margin-bottom: 14px; border-radius: 12px; box-shadow: none;

  &.green  { background: #edfdf4; border: 1px solid #a9f2cb; .course-icon { color: #00a86a; background: #c3f8dc; } .level-tag { color: #766855; background: #f3fff8; } }
  &.yellow { background: #fffced; border: 1px solid #ffe08f; .course-icon { color: #ff8200; background: #fff0bb; } .level-tag { color: #766855; background: #fff9dc; } }
  &.blue   { background: #edf8ff; border: 1px solid #bae4ff; .course-icon { color: #0084ff; background: #d5f0ff; } .level-tag { color: #766855; background: #f6fbff; } }
  &.pink   { background: #fff3f6; border: 1px solid #ffcbd7; .course-icon { color: #ff1f57; background: #ffe1e8; } .level-tag { color: #766855; background: #fff9fb; } }
}

.course-main { display: flex; align-items: flex-start; justify-content: space-between; gap: 14px; }
.course-copy { min-width: 0; h3 { margin: 1px 0 4px; font-size: 17px; font-weight: 700; line-height: 24px; color: #14100c; } }
.course-subtitle { margin: 0; font-size: 14px; line-height: 20px; color: #725f4d; }
.course-icon {
  display: inline-flex; width: 44px; height: 44px; margin-top: 0;
  font-size: 21px; border-radius: 15px; align-items: center; justify-content: center; flex: 0 0 auto;
}

.course-desc  { margin: 14px 0 12px; font-size: 13px; line-height: 22px; color: #5f554c; }

.course-meta {
  display: flex; padding-bottom: 14px; font-size: 11px; line-height: 16px;
  color: #6c6157; white-space: nowrap; border-bottom: 1px solid rgb(117 91 59 / 12%);
  align-items: center; gap: 8px;
  span { display: inline-flex; align-items: center; gap: 3px; min-width: 0; }
  .van-icon { flex: 0 0 auto; font-size: 14px; color: #685b50; }
}

.course-footer { display: flex; align-items: center; justify-content: space-between; padding-top: 14px; gap: 8px; }

.level-tag {
  display: inline-flex; height: 22px; min-width: 47px; padding: 0 9px;
  font-size: 12px; line-height: 1; border-radius: 999px; align-items: center; justify-content: center;
}

.enrolled-tag {
  display: inline-flex; height: 22px; padding: 0 9px;
  font-size: 12px; line-height: 1; color: #fff; background: #07c160;
  border-radius: 999px; align-items: center; justify-content: center;
}

.detail-button {
  display: inline-flex; height: 24px; padding: 0 1px 0 8px;
  font-size: 13px; font-weight: 700; line-height: 1;
  color: #9f4a04; background: transparent; border: 0; align-items: center; gap: 3px;
  .van-icon { font-size: 14px; }
}

.empty-tip { text-align: center; padding: 40px 0; color: #9ca3af; font-size: 14px; }

.notice-card {
  padding: 14px 15px; margin: 8px 16px 16px;
  font-size: 12px; line-height: 21px; color: #6b5c4d;
  background: #f8f0e3; border: 1px solid #eadcc9; border-radius: 12px;
  strong { font-weight: 700; color: #2d2118; }
}

// ===== 详情弹层 =====
.detail-popup { max-height: 80vh; display: flex; flex-direction: column; }

.detail-subtitle { font-size: 15px; color: #725f4d; margin: 0 0 12px; line-height: 22px; }

.detail-desc {
  font-size: 14px; color: #5f554c; line-height: 24px;
  margin: 0 0 20px; padding-bottom: 16px; border-bottom: 1px solid #eee3d4;
  white-space: pre-wrap;
}

.detail-info-grid {
  display: flex; flex-wrap: wrap; gap: 12px;
}

.detail-info-item {
  display: inline-flex; align-items: center; gap: 6px;
  font-size: 13px; color: #6c6157;
  .van-icon { font-size: 16px; color: #a54d04; }
}

@media (width >= 480px) {
  .mobile-training { width: min(420px, 100vw); margin: 0 auto; }
}
</style>
