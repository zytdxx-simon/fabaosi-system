package com.qinlan.module.fabaosi.enums;

/**
 * 床位占用记录状态枚举
 * 数据库存储整数，禁止使用魔法数字
 */
public class BedOccupancyStatusEnum {
    
    /** 在住 */
    public static final Integer ACTIVE = 0;
    
    /** 已退 */
    public static final Integer CHECKED_OUT = 1;
    
    /** 暂时离寺 */
    public static final Integer TEMPORARY_LEAVE = 2;
    
    /** 已预订 */
    public static final Integer RESERVED = 3;
    
    /**
     * 获取状态显示名称
     */
    static String getStatusName(Integer status) {
        if (status == null) {
            return "未知";
        }
        if (ACTIVE.equals(status)) {
            return "在住";
        } else if (CHECKED_OUT.equals(status)) {
            return "已退";
        } else if (TEMPORARY_LEAVE.equals(status)) {
            return "暂时离寺";
        } else if (RESERVED.equals(status)) {
            return "已预订";
        } else {
            return "未知";
        }
    }
    
    /**
     * 判断是否为在住状态
     */
    static boolean isActive(Integer status) {
        return ACTIVE.equals(status);
    }
    
    /**
     * 判断是否为已退状态
     */
    static boolean isCheckedOut(Integer status) {
        return CHECKED_OUT.equals(status);
    }
    
    /**
     * 判断是否为已预订状态
     */
    static boolean isReserved(Integer status) {
        return RESERVED.equals(status);
    }
}
