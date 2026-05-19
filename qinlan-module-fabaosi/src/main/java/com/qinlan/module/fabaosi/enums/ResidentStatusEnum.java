package com.qinlan.module.fabaosi.enums;

/**
 * 住宿人员状态枚举
 */
public interface ResidentStatusEnum {
    
    /** 待审核 */
    String PENDING = "PENDING";
    
    /** 已通过 */
    String APPROVED = "APPROVED";
    
    /** 已拒绝 */
    String REJECTED = "REJECTED";
    
    /** 已入住 */
    String CHECKED_IN = "CHECKED_IN";
    
    /** 已离开 */
    String CHECKED_OUT = "CHECKED_OUT";
    
    /**
     * 获取状态显示名称
     */
    static String getStatusName(String status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case PENDING:
                return "待审核";
            case APPROVED:
                return "已通过";
            case REJECTED:
                return "已拒绝";
            case CHECKED_IN:
                return "已入住";
            case CHECKED_OUT:
                return "已离开";
            default:
                return "未知";
        }
    }
    
    /**
     * 判断是否为待审核状态
     */
    static boolean isPending(String status) {
        return PENDING.equals(status);
    }
    
    /**
     * 判断是否为已通过状态
     */
    static boolean isApproved(String status) {
        return APPROVED.equals(status);
    }
    
    /**
     * 判断是否为已拒绝状态
     */
    static boolean isRejected(String status) {
        return REJECTED.equals(status);
    }
    
    /**
     * 判断是否为已入住状态
     */
    static boolean isCheckedIn(String status) {
        return CHECKED_IN.equals(status);
    }
    
    /**
     * 判断是否为已离开状态
     */
    static boolean isCheckedOut(String status) {
        return CHECKED_OUT.equals(status);
    }
}
