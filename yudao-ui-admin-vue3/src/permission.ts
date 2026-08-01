import router from './router'
import type { RouteRecordRaw } from 'vue-router'
import { isRelogin } from '@/config/axios/service'
import { getAccessToken } from '@/utils/auth'
import { useTitle } from '@/hooks/web/useTitle'
import { useNProgress } from '@/hooks/web/useNProgress'
import { usePageLoading } from '@/hooks/web/usePageLoading'
import { useDictStoreWithOut } from '@/store/modules/dict'
import { useUserStoreWithOut } from '@/store/modules/user'
import { usePermissionStoreWithOut } from '@/store/modules/permission'

const { start, done } = useNProgress()

const { loadStart, loadDone } = usePageLoading()

const parseURL = (
  url: string | null | undefined
): { basePath: string; paramsObject: { [key: string]: string } } => {
  // 如果输入为 null 或 undefined，返回空字符串和空对象
  if (url == null) {
    return { basePath: '', paramsObject: {} }
  }

  // 找到问号 (?) 的位置，它之前是基础路径，之后是查询参数
  const questionMarkIndex = url.indexOf('?')
  let basePath = url
  const paramsObject: { [key: string]: string } = {}

  // 如果找到了问号，说明有查询参数
  if (questionMarkIndex !== -1) {
    // 获取 basePath
    basePath = url.substring(0, questionMarkIndex)

    // 从 URL 中获取查询字符串部分
    const queryString = url.substring(questionMarkIndex + 1)

    // 使用 URLSearchParams 遍历参数
    const searchParams = new URLSearchParams(queryString)
    searchParams.forEach((value, key) => {
      // 封装进 paramsObject 对象
      paramsObject[key] = value
    })
  }

  // 返回 basePath 和 paramsObject
  return { basePath, paramsObject }
}

// 路由不重定向白名单
const whiteList = [
  '/login',
  '/social-login',
  '/auth-redirect',
  '/bind',
  '/register',
  '/oauthLogin/gitee'
]

// 移动端公开路由白名单（无需管理后台登录即可访问，页面内部自行处理移动端Token验证）
// 注意：此处使用前缀匹配，所有子路由（如 /mobile/recruit/detail/123）也会被匹配
const mobilePublicRoutes = [
  '/mobile/activity',                // 活动列表、详情、报名、公开活动
  '/mobile/user/login',              // 移动端登录
  '/mobile/user/register',           // 移动端注册
  '/mobile/profile',                 // 我的、编辑资料
  '/mobile/buddhism',                // 佛事、佛事详情、佛事活动详情
  '/mobile/training',                // 学修
  '/mobile/recruit',                 // 招聘、招聘详情、志工详情
  '/mobile/course'                   // 课程列表、课程详情（内部自行验证移动端session）
]

// 路由加载前
router.beforeEach(async (to, from, next) => {
  start()
  loadStart()
  if (getAccessToken()) {
    if (to.path === '/login') {
      next({ path: '/' })
    } else if (mobilePublicRoutes.some(path => to.path.startsWith(path))) {
      // 移动端公开路由：即使有管理后台Token，也不执行管理后台初始化逻辑
      next()
    } else {
      const dictStore = useDictStoreWithOut()
      const userStore = useUserStoreWithOut()
      const permissionStore = usePermissionStoreWithOut()
      // 异步加载字典
      // 另外，间接 issue：https://gitee.com/yudaocode/yudao-ui-admin-vue3/issues/ID9FLI
      if (!dictStore.getIsSetDict) {
        dictStore.setDictMap().catch(() => {
          // 字典加载失败（如Token过期），忽略错误，不阻塞路由
        })
      }
      if (!userStore.getIsSetUser) {
        isRelogin.show = true
        try {
          await userStore.setUserInfoAction()
        } catch (e) {
          // Token过期等认证失败：handleAuthorized已清除Token并触发页面跳转
          // 此处用next('/login')让路由正常导航，避免uncaught error
          isRelogin.show = false
          next('/login')
          return
        }
        isRelogin.show = false
        // 后端过滤菜单
        await permissionStore.generateRoutes()
        permissionStore.getAddRouters.forEach((route) => {
          router.addRoute(route as unknown as RouteRecordRaw) // 动态添加可访问路由表
        })
        const redirectPath = from.query.redirect || to.path
        // 修复跳转时不带参数的问题
        const redirect = decodeURIComponent(redirectPath as string)
        const { paramsObject: query } = parseURL(redirect)
        const nextData = to.path === redirect ? { ...to, replace: true } : { path: redirect, query }
        next(nextData)
      } else {
        next()
      }
    }
  } else {
    // 未登录情况下的处理
    if (whiteList.indexOf(to.path) !== -1) {
      // 在白名单中的路由，直接访问
      next()
    } else if (mobilePublicRoutes.some(path => to.path.startsWith(path))) {
      // 移动端公开路由（如活动列表、详情等），无需登录
      next()
    } else if (to.meta.requiresAuth === false) {
      // 明确标记为不需要登录的路由，直接访问
      next()
    } else {
      // 其他路由重定向到登录页
      next(`/login?redirect=${to.fullPath}`)
    }
  }
})

router.afterEach((to) => {
  useTitle(to?.meta?.title as string)
  done() // 结束Progress
  loadDone()
})
