package com.qinlan.module.fabaosi.enums;

/**
 * 学修班报名开放状态枚举
 * 数据库存储字符串值，禁止使用魔法数字
 */
public interface RegistrationOpenEnum {
    
    /** 开放报名 */
    String OPEN = "OPEN";
    
    /** 关闭报名 */
    String CLOSED = "CLOSED";
    
    /**
     * 获取状态显示名称
     */
    static String getStatusName(String status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case OPEN:
                return "开放报名";
            case CLOSED:
                return "关闭报名";
            default:
                return "未知";
        }
    }
    
    /**
     * 判断是否为开放报名状态
     */
    static boolean isOpen(String status) {
        return OPEN.equals(status);
    }
    
    /**
     * 判断是否为关闭报名状态
     */
    static boolean isClosed(String status) {
        return CLOSED.equals(status);
    }
}
