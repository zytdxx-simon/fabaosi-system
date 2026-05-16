package com.qinlan.module.fabaosi.enums.activity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 活动状态枚举
 *
 * @author 法宝寺
 */
@Getter
@AllArgsConstructor
public enum ActivityStatusEnum {

    /**
     * 报名中
     */
    REGISTRATION_OPEN("REGISTRATION_OPEN", "报名中"),

    /**
     * 即将开始
     */
    UPCOMING("UPCOMING", "即将开始"),

    /**
     * 结束报名
     */
    REGISTRATION_CLOSED("REGISTRATION_CLOSED", "结束报名");

    /**
     * 状态码
     */
    private final String code;

    /**
     * 状态描述
     */
    private final String desc;

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 枚举值
     */
    public static ActivityStatusEnum fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (ActivityStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
