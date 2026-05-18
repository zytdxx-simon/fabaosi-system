package com.qinlan.module.fabaosi.enums;

/**
 * 性别限制枚举
 * 
 * @author 法宝寺
 */
public interface GenderEnum {

    /** 男 */
    String MAN = "MAN";
    
    /** 女 */
    String WOMAN = "WOMAN";
    
    /** 不限 */
    String NOLIMIT = "NOLIMIT";

    /**
     * 获取性别显示名称
     */
    static String getGenderName(String gender) {
        if (MAN.equalsIgnoreCase(gender)) {
            return "男";
        } else if (WOMAN.equalsIgnoreCase(gender)) {
            return "女";
        } else if (NOLIMIT.equalsIgnoreCase(gender)) {
            return "不限";
        }
        return "未知";
    }

    /**
     * 是否为男
     */
    static boolean isMan(String gender) {
        return MAN.equalsIgnoreCase(gender);
    }

    /**
     * 是否为女
     */
    static boolean isWoman(String gender) {
        return WOMAN.equalsIgnoreCase(gender);
    }

    /**
     * 是否为不限
     */
    static boolean isNoLimit(String gender) {
        return NOLIMIT.equalsIgnoreCase(gender);
    }
}
