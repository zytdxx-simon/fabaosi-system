package com.qinlan.module.fabaosi.enums;

/**
 * 床位挂载层级枚举
 * 
 * @author 法宝寺
 */
public interface BedParentTypeEnum {

    /** 楼栋层级 */
    String BUILDING = "BUILDING";
    
    /** 单元层级 */
    String UNIT = "UNIT";
    
    /** 房间层级 */
    String ROOM = "ROOM";

    /**
     * 获取层级显示名称
     */
    static String getParentTypeName(String parentType) {
        if (BUILDING.equalsIgnoreCase(parentType)) {
            return "楼栋";
        } else if (UNIT.equalsIgnoreCase(parentType)) {
            return "单元";
        } else if (ROOM.equalsIgnoreCase(parentType)) {
            return "房间";
        }
        return "未知";
    }

    /**
     * 是否为楼栋层级
     */
    static boolean isBuilding(String parentType) {
        return BUILDING.equalsIgnoreCase(parentType);
    }

    /**
     * 是否为单元层级
     */
    static boolean isUnit(String parentType) {
        return UNIT.equalsIgnoreCase(parentType);
    }

    /**
     * 是否为房间层级
     */
    static boolean isRoom(String parentType) {
        return ROOM.equalsIgnoreCase(parentType);
    }
}