package com.qinlan.module.fabaosi.enums;

/**
 * 床位状态枚举
 * 数据库存储字符串值，禁止使用魔法数字
 */
public interface BedStatusEnum {
    
    /** 空闲 */
    String VACANT = "VACANT";
    
    /** 已入住 */
    String OCCUPIED = "OCCUPIED";
    
    /** 停用 */
    String DISABLED = "DISABLED";
    
    /**
     * 获取状态显示名称
     */
    static String getStatusName(String status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case VACANT:
                return "空闲";
            case OCCUPIED:
                return "已入住";
            case DISABLED:
                return "停用";
            default:
                return "未知";
        }
    }
    
    /**
     * 判断是否为空闲状态
     */
    static boolean isVacant(String status) {
        return VACANT.equals(status);
    }
    
    /**
     * 判断是否为已入住状态
     */
    static boolean isOccupied(String status) {
        return OCCUPIED.equals(status);
    }
    
    /**
     * 判断是否为停用状态
     */
    static boolean isDisabled(String status) {
        return DISABLED.equals(status);
    }
}
