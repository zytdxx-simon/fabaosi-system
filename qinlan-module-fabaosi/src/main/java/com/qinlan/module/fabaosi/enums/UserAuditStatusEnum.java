package com.qinlan.module.fabaosi.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户审核状态枚举
 *
 * @author 法宝寺
 */
@Getter
@AllArgsConstructor
public enum UserAuditStatusEnum {

    /** 待审核 */
    PENDING("PENDING", "待审核"),
    /** 已通过 */
    APPROVED("APPROVED", "已通过"),
    /** 已拒绝 */
    REJECTED("REJECTED", "已拒绝");

    /**
     * 状态值
     */
    private final String status;
    /**
     * 状态文本
     */
    private final String text;

    /**
     * 根据状态值获取枚举
     */
    public static UserAuditStatusEnum getByStatus(String status) {
        if (status == null) {
            return null;
        }
        for (UserAuditStatusEnum value : values()) {
            if (value.getStatus().equals(status)) {
                return value;
            }
        }
        return null;
    }
}
