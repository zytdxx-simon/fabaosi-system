package com.qinlan.module.fabaosi.framework.security.config;

import cn.iocoder.yudao.framework.security.config.AuthorizeRequestsCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;

/**
 * fabaosi 模块的安全配置
 * 
 * 移动端权限设计：
 * 1. 公开接口（无需登录）：
 *    - /fabaosi/mobile-activity/public/** - 活动公开接口
 *    - /fabaosi/mobile-form-submission/mobile-form/detail - 表单详情（用于报名表单展示）
 *    - /fabaosi/wx-auth/** - 微信授权接口
 *    - /system/dict-data/type - 数据字典（系统模块）
 * 
 * 2. 需认证接口（需要已登录用户，但不需要特定权限）：
 *    - /fabaosi/mobile-form-submission/submit - 提交报名
 *    - /fabaosi/mobile-form-submission/check-duplicate - 检查重复报名
 *    
 * 注意：由于框架默认会对需要认证的接口检查权限，
 * 而移动端报名功能只需要"已登录"即可，不需要特定权限，
 * 因此将这些接口也设置为 permitAll，在 Service 层检查登录状态。
 * 
 * 重要：不限制用户类型，管理员和会员用户都可以访问
 */
@Configuration(proxyBeanMethods = false)
public class FabaosiSecurityConfiguration {

    @Bean("fabaosiAuthorizeRequestsCustomizer")
    public AuthorizeRequestsCustomizer authorizeRequestsCustomizer() {
        return new AuthorizeRequestsCustomizer() {

            @Override
            public void customize(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
                // ========== 移动端公开接口（无需登录）==========
                
                // 1. 活动公开接口 - 获取活动列表、详情等
                registry.requestMatchers(HttpMethod.GET,
                        buildAppApi("/fabaosi/mobile-activity/public/**")).permitAll();
                
                // 2. 表单详情（公开，用于展示报名表单结构）
                registry.requestMatchers(HttpMethod.GET,
                        buildAppApi("/fabaosi/mobile-form-submission/mobile-form/detail")).permitAll();
                
                // 3. 微信授权接口（公开，用于处理未登录用户的授权）
                registry.requestMatchers(
                        buildAppApi("/fabaosi/wx-auth/**")).permitAll();
                
                // 4. 移动端表单提交接口（需要已登录用户，但不需要特定权限）
                // 注意：这里设置为 permitAll，登录状态在 Service 层检查
                // 不限制用户类型，管理员和会员用户都可以访问
                registry.requestMatchers(
                        buildAppApi("/fabaosi/mobile-form-submission/submit")).permitAll();
                registry.requestMatchers(
                        buildAppApi("/fabaosi/mobile-form-submission/check-duplicate")).permitAll();
                
                // ========== 需认证接口（默认拦截）==========
                // 其他接口默认需要认证
            }

        };
    }

}
