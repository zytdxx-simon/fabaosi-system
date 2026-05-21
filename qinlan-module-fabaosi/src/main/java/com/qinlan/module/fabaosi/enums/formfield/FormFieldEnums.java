package com.qinlan.module.fabaosi.enums.formfield;

/**
 * 字段控件类型 / 数据类型 / 枚举来源 常量。
 */
public interface FormFieldEnums {

    // ===== widget_type =====
    String WIDGET_INPUT = "INPUT";
    String WIDGET_NUMBER = "NUMBER";
    String WIDGET_DATE = "DATE";
    String WIDGET_DATETIME = "DATETIME";
    String WIDGET_SELECT = "SELECT";
    String WIDGET_RADIO = "RADIO";
    String WIDGET_CHECKBOX = "CHECKBOX";
    String WIDGET_EDITOR = "EDITOR";
    String WIDGET_TEXTAREA = "TEXTAREA";

    // ===== data_type =====
    String DATA_STRING = "STRING";
    String DATA_NUMBER = "NUMBER";
    String DATA_DATE = "DATE";
    String DATA_TEXT = "TEXT";

    // ===== option_source =====
    String OPTION_MANUAL = "MANUAL";
    String OPTION_DICT = "DICT";

    /** 给定 widget_type 返回默认 data_type. */
    static String defaultDataType(String widget) {
        if (widget == null) {
            return DATA_STRING;
        }
        switch (widget) {
            case WIDGET_NUMBER:
                return DATA_NUMBER;
            case WIDGET_DATE:
            case WIDGET_DATETIME:
                return DATA_DATE;
            case WIDGET_EDITOR:
            case WIDGET_CHECKBOX:
            case WIDGET_TEXTAREA:
                return DATA_TEXT;
            default:
                return DATA_STRING;
        }
    }

    /** 是否枚举型控件. */
    static boolean isEnumWidget(String widget) {
        return WIDGET_SELECT.equals(widget)
                || WIDGET_RADIO.equals(widget)
                || WIDGET_CHECKBOX.equals(widget);
    }

    /** 多选控件（值落 value_text 的 JSON）. */
    static boolean isMultiValueWidget(String widget) {
        return WIDGET_CHECKBOX.equals(widget);
    }
}
