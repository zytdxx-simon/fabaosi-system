package com.qinlan.module.fabaosi.framework.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Web MVC 配置：注册全局 String → LocalDateTime 转换器
 * 兼容 "yyyy-MM-dd HH:mm:ss" 和 "yyyy-MM-dd" 两种格式
 * 解决 @RequestParam LocalDateTime 无法接收纯日期字符串的问题
 */
@Configuration
public class FabaosiWebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new StringToLocalDateTimeConverter());
    }

    /**
     * String → LocalDateTime 全局转换器
     */
    public static class StringToLocalDateTimeConverter implements Converter<String, LocalDateTime> {

        private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        @Override
        public LocalDateTime convert(String source) {
            if (source == null || source.trim().isEmpty()) {
                return null;
            }
            source = source.trim();
            try {
                return LocalDateTime.parse(source, DATE_TIME_FORMATTER);
            } catch (DateTimeParseException e) {
                try {
                    LocalDate date = LocalDate.parse(source, DATE_FORMATTER);
                    return date.atStartOfDay();
                } catch (DateTimeParseException e2) {
                    throw new IllegalArgumentException(
                            "无法解析日期时间: " + source + "，支持的格式: yyyy-MM-dd HH:mm:ss 或 yyyy-MM-dd");
                }
            }
        }
    }
}
