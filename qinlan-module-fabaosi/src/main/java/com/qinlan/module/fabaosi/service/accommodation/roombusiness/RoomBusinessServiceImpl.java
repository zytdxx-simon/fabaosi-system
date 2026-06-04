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
                .totalPeople(0).maleMonkCount(0).femaleMonkCount(0).maleLaityCount(0).femaleLaityCount(0)
                .build();
    }

    @Override
    public List<RoomBusinessDetailVO> getRoomListByDate(LocalDate date, String status) {
        // 实时查询所有房间
        List<RoomDO> allRooms = roomMapper.selectList(new LambdaQueryWrapper<>());
        if (CollUtil.isEmpty(allRooms)) {
            return Collections.emptyList();
        }

        // 查询所有床位
        List<BedDO> allBeds = bedMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, List<BedDO>> roomBedsMap = groupBedsByRoom(allBeds);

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

        // 预加载层级信息用于路径计算
        List<UnitDO> allUnits = unitMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, UnitDO> unitMap = allUnits.stream().collect(Collectors.toMap(UnitDO::getId, u -> u));
        List<BuildingDO> allBuildings = buildingMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, BuildingDO> buildingMap = allBuildings.stream().collect(Collectors.toMap(BuildingDO::getId, b -> b));

        List<RoomBusinessDetailVO> result = new ArrayList<>();
        for (RoomDO room : allRooms) {
            List<BedDO> beds = roomBedsMap.getOrDefault(room.getId(), Collections.emptyList());
            // 排除停用的床位
            List<BedDO> activeBeds = beds.stream()
                    .filter(b -> !BedStatusEnum.isDisabled(b.getStatus()))
                    .collect(Collectors.toList());

            if (activeBeds.isEmpty()) {
                continue; // 没有可用床位的房间跳过
            }

            String roomStatus = computeRoomStatusFromBeds(activeBeds);

            // 按状态过滤
            if (StrUtil.isNotBlank(status) && !status.equals(roomStatus)) {
                continue;
            }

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

            // 计算房间路径
            String fullPath = computeRoomPath(room, unitMap, buildingMap);

            result.add(RoomBusinessDetailVO.builder()
                    .roomId(room.getId())
                    .roomNo(room.getRoomNo())
                    .fullPath(fullPath)
                    .roomStatus(roomStatus)
                    .roomStatusName(RoomStatusEnum.getStatusName(roomStatus))
                    .totalBeds(activeBeds.size())
                    .occupiedBeds(occupied)
                    .dirtyBeds(dirty)
                    .vacantBeds(vacant)
                    .reservedBeds(reserved)
                    .residentCount(occupied) // 在住人数 = 在住床位数
                    .beds(bedDetails)
                    .build());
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

        // 删除已有快照
        snapshotMapper.deleteByDate(date);
        summaryMapper.deleteByDate(date);

        // 查询所有房间
        List<RoomDO> allRooms = roomMapper.selectList(new LambdaQueryWrapper<>());
        List<BedDO> allBeds = bedMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, List<BedDO>> roomBedsMap = groupBedsByRoom(allBeds);

        int totalRooms = 0, occupiedRooms = 0, dirtyRooms = 0, vacantRooms = 0, reservedRooms = 0;

        for (RoomDO room : allRooms) {
            List<BedDO> beds = roomBedsMap.getOrDefault(room.getId(), Collections.emptyList());
            List<BedDO> activeBeds = beds.stream()
                    .filter(b -> !BedStatusEnum.isDisabled(b.getStatus()))
                    .collect(Collectors.toList());

            if (activeBeds.isEmpty()) continue;
            totalRooms++;

            String roomStatus = computeRoomStatusFromBeds(activeBeds);
            int occupied = 0, dirty = 0, vacant = 0, reserved = 0;
            for (BedDO bed : activeBeds) {
                switch (bed.getStatus()) {
                    case BedStatusEnum.OCCUPIED: occupied++; break;
                    case BedStatusEnum.DIRTY: dirty++; break;
                    case BedStatusEnum.RESERVED: reserved++; break;
                    default: vacant++; break;
                }
            }

            switch (roomStatus) {
                case RoomStatusEnum.OCCUPIED: occupiedRooms++; break;
                case RoomStatusEnum.DIRTY: dirtyRooms++; break;
                case RoomStatusEnum.RESERVED: reservedRooms++; break;
                default: vacantRooms++; break;
            }

            // 写入房间快照
            RoomDailySnapshotDO snapshot = RoomDailySnapshotDO.builder()
                    .snapshotDate(date)
                    .roomId(room.getId())
                    .roomStatus(roomStatus)
                    .totalBeds(activeBeds.size())
                    .occupiedBeds(occupied)
                    .dirtyBeds(dirty)
                    .vacantBeds(vacant)
                    .reservedBeds(reserved)
                    .residentCount(occupied)
                    .build();
            snapshotMapper.insert(snapshot);
        }

        // 计算人数统计
        int[] peopleCounts = computePeopleCounts();

        // 写入汇总
        DailyStatsSummaryDO summary = DailyStatsSummaryDO.builder()
                .statsDate(date)
                .totalRooms(totalRooms)
                .occupiedRooms(occupiedRooms)
                .dirtyRooms(dirtyRooms)
                .vacantRooms(vacantRooms)
                .reservedRooms(reservedRooms)
                .totalPeople(peopleCounts[0])
                .maleMonkCount(peopleCounts[1])
                .femaleMonkCount(peopleCounts[2])
                .maleLaityCount(peopleCounts[3])
                .femaleLaityCount(peopleCounts[4])
                .build();
        summaryMapper.insert(summary);

        log.info("房间每日快照生成完成: date={}, totalRooms={}, people={}", date, totalRooms, peopleCounts[0]);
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
     * 将床位按房间ID分组
     * 同时处理 roomId 和 parentType=ROOM/parentId 两种关联方式
     */
    private Map<Long, List<BedDO>> groupBedsByRoom(List<BedDO> allBeds) {
        Map<Long, List<BedDO>> map = new HashMap<>();
        for (BedDO bed : allBeds) {
            Long effectiveRoomId = bed.getRoomId();
            // 如果 roomId 为空，尝试用 parentType=ROOM 的 parentId
            if (effectiveRoomId == null && BedParentTypeEnum.isRoom(bed.getParentType())) {
                effectiveRoomId = bed.getParentId();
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
        List<RoomDO> allRooms = roomMapper.selectList(new LambdaQueryWrapper<>());
        List<BedDO> allBeds = bedMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, List<BedDO>> roomBedsMap = groupBedsByRoom(allBeds);

        int totalRooms = 0, occupiedRooms = 0, dirtyRooms = 0, vacantRooms = 0, reservedRooms = 0;

        for (RoomDO room : allRooms) {
            List<BedDO> beds = roomBedsMap.getOrDefault(room.getId(), Collections.emptyList());
            List<BedDO> activeBeds = beds.stream()
                    .filter(b -> !BedStatusEnum.isDisabled(b.getStatus()))
                    .collect(Collectors.toList());
            if (activeBeds.isEmpty()) continue;
            totalRooms++;

            String roomStatus = computeRoomStatusFromBeds(activeBeds);
            switch (roomStatus) {
                case RoomStatusEnum.OCCUPIED: occupiedRooms++; break;
                case RoomStatusEnum.DIRTY: dirtyRooms++; break;
                case RoomStatusEnum.RESERVED: reservedRooms++; break;
                default: vacantRooms++; break;
            }
        }

        int[] peopleCounts = computePeopleCounts();

        return DailyStatsSummaryVO.builder()
                .date(date)
                .totalRooms(totalRooms)
                .occupiedRooms(occupiedRooms)
                .dirtyRooms(dirtyRooms)
                .vacantRooms(vacantRooms)
                .reservedRooms(reservedRooms)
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
                .totalPeople(entity.getTotalPeople())
                .maleMonkCount(entity.getMaleMonkCount())
                .femaleMonkCount(entity.getFemaleMonkCount())
                .maleLaityCount(entity.getMaleLaityCount())
                .femaleLaityCount(entity.getFemaleLaityCount())
                .build();
    }

}
