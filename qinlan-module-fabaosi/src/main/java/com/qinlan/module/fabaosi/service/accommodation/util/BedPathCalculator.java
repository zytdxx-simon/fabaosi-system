package com.qinlan.module.fabaosi.service.accommodation.util;

import com.qinlan.module.fabaosi.dal.dataobject.accommodation.*;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.*;
import com.qinlan.module.fabaosi.enums.BedParentTypeEnum;
import com.qinlan.module.fabaosi.enums.BedPositionEnum;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 床位路径计算工具类
 */
@Component
public class BedPathCalculator {

    @Resource
    private BuildingMapper buildingMapper;
    
    @Resource
    private UnitMapper unitMapper;
    
    @Resource
    private RoomMapper roomMapper;
    
    @Resource
    private RoomTypeMapper roomTypeMapper;

    /**
     * 计算床位的完整路径
     * 
     * @param bed 床位实体
     * @return 完整路径，如 "女众居士寮房/西庐/1单元/101/1号床"
     */
    public String calculateFullPath(BedDO bed) {
        if (bed == null) {
            return "";
        }
        
        String parentType = bed.getParentType();
        Long parentId = bed.getParentId();
        
        // 如果parentType为空，默认为ROOM
        if (parentType == null || parentType.isEmpty()) {
            parentType = BedParentTypeEnum.ROOM;
        }
        
        // 构建路径部件
        List<String> pathParts = new ArrayList<>();
        
        // 根据parentType确定挂载点，然后向上查找父级
        Long currentId = parentId;
        String currentType = parentType;
        
        // 用于去重和排序（从底往上：房间>单元>楼栋>房型）
        LinkedHashMap<String, String> levelMap = new LinkedHashMap<>();
        
        while (currentId != null && currentId > 0) {
            switch (currentType) {
                case BedParentTypeEnum.ROOM:
                    RoomDO room = roomMapper.selectById(currentId);
                    if (room != null) {
                        if (room.getRoomNo() != null) {
                            levelMap.put("ROOM:" + room.getId(), room.getRoomNo());
                        }
                        currentId = room.getUnitId();
                        currentType = BedParentTypeEnum.UNIT;
                    } else {
                        currentId = null;
                    }
                    break;
                    
                case BedParentTypeEnum.UNIT:
                    UnitDO unit = unitMapper.selectById(currentId);
                    if (unit != null) {
                        if (unit.getName() != null) {
                            levelMap.put("UNIT:" + unit.getId(), unit.getName());
                        }
                        currentId = unit.getBuildingId();
                        currentType = BedParentTypeEnum.BUILDING;
                    } else {
                        currentId = null;
                    }
                    break;
                    
                case BedParentTypeEnum.BUILDING:
                    BuildingDO building = buildingMapper.selectById(currentId);
                    if (building != null) {
                        if (building.getName() != null) {
                            levelMap.put("BUILDING:" + building.getId(), building.getName());
                        }
                        currentId = building.getRoomTypeId();
                        currentType = "ROOM_TYPE";
                    } else {
                        currentId = null;
                    }
                    break;
                    
                case "ROOM_TYPE":
                    RoomTypeDO roomType = roomTypeMapper.selectById(currentId);
                    if (roomType != null) {
                        if (roomType.getName() != null) {
                            levelMap.put("ROOM_TYPE:" + roomType.getId(), roomType.getName());
                        }
                    }
                    currentId = null; // 终止循环
                    break;
                    
                default:
                    currentId = null;
            }
        }
        
        // 逆序添加路径（从房型到床位）
        List<String> orderedParts = new ArrayList<>(levelMap.values());
        Collections.reverse(orderedParts);
        
        // 添加床位号
        orderedParts.add(bed.getBedNo());
        
        // 追加铺位信息（DEFAULT不追加）
        if (bed.getPosition() != null && !BedPositionEnum.DEFAULT.equals(bed.getPosition())) {
            String positionName = BedPositionEnum.getPositionName(bed.getPosition());
            if (positionName != null && !positionName.isEmpty()) {
                orderedParts.add(positionName);
            }
        }
        
        return String.join("/", orderedParts);
    }

    /**
     * 批量计算床位路径
     */
    public Map<Long, String> calculateFullPaths(List<BedDO> beds) {
        if (beds == null || beds.isEmpty()) {
            return Collections.emptyMap();
        }
        
        Map<Long, String> result = new HashMap<>();
        for (BedDO bed : beds) {
            result.put(bed.getId(), calculateFullPath(bed));
        }
        return result;
    }

    /**
     * 根据parentType获取挂载层级显示名称
     */
    public String getParentTypeDisplay(String parentType) {
        return BedParentTypeEnum.getParentTypeName(parentType);
    }
}