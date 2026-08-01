<template>
  <div
    :class="prefixCls"
    class="relative h-[100%] w-full overflow-hidden"
  >
    <!-- 背景图（清晰显示） -->
    <div class="login-bg"></div>
    <!-- 非常淡的遮罩，让卡片区更突出 -->
    <div class="login-mask"></div>

    <!-- 主内容区域 -->
    <div class="relative z-10 flex h-full w-full items-center justify-end px-6 md:px-20 lt-md:justify-center">
      <!-- 右上角的主题、语言选择 -->
      <div class="absolute top-4 right-4 z-20 flex items-center space-x-3">
        <ThemeSwitch />
        <LocaleDropdown />
      </div>

      <!-- 登录卡片 -->
      <Transition appear enter-active-class="animate__animated animate__bounceInRight">
        <div class="login-card">
          <!-- 系统标题 -->
          <div v-if="isTabVisible" class="login-card__title">
            {{ systemTitle }}
          </div>

          <!-- Tab 切换：账密登录 / 验证码登录 -->
          <div
            v-if="isTabVisible"
            class="login-tabs"
          >
            <div
              class="login-tabs__item"
              :class="{ 'is-active': activeTab === 'account' }"
              @click="switchTab('account')"
            >
              账密登录
            </div>
            <!-- Deleted:<div -->
            <!-- Deleted:  class="login-tabs__item" -->
            <!-- Deleted:  :class="{ 'is-active': activeTab === 'mobile' }" -->
            <!-- Deleted:  @click="switchTab('mobile')" -->
            <!-- Deleted:> -->
            <!-- Deleted:  验证码登录 -->
            <!-- Deleted:</div> -->
          </div>

          <!-- 登录表单区域 -->
          <div class="login-card__body">
            <!-- 账号登录 -->
            <LoginForm class="login-form-wrapper login-form-account" />
            <!-- 手机登录（验证码登录） -->
            <MobileForm class="login-form-wrapper login-form-mobile" />
            <!-- 二维码登录 -->
            <QrCodeForm class="login-form-wrapper" />
            <!-- 注册 -->
            <RegisterForm class="login-form-wrapper" />
            <!-- 三方登录 -->
            <SSOLoginVue class="login-form-wrapper" />
            <!-- 忘记密码 -->
            <ForgetPasswordForm class="login-form-wrapper" />
          </div>
        </div>
      </Transition>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { useDesign } from '@/hooks/web/useDesign'
import { ThemeSwitch } from '@/layout/components/ThemeSwitch'
import { LocaleDropdown } from '@/layout/components/LocaleDropdown'

import { LoginForm, MobileForm, QrCodeForm, RegisterForm, SSOLoginVue, ForgetPasswordForm } from './components'
import { LoginStateEnum, useLoginState } from './components/useLogin'

defineOptions({ name: 'Login' })

const { t } = useI18n()
const { getPrefixCls } = useDesign()
const prefixCls = getPrefixCls('login')

const { setLoginState, getLoginState } = useLoginState()

// 系统标题
const systemTitle = import.meta.env.VITE_APP_TITLE

// 当前激活的 Tab：account 账密登录 / mobile 验证码登录
const activeTab = computed(() => {
  return unref(getLoginState) === LoginStateEnum.MOBILE ? 'mobile' : 'account'
})

// 只在登录/手机登录状态显示 Tab 和 标题（忘记密码、注册等页面不显示）
const isTabVisible = computed(() => {
  const state = unref(getLoginState)
  return state === LoginStateEnum.LOGIN || state === LoginStateEnum.MOBILE
})

const switchTab = (tab: 'account' | 'mobile') => {
  if (tab === 'account') {
    setLoginState(LoginStateEnum.LOGIN)
  } else {
    setLoginState(LoginStateEnum.MOBILE)
  }
}
</script>

<style lang="scss" scoped>
$prefix-cls: #{$namespace}-login;

.#{$prefix-cls} {
  position: relative;
}

// 背景图：清晰显示，不做虚化，仅轻微降暗以衬托卡片
.login-bg {
  position: absolute;
  top: 0;
  left: 0;
  z-index: 0;
  width: 100%;
  height: 100%;
  background-image: url('/imgs/fabaozengli.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  filter: brightness(0.92);
}

// 极淡的遮罩（几乎透明，用于轻微提升对比）
.login-mask {
  position: absolute;
  top: 0;
  left: 0;
  z-index: 1;
  width: 100%;
  height: 100%;
  background: linear-gradient(
    90deg,
    rgba(0, 0, 0, 0) 0%,
    rgba(0, 0, 0, 0.15) 100%
  );
}

// 白色登录卡片（高对比）
.login-card {
  position: relative;
  z-index: 2;
  width: 380px;
  max-width: 95%;
  padding: 30px 32px;
  background-color: rgba(255, 255, 255, 0.96);
  border: 1px solid rgba(255, 255, 255, 0.8);
  border-radius: 12px;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.35);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);

  &__title {
    margin-bottom: 16px;
    color: #1f2937;
    font-size: 20px;
    font-weight: 600;
    text-align: center;
    letter-spacing: 1px;
  }

  &__body {
    // 账密登录 / 验证码登录 隐藏内部原标题（已由顶部 Tab 代替）
    // 使用 >  直接子选择器，避免误伤验证码输入框内的嵌套 el-row
    :deep(.login-form-account > .el-row > .el-col:nth-child(1)),
    :deep(.login-form-mobile > .el-row > .el-col:nth-child(1)) {
      display: none;
    }

    // 隐藏 账密登录 底部的"手机登录"按钮（最后一个 col）
    :deep(.login-form-account > .el-row > .el-col:last-child) {
      display: none;
    }

    // 隐藏 验证码登录 底部的"返回"按钮（最后一个 col）
    :deep(.login-form-mobile > .el-row > .el-col:last-child) {
      display: none;
    }
  }
}

// 支付宝风格 Tab
.login-tabs {
  display: flex;
  margin-bottom: 20px;
  border-bottom: 1px solid #e5e7eb;

  &__item {
    position: relative;
    padding: 10px 4px;
    margin-right: 28px;
    color: #6b7280;
    font-size: 15px;
    cursor: pointer;
    transition: color 0.2s;

    &:hover {
      color: #111827;
    }

    &.is-active {
      color: #2563eb;
      font-weight: 500;

      &::after {
        content: '';
        position: absolute;
        bottom: -1px;
        left: 0;
        right: 0;
        height: 2px;
        background: #2563eb;
        border-radius: 2px;
      }
    }
  }
}

.login-form-wrapper {
  width: 100%;
}

// 小屏幕适配
@media (max-width: 768px) {
  .login-card {
    width: 92%;
    padding: 24px 22px;
  }
}
</style>

<style lang="scss">
.dark .login-form {
  .el-divider__text {
    background-color: transparent;
  }

  .el-card {
    background-color: transparent;
  }
}
</style>
