package com.qinlan.module.fabaosi.enums;

/**
 * 表单提交状态枚举
 */
public interface SubmissionStatusEnum {
    
    /** 待审核 */
    Integer PENDING = 0;
    
    /** 已通过 */
    Integer APPROVED = 1;
    
    /** 已拒绝 */
    Integer REJECTED = 2;

    /** 已完成（处理完成） */
    Integer COMPLETED = 3;
    
    /**
     * 获取状态显示名称
     */
    static String getStatusName(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0:
                return "待审核";
            case 1:
                return "已通过";
            case 2:
                return "已拒绝";
            case 3:
                return "已完成";
            default:
                return "未知";
        }
    }
    
    /**
     * 判断是否为待审核状态
     */
    static boolean isPending(Integer status) {
        return PENDING.equals(status);
    }
    
    /**
     * 判断是否为已通过状态
     */
    static boolean isApproved(Integer status) {
        return APPROVED.equals(status);
    }
    
    /**
     * 判断是否为已拒绝状态
     */
    static boolean isRejected(Integer status) {
        return REJECTED.equals(status);
    }
}
