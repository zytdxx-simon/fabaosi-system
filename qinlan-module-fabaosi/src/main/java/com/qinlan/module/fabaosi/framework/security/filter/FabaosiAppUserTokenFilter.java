package com.qinlan.module.fabaosi.framework.security.filter;

import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO;
import com.qinlan.module.fabaosi.service.appuser.AppUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 移动端用户Token认证过滤器
 * 
 * 在 TokenAuthenticationFilter 之前执行，处理移动端用户的自动登录。
 * 
 * 流程：
 * 1. 从请求 Header 或 Cookie 中读取 fabao_token
 * 2. 校验Token有效性，获取用户信息
 * 3. 自动续期Token（延长365天）
 * 4. 将用户信息设置到Security上下文（模拟LoginUser）
 * 
 * @author 法宝寺
 */
@Slf4j
public class FabaosiAppUserTokenFilter extends OncePerRequestFilter {

    /** Token Cookie 名称 */
    private static final String TOKEN_COOKIE_NAME = "fabao_token";

    /** Token Header 名称（自定义） */
    private static final String TOKEN_HEADER_NAME = "X-Fabao-Token";

    /** Authorization Header 名称（标准Bearer Token） */
    private static final String AUTHORIZATION_HEADER = "Authorization";

    /** Bearer 前缀 */
    private static final String BEARER_PREFIX = "Bearer ";

    /** 仅处理移动端app-api路径 */
    private static final String APP_API_PREFIX = "/app-api/";

    private final AppUserService appUserService;

    public FabaosiAppUserTokenFilter(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String uri = request.getRequestURI();
        log.info("[AppUserToken] 过滤器执行, URI={}, Method={}", uri, request.getMethod());
        
        // 1. 从请求中提取Token
        String token = extractToken(request);
        if (token == null || token.isEmpty()) {
            log.warn("[AppUserToken] 未找到Token, URI={}, Cookies={}, Headers={}", 
                uri, 
                request.getCookies() != null ? request.getCookies().length : 0,
                request.getHeader("Authorization"));
            chain.doFilter(request, response);
            return;
        }

        log.info("[AppUserToken] 提取到Token, URI={}, token前8位={}", uri, token.substring(0, Math.min(8, token.length())));

        // 2. 校验Token
        AppUserDO user = appUserService.validateToken(token);
        if (user == null) {
            log.warn("[AppUserToken] Token验证失败, token前8位={}", token.substring(0, Math.min(8, token.length())));
            chain.doFilter(request, response);
            return;
        }

        // 3. 自动续期Token
        appUserService.renewToken(token);

        // 4. 构建LoginUser并设置到Security上下文
        LoginUser loginUser = new LoginUser();
        loginUser.setId(user.getId());
        loginUser.setUserType(UserTypeEnum.MEMBER.getValue());
        loginUser.setTenantId(WebFrameworkUtils.getTenantId(request));

        // 将token和用户信息存入LoginUser.info，供check-status接口返回给前端
        // 前端在localStorage被清时，通过check-status获取token重建localStorage
        Map<String, String> userInfo = new HashMap<>();
        userInfo.put("token", token);
        userInfo.put("name", user.getName());
        userInfo.put("mobile", user.getMobile());
        loginUser.setInfo(userInfo);

        SecurityFrameworkUtils.setLoginUser(loginUser, request);

        log.info("[AppUserToken] 自动登录成功, userId={}, mobile={}, URI={}", user.getId(), user.getMobile(), uri);

        chain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // 仅对 /app-api/ 下的移动端接口生效
        String uri = request.getRequestURI();
        if (uri == null) {
            return true;
        }
        return !uri.contains(APP_API_PREFIX);
    }

    /**
     * 从请求中提取Token（优先Header，其次Cookie）
     *
     * Header优先原因：Header由前端JS显式设置，不受微信Cookie清理策略影响
     */
    private String extractToken(HttpServletRequest request) {
        // 1. 从自定义Header获取（前端拦截器设置，最可靠）
        String token = request.getHeader(TOKEN_HEADER_NAME);
        if (token != null && !token.isEmpty()) {
            return token;
        }

        // 2. 从Cookie获取（后端Filter自动读取，微信关闭后可能被清）
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (TOKEN_COOKIE_NAME.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        // 3. 从标准Authorization Header获取（Bearer Token）
        String authorization = request.getHeader(AUTHORIZATION_HEADER);
        if (authorization != null && authorization.startsWith(BEARER_PREFIX)) {
            return authorization.substring(BEARER_PREFIX.length());
        }

        return null;
    }
}
