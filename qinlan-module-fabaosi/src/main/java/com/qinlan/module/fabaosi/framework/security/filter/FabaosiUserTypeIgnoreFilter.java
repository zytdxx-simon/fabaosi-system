package com.qinlan.module.fabaosi.framework.security.filter;

import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * fabaosi 模块用户类型忽略过滤器
 *
 * 作用：将 fabaosi 移动端接口的用户类型设置为 ALL(0)，允许管理员和会员用户都可以访问
 *
 * 原理：
 * 1. 对于 /app-api/fabaosi/mobile-* 的请求，提前通过 request.setAttribute 设置 "login_user_type" 为 ALL(0)
 * 2. 后续 TokenAuthenticationFilter 通过 WebFrameworkUtils.getLoginUserType(request) 获取时，
 *    会优先从 attribute 中拿到 ALL(0)，而不是基于 URL 前缀判断为 MEMBER(1)
 * 3. TokenAuthenticationFilter 检测到 userType == ALL 时，跳过用户类型检查，允许任意类型用户访问
 *
 * 注意：
 * - 必须在 Spring Security 的 DelegatingFilterProxy 之前执行，故 Order 设置为 HIGHEST_PRECEDENCE
 * - shouldNotFilter 必须使用 getRequestURI()，因为 getServletPath() 在 Spring Boot 内嵌 Tomcat 中
 *   返回的是完整路径（含 /app-api 前缀），与 /fabaosi/mobile- 不匹配会导致过滤器被跳过
 *
 * @author 法宝寺
 */
public class FabaosiUserTypeIgnoreFilter extends OncePerRequestFilter {

    /**
     * 需要忽略用户类型的路径关键字（完整 URI 路径）
     */
    private static final String FABAOSI_MOBILE_PATH = "/fabaosi/mobile-";

    /**
     * login_user_type 的 attribute key，与 WebFrameworkUtils 中的常量保持一致
     */
    private static final String REQUEST_ATTRIBUTE_LOGIN_USER_TYPE = "login_user_type";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // 在进入 Spring Security 过滤器链之前，将用户类型设置为 ALL(0)
        // 这样 TokenAuthenticationFilter 调用 WebFrameworkUtils.getLoginUserType() 时，
        // 会优先从 attribute 获取到 ALL(0)，从而跳过用户类型校验
        request.setAttribute(REQUEST_ATTRIBUTE_LOGIN_USER_TYPE, UserTypeEnum.ALL.getValue());
        chain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // 关键修复：使用 getRequestURI() 获取完整路径（含 /app-api 或 /admin-api 前缀）
        // 而不是 getServletPath()，否则在 Spring Boot 内嵌 Tomcat 下匹配不上
        String uri = request.getRequestURI();
        if (uri == null) {
            return true;
        }
        // 仅对包含 /fabaosi/mobile- 的请求生效（同时支持 /app-api 和 /admin-api 前缀）
        return !uri.contains(FABAOSI_MOBILE_PATH);
    }
}
