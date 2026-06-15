package com.qinlan.module.fabaosi.service.accommodation.roombusiness;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roombusiness.DailyStatsSummaryVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roombusiness.RoomBusinessDetailVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.*;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.*;
import com.qinlan.module.fabaosi.enums.BedOccupancyStatusEnum;
import com.qinlan.module.fabaosi.enums.BedParentTypeEnum;
import com.qinlan.module.fabaosi.enums.BedPositionEnum;
import com.qinlan.module.fabaosi.enums.BedStatusEnum;
import com.qinlan.module.fabaosi.enums.GenderEnum;
import com.qinlan.module.fabaosi.enums.RoomStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 房间业务管理 Service 实现
 */
@Slf4j
@Service
@Validated
public class RoomBusinessServiceImpl implements RoomBusinessService {

    @Resource
    private RoomMapper roomMapper;
    @Resource
    private BedMapper bedMapper;
    @Resource
    private BedOccupancyMapper bedOccupancyMapper;
    @Resource
    private ResidentMapper residentMapper;
    @Resource
    private UnitMapper unitMapper;
    @Resource
    private BuildingMapper buildingMapper;
    @Resource
    private RoomTypeMapper roomTypeMapper;
    @Resource
    private RoomDailySnapshotMapper snapshotMapper;
    @Resource
    private DailyStatsSummaryMapper summaryMapper;

    @Override
    public List<DailyStatsSummaryVO> getMonthlyStats(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();

        // 从汇总表读取历史数据
        List<DailyStatsSummaryDO> summaries = summaryMapper.selectListByDateRange(startDate, endDate);
        Map<LocalDate, DailyStatsSummaryDO> summaryMap = summaries.stream()
                .collect(Collectors.toMap(DailyStatsSummaryDO::getStatsDate, s -> s));

        List<DailyStatsSummaryVO> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            if (d.equals(today)) {
                // 今天：实时计算
                result.add(computeRealtimeStats(today));
            } else if (summaryMap.containsKey(d)) {
                // 有历史快照
                result.add(convertToVO(summaryMap.get(d)));
            } else {
                // 无数据（未来或未生成快照的日期）
                result.add(DailyStatsSummaryVO.builder()
                        .date(d)
                        .totalRooms(0).occupiedRooms(0).dirtyRooms(0).vacantRooms(0).reservedRooms(0)
                        .totalBeds(0).occupiedBeds(0).dirtyBeds(0).vacantBeds(0).reservedBeds(0)
                        .totalPeople(0).maleMonkCount(0).femaleMonkCount(0).maleLaityCount(0).femaleLaityCount(0)
                        .build());
            }
        }
        return result;
    }

    @Override
    public DailyStatsSummaryVO getDailyStats(LocalDate date) {
        if (date.equals(LocalDate.now())) {
            return computeRealtimeStats(date);
        }
        DailyStatsSummaryDO summary = summaryMapper.selectByDate(date);
        if (summary != null) {
            return convertToVO(summary);
        }
        return DailyStatsSummaryVO.builder()
                .date(date)
                .totalRooms(0).occupiedRooms(0).dirtyRooms(0).vacantRooms(0).reservedRooms(0)
                .totalBeds(0).occupiedBeds(0).dirtyBeds(0).vacantBeds(0).reservedBeds(0)
                .totalPeople(0).maleMonkCount(0).femaleMonkCount(0).maleLaityCount(0).femaleLaityCount(0)
                .build();
    }

    @Override
    public List<RoomBusinessDetailVO> getRoomListByDate(LocalDate date, String status) {
        // 查询所有床位
        List<BedDO> allBeds = bedMapper.selectList(new LambdaQueryWrapper<>());
        log.info("[房间业务] 查询到床位总数: {}", allBeds != null ? allBeds.size() : 0);
        if (CollUtil.isEmpty(allBeds)) {
            return Collections.emptyList();
        }

        // 查询所有在住住户信息
        Set<Long> residentIds = allBeds.stream()
                .filter(b -> b.getCurrentResidentId() != null)
                .map(BedDO::getCurrentResidentId)
                .collect(Collectors.toSet());
        Map<Long, ResidentDO> residentMap = new HashMap<>();
        if (!residentIds.isEmpty()) {
            List<ResidentDO> residents = residentMapper.selectListByIds(residentIds);
            residentMap = residents.stream().collect(Collectors.toMap(ResidentDO::getId, r -> r, (a, b) -> a));
        }

        // 预加载层级信息
        List<UnitDO> allUnits = unitMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, UnitDO> unitMap = allUnits.stream().collect(Collectors.toMap(UnitDO::getId, u -> u));
        List<BuildingDO> allBuildings = buildingMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, BuildingDO> buildingMap = allBuildings.stream().collect(Collectors.toMap(BuildingDO::getId, b -> b));
        List<RoomDO> allRooms = roomMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, RoomDO> roomMap = allRooms.stream().collect(Collectors.toMap(RoomDO::getId, r -> r));

        // 按挂载节点分组床位
        Map<String, List<BedDO>> nodeBedsMap = groupBedsByNode(allBeds);
        log.info("[房间业务] 挂载节点数: {}", nodeBedsMap.size());

        List<RoomBusinessDetailVO> result = new ArrayList<>();
        int skippedByStatus = 0;
        
        // 用于保存排序信息的列表
        List<RoomWithSort> roomWithSortList = new ArrayList<>();
        
        for (Map.Entry<String, List<BedDO>> entry : nodeBedsMap.entrySet()) {
            String nodeKey = entry.getKey();
            List<BedDO> beds = entry.getValue();
            
            // 排除停用的床位
            List<BedDO> activeBeds = beds.stream()
                    .filter(b -> !BedStatusEnum.isDisabled(b.getStatus()))
                    .collect(Collectors.toList());

            if (activeBeds.isEmpty()) {
                continue;
            }

            String roomStatus = computeRoomStatusFromBeds(activeBeds);

            // 按状态过滤
            if (StrUtil.isNotBlank(status)) {
                boolean hasMatchingBed = activeBeds.stream()
                        .anyMatch(bed -> status.equals(bed.getStatus()));
                if (!hasMatchingBed) {
                    skippedByStatus++;
                    continue;
                }
            }

            // 解析节点信息（nodeKey格式：TYPE:ID）
            String[] parts = nodeKey.split(":");
            String parentType = parts[0];
            Long parentId = Long.parseLong(parts[1]);
            
            // 获取节点名称、性别和路径
            String nodeName = "";
            String nodeGender = null;
            String fullPath = "";
            
            // 用于排序的字段
            Integer buildingSort = Integer.MAX_VALUE;
            Integer unitSort = Integer.MAX_VALUE;
            Integer roomSort = Integer.MAX_VALUE;
            
            switch (parentType) {
                case "BUILDING":
                    BuildingDO building = buildingMap.get(parentId);
                    log.info("[房间业务-调试] BUILDING parent_id={}, buildingMap中包含={}, building对象={}", 
                            parentId, buildingMap.containsKey(parentId), building);
                    if (building != null) {
                        nodeName = building.getName();
                        nodeGender = building.getGender();
                        fullPath = building.getName();
                        buildingSort = building.getSort() != null ? building.getSort() : Integer.MAX_VALUE;
                    } else {
                        log.warn("[房间业务-错误] 找不到BUILDING id={}", parentId);
                    }
                    break;
                case "UNIT":
                    UnitDO unit = unitMap.get(parentId);
                    if (unit != null) {
                        nodeName = unit.getName();
                        nodeGender = unit.getGender();
                        BuildingDO parentBuilding = buildingMap.get(unit.getBuildingId());
                        fullPath = (parentBuilding != null ? parentBuilding.getName() : "") + " > " + unit.getName();
                        buildingSort = parentBuilding != null && parentBuilding.getSort() != null ? parentBuilding.getSort() : Integer.MAX_VALUE;
                        unitSort = unit.getSort() != null ? unit.getSort() : Integer.MAX_VALUE;
                    }
                    break;
                case "ROOM":
                    RoomDO room = roomMap.get(parentId);
                    if (room != null) {
                        nodeName = room.getRoomNo();
                        nodeGender = room.getGender();
                        fullPath = computeRoomPath(room, unitMap, buildingMap);
                        roomSort = room.getSort() != null ? room.getSort() : Integer.MAX_VALUE;
                        
                        // 获取单元和楼栋的排序号
                        if (room.getUnitId() != null) {
                            UnitDO parentUnit = unitMap.get(room.getUnitId());
                            if (parentUnit != null) {
                                unitSort = parentUnit.getSort() != null ? parentUnit.getSort() : Integer.MAX_VALUE;
                                BuildingDO parentBuilding = buildingMap.get(parentUnit.getBuildingId());
                                if (parentBuilding != null) {
                                    buildingSort = parentBuilding.getSort() != null ? parentBuilding.getSort() : Integer.MAX_VALUE;
                                }
                            }
                        }
                    }
                    break;
            }
            
            log.info("[房间业务] {}[{}] 性别:{} 状态:{} 床位数:{}", 
                    parentType, nodeName, nodeGender, roomStatus, activeBeds.size());

            // 统计各状态床位数
            int occupied = 0, dirty = 0, vacant = 0, reserved = 0;
            for (BedDO bed : activeBeds) {
                switch (bed.getStatus()) {
                    case BedStatusEnum.OCCUPIED: occupied++; break;
                    case BedStatusEnum.DIRTY: dirty++; break;
                    case BedStatusEnum.RESERVED: reserved++; break;
                    default: vacant++; break;
                }
            }

            // 构建床位详情列表
            List<RoomBusinessDetailVO.BedDetailVO> bedDetails = new ArrayList<>();
            for (BedDO bed : activeBeds) {
                RoomBusinessDetailVO.BedDetailVO.BedDetailVOBuilder bedBuilder = RoomBusinessDetailVO.BedDetailVO.builder()
                        .bedId(bed.getId())
                        .bedNo(bed.getBedNo())
                        .position(bed.getPosition())
                        .positionName(BedPositionEnum.getPositionName(bed.getPosition()))
                        .status(bed.getStatus())
                        .statusName(BedStatusEnum.getStatusName(bed.getStatus()));

                if (bed.getCurrentResidentId() != null) {
                    ResidentDO resident = residentMap.get(bed.getCurrentResidentId());
                    if (resident != null) {
                        bedBuilder.residentId(resident.getId())
                                .residentName(resident.getName())
                                .residentCategory(resident.getCategory())
                                .residentGender(resident.getGender());
                    }
                }
                bedDetails.add(bedBuilder.build());
            }

            RoomBusinessDetailVO.RoomBusinessDetailVOBuilder voBuilder = RoomBusinessDetailVO.builder()
                    .roomId(parentId)
                    .roomNo(nodeName)
                    .fullPath(fullPath)
                    .roomStatus(roomStatus)
                    .roomStatusName(RoomStatusEnum.getStatusName(roomStatus))
                    .roomGender(nodeGender)
                    .roomGenderName(GenderEnum.getGenderName(nodeGender))
                    .totalBeds(activeBeds.size())
                    .occupiedBeds(occupied)
                    .dirtyBeds(dirty)
                    .vacantBeds(vacant)
                    .reservedBeds(reserved)
                    .residentCount(occupied)
                    .beds(bedDetails);
            
            // 将排序信息存储到VO中（使用扩展字段或临时方案）
            // 这里我们使用一个临时的方式：在构建VO后添加到result，然后排序
            RoomBusinessDetailVO vo = voBuilder.build();
            
            // 保存排序信息
            roomWithSortList.add(new RoomWithSort(vo, nodeGender, buildingSort, unitSort, roomSort));
        }
        
        log.info("[房间业务] 统计 - 总节点:{}, 包含节点:{}, 状态过滤跳过:{}", 
                nodeBedsMap.size(), result.size(), skippedByStatus);

        // 排序：先按性别（女->男->不限），再按楼栋排序号，再按单元排序号，最后按房间排序号
        roomWithSortList.sort((r1, r2) -> {
            // 1. 按性别排序：WOMAN -> MAN -> NOLIMIT
            int genderCompare = compareGender(r1.gender, r2.gender);
            if (genderCompare != 0) {
                return genderCompare;
            }
            
            // 2. 按楼栋排序号排序
            int buildingCompare = compareSort(r1.buildingSort, r2.buildingSort);
            if (buildingCompare != 0) {
                return buildingCompare;
            }
            
            // 3. 按单元排序号排序
            int unitCompare = compareSort(r1.unitSort, r2.unitSort);
            if (unitCompare != 0) {
                return unitCompare;
            }
            
            // 4. 按房间排序号排序
            return compareSort(r1.roomSort, r2.roomSort);
        });
        
        // 提取排序后的VO列表
        for (RoomWithSort roomWithSort : roomWithSortList) {
            result.add(roomWithSort.vo);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkOutBed(Long bedId) {
        BedDO bed = bedMapper.selectById(bedId);
        if (bed == null) {
            throw exception(BED_NOT_EXISTS);
        }
        if (!BedStatusEnum.isOccupied(bed.getStatus())) {
            throw exception(BED_NOT_OCCUPIED);
        }
        // 更新床位状态为 DIRTY（而非 VACANT）
        bedMapper.update(new LambdaUpdateWrapper<BedDO>()
                .eq(BedDO::getId, bedId)
                .set(BedDO::getStatus, BedStatusEnum.DIRTY)
                .set(BedDO::getCurrentResidentId, null)
                .set(BedDO::getCurrentCheckInTime, null)
                .set(BedDO::getExpectedCheckOutTime, null));
        // 更新占用记录
        bedOccupancyMapper.updateActiveToCheckedOut(bedId, LocalDateTime.now(), "房间业务管理退房");
        log.info("房间业务管理-退房: bedId={}", bedId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markBedCleaned(Long bedId) {
        BedDO bed = bedMapper.selectById(bedId);
        if (bed == null) {
            throw exception(BED_NOT_EXISTS);
        }
        if (!BedStatusEnum.isDirty(bed.getStatus())) {
            throw exception(BED_STATUS_ERROR);
        }
        // 更新床位状态为 VACANT
        bedMapper.update(new LambdaUpdateWrapper<BedDO>()
                .eq(BedDO::getId, bedId)
                .set(BedDO::getStatus, BedStatusEnum.VACANT));
        log.info("房间业务管理-打扫完成: bedId={}", bedId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkInBed(Long bedId, Long residentId) {
        BedDO bed = bedMapper.selectById(bedId);
        if (bed == null) {
            throw exception(BED_NOT_EXISTS);
        }
        if (!BedStatusEnum.isVacant(bed.getStatus())) {
            throw exception(BED_ALREADY_OCCUPIED);
        }
        // 更新床位状态
        bedMapper.update(new LambdaUpdateWrapper<BedDO>()
                .eq(BedDO::getId, bedId)
                .set(BedDO::getStatus, BedStatusEnum.OCCUPIED)
                .set(BedDO::getCurrentResidentId, residentId)
                .set(BedDO::getCurrentCheckInTime, LocalDateTime.now()));
        // 创建占用记录
        BedOccupancyDO occupancy = BedOccupancyDO.builder()
                .bedId(bedId)
                .residentId(residentId)
                .checkInTime(LocalDateTime.now())
                .status(BedOccupancyStatusEnum.ACTIVE)
                .build();
        bedOccupancyMapper.insert(occupancy);
        log.info("房间业务管理-入住: bedId={}, residentId={}", bedId, residentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReservation(Long bedId) {
        BedDO bed = bedMapper.selectById(bedId);
        if (bed == null) {
            throw exception(BED_NOT_EXISTS);
        }
        if (!BedStatusEnum.isReserved(bed.getStatus())) {
            throw exception(BED_STATUS_ERROR);
        }
        // 退订：恢复为空闲
        bedMapper.update(new LambdaUpdateWrapper<BedDO>()
                .eq(BedDO::getId, bedId)
                .set(BedDO::getStatus, BedStatusEnum.VACANT)
                .set(BedDO::getCurrentResidentId, null)
                .set(BedDO::getCurrentCheckInTime, null)
                .set(BedDO::getExpectedCheckOutTime, null));
        log.info("房间业务管理-退订: bedId={}", bedId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reservedCheckIn(Long bedId) {
        BedDO bed = bedMapper.selectById(bedId);
        if (bed == null) {
            throw exception(BED_NOT_EXISTS);
        }
        if (!BedStatusEnum.isReserved(bed.getStatus())) {
            throw exception(BED_STATUS_ERROR);
        }
        Long residentId = bed.getCurrentResidentId();
        // 更新为已入住
        bedMapper.update(new LambdaUpdateWrapper<BedDO>()
                .eq(BedDO::getId, bedId)
                .set(BedDO::getStatus, BedStatusEnum.OCCUPIED)
                .set(BedDO::getCurrentCheckInTime, LocalDateTime.now()));
        // 创建占用记录
        if (residentId != null) {
            BedOccupancyDO occupancy = BedOccupancyDO.builder()
                    .bedId(bedId)
                    .residentId(residentId)
                    .checkInTime(LocalDateTime.now())
                    .status(BedOccupancyStatusEnum.ACTIVE)
                    .build();
            bedOccupancyMapper.insert(occupancy);
        }
        log.info("房间业务管理-预订入住: bedId={}, residentId={}", bedId, residentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateDailySnapshot(LocalDate date) {
        log.info("开始生成房间每日快照: date={}", date);
        // 不再需要先删除——改用 ON DUPLICATE KEY UPDATE 自动更新已有数据
        
        // 查询所有床位
        List<BedDO> allBeds = bedMapper.selectList(new LambdaQueryWrapper<>());
        if (CollUtil.isEmpty(allBeds)) {
            log.info("没有床位数据，跳过快照生成");
            return;
        }

        // 按挂载节点分组
        Map<String, List<BedDO>> nodeBedsMap = groupBedsByNode(allBeds);

        int totalNodes = 0, occupiedNodes = 0, dirtyNodes = 0, vacantNodes = 0, reservedNodes = 0;
        
        // 床位统计 ✨ 新增
        int totalBeds = 0, occupiedBeds = 0, dirtyBeds = 0, vacantBeds = 0, reservedBeds = 0;

        for (Map.Entry<String, List<BedDO>> entry : nodeBedsMap.entrySet()) {
            List<BedDO> beds = entry.getValue();
            List<BedDO> activeBeds = beds.stream()
                    .filter(b -> !BedStatusEnum.isDisabled(b.getStatus()))
                    .collect(Collectors.toList());

            if (activeBeds.isEmpty()) continue;
            totalNodes++;

            String nodeStatus = computeRoomStatusFromBeds(activeBeds);
            int occupied = 0, dirty = 0, vacant = 0, reserved = 0;
            for (BedDO bed : activeBeds) {
                switch (bed.getStatus()) {
                    case BedStatusEnum.OCCUPIED: occupied++; break;
                    case BedStatusEnum.DIRTY: dirty++; break;
                    case BedStatusEnum.RESERVED: reserved++; break;
                    default: vacant++; break;
                }
            }

            switch (nodeStatus) {
                case RoomStatusEnum.OCCUPIED: occupiedNodes++; break;
                case RoomStatusEnum.DIRTY: dirtyNodes++; break;
                case RoomStatusEnum.RESERVED: reservedNodes++; break;
                default: vacantNodes++; break;
            }
            
            // 累计床位统计 ✨ 新增
            totalBeds += activeBeds.size();
            occupiedBeds += occupied;
            dirtyBeds += dirty;
            vacantBeds += vacant;
            reservedBeds += reserved;

            // 写入节点快照
            String[] parts = entry.getKey().split(":");
            String parentType = parts[0];
            Long parentId = Long.parseLong(parts[1]);
            
            RoomDailySnapshotDO snapshot = RoomDailySnapshotDO.builder()
                    .snapshotDate(date)
                    .roomId(parentId)
                    .roomStatus(nodeStatus)
                    .totalBeds(activeBeds.size())
                    .occupiedBeds(occupied)
                    .dirtyBeds(dirty)
                    .vacantBeds(vacant)
                    .reservedBeds(reserved)
                    .residentCount(occupied)
                    .build();
            // 使用 upsert：存在则更新，不存在则插入
            snapshotMapper.upsert(snapshot);
        }

        // 计算人数统计
        int[] peopleCounts = computePeopleCounts();

        // 写入汇总——使用 upsert：存在则更新，不存在则插入
        DailyStatsSummaryDO summary = DailyStatsSummaryDO.builder()
                .statsDate(date)
                .totalRooms(totalNodes)
                .occupiedRooms(occupiedNodes)
                .dirtyRooms(dirtyNodes)
                .vacantRooms(vacantNodes)
                .reservedRooms(reservedNodes)
                .totalBeds(totalBeds)
                .occupiedBeds(occupiedBeds)
                .dirtyBeds(dirtyBeds)
                .vacantBeds(vacantBeds)
                .reservedBeds(reservedBeds)
                .totalPeople(peopleCounts[0])
                .maleMonkCount(peopleCounts[1])
                .femaleMonkCount(peopleCounts[2])
                .maleLaityCount(peopleCounts[3])
                .femaleLaityCount(peopleCounts[4])
                .build();
        summaryMapper.upsert(summary);

        log.info("房间每日快照生成完成: date={}, totalNodes={}, totalBeds={}, people={}", date, totalNodes, totalBeds, peopleCounts[0]);
    }

    @Override
    public String computeRoomStatus(Long roomId) {
        List<BedDO> beds = bedMapper.selectList(new LambdaQueryWrapper<BedDO>()
                .eq(BedDO::getRoomId, roomId)
                .ne(BedDO::getStatus, BedStatusEnum.DISABLED));
        if (CollUtil.isEmpty(beds)) {
            return RoomStatusEnum.VACANT;
        }
        return computeRoomStatusFromBeds(beds);
    }

    // ===================== 内部方法 =====================

    /**
     * 将床位按挂载节点分组（支持BUILDING/UNIT/ROOM三种类型）
     */
    private Map<String, List<BedDO>> groupBedsByNode(List<BedDO> allBeds) {
        Map<String, List<BedDO>> map = new HashMap<>();
        for (BedDO bed : allBeds) {
            // nodeKey格式: "TYPE:ID"
            String nodeKey = bed.getParentType() + ":" + bed.getParentId();
            map.computeIfAbsent(nodeKey, k -> new ArrayList<>()).add(bed);
        }
        return map;
    }

    /**
     * 将床位按房间ID分组
     * 处理三种关联方式：
     * 1. roomId 直接关联
     * 2. parentType=ROOM 的 parentId
     * 3. parentType=UNIT/BUILDING 的床位，需要查找该层级下的所有房间
     */
    private Map<Long, List<BedDO>> groupBedsByRoom(List<BedDO> allBeds) {
        Map<Long, List<BedDO>> map = new HashMap<>();
        
        for (BedDO bed : allBeds) {
            Long effectiveRoomId = null;
            
            // 优先级1: 直接使用 roomId
            if (bed.getRoomId() != null) {
                effectiveRoomId = bed.getRoomId();
            }
            // 优先级2: parentType=ROOM 的 parentId
            else if (BedParentTypeEnum.isRoom(bed.getParentType())) {
                effectiveRoomId = bed.getParentId();
            }
            // 优先级3: parentType=UNIT/BUILDING 的床位，需要找到该层级下的所有房间
            // 这种床位的gender继承自UNIT/BUILDING，应该分配给该层级下的所有房间
            else if (BedParentTypeEnum.isUnit(bed.getParentType()) || BedParentTypeEnum.isBuilding(bed.getParentType())) {
                // 这种床位不直接关联到某个具体房间，暂时跳过
                // 如果需要处理，需要根据业务逻辑决定分配规则
                continue;
            }
            
            if (effectiveRoomId != null) {
                map.computeIfAbsent(effectiveRoomId, k -> new ArrayList<>()).add(bed);
            }
        }
        return map;
    }

    /**
     * 根据床位列表计算房间状态
     * 优先级：DIRTY > OCCUPIED > RESERVED > VACANT
     */
    private String computeRoomStatusFromBeds(List<BedDO> beds) {
        if (CollUtil.isEmpty(beds)) {
            return RoomStatusEnum.VACANT;
        }

        boolean hasDirty = false;
        boolean hasVacant = false;
        boolean hasReserved = false;
        boolean allOccupied = true;

        for (BedDO bed : beds) {
            String s = bed.getStatus();
            if (BedStatusEnum.isDirty(s)) {
                hasDirty = true;
                allOccupied = false;
            } else if (BedStatusEnum.isVacant(s)) {
                hasVacant = true;
                allOccupied = false;
            } else if (BedStatusEnum.isReserved(s)) {
                hasReserved = true;
                allOccupied = false;
            }
            // OCCUPIED does not change allOccupied
        }

        // 优先级判定
        if (hasDirty) return RoomStatusEnum.DIRTY;
        if (allOccupied) return RoomStatusEnum.OCCUPIED;
        if (!hasVacant && hasReserved) return RoomStatusEnum.RESERVED; // 全部为 OCCUPIED 或 RESERVED
        return RoomStatusEnum.VACANT;
    }

    /**
     * 实时计算今天的统计数据
     */
    private DailyStatsSummaryVO computeRealtimeStats(LocalDate date) {
        // 查询所有床位
        List<BedDO> allBeds = bedMapper.selectList(new LambdaQueryWrapper<>());
        if (CollUtil.isEmpty(allBeds)) {
            return DailyStatsSummaryVO.builder()
                    .date(date)
                    .totalRooms(0).occupiedRooms(0).dirtyRooms(0).vacantRooms(0).reservedRooms(0)
                    .totalBeds(0).occupiedBeds(0).dirtyBeds(0).vacantBeds(0).reservedBeds(0)
                    .totalPeople(0).maleMonkCount(0).femaleMonkCount(0).maleLaityCount(0).femaleLaityCount(0)
                    .build();
        }

        // 按挂载节点分组
        Map<String, List<BedDO>> nodeBedsMap = groupBedsByNode(allBeds);

        int totalNodes = 0, occupiedNodes = 0, dirtyNodes = 0, vacantNodes = 0, reservedNodes = 0;
        
        // 床位统计 ✨ 新增
        int totalBeds = 0, occupiedBeds = 0, dirtyBeds = 0, vacantBeds = 0, reservedBeds = 0;

        for (Map.Entry<String, List<BedDO>> entry : nodeBedsMap.entrySet()) {
            List<BedDO> beds = entry.getValue();
            List<BedDO> activeBeds = beds.stream()
                    .filter(b -> !BedStatusEnum.isDisabled(b.getStatus()))
                    .collect(Collectors.toList());
            if (activeBeds.isEmpty()) continue;
            totalNodes++;

            String nodeStatus = computeRoomStatusFromBeds(activeBeds);
            switch (nodeStatus) {
                case RoomStatusEnum.OCCUPIED: occupiedNodes++; break;
                case RoomStatusEnum.DIRTY: dirtyNodes++; break;
                case RoomStatusEnum.RESERVED: reservedNodes++; break;
                default: vacantNodes++; break;
            }
            
            // 统计床位 ✨ 新增
            for (BedDO bed : activeBeds) {
                totalBeds++;
                if (BedStatusEnum.isOccupied(bed.getStatus())) {
                    occupiedBeds++;
                } else if (BedStatusEnum.isDirty(bed.getStatus())) {
                    dirtyBeds++;
                } else if (BedStatusEnum.isVacant(bed.getStatus())) {
                    vacantBeds++;
                } else if (BedStatusEnum.isReserved(bed.getStatus())) {
                    reservedBeds++;
                }
            }
        }

        int[] peopleCounts = computePeopleCounts();

        return DailyStatsSummaryVO.builder()
                .date(date)
                .totalRooms(totalNodes)
                .occupiedRooms(occupiedNodes)
                .dirtyRooms(dirtyNodes)
                .vacantRooms(vacantNodes)
                .reservedRooms(reservedNodes)
                .totalBeds(totalBeds)
                .occupiedBeds(occupiedBeds)
                .dirtyBeds(dirtyBeds)
                .vacantBeds(vacantBeds)
                .reservedBeds(reservedBeds)
                .totalPeople(peopleCounts[0])
                .maleMonkCount(peopleCounts[1])
                .femaleMonkCount(peopleCounts[2])
                .maleLaityCount(peopleCounts[3])
                .femaleLaityCount(peopleCounts[4])
                .build();
    }

    /**
     * 计算当前在住人数分类统计
     * 返回: [总人数, 出家男, 出家女, 在家男, 在家女]
     * 统计范围：OCCUPIED（在住）和 RESERVED（已预定并分配了住户）的床位
     */
    private int[] computePeopleCounts() {
        // 查询所有当前有住户的床位（OCCUPIED 或 RESERVED 状态）
        List<BedDO> occupiedBeds = bedMapper.selectList(new LambdaQueryWrapper<BedDO>()
                .in(BedDO::getStatus, BedStatusEnum.OCCUPIED, BedStatusEnum.RESERVED)
                .isNotNull(BedDO::getCurrentResidentId));

        if (CollUtil.isEmpty(occupiedBeds)) {
            return new int[]{0, 0, 0, 0, 0};
        }

        Set<Long> residentIds = occupiedBeds.stream()
                .map(BedDO::getCurrentResidentId)
                .collect(Collectors.toSet());
        List<ResidentDO> residents = residentMapper.selectListByIds(residentIds);

        int total = residents.size();
        int maleMonk = 0, femaleMonk = 0, maleLaity = 0, femaleLaity = 0;

        for (ResidentDO r : residents) {
            boolean isFashi = "fashi".equals(r.getCategory());
            boolean isMale = "MAN".equalsIgnoreCase(r.getGender());
            boolean isFemale = "WOMAN".equalsIgnoreCase(r.getGender());

            if (isFashi && isMale) maleMonk++;
            else if (isFashi && isFemale) femaleMonk++;
            else if (!isFashi && isMale) maleLaity++;
            else if (!isFashi && isFemale) femaleLaity++;
        }

        return new int[]{total, maleMonk, femaleMonk, maleLaity, femaleLaity};
    }

    /**
     * 计算房间路径（楼栋/单元/房号）
     */
    private String computeRoomPath(RoomDO room, Map<Long, UnitDO> unitMap, Map<Long, BuildingDO> buildingMap) {
        List<String> parts = new ArrayList<>();
        if (room.getUnitId() != null) {
            UnitDO unit = unitMap.get(room.getUnitId());
            if (unit != null) {
                BuildingDO building = buildingMap.get(unit.getBuildingId());
                if (building != null) {
                    parts.add(building.getName());
                }
                parts.add(unit.getName());
            }
        }
        parts.add(room.getRoomNo());
        return String.join("/", parts);
    }

    private DailyStatsSummaryVO convertToVO(DailyStatsSummaryDO entity) {
        return DailyStatsSummaryVO.builder()
                .date(entity.getStatsDate())
                .totalRooms(entity.getTotalRooms())
                .occupiedRooms(entity.getOccupiedRooms())
                .dirtyRooms(entity.getDirtyRooms())
                .vacantRooms(entity.getVacantRooms())
                .reservedRooms(entity.getReservedRooms())
                .totalBeds(entity.getTotalBeds())
                .occupiedBeds(entity.getOccupiedBeds())
                .dirtyBeds(entity.getDirtyBeds())
                .vacantBeds(entity.getVacantBeds())
                .reservedBeds(entity.getReservedBeds())
                .totalPeople(entity.getTotalPeople())
                .maleMonkCount(entity.getMaleMonkCount())
                .femaleMonkCount(entity.getFemaleMonkCount())
                .maleLaityCount(entity.getMaleLaityCount())
                .femaleLaityCount(entity.getFemaleLaityCount())
                .build();
    }

    /**
     * 房间带排序信息的包装类
     */
    private static class RoomWithSort {
        RoomBusinessDetailVO vo;
        String gender;
        Integer buildingSort;
        Integer unitSort;
        Integer roomSort;

        RoomWithSort(RoomBusinessDetailVO vo, String gender, Integer buildingSort, Integer unitSort, Integer roomSort) {
            this.vo = vo;
            this.gender = gender;
            this.buildingSort = buildingSort;
            this.unitSort = unitSort;
            this.roomSort = roomSort;
        }
    }

    /**
     * 比较性别顺序：女 -> 男 -> 不限
     */
    private int compareGender(String gender1, String gender2) {
        int order1 = getGenderOrder(gender1);
        int order2 = getGenderOrder(gender2);
        return Integer.compare(order1, order2);
    }

    /**
     * 获取性别的排序顺序：WOMAN=1, MAN=2, NOLIMIT=3
     */
    private int getGenderOrder(String gender) {
        if (GenderEnum.isWoman(gender)) {
            return 1;
        } else if (GenderEnum.isMan(gender)) {
            return 2;
        } else {
            return 3; // NOLIMIT 或其他
        }
    }

    /**
     * 比较排序号（null 值排在最后）
     */
    private int compareSort(Integer sort1, Integer sort2) {
        if (sort1 == null && sort2 == null) {
            return 0;
        }
        if (sort1 == null) {
            return 1; // null 排在后面
        }
        if (sort2 == null) {
            return -1;
        }
        return Integer.compare(sort1, sort2);
    }

}
