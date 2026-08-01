package com.qinlan.module.fabaosi.service.accommodation.occupancy;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancyPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancyRespVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.*;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.*;
import com.qinlan.module.fabaosi.enums.BedPositionEnum;
import com.qinlan.module.fabaosi.enums.BedStatusEnum;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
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

    // 占用状态常量
    private static final Integer STATUS_ACTIVE = 0;        // 在住
    private static final Integer STATUS_CHECKED_OUT = 1;   // 已退
    private static final Integer STATUS_TEMPORARY_LEAVE = 2; // 暂时离寺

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
        // 处理复杂搜索条件：residentName、gender、category、sourceType、bedDescKeyword
        boolean hasResidentFilter = (reqVO.getResidentName() != null && !reqVO.getResidentName().trim().isEmpty())
                || (reqVO.getGender() != null && !reqVO.getGender().isEmpty())
                || (reqVO.getCategory() != null && !reqVO.getCategory().isEmpty())
                || (reqVO.getSourceType() != null && !reqVO.getSourceType().isEmpty());
        boolean hasBedDescFilter = reqVO.getBedDescKeyword() != null && !reqVO.getBedDescKeyword().trim().isEmpty();
        
        // 如果有resident相关过滤条件，先查询匹配的resident IDs
        if (hasResidentFilter) {
            LambdaQueryWrapperX<ResidentDO> residentQuery = new LambdaQueryWrapperX<>();
            
            // 姓名模糊搜索
            if (reqVO.getResidentName() != null && !reqVO.getResidentName().trim().isEmpty()) {
                residentQuery.like(ResidentDO::getName, reqVO.getResidentName());
            }
            
            // 性别精确匹配
            if (reqVO.getGender() != null && !reqVO.getGender().isEmpty()) {
                residentQuery.eq(ResidentDO::getGender, reqVO.getGender());
            }
            
            // 类别精确匹配
            if (reqVO.getCategory() != null && !reqVO.getCategory().isEmpty()) {
                residentQuery.eq(ResidentDO::getCategory, reqVO.getCategory());
            }
            
            // 来源类型精确匹配
            if (reqVO.getSourceType() != null && !reqVO.getSourceType().isEmpty()) {
                residentQuery.eq(ResidentDO::getSourceType, reqVO.getSourceType());
            }
            
            List<ResidentDO> matchedResidents = residentMapper.selectList(residentQuery);
            
            if (matchedResidents.isEmpty()) {
                // 没有找到匹配的住宿人员，返回空结果
                return new PageResult<>(new ArrayList<>(), 0L);
            }
            
            // 提取匹配的resident IDs
            Set<Long> matchedResidentIds = matchedResidents.stream()
                    .map(ResidentDO::getId)
                    .collect(Collectors.toSet());
            
            // 创建一个新的查询条件，使用matchedResidentIds
            BedOccupancyPageReqVO modifiedReqVO = new BedOccupancyPageReqVO();
            modifiedReqVO.setPageNo(reqVO.getPageNo());
            modifiedReqVO.setPageSize(reqVO.getPageSize());
            modifiedReqVO.setBedId(reqVO.getBedId());
            modifiedReqVO.setStatus(reqVO.getStatus());
            modifiedReqVO.setCheckInTime(reqVO.getCheckInTime());
            modifiedReqVO.setCheckOutTime(reqVO.getCheckOutTime());
            // 注意：不设置residentId，因为我们有多个可能的ID
            
            PageResult<BedOccupancyDO> pageResult = bedOccupancyMapper.selectPageByResidentIds(modifiedReqVO, matchedResidentIds);
            // 填充入住人姓名和床位描述
            populateResidentNames(pageResult.getList());
            populateBedDescriptions(pageResult.getList());
            
            // 如果还有床位描述过滤条件，在填充描述后再过滤
            if (hasBedDescFilter) {
                return filterByBedDesc(pageResult, reqVO.getBedDescKeyword());
            }
            
            return pageResult;
        }
        
        // 如果没有resident过滤，但有床位描述过滤
        if (hasBedDescFilter) {
            PageResult<BedOccupancyDO> pageResult = bedOccupancyMapper.selectPage(reqVO);
            // 填充入住人姓名和床位描述
            populateResidentNames(pageResult.getList());
            populateBedDescriptions(pageResult.getList());
            // 再根据床位描述过滤
            return filterByBedDesc(pageResult, reqVO.getBedDescKeyword());
        }
        
        PageResult<BedOccupancyDO> pageResult = bedOccupancyMapper.selectPage(reqVO);
        // 填充入住人姓名和床位描述
        populateResidentNames(pageResult.getList());
        populateBedDescriptions(pageResult.getList());
        return pageResult;
    }
    
    /**
     * 根据床位描述关键字过滤结果
     */
    private PageResult<BedOccupancyDO> filterByBedDesc(PageResult<BedOccupancyDO> pageResult, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return pageResult;
        }
        
        String lowerKeyword = keyword.trim().toLowerCase();
        List<BedOccupancyDO> filteredList = pageResult.getList().stream()
                .filter(record -> {
                    String bedDesc = record.getBedDesc();
                    return bedDesc != null && bedDesc.toLowerCase().contains(lowerKeyword);
                })
                .collect(Collectors.toList());
        
        return new PageResult<>(filteredList, (long) filteredList.size());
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
        
        // 收集房间ID：兼容老数据(roomId)和新数据(parentType=ROOM)
        Set<Long> roomIds = new HashSet<>();
        beds.stream().filter(b -> b.getRoomId() != null).map(BedDO::getRoomId).forEach(roomIds::add);
        beds.stream().filter(b -> "ROOM".equals(b.getParentType()) && b.getParentId() != null).map(BedDO::getParentId).forEach(roomIds::add);
        
        // 查询房间信息（防止空集合导致SQL语法错误）
        Map<Long, RoomDO> roomMap = new HashMap<>();
        if (!roomIds.isEmpty()) {
            List<RoomDO> rooms = roomMapper.selectBatchIds(roomIds);
            roomMap = rooms.stream()
                    .collect(Collectors.toMap(RoomDO::getId, r -> r));
        }
        
        // 收集单元ID：从roomMap中获取 + 床位直接挂载在UNIT的parentId
        Set<Long> unitIds = roomMap.values().stream()
                .map(RoomDO::getUnitId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        beds.stream().filter(b -> "UNIT".equals(b.getParentType()) && b.getParentId() != null).map(BedDO::getParentId).forEach(unitIds::add);
        
        // 查询单元信息（防止空集合导致SQL语法错误）
        Map<Long, UnitDO> unitMap = new HashMap<>();
        if (!unitIds.isEmpty()) {
            List<UnitDO> units = unitMapper.selectBatchIds(unitIds);
            unitMap = units.stream()
                    .collect(Collectors.toMap(UnitDO::getId, u -> u));
        }
        
        // 收集楼栋ID：从unitMap中获取 + 床位直接挂载在BUILDING的parentId
        Set<Long> buildingIds = unitMap.values().stream()
                .map(UnitDO::getBuildingId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        beds.stream().filter(b -> "BUILDING".equals(b.getParentType()) && b.getParentId() != null).map(BedDO::getParentId).forEach(buildingIds::add);
        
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
            StringBuilder desc = new StringBuilder();
            
            // 优先使用parentType/parentId（新数据），回退到roomId（老数据）
            if ("ROOM".equals(bed.getParentType())) {
                RoomDO room = roomMap.get(bed.getParentId());
                if (room != null) {
                    UnitDO unit = unitMap.get(room.getUnitId());
                    BuildingDO building = unit != null ? buildingMap.get(unit.getBuildingId()) : null;
                    if (building != null) desc.append(building.getName());
                    if (desc.length() > 0) desc.append("/");
                    desc.append(unit != null ? unit.getName() : "");
                    if (room.getRoomNo() != null) {
                        if (desc.length() > 0) desc.append("/");
                        desc.append(room.getRoomNo());
                    }
                }
            } else if ("UNIT".equals(bed.getParentType())) {
                UnitDO unit = unitMap.get(bed.getParentId());
                if (unit != null) {
                    BuildingDO building = buildingMap.get(unit.getBuildingId());
                    if (building != null) desc.append(building.getName());
                    if (desc.length() > 0) desc.append("/");
                    desc.append(unit.getName());
                }
            } else if ("BUILDING".equals(bed.getParentType())) {
                BuildingDO building = buildingMap.get(bed.getParentId());
                if (building != null) desc.append(building.getName());
            } else if (bed.getRoomId() != null) {
                // 兼容老数据：parentType为null时，使用roomId关联
                RoomDO room = roomMap.get(bed.getRoomId());
                if (room != null) {
                    UnitDO unit = unitMap.get(room.getUnitId());
                    BuildingDO building = unit != null ? buildingMap.get(unit.getBuildingId()) : null;
                    if (building != null) desc.append(building.getName());
                    if (desc.length() > 0) desc.append("/");
                    if (unit != null) desc.append(unit.getName());
                    if (room.getRoomNo() != null) {
                        if (desc.length() > 0) desc.append("/");
                        desc.append(room.getRoomNo());
                    }
                }
            }
            
            // 如果路径为空，只显示床号
            if (desc.length() == 0) {
                bedDescMap.put(bed.getId(), bed.getBedNo() != null ? bed.getBedNo() : "");
                continue;
            }
            
            if (bed.getBedNo() != null) {
                if (desc.length() > 0) desc.append("/");
                desc.append(bed.getBedNo());
            }
            // 添加铺位位置（如果有上下铺等，不是单一床铺）
            if (bed.getPosition() != null && 
                !com.qinlan.module.fabaosi.enums.BedPositionEnum.DEFAULT.equals(bed.getPosition())) {
                String positionName = com.qinlan.module.fabaosi.enums.BedPositionEnum.getPositionName(bed.getPosition());
                if (positionName != null) {
                    if (desc.length() > 0) desc.append("/");
                    desc.append(positionName);
                }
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
        Map<Long, String> sourceMap = residents.stream()
                .collect(Collectors.toMap(ResidentDO::getId, r -> r.getSourceType() != null ? r.getSourceType() : "MANUAL"));
        for (BedOccupancyDO record : records) {
            if (record.getResidentId() != null) {
                record.setResidentName(nameMap.get(record.getResidentId()));
                record.setSourceType(sourceMap.get(record.getResidentId()));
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

    @Override
    public void temporaryLeave(Long id) {
        BedOccupancyDO occupancy = validateBedOccupancyExists(id);
        // 检查当前状态是否为“在住”
        if (!STATUS_ACTIVE.equals(occupancy.getStatus())) {
            throw new IllegalArgumentException("只有在住状态才能标记为暂时离寺");
        }
        // 更新状态为暂时离寺
        BedOccupancyDO updateDO = new BedOccupancyDO();
        updateDO.setId(id);
        updateDO.setStatus(STATUS_TEMPORARY_LEAVE);
        bedOccupancyMapper.updateById(updateDO);
    }

    @Override
    public void returnFromLeave(Long id) {
        BedOccupancyDO occupancy = validateBedOccupancyExists(id);
        // 检查当前状态是否为“暂时离寺”
        if (!STATUS_TEMPORARY_LEAVE.equals(occupancy.getStatus())) {
            throw new IllegalArgumentException("只有暂时离寺状态才能返回寺庙");
        }
        // 更新状态为在住
        BedOccupancyDO updateDO = new BedOccupancyDO();
        updateDO.setId(id);
        updateDO.setStatus(STATUS_ACTIVE);
        bedOccupancyMapper.updateById(updateDO);
    }

    @Override
    public List<Map<String, Object>> getSwapAvailableBeds(Long currentOccupancyId) {
        BedOccupancyDO currentOccupancy = validateBedOccupancyExists(currentOccupancyId);
        if (!STATUS_ACTIVE.equals(currentOccupancy.getStatus())) {
            throw new IllegalArgumentException("只有在住状态才能调换床位");
        }
        
        Long currentBedId = currentOccupancy.getBedId();
        Long currentResidentId = currentOccupancy.getResidentId();
        
        // 获取当前住户的性别
        String residentGender = "NOLIMIT";
        if (currentResidentId != null && currentResidentId > 0) {
            ResidentDO resident = residentMapper.selectById(currentResidentId);
            if (resident != null) {
                residentGender = resident.getGender();
            }
        }
        // 如果住户记录不存在或性别为空，使用当前床位的性别作为 fallback
        if (residentGender == null || "NOLIMIT".equals(residentGender)) {
            BedDO currentBed = bedMapper.selectById(currentBedId);
            if (currentBed != null && currentBed.getGender() != null) {
                residentGender = currentBed.getGender();
            }
        }
        final String finalResidentGender = residentGender;
        
        // 查询所有非停用的床位（排除当前床位）
        List<BedDO> allBeds = bedMapper.selectList(
                new LambdaQueryWrapper<BedDO>()
                        .ne(BedDO::getId, currentBedId)
                        .ne(BedDO::getStatus, BedStatusEnum.DISABLED)
        );
        
        if (allBeds.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 性别过滤：床位性别必须与当前住户匹配（NOLIMIT 的床位任何性别都可以住）
        if (!"NOLIMIT".equals(finalResidentGender)) {
            allBeds = allBeds.stream()
                    .filter(b -> "NOLIMIT".equals(b.getGender()) || finalResidentGender.equals(b.getGender()))
                    .collect(Collectors.toList());
        }
        
        if (allBeds.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 根据当前时间查询每个床位的实际占用情况
        LocalDateTime now = LocalDateTime.now();
        Set<Long> bedIds = allBeds.stream().map(BedDO::getId).collect(Collectors.toSet());
        
        // 查询当前时间在住中的占用记录：checkInTime <= now AND (checkOutTime IS NULL OR checkOutTime >= now)
        List<BedOccupancyDO> activeOccupancies = bedOccupancyMapper.selectList(
                new LambdaQueryWrapper<BedOccupancyDO>()
                        .in(BedOccupancyDO::getBedId, bedIds)
                        .eq(BedOccupancyDO::getStatus, STATUS_ACTIVE)
                        .le(BedOccupancyDO::getCheckInTime, now)
                        .and(w -> w.isNull(BedOccupancyDO::getCheckOutTime)
                                 .or().ge(BedOccupancyDO::getCheckOutTime, now))
        );
        
        // 构建床位 ID 到占用记录的映射
        Map<Long, BedOccupancyDO> bedOccupancyMap = activeOccupancies.stream()
                .collect(Collectors.toMap(BedOccupancyDO::getBedId, o -> o, (a, b) -> a));
        
        // 获取占用床位的住户信息
        Set<Long> occupiedResidentIds = activeOccupancies.stream()
                .map(BedOccupancyDO::getResidentId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> residentNameMap = new HashMap<>();
        if (!occupiedResidentIds.isEmpty()) {
            residentNameMap = residentMapper.selectBatchIds(occupiedResidentIds).stream()
                    .collect(Collectors.toMap(ResidentDO::getId, ResidentDO::getName));
        }
        
        // 构建路径描述
        Set<Long> roomIds = new HashSet<>();
        allBeds.stream().filter(b -> "ROOM".equals(b.getParentType())).map(BedDO::getParentId).filter(Objects::nonNull).forEach(roomIds::add);
        allBeds.stream().filter(b -> b.getParentType() == null && b.getRoomId() != null).map(BedDO::getRoomId).forEach(roomIds::add);
        Map<Long, RoomDO> roomMap = new HashMap<>();
        if (!roomIds.isEmpty()) {
            roomMap = roomMapper.selectBatchIds(roomIds).stream()
                    .collect(Collectors.toMap(RoomDO::getId, r -> r));
        }
        Set<Long> unitIds = roomMap.values().stream().map(RoomDO::getUnitId).filter(Objects::nonNull).collect(Collectors.toSet());
        allBeds.stream().filter(b -> "UNIT".equals(b.getParentType())).map(BedDO::getParentId).filter(Objects::nonNull).forEach(unitIds::add);
        Map<Long, UnitDO> unitMap = new HashMap<>();
        if (!unitIds.isEmpty()) {
            unitMap = unitMapper.selectBatchIds(unitIds).stream()
                    .collect(Collectors.toMap(UnitDO::getId, u -> u));
        }
        Set<Long> buildingIds = unitMap.values().stream().map(UnitDO::getBuildingId).filter(Objects::nonNull).collect(Collectors.toSet());
        allBeds.stream().filter(b -> "BUILDING".equals(b.getParentType())).map(BedDO::getParentId).filter(Objects::nonNull).forEach(buildingIds::add);
        Map<Long, BuildingDO> buildingMap = new HashMap<>();
        if (!buildingIds.isEmpty()) {
            buildingMap = buildingMapper.selectBatchIds(buildingIds).stream()
                    .collect(Collectors.toMap(BuildingDO::getId, b -> b));
        }
        
        // 构建结果：根据当前时间判断床位状态（有空闲记录=在住，否则=空闲）
        List<Map<String, Object>> result = new ArrayList<>();
        for (BedDO bed : allBeds) {
            String bedDesc = buildSwapBedPath(bed, roomMap, unitMap, buildingMap);
            BedOccupancyDO occupancy = bedOccupancyMap.get(bed.getId());
            boolean isOccupied = occupancy != null;
            
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("bedId", bed.getId());
            item.put("bedDesc", bedDesc);
            item.put("status", bed.getStatus());
            item.put("statusName", isOccupied ? "在住" : "空闲");
            item.put("residentName", isOccupied && occupancy.getResidentId() != null 
                    ? residentNameMap.getOrDefault(occupancy.getResidentId(), "未知") 
                    : null);
            item.put("gender", bed.getGender());
            result.add(item);
        }
        
        // 排序：空闲在前，已住在后
        result.sort((a, b) -> {
            boolean aVacant = "空闲".equals(a.get("statusName"));
            boolean bVacant = "空闲".equals(b.get("statusName"));
            if (aVacant && !bVacant) return -1;
            if (!aVacant && bVacant) return 1;
            return String.valueOf(a.get("bedDesc")).compareTo(String.valueOf(b.get("bedDesc")));
        });
        
        return result;
    }
    
    private String buildSwapBedPath(BedDO bed, Map<Long, RoomDO> roomMap, Map<Long, UnitDO> unitMap, Map<Long, BuildingDO> buildingMap) {
        StringBuilder desc = new StringBuilder();
        
        if ("ROOM".equals(bed.getParentType())) {
            RoomDO room = roomMap.get(bed.getParentId());
            if (room != null) {
                UnitDO unit = unitMap.get(room.getUnitId());
                if (unit != null) {
                    BuildingDO building = buildingMap.get(unit.getBuildingId());
                    if (building != null) desc.append(building.getName());
                    if (desc.length() > 0) desc.append("/");
                    desc.append(unit.getName());
                }
                if (room.getRoomNo() != null) {
                    if (desc.length() > 0) desc.append("/");
                    desc.append(room.getRoomNo());
                }
            }
        } else if ("UNIT".equals(bed.getParentType())) {
            UnitDO unit = unitMap.get(bed.getParentId());
            if (unit != null) {
                BuildingDO building = buildingMap.get(unit.getBuildingId());
                if (building != null) desc.append(building.getName());
                if (desc.length() > 0) desc.append("/");
                desc.append(unit.getName());
            }
        } else if ("BUILDING".equals(bed.getParentType())) {
            BuildingDO building = buildingMap.get(bed.getParentId());
            if (building != null) desc.append(building.getName());
        } else if (bed.getRoomId() != null) {
            // 兼容老数据：parentType为null时，使用roomId关联
            RoomDO room = roomMap.get(bed.getRoomId());
            if (room != null) {
                UnitDO unit = unitMap.get(room.getUnitId());
                if (unit != null) {
                    BuildingDO building = buildingMap.get(unit.getBuildingId());
                    if (building != null) desc.append(building.getName());
                    if (desc.length() > 0) desc.append("/");
                    desc.append(unit.getName());
                }
                if (room.getRoomNo() != null) {
                    if (desc.length() > 0) desc.append("/");
                    desc.append(room.getRoomNo());
                }
            }
        }
        
        if (bed.getBedNo() != null) {
            if (desc.length() > 0) desc.append("/");
            desc.append(bed.getBedNo());
        }
        if (bed.getPosition() != null && !BedPositionEnum.DEFAULT.equals(bed.getPosition())) {
            String positionName = BedPositionEnum.getPositionName(bed.getPosition());
            if (positionName != null) {
                if (desc.length() > 0) desc.append("/");
                desc.append(positionName);
            }
        }
        return desc.toString();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void swapBed(Long occupancyId, Long targetBedId) {
        BedOccupancyDO currentOccupancy = validateBedOccupancyExists(occupancyId);
        // 允许在住或暂离状态调换床位
        if (!STATUS_ACTIVE.equals(currentOccupancy.getStatus()) && !STATUS_TEMPORARY_LEAVE.equals(currentOccupancy.getStatus())) {
            throw new IllegalArgumentException("只有在住或暂离状态才能调换床位");
        }
        
        Long currentBedId = currentOccupancy.getBedId();
        Long currentResidentId = currentOccupancy.getResidentId();
        
        // 验证目标床位存在
        BedDO targetBed = bedMapper.selectById(targetBedId);
        if (targetBed == null) {
            throw new IllegalArgumentException("目标床位不存在");
        }
        if (targetBed.getId().equals(currentBedId)) {
            throw new IllegalArgumentException("不能调换到当前床位");
        }
        
        // 目标床位必须是空闲或已入住
        if (!BedStatusEnum.isVacant(targetBed.getStatus()) && !BedStatusEnum.isOccupied(targetBed.getStatus())) {
            throw new IllegalArgumentException("目标床位状态不允许调换");
        }
        
        // 验证性别匹配
        if (currentResidentId != null) {
            ResidentDO currentResident = residentMapper.selectById(currentResidentId);
            if (currentResident != null && !"NOLIMIT".equals(targetBed.getGender())) {
                if (!targetBed.getGender().equals(currentResident.getGender())) {
                    throw new IllegalArgumentException("目标床位性别限制不匹配");
                }
            }
        }
        
        BedDO currentBed = bedMapper.selectById(currentBedId);
        
        if (BedStatusEnum.isVacant(targetBed.getStatus())) {
            // 情况1：目标床位空闲，直接搬过去
            // 更新当前床位为空闲
            bedMapper.update(new LambdaUpdateWrapper<BedDO>()
                    .eq(BedDO::getId, currentBedId)
                    .set(BedDO::getStatus, BedStatusEnum.VACANT)
                    .set(BedDO::getCurrentResidentId, null)
                    .set(BedDO::getCurrentCheckInTime, null)
                    .set(BedDO::getExpectedCheckOutTime, null));
            
            // 更新目标床位为已入住
            bedMapper.update(new LambdaUpdateWrapper<BedDO>()
                    .eq(BedDO::getId, targetBedId)
                    .set(BedDO::getStatus, BedStatusEnum.OCCUPIED)
                    .set(BedDO::getCurrentResidentId, currentResidentId)
                    .set(BedDO::getCurrentCheckInTime, java.time.LocalDateTime.now()));
            
            // 更新占用记录的床位ID
            currentOccupancy.setBedId(targetBedId);
            bedOccupancyMapper.updateById(currentOccupancy);
            
        } else {
            // 情况 2：目标床位有人住，交换
            // 查找目标床位的占用记录（取最新的一条）
            BedOccupancyDO targetOccupancy = bedOccupancyMapper.selectOne(
                    new LambdaQueryWrapper<BedOccupancyDO>()
                            .eq(BedOccupancyDO::getBedId, targetBedId)
                            .eq(BedOccupancyDO::getStatus, STATUS_ACTIVE)
                            .orderByDesc(BedOccupancyDO::getCreateTime)
                            .last("LIMIT 1")
            );
            if (targetOccupancy == null) {
                throw new IllegalArgumentException("目标床位占用记录不存在");
            }
            Long targetResidentId = targetOccupancy.getResidentId();
            
            // 交换床位上的住户ID
            bedMapper.update(new LambdaUpdateWrapper<BedDO>()
                    .eq(BedDO::getId, currentBedId)
                    .set(BedDO::getCurrentResidentId, targetResidentId));
            
            bedMapper.update(new LambdaUpdateWrapper<BedDO>()
                    .eq(BedDO::getId, targetBedId)
                    .set(BedDO::getCurrentResidentId, currentResidentId));
            
            // 交换占用记录的床位ID
            currentOccupancy.setBedId(targetBedId);
            bedOccupancyMapper.updateById(currentOccupancy);
            
            targetOccupancy.setBedId(currentBedId);
            bedOccupancyMapper.updateById(targetOccupancy);
        }
    }

}
