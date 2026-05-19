package com.qinlan.module.fabaosi.service.accommodation.bed;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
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

    @Override
    public Long createBed(BedSaveReqVO reqVO) {
        BedDO bed = BeanUtils.toBean(reqVO, BedDO.class);
        // 新建床位默认为空闲
        bed.setStatus(BedStatusEnum.VACANT);
        bedMapper.insert(bed);
        return bed.getId();
    }

    @Override
    public void updateBed(BedSaveReqVO reqVO) {
        validateBedExists(reqVO.getId());
        BedDO updateObj = BeanUtils.toBean(reqVO, BedDO.class);
        bedMapper.updateById(updateObj);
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
        PageResult<BedDO> pageResult = bedMapper.selectPage(reqVO);
        // 填充入住人姓名
        populateResidentNames(pageResult.getList());
        // 填充性别限制
        populateGender(pageResult.getList());
        return pageResult;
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
    
    /**
     * 批量填充性别限制到 BedDO
     * 从床位挂载的层级实体直接获取gender字段
     */
    private void populateGender(List<BedDO> beds) {
        if (beds == null || beds.isEmpty()) {
            return;
        }
        
        for (BedDO bed : beds) {
            if (bed.getParentType() == null || bed.getParentId() == null) {
                continue;
            }
            
            String gender = null;
            switch (bed.getParentType()) {
                case BedParentTypeEnum.ROOM:
                    RoomDO room = roomMapper.selectById(bed.getParentId());
                    if (room != null) {
                        gender = room.getGender();
                    }
                    break;
                case BedParentTypeEnum.UNIT:
                    UnitDO unit = unitMapper.selectById(bed.getParentId());
                    if (unit != null) {
                        gender = unit.getGender();
                    }
                    break;
                case BedParentTypeEnum.BUILDING:
                    BuildingDO building = buildingMapper.selectById(bed.getParentId());
                    if (building != null) {
                        gender = building.getGender();
                    }
                    break;
            }
            
            bed.setGender(gender);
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
        bedMapper.update(new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<BedDO>()
                .eq(BedDO::getId, bedId)
                .set(BedDO::getCurrentResidentId, null)
                .set(BedDO::getCurrentCheckInTime, null)
                .set(BedDO::getExpectedCheckOutTime, null)
                .set(BedDO::getStatus, BedStatusEnum.VACANT));
        // 更新占用记录为已退
        bedOccupancyMapper.updateActiveToCheckedOut(bedId, checkOutTime, remark);
    }

}
