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
      }
    ]
  }
]

export default routes
