package com.qinlan.module.fabaosi.enums;

/**
 * 入住订单状态枚举
 * 数据库存储字符串值，禁止使用魔法数字
 */
public class CheckinOrderStatusEnum {

    /** 已预定（原PENDING，语义更明确） */
    public static final String RESERVED = "RESERVED";

    /** @deprecated 使用 RESERVED 代替 */
    public static final String PENDING = "RESERVED";

    /** 已入住 */
    public static final String CHECKED_IN = "CHECKED_IN";

    /** 已退房 */
    public static final String CHECKED_OUT = "CHECKED_OUT";

    /** 已退订 */
    public static final String CANCELLED = "CANCELLED";

    /** 已作废 */
    public static final String VOIDED = "VOIDED";

    /**
     * 获取状态显示名称
     */
    public static String getStatusName(String status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case RESERVED:
            case "PENDING": // 兼容历史数据
                return "已预定";
            case CHECKED_IN:
                return "已入住";
            case CHECKED_OUT:
                return "已退房";
            case CANCELLED:
                return "已退订";
            case VOIDED:
                return "已作废";
            default:
                return "未知";
        }
    }

    /**
     * 判断是否为待入住状态
     */
    public static boolean isPending(String status) {
        return RESERVED.equals(status) || "PENDING".equals(status);
    }

    /**
     * 判断是否为已入住状态
     */
    public static boolean isCheckedIn(String status) {
        return CHECKED_IN.equals(status);
    }

    /**
     * 判断是否为已退房状态
     */
    public static boolean isCheckedOut(String status) {
        return CHECKED_OUT.equals(status);
    }

    /**
     * 判断是否为已退订状态
     */
    public static boolean isCancelled(String status) {
        return CANCELLED.equals(status);
    }

    /**
     * 判断是否为已作废状态
     */
    public static boolean isVoided(String status) {
        return VOIDED.equals(status);
    }
}
