package com.qinlan.module.fabaosi.service.accommodation.occupancy;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancyPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancyRespVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.*;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.*;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.BED_OCCUPANCY_NOT_EXISTS;

/**
 * 床位占用记录 Service 实现类
 */
@Service
@Validated
public class BedOccupancyServiceImpl implements BedOccupancyService {

    @Resource
    private BedOccupancyMapper bedOccupancyMapper;

    @Resource
    private ResidentMapper residentMapper;

    @Resource
    private BedMapper bedMapper;

    @Resource
    private RoomMapper roomMapper;

    @Resource
    private UnitMapper unitMapper;

    @Resource
    private BuildingMapper buildingMapper;

    @Override
    public Long createBedOccupancy(BedOccupancySaveReqVO reqVO) {
        BedOccupancyDO occupancy = BeanUtils.toBean(reqVO, BedOccupancyDO.class);
        bedOccupancyMapper.insert(occupancy);
        return occupancy.getId();
    }

    @Override
    public void updateBedOccupancy(BedOccupancySaveReqVO reqVO) {
        validateBedOccupancyExists(reqVO.getId());
        BedOccupancyDO updateObj = BeanUtils.toBean(reqVO, BedOccupancyDO.class);
        bedOccupancyMapper.updateById(updateObj);
    }

    @Override
    public void deleteBedOccupancy(Long id) {
        validateBedOccupancyExists(id);
        bedOccupancyMapper.deleteById(id);
    }

    @Override
    public void deleteBedOccupancyList(List<Long> ids) {
        bedOccupancyMapper.deleteByIds(ids);
    }

    @Override
    public BedOccupancyDO getBedOccupancy(Long id) {
        return bedOccupancyMapper.selectById(id);
    }

    @Override
    public PageResult<BedOccupancyDO> getBedOccupancyPage(BedOccupancyPageReqVO reqVO) {
        PageResult<BedOccupancyDO> pageResult = bedOccupancyMapper.selectPage(reqVO);
        // 填充入住人姓名和床位描述
        populateResidentNames(pageResult.getList());
        populateBedDescriptions(pageResult.getList());
        return pageResult;
    }

    /**
     * 批量填充床位描述（楼栋/单元/房间/床号）
     */
    private void populateBedDescriptions(List<BedOccupancyDO> records) {
        Set<Long> bedIds = records.stream()
                .map(BedOccupancyDO::getBedId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        if (bedIds.isEmpty()) {
            return;
        }
        
        // 查询床位信息
        List<BedDO> beds = bedMapper.selectBatchIds(bedIds);
        if (beds.isEmpty()) {
            return;
        }
        
        // 收集房间ID
        Set<Long> roomIds = beds.stream()
                .map(BedDO::getRoomId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        
        // 查询房间信息（防止空集合导致SQL语法错误）
        Map<Long, RoomDO> roomMap = new HashMap<>();
        if (!roomIds.isEmpty()) {
            List<RoomDO> rooms = roomMapper.selectBatchIds(roomIds);
            roomMap = rooms.stream()
                    .collect(Collectors.toMap(RoomDO::getId, r -> r));
        }
        
        // 收集单元ID（从roomMap中获取）
        Set<Long> unitIds = roomMap.values().stream()
                .map(RoomDO::getUnitId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        
        // 查询单元信息（防止空集合导致SQL语法错误）
        Map<Long, UnitDO> unitMap = new HashMap<>();
        if (!unitIds.isEmpty()) {
            List<UnitDO> units = unitMapper.selectBatchIds(unitIds);
            unitMap = units.stream()
                    .collect(Collectors.toMap(UnitDO::getId, u -> u));
        }
        
        // 收集楼栋ID（从unitMap中获取）
        Set<Long> buildingIds = unitMap.values().stream()
                .map(UnitDO::getBuildingId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        
        // 查询楼栋信息（防止空集合导致SQL语法错误）
        Map<Long, BuildingDO> buildingMap = new HashMap<>();
        if (!buildingIds.isEmpty()) {
            List<BuildingDO> buildings = buildingMapper.selectBatchIds(buildingIds);
            buildingMap = buildings.stream()
                    .collect(Collectors.toMap(BuildingDO::getId, b -> b));
        }
        
        // 构建床位描述映射
        Map<Long, String> bedDescMap = new HashMap<>();
        for (BedDO bed : beds) {
            RoomDO room = roomMap.get(bed.getRoomId());
            if (room == null) {
                bedDescMap.put(bed.getId(), bed.getBedNo());
                continue;
            }
            
            UnitDO unit = unitMap.get(room.getUnitId());
            BuildingDO building = unit != null ? buildingMap.get(unit.getBuildingId()) : null;
            
            // 构建层级描述：楼栋/单元/房间/床号
            StringBuilder desc = new StringBuilder();
            if (building != null) {
                desc.append(building.getName());
            }
            if (unit != null) {
                if (desc.length() > 0) desc.append("/");
                desc.append(unit.getName());
            }
            if (room.getRoomNo() != null) {
                if (desc.length() > 0) desc.append("/");
                desc.append(room.getRoomNo());
            }
            if (bed.getBedNo() != null) {
                if (desc.length() > 0) desc.append("/");
                desc.append(bed.getBedNo());
            }
            
            bedDescMap.put(bed.getId(), desc.toString());
        }
        
        // 填充床位描述
        for (BedOccupancyDO record : records) {
            if (record.getBedId() != null) {
                record.setBedDesc(bedDescMap.get(record.getBedId()));
            }
        }
    }

    /**
     * 批量填充入住人姓名
     */
    private void populateResidentNames(List<BedOccupancyDO> records) {
        Set<Long> residentIds = records.stream()
                .map(BedOccupancyDO::getResidentId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        if (residentIds.isEmpty()) {
            return;
        }
        List<ResidentDO> residents = residentMapper.selectBatchIds(residentIds);
        Map<Long, String> nameMap = residents.stream()
                .collect(Collectors.toMap(ResidentDO::getId, ResidentDO::getName));
        for (BedOccupancyDO record : records) {
            if (record.getResidentId() != null) {
                record.setResidentName(nameMap.get(record.getResidentId()));
            }
        }
    }

    @Override
    public BedOccupancyDO validateBedOccupancyExists(Long id) {
        BedOccupancyDO occupancy = bedOccupancyMapper.selectById(id);
        if (occupancy == null) {
            throw exception(BED_OCCUPANCY_NOT_EXISTS);
        }
        return occupancy;
    }

}
