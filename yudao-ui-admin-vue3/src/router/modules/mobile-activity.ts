import type { RouteRecordRaw } from 'vue-router'

/**
 * 移动端活动路由配置
 * 这些路由不需要登录验证，可在微信公众号中直接访问
 */
const routes: RouteRecordRaw[] = [
  {
    path: '/mobile',
    component: () => import('@/layout/blank.vue'),
    children: [
      {
        path: 'activity/list',
        name: 'MobileActivityList',
        component: () => import('@/views/fabaosi/mobile-activity/index.vue'),
        meta: {
          title: '活动列表',
          requiresAuth: false, // 不需要登录
          keepAlive: false
        }
      },
      {
        path: 'activity/detail/:id',
        name: 'MobileActivityDetail',
        component: () => import('@/views/fabaosi/mobile-activity/detail.vue'),
        meta: {
          title: '活动详情',
          requiresAuth: false,
          keepAlive: false
        }
      },
      {
        path: 'activity/registration/:activityId',
        name: 'MobileActivityRegistration',
        component: () => import('@/views/fabaosi/mobile-activity/registration.vue'),
        meta: {
          title: '活动报名',
          requiresAuth: false,
          keepAlive: false
        }
      },
      {
        path: 'user/login',
        name: 'MobileLogin',
        component: () => import('@/views/fabaosi/mobile-activity/login.vue'),
        meta: {
          title: '用户登录',
          requiresAuth: false,
          keepAlive: false
        }
      },
      {
        path: 'user/register',
        name: 'MobileRegister',
        component: () => import('@/views/fabaosi/mobile-activity/register.vue'),
        meta: {
          title: '用户注册',
          requiresAuth: false,
          keepAlive: false
        }
      },
      {
        path: 'profile',
        name: 'MobileProfile',
        component: () => import('@/views/fabaosi/mobile-activity/profile.vue'),
        meta: {
          title: '我的',
          requiresAuth: false,
          keepAlive: false
        }
      },
      {
        path: 'profile/edit',
        name: 'MobileEditProfile',
        component: () => import('@/views/fabaosi/mobile-activity/edit-profile.vue'),
        meta: {
          title: '编辑资料',
          requiresAuth: false,  // 改为false，页面内部会检查移动端token
          keepAlive: false
        }
      },
      {
        path: 'buddhism',
        name: 'MobileBuddhism',
        component: () => import('@/views/fabaosi/mobile-activity/buddhism.vue'),
        meta: {
          title: '佛事',
          requiresAuth: false,  // 页面内部会检查移动端token
          keepAlive: false
        }
      },
      {
        path: 'buddhism/detail/:id',
        name: 'MobileBuddhismDetail',
        component: () => import('@/views/fabaosi/mobile-activity/buddhism-detail.vue'),
        meta: {
          title: '佛事详情',
          requiresAuth: false,
          keepAlive: false
        }
      },
      {
        path: 'buddhism/activity-detail/:id',
        name: 'MobileBuddhismActivityDetail',
        component: () => import('@/views/fabaosi/mobile-activity/buddhism-activity-detail.vue'),
        meta: {
          title: '佛事活动详情',
          requiresAuth: false,
          keepAlive: false
        }
      },
      {
        path: 'training',
        name: 'MobileTraining',
        component: () => import('@/views/fabaosi/mobile-activity/training.vue'),
        meta: {
          title: '培训',
          requiresAuth: false,  // 页面内部会检查移动端token
          keepAlive: false
        }
      },
      {
        path: 'training/detail/:id',
        name: 'MobileTrainingDetail',
        component: () => import('@/views/fabaosi/mobile-activity/training-detail.vue'),
        meta: {
          title: '培训详情',
          requiresAuth: false,
          keepAlive: false
        }
      },
      {
        path: 'course/list/:trainingId?',
        name: 'MobileCourseList',
        component: () => import('@/views/fabaosi/mobile-activity/course-list.vue'),
        meta: {
          title: '课程列表',
          requiresAuth: true,  // 需要验证移动端session
          keepAlive: false
        }
      },
      {
        path: 'course/detail/:id',
        name: 'MobileCourseDetail',
        component: () => import('@/views/fabaosi/mobile-activity/course-detail.vue'),
        meta: {
          title: '课程详情',
          requiresAuth: true,  // 需要验证移动端session
          keepAlive: false
        }
      },
      {
        path: 'recruit',
        name: 'MobileRecruit',
        component: () => import('@/views/fabaosi/mobile-activity/recruit.vue'),
        meta: {
          title: '招聘',
          requiresAuth: false,  // 页面内部会检查移动端token
          keepAlive: false
        }
      },
      {
        path: 'recruit/detail/:id',
        name: 'MobileRecruitDetail',
        component: () => import('@/views/fabaosi/mobile-activity/recruit-detail.vue'),
        meta: {
          title: '招聘详情',
          requiresAuth: false,
          keepAlive: false
        }
      },
      {
        path: 'recruit/volunteer-detail/:id',
        name: 'MobileVolunteerDetail',
        component: () => import('@/views/fabaosi/mobile-activity/volunteer-detail.vue'),
        meta: {
          title: '志工招募详情',
          requiresAuth: false,
          keepAlive: false
        }
      }
    ]
  }
]

export default routes
