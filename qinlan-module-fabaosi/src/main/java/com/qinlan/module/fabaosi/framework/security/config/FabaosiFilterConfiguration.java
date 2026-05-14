package com.qinlan.module.fabaosi.framework.security.config;

import com.qinlan.module.fabaosi.framework.security.filter.FabaosiUserTypeIgnoreFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * fabaosi 模块过滤器配置
 * 
 * 注意：Servlet URL Pattern 不支持中间的 *（如 /app-api/fabaosi/mobile-*）
 * 只能是：完整路径、/path/* 或 *.ext
 * 因此使用 /* 拦截所有请求，在 Filter 内部判断是否需要处理
 * 
 * @author 法宝寺
 */
@Configuration
public class FabaosiFilterConfiguration {

    @Bean
    public FilterRegistrationBean<FabaosiUserTypeIgnoreFilter> fabaosiUserTypeIgnoreFilter() {
        FilterRegistrationBean<FabaosiUserTypeIgnoreFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new FabaosiUserTypeIgnoreFilter());
        // 拦截所有请求，在 Filter 内部判断是否需要处理特定路径
        registrationBean.addUrlPatterns("/*");
        registrationBean.setName("fabaosiUserTypeIgnoreFilter");
        // 设置为最高优先级，确保在 Spring Security 的 DelegatingFilterProxy 之前执行
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registrationBean;
    }
}
