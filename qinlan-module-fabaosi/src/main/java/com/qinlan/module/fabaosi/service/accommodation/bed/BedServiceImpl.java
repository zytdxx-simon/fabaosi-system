package com.qinlan.module.fabaosi.service.accommodation.bed;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.bed.BedPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.bed.BedSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedOccupancyDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.ResidentDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BuildingDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.UnitDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomTypeDO;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedOccupancyMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.ResidentMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BuildingMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.UnitMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.RoomMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.RoomTypeMapper;
import com.qinlan.module.fabaosi.enums.BedPositionEnum;
import com.qinlan.module.fabaosi.enums.BedStatusEnum;
import com.qinlan.module.fabaosi.enums.BedOccupancyStatusEnum;
import com.qinlan.module.fabaosi.enums.BedParentTypeEnum;
import com.qinlan.module.fabaosi.service.accommodation.util.BedPathCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 住宿床位 Service 实现类
 */
@Service
@Validated
public class BedServiceImpl implements BedService {

    @Resource
    private BedMapper bedMapper;

    @Resource
    private BedOccupancyMapper bedOccupancyMapper;

    @Resource
    private ResidentMapper residentMapper;
    
    @Resource
    private BuildingMapper buildingMapper;
    
    @Resource
    private UnitMapper unitMapper;
    
    @Resource
    private RoomMapper roomMapper;
    
    @Resource
    private RoomTypeMapper roomTypeMapper;

    @Resource
    private BedPathCalculator bedPathCalculator;

    @Override
    public Long createBed(BedSaveReqVO reqVO) {
        BedDO bed = BeanUtils.toBean(reqVO, BedDO.class);
        // 新建床位默认为空闲
        bed.setStatus(BedStatusEnum.VACANT);
        
        // 自动填充gender冗余字段（从挂载节点继承）
        bed.setGender(inheritGenderFromParent(reqVO.getParentType(), reqVO.getParentId()));
        
        // 计算并填充床位全路径
        bed.setFullPath(bedPathCalculator.calculateFullPath(bed));
        
        bedMapper.insert(bed);
        return bed.getId();
    }

    @Override
    public void updateBed(BedSaveReqVO reqVO) {
        validateBedExists(reqVO.getId());
        BedDO updateObj = BeanUtils.toBean(reqVO, BedDO.class);
        
        // 如果修改了挂载层级，重新计算gender
        if (reqVO.getParentType() != null && reqVO.getParentId() != null) {
            updateObj.setGender(inheritGenderFromParent(reqVO.getParentType(), reqVO.getParentId()));
        }
        
        // 重新计算床位全路径（挂载层级/床号/铺位任一变化时都需更新）
        BedDO fullBed = bedMapper.selectById(reqVO.getId());
        // 用更新后的字段覆盖，确保路径计算使用最新值
        if (reqVO.getParentType() != null) fullBed.setParentType(reqVO.getParentType());
        if (reqVO.getParentId() != null) fullBed.setParentId(reqVO.getParentId());
        if (reqVO.getBedNo() != null) fullBed.setBedNo(reqVO.getBedNo());
        if (reqVO.getPosition() != null) fullBed.setPosition(reqVO.getPosition());
        updateObj.setFullPath(bedPathCalculator.calculateFullPath(fullBed));
        
        bedMapper.updateById(updateObj);
    }

    /**
     * 从父级节点继承性别
     * 优先级：当前节点 > 上级节点（单元→楼栋，房间→单元→楼栋）
     */
    private String inheritGenderFromParent(String parentType, Long parentId) {
        if (parentType == null || parentId == null) {
            return null;
        }
        
        String gender = null;
        
        switch (parentType) {
            case BedParentTypeEnum.ROOM:
                RoomDO room = roomMapper.selectById(parentId);
                if (room != null) {
                    gender = room.getGender();
                    // 房间没有性别，继承单元
                    if (gender == null && room.getUnitId() != null) {
                        UnitDO unit = unitMapper.selectById(room.getUnitId());
                        if (unit != null) {
                            gender = unit.getGender();
                            // 单元没有性别，继承楼栋
                            if (gender == null && unit.getBuildingId() != null) {
                                BuildingDO building = buildingMapper.selectById(unit.getBuildingId());
                                if (building != null) {
                                    gender = building.getGender();
                                }
                            }
                        }
                    }
                }
                break;
                
            case BedParentTypeEnum.UNIT:
                UnitDO unit = unitMapper.selectById(parentId);
                if (unit != null) {
                    gender = unit.getGender();
                    // 单元没有性别，继承楼栋
                    if (gender == null && unit.getBuildingId() != null) {
                        BuildingDO building = buildingMapper.selectById(unit.getBuildingId());
                        if (building != null) {
                            gender = building.getGender();
                        }
                    }
                }
                break;
                
            case BedParentTypeEnum.BUILDING:
                BuildingDO building = buildingMapper.selectById(parentId);
                if (building != null) {
                    gender = building.getGender();
                }
                break;
        }
        
        return gender;
    }

    @Override
    public void deleteBed(Long id) {
        BedDO bed = validateBedExists(id);
        // 校验床位未被占用
        if (bed.getStatus() != null && BedStatusEnum.isOccupied(bed.getStatus())) {
            throw exception(BED_OCCUPIED);
        }
        bedMapper.deleteById(id);
    }

    @Override
    public void deleteBedList(List<Long> ids) {
        for (Long id : ids) {
            deleteBed(id);
        }
    }

    @Override
    public BedDO getBed(Long id) {
        BedDO bed = bedMapper.selectById(id);
        if (bed != null && bed.getCurrentResidentId() != null) {
            ResidentDO resident = residentMapper.selectById(bed.getCurrentResidentId());
            if (resident != null) {
                bed.setCurrentResidentName(resident.getName());
            }
        }
        return bed;
    }

    @Override
    public PageResult<BedDO> getBedPage(BedPageReqVO reqVO) {
        // 如果有fullPathKeyword搜索条件，需要特殊处理
        if (reqVO.getFullPathKeyword() != null && !reqVO.getFullPathKeyword().trim().isEmpty()) {
            return getBedPageByFullPathKeyword(reqVO);
        }
        
        PageResult<BedDO> pageResult = bedMapper.selectPage(reqVO);
        // 填充入住人姓名
        populateResidentNames(pageResult.getList());
        // gender字段已经是数据库字段，无需再填充
        return pageResult;
    }
    
    /**
     * 根据全路径关键字搜索床位
     */
    private PageResult<BedDO> getBedPageByFullPathKeyword(BedPageReqVO reqVO) {
        // 先查询所有床位（不分页）
        List<BedDO> allBeds = bedMapper.selectList(new LambdaQueryWrapperX<BedDO>()
                .eqIfPresent(BedDO::getStatus, reqVO.getStatus())
                .orderByAsc(BedDO::getSort)
                .orderByDesc(BedDO::getId));
        
        if (allBeds.isEmpty()) {
            return new PageResult<>(new ArrayList<>(), 0L);
        }
        
        // 构建全路径并过滤
        String keyword = reqVO.getFullPathKeyword().trim().toLowerCase();
        List<BedDO> filteredBeds = new ArrayList<>();
        
        for (BedDO bed : allBeds) {
            String fullPath = buildFullPathForBed(bed);
            if (fullPath != null && fullPath.toLowerCase().contains(keyword)) {
                filteredBeds.add(bed);
            }
        }
        
        // 手动分页
        int total = filteredBeds.size();
        int pageNo = reqVO.getPageNo() != null ? reqVO.getPageNo() : 1;
        int pageSize = reqVO.getPageSize() != null ? reqVO.getPageSize() : 10;
        int fromIndex = (pageNo - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);
        
        List<BedDO> pageList = fromIndex < total ? filteredBeds.subList(fromIndex, toIndex) : new ArrayList<>();
        
        // 填充入住人姓名
        populateResidentNames(pageList);
        
        return new PageResult<>(pageList, (long) total);
    }
    
    /**
     * 构建床位的全路径
     */
    private String buildFullPathForBed(BedDO bed) {
        // 这里复用populateBedDescriptions中的逻辑
        // 简单实现：根据parentType和parentId构建路径
        // 实际应该查询相关的room/unit/building表
        StringBuilder path = new StringBuilder();
        
        if (bed.getParentType() != null) {
            switch (bed.getParentType()) {
                case "ROOM":
                    // 查询房间信息
                    if (bed.getParentId() != null) {
                        RoomDO room = roomMapper.selectById(bed.getParentId());
                        if (room != null) {
                            // 查询单元
                            if (room.getUnitId() != null) {
                                UnitDO unit = unitMapper.selectById(room.getUnitId());
                                if (unit != null) {
                                    // 查询楼栋
                                    if (unit.getBuildingId() != null) {
                                        BuildingDO building = buildingMapper.selectById(unit.getBuildingId());
                                        if (building != null) {
                                            path.append(building.getName()).append("/");
                                        }
                                    }
                                    path.append(unit.getName()).append("/");
                                }
                            }
                            if (room.getRoomNo() != null) {
                                path.append(room.getRoomNo()).append("/");
                            }
                        }
                    }
                    break;
                case "UNIT":
                    if (bed.getParentId() != null) {
                        UnitDO unit = unitMapper.selectById(bed.getParentId());
                        if (unit != null) {
                            if (unit.getBuildingId() != null) {
                                BuildingDO building = buildingMapper.selectById(unit.getBuildingId());
                                if (building != null) {
                                    path.append(building.getName()).append("/");
                                }
                            }
                            path.append(unit.getName()).append("/");
                        }
                    }
                    break;
                case "BUILDING":
                    if (bed.getParentId() != null) {
                        BuildingDO building = buildingMapper.selectById(bed.getParentId());
                        if (building != null) {
                            path.append(building.getName()).append("/");
                        }
                    }
                    break;
            }
        }
        
        if (bed.getBedNo() != null) {
            path.append(bed.getBedNo());
        }
        
        return path.toString();
    }

    /**
     * 批量填充入住人姓名到 BedDO
     */
    private void populateResidentNames(List<BedDO> beds) {
        Set<Long> residentIds = beds.stream()
                .map(BedDO::getCurrentResidentId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        if (residentIds.isEmpty()) {
            return;
        }
        List<ResidentDO> residents = residentMapper.selectListByIds(residentIds);
        Map<Long, String> nameMap = residents.stream()
                .collect(Collectors.toMap(ResidentDO::getId, ResidentDO::getName));
        for (BedDO bed : beds) {
            if (bed.getCurrentResidentId() != null) {
                bed.setCurrentResidentName(nameMap.get(bed.getCurrentResidentId()));
            }
        }
    }

    @Override
    public BedDO validateBedExists(Long id) {
        BedDO bed = bedMapper.selectById(id);
        if (bed == null) {
            throw exception(BED_NOT_EXISTS);
        }
        return bed;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkIn(Long bedId, Long residentId, LocalDateTime checkInTime, LocalDateTime expectedCheckOutTime, String remark) {
        BedDO bed = validateBedExists(bedId);
        // 校验床位状态
        if (bed.getStatus() != null && BedStatusEnum.isDisabled(bed.getStatus())) {
            throw exception(BED_DISABLED);
        }
        if (bed.getStatus() != null && BedStatusEnum.isOccupied(bed.getStatus())) {
            throw exception(BED_ALREADY_OCCUPIED);
        }
        // 更新床位快照 - 使用 LambdaUpdateWrapper 确保 null 字段也被更新
        bedMapper.update(new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<BedDO>()
                .eq(BedDO::getId, bedId)
                .set(BedDO::getCurrentResidentId, residentId)
                .set(BedDO::getCurrentCheckInTime, checkInTime)
                .set(BedDO::getExpectedCheckOutTime, expectedCheckOutTime)
                .set(BedDO::getStatus, BedStatusEnum.OCCUPIED));
        // 创建占用记录
        BedOccupancyDO occupancy = new BedOccupancyDO();
        occupancy.setBedId(bedId);
        occupancy.setResidentId(residentId);
        occupancy.setCheckInTime(checkInTime);
        occupancy.setStatus(BedOccupancyStatusEnum.ACTIVE);
        occupancy.setRemark(remark);
        bedOccupancyMapper.insert(occupancy);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkOut(Long bedId, LocalDateTime checkOutTime, String remark) {
        BedDO bed = validateBedExists(bedId);
        // 校验床位当前是否有人
        if (bed.getCurrentResidentId() == null) {
            throw exception(BED_NOT_OCCUPIED);
        }
        // 更新床位快照 - 使用 LambdaUpdateWrapper 强制清空 null 字段
        // 退房后设为 DIRTY（待打扫），需要打扫完成后才变为 VACANT
        bedMapper.update(new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<BedDO>()
                .eq(BedDO::getId, bedId)
                .set(BedDO::getCurrentResidentId, null)
                .set(BedDO::getCurrentCheckInTime, null)
                .set(BedDO::getExpectedCheckOutTime, null)
                .set(BedDO::getStatus, BedStatusEnum.DIRTY));
        // 更新占用记录为已退
        bedOccupancyMapper.updateActiveToCheckedOut(bedId, checkOutTime, remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markCleaned(Long bedId) {
        BedDO bed = validateBedExists(bedId);
        // 校验床位是否为待打扫状态
        if (!BedStatusEnum.isDirty(bed.getStatus())) {
            throw exception(BED_STATUS_ERROR);
        }
        // 更新床位状态为 VACANT（空闲）
        bedMapper.update(new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<BedDO>()
                .eq(BedDO::getId, bedId)
                .set(BedDO::getStatus, BedStatusEnum.VACANT));
    }

}
