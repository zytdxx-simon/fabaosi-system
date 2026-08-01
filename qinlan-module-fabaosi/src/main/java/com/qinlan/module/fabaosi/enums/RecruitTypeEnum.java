package com.qinlan.module.fabaosi.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 招聘类型枚举
 *
 * @author fabaosi
 */
@Getter
@AllArgsConstructor
public enum RecruitTypeEnum {

    FULL_TIME("FULL_TIME", "全职"),
    PART_TIME("PART_TIME", "兼职");

    private final String code;
    private final String name;

    public static RecruitTypeEnum getByCode(String code) {
        for (RecruitTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
