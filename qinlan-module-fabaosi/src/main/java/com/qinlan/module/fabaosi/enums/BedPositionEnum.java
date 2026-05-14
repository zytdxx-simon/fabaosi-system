package com.qinlan.module.fabaosi.enums;

/**
 * 铺位位置枚举
 * 数据库存储字符串值，禁止使用魔法数字
 */
public interface BedPositionEnum {
    
    /** 下铺 */
    String LOWER = "LOWER";
    
    /** 中铺 */
    String MIDDLE = "MIDDLE";
    
    /** 上铺 */
    String UPPER = "UPPER";
    
    /** 默认 */
    String DEFAULT = "DEFAULT";
    
    /**
     * 获取位置显示名称
     */
    static String getPositionName(String position) {
        if (position == null) {
            return "床位";
        }
        switch (position) {
            case LOWER:
                return "下铺";
            case MIDDLE:
                return "中铺";
            case UPPER:
                return "上铺";
            case DEFAULT:
                return "床位";
            default:
                return "床位";
        }
    }
    
    /**
     * 判断是否为下铺
     */
    static boolean isLower(String position) {
        return LOWER.equals(position);
    }
    
    /**
     * 判断是否为中铺
     */
    static boolean isMiddle(String position) {
        return MIDDLE.equals(position);
    }
    
    /**
     * 判断是否为上铺
     */
    static boolean isUpper(String position) {
        return UPPER.equals(position);
    }
}
