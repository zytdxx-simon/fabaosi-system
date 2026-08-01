package com.qinlan.module.fabaosi.enums;

/**
 * 资产变更类型枚举
 * 数据库存储字符串值，禁止使用魔法数字
 */
public interface AssetChangeTypeEnum {

    /** 入库 */
    String INBOUND = "INBOUND";

    /** 出库 */
    String OUTBOUND = "OUTBOUND";

    /** 盘点 */
    String CHECK = "CHECK";

    /** 更正 */
    String CORRECT = "CORRECT";

    /** 其他 */
    String OTHER = "OTHER";

    /** 导入（仅导入操作使用，前端不显示） */
    String IMPORT = "IMPORT";

    /**
     * 获取变更类型显示名称
     */
    static String getChangeTypeName(String changeType) {
        if (changeType == null) {
            return "未知";
        }
        switch (changeType) {
            case INBOUND:
                return "入库";
            case OUTBOUND:
                return "出库";
            case CHECK:
                return "盘点";
            case CORRECT:
                return "更正";
            case OTHER:
                return "其他";
            case IMPORT:
                return "导入";
            default:
                return "未知";
        }
    }

}
