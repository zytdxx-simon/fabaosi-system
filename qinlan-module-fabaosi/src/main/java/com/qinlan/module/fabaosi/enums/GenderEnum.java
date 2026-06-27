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
     * 获取性别显示名称（支持多种格式：MAN/WOMAN/man/woman/male/female/男/女等）
     */
    static String getGenderName(String gender) {
        if (gender == null) {
            return "未知";
        }
        // 先处理中文（直接返回）
        if ("男".equals(gender)) {
            return "男";
        }
        if ("女".equals(gender)) {
            return "女";
        }
        // 统一转小写进行匹配
        String lower = gender.toLowerCase();
        if ("man".equals(lower) || "male".equals(lower) || "m".equals(lower)) {
            return "男";
        } else if ("woman".equals(lower) || "female".equals(lower) || "f".equals(lower)) {
            return "女";
        } else if ("nolimit".equals(lower)) {
            return "不限";
        }
        return "未知";
    }

    /**
     * 是否为男
     */
    static boolean isMan(String gender) {
        if (gender == null) return false;
        String lower = gender.toLowerCase();
        return "man".equals(lower) || "male".equals(lower) || "m".equals(lower) || "男".equals(gender);
    }

    /**
     * 是否为女
     */
    static boolean isWoman(String gender) {
        if (gender == null) return false;
        String lower = gender.toLowerCase();
        return "woman".equals(lower) || "female".equals(lower) || "f".equals(lower) || "女".equals(gender);
    }

    /**
     * 是否为不限
     */
    static boolean isNoLimit(String gender) {
        return gender != null && NOLIMIT.equalsIgnoreCase(gender);
    }
}
