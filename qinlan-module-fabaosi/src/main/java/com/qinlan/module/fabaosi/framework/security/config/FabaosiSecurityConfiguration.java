package com.qinlan.module.fabaosi.framework.security.config;

import cn.iocoder.yudao.framework.security.core.filter.TokenAuthenticationFilter;
import com.qinlan.module.fabaosi.framework.security.filter.FabaosiAppUserTokenFilter;
import com.qinlan.module.fabaosi.service.appuser.AppUserService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.annotation.Resource;

/**
 * fabaosi 模块 Spring Security 过滤器链配置
 *
 * 将 FabaosiAppUserTokenFilter 放在 Spring Security 链内部，
 * 确保它在 SecurityContextPersistenceFilter 之后执行，
 * 避免 SecurityContext 被清空导致 token 认证失效。
 *
 * 该链仅处理 /app-api/fabaosi/** 路径，其他路径仍由框架默认链处理。
 *
 * @author 法宝寺
 */
@AutoConfiguration
@AutoConfigureOrder(-1) // 确保在默认 Security 配置之前加载
public class FabaosiSecurityConfiguration {

    @Resource
    private AppUserService appUserService;

    @Resource
    private AuthenticationEntryPoint authenticationEntryPoint;

    @Resource
    private AccessDeniedHandler accessDeniedHandler;

    @Resource
    private TokenAuthenticationFilter authenticationTokenFilter;

    /**
     * fabaosi 移动端 API 的安全过滤器链
     *
     * 优先级高于框架默认链，仅匹配 /app-api/fabaosi/** 路径。
     * 所有请求在 Spring Security 层面放行（permitAll），
     * 具体鉴权由各 Service 方法通过 SecurityFrameworkUtils.getLoginUserId() 判断。
     */
    @Bean
    @org.springframework.core.annotation.Order(Ordered.HIGHEST_PRECEDENCE)
    SecurityFilterChain fabaosiAppApiSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                // 仅匹配 fabaosi 移动端 API
                .securityMatcher("/app-api/fabaosi/**")
                // 跨域
                .cors(Customizer.withDefaults())
                // CSRF 禁用
                .csrf(AbstractHttpConfigurer::disable)
                // 无状态会话（不使用 Session）
                .sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 允许 iframe
                .headers(c -> c.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))
                // 认证/授权异常处理
                .exceptionHandling(c -> c
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                // 全部放行：具体鉴权由 Service 层处理
                .authorizeHttpRequests(c -> c.anyRequest().permitAll());

        // 1. 先添加移动端 Token 过滤器（解析 fabao_token，设置 LoginUser）
        http.addFilterBefore(new FabaosiAppUserTokenFilter(appUserService),
                UsernamePasswordAuthenticationFilter.class);
        // 2. 再添加标准 Token 过滤器（支持 admin 用户通过 OAuth2 token 访问）
        http.addFilterBefore(authenticationTokenFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
