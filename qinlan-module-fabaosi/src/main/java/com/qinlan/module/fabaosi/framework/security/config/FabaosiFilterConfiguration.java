package com.qinlan.module.fabaosi.framework.security.config;

import com.qinlan.module.fabaosi.framework.security.filter.FabaosiUserTypeIgnoreFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * fabaosi 模块 Servlet 过滤器配置
 * 
 * 注意：FabaosiAppUserTokenFilter 已移至 Spring Security 过滤器链内部
 * （见 {@link FabaosiSecurityConfiguration}），
 * 以避免 SecurityContextPersistenceFilter 清空认证信息。
 * 
 * 过滤器链顺序：
 * 1. FabaosiUserTypeIgnoreFilter (HIGHEST_PRECEDENCE) - 设置用户类型为ALL
 * 2. [Spring Security 链内部] FabaosiAppUserTokenFilter - 移动端Token自动登录
 * 3. [Spring Security 链内部] TokenAuthenticationFilter - 系统标准Token认证
 * 
 * @author 法宝寺
 */
@Configuration
public class FabaosiFilterConfiguration {

    @Bean
    public FilterRegistrationBean<FabaosiUserTypeIgnoreFilter> fabaosiUserTypeIgnoreFilter() {
        FilterRegistrationBean<FabaosiUserTypeIgnoreFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new FabaosiUserTypeIgnoreFilter());
        registrationBean.addUrlPatterns("/*");
        registrationBean.setName("fabaosiUserTypeIgnoreFilter");
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registrationBean;
    }
}
