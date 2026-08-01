package com.qinlan.module.fabaosi.enums;

/**
 * 房间状态枚举（基于床位聚合计算）
 * 数据库存储字符串值，禁止使用魔法数字
 */
public interface RoomStatusEnum {

    /** 在住房间：所有床位都已入住 */
    String OCCUPIED = "OCCUPIED";

    /** 待打扫：有任意床位处于退房未打扫状态 */
    String DIRTY = "DIRTY";

    /** 空房：存在未入住的空闲床位 */
    String VACANT = "VACANT";

    /** 已预定房：所有床位都已入住或已预定 */
    String RESERVED = "RESERVED";

    /**
     * 获取状态显示名称
     */
    static String getStatusName(String status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case OCCUPIED:
                return "在住房间";
            case DIRTY:
                return "待打扫";
            case VACANT:
                return "空房";
            case RESERVED:
                return "已预定房";
            default:
                return "未知";
        }
    }
}
