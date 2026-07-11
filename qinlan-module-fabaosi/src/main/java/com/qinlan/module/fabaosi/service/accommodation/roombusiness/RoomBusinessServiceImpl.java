package com.qinlan.module.fabaosi.service.accommodation.roombusiness;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roombusiness.DailyStatsSummaryVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roombusiness.ResidentInfoVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roombusiness.RoomBusinessDetailVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.*;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.*;
import com.qinlan.module.fabaosi.enums.BedOccupancyStatusEnum;
import com.qinlan.module.fabaosi.enums.BedParentTypeEnum;
import com.qinlan.module.fabaosi.enums.BedPositionEnum;
import com.qinlan.module.fabaosi.enums.BedStatusEnum;
import com.qinlan.module.fabaosi.enums.CheckinOrderStatusEnum;
import com.qinlan.module.fabaosi.enums.GenderEnum;
import com.qinlan.module.fabaosi.enums.RoomStatusEnum;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin.CheckinOrderSaveReqVO;
import com.qinlan.module.fabaosi.service.accommodation.checkin.CheckinOrderService;
import com.qinlan.module.fabaosi.service.accommodation.util.BedPathCalculator;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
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
    @Resource
    private CheckinOrderMapper checkinOrderMapper;
    @Resource
    private BedPathCalculator bedPathCalculator;
    @Resource
    private CheckinOrderService checkinOrderService;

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
        // log.info("[房间业务] 查询到床位总数: {}", allBeds != null ? allBeds.size() : 0);
        if (CollUtil.isEmpty(allBeds)) {
            return Collections.emptyList();
        }

        // 查询指定日期的占用记录（只查询有效状态：在住/暂时离寺/已预定，排除已退记录）
        // 条件：checkInTime < dayEnd AND (checkOutTime IS NULL OR checkOutTime >= dayStart)
        // 即预定/入住的时间段覆盖了查询日期当天
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
        List<BedOccupancyDO> occupancyRecords = bedOccupancyMapper.selectList(
                new LambdaQueryWrapper<BedOccupancyDO>()
                        .in(BedOccupancyDO::getStatus, 
                                BedOccupancyStatusEnum.ACTIVE,           // 0=在住
                                BedOccupancyStatusEnum.TEMPORARY_LEAVE,  // 2=暂时离寺
                                BedOccupancyStatusEnum.RESERVED)         // 3=已预定
                        .apply("check_in_time < {0}", dayEnd)
                        .and(w -> w.isNull(BedOccupancyDO::getCheckOutTime)
                                .or().apply("check_out_time >= {0}", dayStart))
        );
        // 构建 bedId -> 占用记录 的映射
        Map<Long, BedOccupancyDO> bedOccupancyMap = new HashMap<>();
        for (BedOccupancyDO record : occupancyRecords) {
            bedOccupancyMap.put(record.getBedId(), record);
        }

        // ===== DEBUG-283: 排查订单283/bedId=208 预定情况（用后删除）=====
        if ("2026-07-13".equals(date.toString())) {
            BedOccupancyDO d = bedOccupancyMap.get(208L);
            log.warn("[DEBUG-283] bed208 occFound={}, status={}, checkIn={}, checkOut={}, totalOccSize={}",
                    d != null, d != null ? d.getStatus() : "N/A",
                    d != null ? d.getCheckInTime() : "N/A",
                    d != null ? d.getCheckOutTime() : "N/A",
                    occupancyRecords.size());
        }
        // ===== DEBUG-283 END =====

        // 查询活跃订单（已预定/已入住），用于补充床位详情中的人员信息
        List<CheckinOrderDO> activeOrders = checkinOrderMapper.selectList(
                new LambdaQueryWrapper<CheckinOrderDO>()
                        .in(CheckinOrderDO::getStatus, "RESERVED", "CHECKED_IN", "PENDING")
        );
        Map<Long, CheckinOrderDO> bedOrderMap = new HashMap<>();
        for (CheckinOrderDO order : activeOrders) {
            if (order.getBedId() != null) {
                bedOrderMap.put(order.getBedId(), order);
            }
        }

        // 查询所有在住住户信息（同时包含占用记录中的residentId，确保已预定人员也被加载）
        Set<Long> residentIds = allBeds.stream()
                .filter(b -> b.getCurrentResidentId() != null)
                .map(BedDO::getCurrentResidentId)
                .collect(Collectors.toSet());
        // 补充占用记录中的residentId（已预定时bed.currentResidentId可能为空，但占用记录有residentId）
        for (BedOccupancyDO occ : occupancyRecords) {
            if (occ.getResidentId() != null) {
                residentIds.add(occ.getResidentId());
            }
        }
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
        // 预加载住房类型信息
        List<RoomTypeDO> allRoomTypes = roomTypeMapper.selectListAll();
        Map<Long, RoomTypeDO> roomTypeMap = allRoomTypes.stream().collect(Collectors.toMap(RoomTypeDO::getId, rt -> rt));

        // 按挂载节点分组床位
        Map<String, List<BedDO>> nodeBedsMap = groupBedsByNode(allBeds);
        // log.info("[房间业务] 挂载节点数: {}", nodeBedsMap.size());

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

            // 计算每个床位在指定日期的状态
            Map<Long, String> bedStatusForDate = new HashMap<>();
            for (BedDO bed : activeBeds) {
                if (bed.getId() == 208L) {
                    String s = computeBedStatusForDate(bed, date, bedOccupancyMap);
                    log.warn("[DEBUG-283] bed208 computedStatus={}, bed.status={}, bed.fullPath={}",
                            s, bed.getStatus(), bed.getFullPath());
                    bedStatusForDate.put(bed.getId(), s);
                } else {
                    bedStatusForDate.put(bed.getId(), computeBedStatusForDate(bed, date, bedOccupancyMap));
                }
            }

            String roomStatus = computeRoomStatusFromBedStatusMap(bedStatusForDate);

            // 按状态过滤
            if (StrUtil.isNotBlank(status)) {
                boolean hasMatchingBed = bedStatusForDate.values().stream()
                        .anyMatch(bedStatus -> status.equals(bedStatus));
                if (!hasMatchingBed) {
                    skippedByStatus++;
                    if (bedStatusForDate.containsKey(208L)) {
                        log.warn("[DEBUG-283] node skipped by status filter, nodeKey={}, bed208 status={}", nodeKey, bedStatusForDate.get(208L));
                    }
                    continue;
                }
            }

            // DEBUG-283: check if node containing bed 208 is processed
            if (bedStatusForDate.containsKey(208L)) {
                log.warn("[DEBUG-283] node processed, nodeKey={}, roomStatus={}, bed208 status={}", nodeKey, roomStatus, bedStatusForDate.get(208L));
            }

            // 解析节点信息（nodeKey格式：TYPE:ID）
            String[] parts = nodeKey.split(":");
            String parentType = parts[0];
            Long parentId = Long.parseLong(parts[1]);
            
            // 获取节点名称、性别、路径和住房类型
            String nodeName = "";
            String nodeGender = null;
            String fullPath = "";
            String roomTypeName = "";
            
            // 用于排序的字段
            Integer buildingSort = Integer.MAX_VALUE;
            Integer unitSort = Integer.MAX_VALUE;
            Integer roomSort = Integer.MAX_VALUE;
            
            // 用于获取该节点对应的buildingId，从而查询住房类型
            Long effectiveBuildingId = null;
            
            switch (parentType) {
                case "BUILDING":
                    BuildingDO building = buildingMap.get(parentId);
                    if (building != null) {
                        nodeName = building.getName();
                        nodeGender = building.getGender();
                        fullPath = building.getName();
                        buildingSort = building.getSort() != null ? building.getSort() : Integer.MAX_VALUE;
                        effectiveBuildingId = building.getId();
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
                        effectiveBuildingId = unit.getBuildingId();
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
                                    effectiveBuildingId = parentBuilding.getId();
                                }
                            }
                        }
                    }
                    break;
            }
            
            // 根据effectiveBuildingId查询住房类型名称
            if (effectiveBuildingId != null) {
                BuildingDO effBuilding = buildingMap.get(effectiveBuildingId);
                if (effBuilding != null && effBuilding.getRoomTypeId() != null) {
                    RoomTypeDO roomType = roomTypeMap.get(effBuilding.getRoomTypeId());
                    if (roomType != null) {
                        roomTypeName = roomType.getName();
                    }
                }
            }
            
            // log.info("[房间业务] {}[{}] 性别:{} 状态:{} 床位数:{}", 
            //         parentType, nodeName, nodeGender, roomStatus, activeBeds.size());

            // 统计各状态床位数
            int occupied = 0, dirty = 0, vacant = 0, reserved = 0;
            for (BedDO bed : activeBeds) {
                String bedStatus = bedStatusForDate.get(bed.getId());
                switch (bedStatus) {
                    case BedStatusEnum.OCCUPIED: occupied++; break;
                    case BedStatusEnum.DIRTY: dirty++; break;
                    case BedStatusEnum.RESERVED: reserved++; break;
                    default: vacant++; break;
                }
            }

            // 构建床位详情列表
            List<RoomBusinessDetailVO.BedDetailVO> bedDetails = new ArrayList<>();
            for (BedDO bed : activeBeds) {
                String bedStatus = bedStatusForDate.get(bed.getId());

                // 用局部变量收集各数据源的值，最后统一 build
                Long residentId = null;
                String residentName = null;
                String residentCategory = null;
                String residentGender = null;
                String residentPhone = null;
                LocalDateTime checkInTime = null;
                LocalDateTime expectedCheckOutTime = bed.getExpectedCheckOutTime();

                // 数据源1：占用记录 → 入住时间 + 住户ID（当bed.currentResidentId为空时从占用记录取）
                BedOccupancyDO occupancy = bedOccupancyMap.get(bed.getId());
                if (occupancy != null) {
                    checkInTime = occupancy.getCheckInTime();
                    // 已预定状态下bed.currentResidentId可能为空，从占用记录补充
                    if (bed.getCurrentResidentId() == null && occupancy.getResidentId() != null) {
                        residentId = occupancy.getResidentId();
                        ResidentDO occResident = residentMap.get(occupancy.getResidentId());
                        if (occResident != null) {
                            residentName = occResident.getName();
                            residentCategory = occResident.getCategory();
                            residentGender = occResident.getGender();
                            residentPhone = occResident.getPhone();
                        }
                    }
                }

                // 数据源2：住户表 → 姓名/电话/分类/性别（优先使用bed.currentResidentId）
                if (bed.getCurrentResidentId() != null) {
                    ResidentDO resident = residentMap.get(bed.getCurrentResidentId());
                    if (resident != null) {
                        residentId = resident.getId();
                        residentName = resident.getName();
                        residentCategory = resident.getCategory();
                        residentGender = resident.getGender();
                        residentPhone = resident.getPhone();
                    }
                }

                // 数据源3：订单表 → 兆底补充姓名/电话/时间
                CheckinOrderDO order = bedOrderMap.get(bed.getId());
                if (order != null) {
                    if (StrUtil.isBlank(residentName)) residentName = order.getResidentName();
                    if (StrUtil.isBlank(residentPhone)) residentPhone = order.getPhone();
                    if (checkInTime == null) checkInTime = order.getCheckInDate();
                    if (expectedCheckOutTime == null) expectedCheckOutTime = order.getExpectedCheckOutDate();
                }

                bedDetails.add(RoomBusinessDetailVO.BedDetailVO.builder()
                        .bedId(bed.getId())
                        .bedNo(bed.getBedNo())
                        .position(bed.getPosition())
                        .positionName(BedPositionEnum.getPositionName(bed.getPosition()))
                        .status(bedStatus)
                        .statusName(BedStatusEnum.getStatusName(bedStatus))
                        .residentId(residentId)
                        .residentName(residentName)
                        .residentCategory(residentCategory)
                        .residentGender(residentGender)
                        .residentPhone(residentPhone)
                        .checkInTime(checkInTime)
                        .expectedCheckOutTime(expectedCheckOutTime)
                        .build());
            }

            RoomBusinessDetailVO.RoomBusinessDetailVOBuilder voBuilder = RoomBusinessDetailVO.builder()
                    .roomId(parentId)
                    .roomNo(nodeName)
                    .fullPath(fullPath)
                    .roomTypeName(roomTypeName)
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
        
        // log.info("[房间业务] 统计 - 总节点:{}, 包含节点:{}, 状态过滤跳过:{}", 
        //         nodeBedsMap.size(), result.size(), skippedByStatus);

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
    public void checkOutBed(Long bedId, LocalDateTime checkOutTime, String remark) {
        BedDO bed = bedMapper.selectById(bedId);
        if (bed == null) {
            throw exception(BED_NOT_EXISTS);
        }
        if (!BedStatusEnum.isOccupied(bed.getStatus())) {
            throw exception(BED_NOT_OCCUPIED);
        }
        // 查找该床位关联的在住订单
        CheckinOrderDO order = checkinOrderMapper.selectOne(
                new LambdaQueryWrapper<CheckinOrderDO>()
                        .eq(CheckinOrderDO::getBedId, bedId)
                        .eq(CheckinOrderDO::getStatus, CheckinOrderStatusEnum.CHECKED_IN)
                        .orderByDesc(CheckinOrderDO::getCreateTime)
                        .last("LIMIT 1")
        );
        if (order != null) {
            // 委托给入住订单服务处理退房，同步更新订单状态+床位+占用记录+操作流水
            CheckinOrderSaveReqVO reqVO = new CheckinOrderSaveReqVO();
            reqVO.setResidentName(order.getResidentName());
            reqVO.setCheckOutTime(checkOutTime);
            reqVO.setRemark(remark);
            checkinOrderService.checkOut(order.getId(), reqVO);
        } else {
            // 无关联订单时，仅更新床位和占用记录（兼容旧数据）
            bedMapper.update(new LambdaUpdateWrapper<BedDO>()
                    .eq(BedDO::getId, bedId)
                    .set(BedDO::getStatus, BedStatusEnum.DIRTY)
                    .set(BedDO::getCurrentResidentId, null)
                    .set(BedDO::getCurrentCheckInTime, null)
                    .set(BedDO::getExpectedCheckOutTime, null));
            bedOccupancyMapper.updateActiveToCheckedOut(bedId, LocalDateTime.now(), "房间业务管理退房");
        }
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
        // 查找该床位关联的已退房订单
        CheckinOrderDO order = checkinOrderMapper.selectOne(
                new LambdaQueryWrapper<CheckinOrderDO>()
                        .eq(CheckinOrderDO::getBedId, bedId)
                        .eq(CheckinOrderDO::getStatus, CheckinOrderStatusEnum.CHECKED_OUT)
                        .orderByDesc(CheckinOrderDO::getCreateTime)
                        .last("LIMIT 1")
        );
        if (order != null) {
            // 委托给入住订单服务处理打扫完成，同步更新床位+写操作流水
            checkinOrderService.markCleaned(order.getId());
        } else {
            // 无关联订单时，仅更新床位状态（兼容旧数据）
            bedMapper.update(new LambdaUpdateWrapper<BedDO>()
                    .eq(BedDO::getId, bedId)
                    .set(BedDO::getStatus, BedStatusEnum.VACANT));
        }
        log.info("房间业务管理-打扫完成: bedId={}", bedId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkInBed(Long bedId, Long residentId, String residentName, LocalDateTime checkInTime, LocalDateTime expectedCheckOutTime, String remark) {
        // 委托给入住订单服务的直接入住方法，同步创建订单、占用记录、更新床位状态、写操作流水
        CheckinOrderSaveReqVO reqVO = new CheckinOrderSaveReqVO();
        reqVO.setBedId(bedId);
        reqVO.setResidentId(residentId);
        reqVO.setResidentName(residentName);
        reqVO.setCheckInDate(checkInTime);
        reqVO.setExpectedCheckOutDate(expectedCheckOutTime);
        reqVO.setRemark(remark);
        checkinOrderService.directCheckIn(reqVO);
        log.info("房间业务管理-入住: bedId={}, residentId={}", bedId, residentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReservation(Long bedId) {
        BedDO bed = bedMapper.selectById(bedId);
        if (bed == null) {
            throw exception(BED_NOT_EXISTS);
        }
        // 检查是否有已预订的占用记录
        List<BedOccupancyDO> reservedRecords = bedOccupancyMapper.selectList(
                new LambdaQueryWrapper<BedOccupancyDO>()
                        .eq(BedOccupancyDO::getBedId, bedId)
                        .eq(BedOccupancyDO::getStatus, BedOccupancyStatusEnum.RESERVED)
        );
        if (CollUtil.isEmpty(reservedRecords)) {
            throw exception(BED_STATUS_ERROR);
        }
        
        // 退订：清空床位预定信息（不改变床位状态，保持VACANT或DIRTY）
        bedMapper.update(new LambdaUpdateWrapper<BedDO>()
                .eq(BedDO::getId, bedId)
                .set(BedDO::getCurrentResidentId, null)
                .set(BedDO::getCurrentCheckInTime, null)
                .set(BedDO::getExpectedCheckOutTime, null)
                .set(BedDO::getExpectedCheckInTime, null)
                .set(BedDO::getReservedResidentName, null));
        
        // 更新占用记录状态为已退
        bedOccupancyMapper.update(new LambdaUpdateWrapper<BedOccupancyDO>()
                .eq(BedOccupancyDO::getBedId, bedId)
                .eq(BedOccupancyDO::getStatus, BedOccupancyStatusEnum.RESERVED)
                .set(BedOccupancyDO::getStatus, BedOccupancyStatusEnum.CHECKED_OUT)
                .set(BedOccupancyDO::getCheckOutTime, LocalDateTime.now()));
        
        log.info("房间业务管理-退订: bedId={}", bedId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reservedCheckIn(Long bedId) {
        BedDO bed = bedMapper.selectById(bedId);
        if (bed == null) {
            throw exception(BED_NOT_EXISTS);
        }
        // 检查是否有已预订的占用记录
        List<BedOccupancyDO> reservedRecords = bedOccupancyMapper.selectList(
                new LambdaQueryWrapper<BedOccupancyDO>()
                        .eq(BedOccupancyDO::getBedId, bedId)
                        .eq(BedOccupancyDO::getStatus, BedOccupancyStatusEnum.RESERVED)
        );
        if (CollUtil.isEmpty(reservedRecords)) {
            throw exception(BED_STATUS_ERROR);
        }
        Long residentId = reservedRecords.get(0).getResidentId();
        // 更新床位为已入住
        bedMapper.update(new LambdaUpdateWrapper<BedDO>()
                .eq(BedDO::getId, bedId)
                .set(BedDO::getStatus, BedStatusEnum.OCCUPIED)
                .set(BedDO::getCurrentResidentId, residentId)
                .set(BedDO::getCurrentCheckInTime, LocalDateTime.now()));
        // 将已预订的占用记录更新为在住
        if (residentId != null) {
            bedOccupancyMapper.update(new LambdaUpdateWrapper<BedOccupancyDO>()
                    .eq(BedOccupancyDO::getBedId, bedId)
                    .eq(BedOccupancyDO::getStatus, BedOccupancyStatusEnum.RESERVED)
                    .set(BedOccupancyDO::getStatus, BedOccupancyStatusEnum.ACTIVE)
                    .set(BedOccupancyDO::getCheckInTime, LocalDateTime.now()));
        }
        log.info("房间业务管理-预订入住: bedId={}, residentId={}", bedId, residentId);
    }

    @Override
    public List<Map<String, Object>> getAvailableBeds(LocalDateTime startDate, LocalDateTime endDate, String gender, Long excludeResidentId) {
        // 查询所有性别匹配的床位（不限状态，后续通过时间段冲突检测来过滤）
        log.info("[getAvailableBeds] 入参: startDate={}, endDate={}, gender={}, excludeResidentId={}", startDate, endDate, gender, excludeResidentId);
        LambdaQueryWrapper<BedDO> query = new LambdaQueryWrapper<BedDO>();
        
        if (StrUtil.isNotBlank(gender)) {
            // 仅按性别精确匹配（寺院系统所有床位都有明确性别限制）
            query.apply("LOWER(gender) = LOWER({0})", gender);
        }
        
        List<BedDO> allBeds = bedMapper.selectList(query);
        log.info("[getAvailableBeds] 查询到床位数={}, 其中性别分布: {}", allBeds.size(), 
            allBeds.stream().collect(Collectors.groupingBy(b -> b.getGender() == null ? "NULL" : b.getGender(), Collectors.counting())));
        if (CollUtil.isEmpty(allBeds)) {
            return Collections.emptyList();
        }
        
        List<Long> allBedIds = allBeds.stream().map(BedDO::getId).collect(Collectors.toList());
        
        // 若指定了待入住人员，先查出该人员已有的占用记录（这些床位不视为冲突，允许直接入住）
        Set<Long> excludeResidentBedIds = new HashSet<>();
        if (excludeResidentId != null) {
            List<BedOccupancyDO> ownOccupancies = bedOccupancyMapper.selectList(
                    new LambdaQueryWrapper<BedOccupancyDO>()
                            .in(BedOccupancyDO::getBedId, allBedIds)
                            .eq(BedOccupancyDO::getResidentId, excludeResidentId)
            );
            excludeResidentBedIds = ownOccupancies.stream()
                    .map(BedOccupancyDO::getBedId)
                    .collect(Collectors.toSet());
            log.info("[getAvailableBeds] 排除人员({})自己的占用床位: {}", excludeResidentId, excludeResidentBedIds);
        }
        
        // 检查时间段冲突：排除在指定时间段内有在住/暂时离寺/已预订记录的床位
        LambdaQueryWrapper<BedOccupancyDO> occQuery = new LambdaQueryWrapper<BedOccupancyDO>()
                .in(BedOccupancyDO::getBedId, allBedIds)
                .in(BedOccupancyDO::getStatus, BedOccupancyStatusEnum.ACTIVE, BedOccupancyStatusEnum.TEMPORARY_LEAVE, BedOccupancyStatusEnum.RESERVED)
                .apply("check_in_time < {0}", endDate)
                .and(w -> w.isNull(BedOccupancyDO::getCheckOutTime).or().apply("check_out_time > {0}", startDate));
        // 跳过指定人员自己的占用记录（自己的预定不视为冲突）
        if (excludeResidentId != null) {
            occQuery.ne(BedOccupancyDO::getResidentId, excludeResidentId);
        }
        List<BedOccupancyDO> conflicts = bedOccupancyMapper.selectList(occQuery);
        
        Set<Long> conflictBedIds = conflicts.stream()
                .map(BedOccupancyDO::getBedId)
                .collect(Collectors.toSet());
        
        // 兆底：同时排除 checkin_order 中 RESERVED/PENDING/CHECKED_IN 的订单（PENDING兼容历史数据）
        LambdaQueryWrapper<CheckinOrderDO> orderQuery = new LambdaQueryWrapper<CheckinOrderDO>()
                .in(CheckinOrderDO::getBedId, allBedIds)
                .in(CheckinOrderDO::getStatus, "RESERVED", "PENDING", "CHECKED_IN")
                .apply("check_in_date < {0}", endDate)
                .and(w -> w.isNull(CheckinOrderDO::getExpectedCheckOutDate)
                        .or().apply("expected_check_out_date > {0}", startDate));
        // 跳过指定人员自己的预定床位对应的订单（checkin_order 无 residentId，通过 bedId 关联排除）
        if (!excludeResidentBedIds.isEmpty()) {
            orderQuery.notIn(CheckinOrderDO::getBedId, excludeResidentBedIds);
        }
        List<CheckinOrderDO> orderConflicts = checkinOrderMapper.selectList(orderQuery);
        orderConflicts.forEach(o -> conflictBedIds.add(o.getBedId()));
        
        // 最后从冲突集合中移除指定人员自己的床位（兜底，确保自己的预定床位一定可用）
        if (!excludeResidentBedIds.isEmpty()) {
            conflictBedIds.removeAll(excludeResidentBedIds);
        }
        
        List<BedDO> availableBeds = allBeds.stream()
                .filter(b -> !conflictBedIds.contains(b.getId()))
                .collect(Collectors.toList());
        
        if (CollUtil.isEmpty(availableBeds)) {
            return Collections.emptyList();
        }
        
        // 构建床位路径描述（直接使用数据库中存储的full_path字段）
        List<Map<String, Object>> result = new ArrayList<>();
        for (BedDO bed : availableBeds) {
            String bedDesc = bed.getFullPath() != null ? bed.getFullPath() : "";
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("bedId", bed.getId());
            item.put("bedNo", bed.getBedNo());
            item.put("position", bed.getPosition());
            item.put("positionName", BedPositionEnum.getPositionName(bed.getPosition()));
            item.put("bedDesc", bedDesc);
            item.put("gender", bed.getGender());
            item.put("genderName", GenderEnum.getGenderName(bed.getGender()));
            result.add(item);
        }
        
        return result;
    }
    
    /**
     * 构建床位完整路径描述
     */
    private String buildBedPath(BedDO bed, Map<Long, RoomDO> roomMap, Map<Long, UnitDO> unitMap, Map<Long, BuildingDO> buildingMap) {
        StringBuilder desc = new StringBuilder();
        
        if ("ROOM".equals(bed.getParentType())) {
            RoomDO room = roomMap.get(bed.getParentId());
            if (room != null) {
                UnitDO unit = unitMap.get(room.getUnitId());
                if (unit != null) {
                    BuildingDO building = buildingMap.get(unit.getBuildingId());
                    if (building != null) {
                        desc.append(building.getName());
                    }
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
                if (building != null) {
                    desc.append(building.getName());
                }
                if (desc.length() > 0) desc.append("/");
                desc.append(unit.getName());
            }
        } else if ("BUILDING".equals(bed.getParentType())) {
            BuildingDO building = buildingMap.get(bed.getParentId());
            if (building != null) {
                desc.append(building.getName());
            }
        }
        
        if (bed.getBedNo() != null) {
            if (desc.length() > 0) desc.append("/");
            desc.append(bed.getBedNo());
        }
        
        // 添加铺位位置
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
    public void reserveBed(Long bedId, LocalDateTime startDate, LocalDateTime endDate, String residentName, String residentGender, String remark) {
        BedDO bed = bedMapper.selectById(bedId);
        if (bed == null) {
            throw exception(BED_NOT_EXISTS);
        }
        // 允许空闲或待打扫状态的床位被预定
        if (!BedStatusEnum.isVacant(bed.getStatus()) && !BedStatusEnum.DIRTY.equals(bed.getStatus())) {
            throw new IllegalArgumentException("只能预定空闲或待打扫的床位");
        }
        if (StrUtil.isBlank(residentGender) || "NOLIMIT".equals(residentGender)) {
            throw new IllegalArgumentException("预定必须指定性别");
        }
        // 验证性别匹配
        if (!"NOLIMIT".equals(bed.getGender()) && !bed.getGender().equals(residentGender)) {
            throw new IllegalArgumentException("住户性别与床位性别限制不匹配");
        }
        if (startDate == null || endDate == null || !startDate.isBefore(endDate)) {
            throw new IllegalArgumentException("预定开始时间必须早于结束时间");
        }
        
        // 再次检查时间段冲突（包括已预订记录）
        List<BedOccupancyDO> conflicts = bedOccupancyMapper.selectList(
                new LambdaQueryWrapper<BedOccupancyDO>()
                        .eq(BedOccupancyDO::getBedId, bedId)
                        .in(BedOccupancyDO::getStatus, BedOccupancyStatusEnum.ACTIVE, BedOccupancyStatusEnum.TEMPORARY_LEAVE, BedOccupancyStatusEnum.RESERVED)
                        .and(w -> w
                                .apply("check_in_time < {0}", endDate)
                                .apply("check_out_time > {0}", startDate)
                        )
        );
        if (!conflicts.isEmpty()) {
            throw new IllegalArgumentException("该床位在指定时间段内已有预定或在住记录");
        }
        
        // 创建或查找住户记录
        Long residentId = null;
        if (StrUtil.isNotBlank(residentName)) {
            // 查找是否已有同名住户
            List<ResidentDO> existingResidents = residentMapper.selectList(
                    new LambdaQueryWrapper<ResidentDO>()
                            .eq(ResidentDO::getName, residentName.trim())
                            .eq(ResidentDO::getGender, residentGender)
            );
            if (!existingResidents.isEmpty()) {
                residentId = existingResidents.get(0).getId();
            } else {
                // 创建新住户记录
                ResidentDO resident = ResidentDO.builder()
                        .name(residentName.trim())
                        .gender(residentGender)
                        .sourceType("MANUAL")
                        .registerDate(LocalDate.now())
                        .status("APPROVED")
                        .build();
                residentMapper.insert(resident);
                residentId = resident.getId();
            }
        }
        
        // 创建占用记录（已预订状态）
        if (residentId != null) {
            BedOccupancyDO occupancy = BedOccupancyDO.builder()
                    .bedId(bedId)
                    .residentId(residentId)
                    .checkInTime(startDate)
                    .checkOutTime(endDate)
                    .status(BedOccupancyStatusEnum.RESERVED)
                    .remark(remark)
                    .build();
            bedOccupancyMapper.insert(occupancy);
        }
        
        // 更新床位预定信息，但不改变床位状态（保持VACANT或DIRTY，以便其他时间段仍可预定/入住）
        bedMapper.update(new LambdaUpdateWrapper<BedDO>()
                .eq(BedDO::getId, bedId)
                .set(BedDO::getCurrentResidentId, residentId)
                .set(BedDO::getExpectedCheckOutTime, endDate)
                .set(BedDO::getExpectedCheckInTime, startDate)
                .set(BedDO::getReservedResidentName, residentName));
        
        log.info("房间业务管理-预定: bedId={}, residentName={}, startDate={}, endDate={}", 
                bedId, residentName, startDate, endDate);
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
                .temporaryLeaveCount(peopleCounts[5])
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
     * 计算床位在指定日期的状态
     * 如果有活跃的占用记录（在住/暂时离寺/已预定），根据记录状态返回；
     * 否则返回床位当前实际状态（如已退记录不覆盖，以床位真实状态为准）
     * 注意：当床位当前状态为 RESERVED 但无占用记录覆盖查询日期时，
     * 说明预定尚未开始（或已结束），该日期床位应视为 VACANT
     */
    private String computeBedStatusForDate(BedDO bed, LocalDate date, Map<Long, BedOccupancyDO> bedOccupancyMap) {
        if (bed.getId() == 208L && "2026-07-13".equals(date.toString())) {
            BedOccupancyDO o = bedOccupancyMap.get(bed.getId());
            log.warn("[DEBUG-283-BED] bed.status={}, occ.status={}, dayStart={}, dayEnd={}",
                    bed.getStatus(),
                    o != null ? o.getStatus() : "null",
                    date.atStartOfDay(), date.plusDays(1).atStartOfDay());
        }
        BedOccupancyDO occupancy = bedOccupancyMap.get(bed.getId());
        if (occupancy != null && occupancy.getStatus() != null) {
            switch (occupancy.getStatus()) {
                case 0: return BedStatusEnum.OCCUPIED;      // 在住
                case 2: return BedStatusEnum.OCCUPIED;      // 暂时离寺（仍算占用）
                case 3: return BedStatusEnum.RESERVED;      // 已预定
                // case 1（已退）：不覆盖，走下方逻辑使用床位实际状态
                // 因为退房后床位变为DIRTY（待打扫），不能用占用记录的"已退"覆盖为VACANT
            }
        }
        // 无占用记录或占用记录为"已退"，返回床位当前实际状态
        // 但如果床位状态为 RESERVED，说明预定覆盖的是其他日期段，
        // 当前查询日期不在预定范围内，应视为 VACANT
        if (BedStatusEnum.isReserved(bed.getStatus())) {
            return BedStatusEnum.VACANT;
        }
        return bed.getStatus();
    }

    /**
     * 根据床位状态Map计算房间状态
     */
    private String computeRoomStatusFromBedStatusMap(Map<Long, String> bedStatusMap) {
        if (bedStatusMap == null || bedStatusMap.isEmpty()) {
            return RoomStatusEnum.VACANT;
        }

        boolean hasDirty = false;
        boolean hasVacant = false;
        boolean hasReserved = false;
        boolean allOccupied = true;

        for (String status : bedStatusMap.values()) {
            if (BedStatusEnum.isDirty(status)) {
                hasDirty = true;
                allOccupied = false;
            } else if (BedStatusEnum.isVacant(status)) {
                hasVacant = true;
                allOccupied = false;
            } else if (BedStatusEnum.isReserved(status)) {
                hasReserved = true;
                allOccupied = false;
            }
        }

        // 优先级判定
        if (hasDirty) return RoomStatusEnum.DIRTY;
        if (allOccupied) return RoomStatusEnum.OCCUPIED;
        if (!hasVacant && hasReserved) return RoomStatusEnum.RESERVED;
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
                .temporaryLeaveCount(peopleCounts[5])
                .build();
    }

    /**
     * 判断该分类是否属于出家众（僧众/法师）
     * 除"僧众"外，其他分类（居士、义工、访客、其他）均视为在家众
     */
    private boolean isMonastic(String category) {
        if (category == null) return false;
        // 兼容数据字典值（fashi=法师）和中文硬编码值（僧众）
        return "fashi".equals(category) || "僧众".equals(category);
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

        // 查询所有暂时离寺的占用记录
        List<BedOccupancyDO> temporaryLeaveRecords = bedOccupancyMapper.selectList(
                new LambdaQueryWrapper<BedOccupancyDO>()
                        .eq(BedOccupancyDO::getStatus, 2) // 暂时离寺状态
        );

        if (CollUtil.isEmpty(occupiedBeds) && CollUtil.isEmpty(temporaryLeaveRecords)) {
            return new int[]{0, 0, 0, 0, 0, 0};
        }

        Set<Long> residentIds = new HashSet<>();
        if (!CollUtil.isEmpty(occupiedBeds)) {
            residentIds.addAll(occupiedBeds.stream()
                    .map(BedDO::getCurrentResidentId)
                    .collect(Collectors.toSet()));
        }
        if (!CollUtil.isEmpty(temporaryLeaveRecords)) {
            residentIds.addAll(temporaryLeaveRecords.stream()
                    .map(BedOccupancyDO::getResidentId)
                    .collect(Collectors.toSet()));
        }

        List<ResidentDO> residents = residentMapper.selectListByIds(residentIds);

        int maleMonk = 0, femaleMonk = 0, maleLaity = 0, femaleLaity = 0;
        int temporaryLeaveCount = temporaryLeaveRecords.size();

        // 只统计在住和已预定的人员分类（不包括暂时离寺）
        Set<Long> activeResidentIds = new HashSet<>();
        if (!CollUtil.isEmpty(occupiedBeds)) {
            activeResidentIds.addAll(occupiedBeds.stream()
                    .map(BedDO::getCurrentResidentId)
                    .collect(Collectors.toSet()));
        }
        // 关键：从活跃集合中剔除暂时离寺的人员（避免床位仍为OCCUPIED但人已暂离导致重复统计）
        if (!CollUtil.isEmpty(temporaryLeaveRecords)) {
            Set<Long> leaveResidentIds = temporaryLeaveRecords.stream()
                    .map(BedOccupancyDO::getResidentId)
                    .collect(Collectors.toSet());
            activeResidentIds.removeAll(leaveResidentIds);
        }

        for (ResidentDO r : residents) {
            // 如果是暂时离寺的人员，不计入分类统计
            if (!activeResidentIds.contains(r.getId())) {
                continue;
            }

            boolean monastic = isMonastic(r.getCategory());
            boolean isMale = "MAN".equalsIgnoreCase(r.getGender());
            boolean isFemale = "WOMAN".equalsIgnoreCase(r.getGender());

            if (monastic && isMale) maleMonk++;
            else if (monastic && isFemale) femaleMonk++;
            else if (!monastic && isMale) maleLaity++;
            else if (!monastic && isFemale) femaleLaity++;
        }

        // 总人数只算在住+已预定（不含暂时离寺）
        int total = activeResidentIds.size();

        // 返回数组：[总人数, 出家男众, 出家女众, 在家男众, 在家女众, 暂时离寺]
        return new int[]{total, maleMonk, femaleMonk, maleLaity, femaleLaity, temporaryLeaveCount};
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
                .temporaryLeaveCount(entity.getTemporaryLeaveCount())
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
     * 获取性别的排序顺序：MAN=1, WOMAN=2, NOLIMIT=3
     */
    private int getGenderOrder(String gender) {
        if (GenderEnum.isMan(gender)) {
            return 1;
        } else if (GenderEnum.isWoman(gender)) {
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

    @Override
    public void exportAccommodationDetail(HttpServletResponse response) throws IOException {
        // 获取今天的统计数据
        DailyStatsSummaryVO stats = computeRealtimeStats(LocalDate.now());
        
        // 获取房间列表
        List<RoomBusinessDetailVO> roomList = getRoomListByDate(LocalDate.now(), null);
        
        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("法宝寺安单明细表");
        
        // 创建边框样式
        CellStyle borderStyle = workbook.createCellStyle();
        borderStyle.setBorderTop(BorderStyle.THIN);
        borderStyle.setBorderBottom(BorderStyle.THIN);
        borderStyle.setBorderLeft(BorderStyle.THIN);
        borderStyle.setBorderRight(BorderStyle.THIN);
        
        // 表头样式（带边框）
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 14);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setFont(headerFont);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        
        // 统计样式（带边框）
        CellStyle statsStyle = workbook.createCellStyle();
        Font statsFont = workbook.createFont();
        statsFont.setBold(true);
        statsFont.setFontHeightInPoints((short) 11);
        statsStyle.setAlignment(HorizontalAlignment.LEFT);
        statsStyle.setFont(statsFont);
        statsStyle.setBorderTop(BorderStyle.THIN);
        statsStyle.setBorderBottom(BorderStyle.THIN);
        statsStyle.setBorderLeft(BorderStyle.THIN);
        statsStyle.setBorderRight(BorderStyle.THIN);
        
        // 在住状态样式：黄色背景 + 红色字体（带边框）
        CellStyle occupiedStyle = workbook.createCellStyle();
        Font occupiedFont = workbook.createFont();
        occupiedFont.setColor(IndexedColors.RED.getIndex());
        occupiedFont.setBold(true);
        occupiedStyle.setFont(occupiedFont);
        occupiedStyle.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        occupiedStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        occupiedStyle.setBorderTop(BorderStyle.THIN);
        occupiedStyle.setBorderBottom(BorderStyle.THIN);
        occupiedStyle.setBorderLeft(BorderStyle.THIN);
        occupiedStyle.setBorderRight(BorderStyle.THIN);
        occupiedStyle.setAlignment(HorizontalAlignment.LEFT);
        
        // 待打扫状态样式：浅橙色背景（带边框）
        CellStyle dirtyStyle = workbook.createCellStyle();
        Font dirtyFont = workbook.createFont();
        dirtyFont.setColor(IndexedColors.ORANGE.getIndex());
        dirtyStyle.setFont(dirtyFont);
        dirtyStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(253, 246, 236), null));
        dirtyStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        dirtyStyle.setBorderTop(BorderStyle.THIN);
        dirtyStyle.setBorderBottom(BorderStyle.THIN);
        dirtyStyle.setBorderLeft(BorderStyle.THIN);
        dirtyStyle.setBorderRight(BorderStyle.THIN);
        dirtyStyle.setAlignment(HorizontalAlignment.LEFT);
        
        // 空房状态样式：浅灰色背景（带边框）
        CellStyle vacantStyle = workbook.createCellStyle();
        Font vacantFont = workbook.createFont();
        vacantFont.setColor(IndexedColors.GREY_80_PERCENT.getIndex());
        vacantStyle.setFont(vacantFont);
        vacantStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(244, 244, 245), null));
        vacantStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        vacantStyle.setBorderTop(BorderStyle.THIN);
        vacantStyle.setBorderBottom(BorderStyle.THIN);
        vacantStyle.setBorderLeft(BorderStyle.THIN);
        vacantStyle.setBorderRight(BorderStyle.THIN);
        vacantStyle.setAlignment(HorizontalAlignment.LEFT);
        
        // 已预定状态样式：浅蓝色背景（带边框）
        CellStyle reservedStyle = workbook.createCellStyle();
        Font reservedFont = workbook.createFont();
        reservedFont.setColor(IndexedColors.BLUE.getIndex());
        reservedStyle.setFont(reservedFont);
        reservedStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(236, 245, 255), null));
        reservedStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        reservedStyle.setBorderTop(BorderStyle.THIN);
        reservedStyle.setBorderBottom(BorderStyle.THIN);
        reservedStyle.setBorderLeft(BorderStyle.THIN);
        reservedStyle.setBorderRight(BorderStyle.THIN);
        reservedStyle.setAlignment(HorizontalAlignment.LEFT);
        
        // 普通样式（带边框）
        CellStyle normalStyle = workbook.createCellStyle();
        normalStyle.setAlignment(HorizontalAlignment.LEFT);
        normalStyle.setBorderTop(BorderStyle.THIN);
        normalStyle.setBorderBottom(BorderStyle.THIN);
        normalStyle.setBorderLeft(BorderStyle.THIN);
        normalStyle.setBorderRight(BorderStyle.THIN);
        
        // 住房类型样式：蓝色背景 + 黑色字体（加粗）
        CellStyle typeRowStyle = workbook.createCellStyle();
        Font typeFont = workbook.createFont();
        typeFont.setBold(true);
        typeFont.setColor(IndexedColors.BLACK.getIndex());
        typeFont.setFontHeightInPoints((short) 12);
        typeRowStyle.setFont(typeFont);
        typeRowStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(91, 155, 213), null));
        typeRowStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        typeRowStyle.setBorderTop(BorderStyle.THIN);
        typeRowStyle.setBorderBottom(BorderStyle.THIN);
        typeRowStyle.setBorderLeft(BorderStyle.THIN);
        typeRowStyle.setBorderRight(BorderStyle.THIN);
        typeRowStyle.setAlignment(HorizontalAlignment.LEFT);
        
        // 第一行：表头
        Row titleRow = sheet.createRow(0);
        titleRow.setHeightInPoints(30);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("法宝寺安单明细表");
        titleCell.setCellStyle(headerStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 5));
        
        // 第二行：人数统计
        Row peopleStatsRow = sheet.createRow(1);
        peopleStatsRow.setHeightInPoints(25);
        createCell(peopleStatsRow, 0, "总人数：" + stats.getTotalPeople(), statsStyle);
        createCell(peopleStatsRow, 1, "出家男众：" + stats.getMaleMonkCount(), statsStyle);
        createCell(peopleStatsRow, 2, "出家女众：" + stats.getFemaleMonkCount(), statsStyle);
        createCell(peopleStatsRow, 3, "在家男众：" + stats.getMaleLaityCount(), statsStyle);
        createCell(peopleStatsRow, 4, "在家女众：" + stats.getFemaleLaityCount(), statsStyle);
        
        // 第三行：房间统计
        Row roomStatsRow = sheet.createRow(2);
        roomStatsRow.setHeightInPoints(25);
        createCell(roomStatsRow, 0, "在住房间：" + stats.getOccupiedRooms(), statsStyle);
        createCell(roomStatsRow, 1, "待打扫：" + stats.getDirtyRooms(), statsStyle);
        createCell(roomStatsRow, 2, "空房：" + stats.getVacantRooms(), statsStyle);
        createCell(roomStatsRow, 3, "已预定：" + stats.getReservedRooms(), statsStyle);
        
        // 第四行：表头
        Row headerRow = sheet.createRow(3);
        headerRow.setHeightInPoints(25);
        String[] headers = {"位置", "床号", "铺位", "状态", "住宿人员", "分类"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // 按性别分组：先女后男
        List<RoomBusinessDetailVO> femaleRooms = roomList.stream()
                .filter(r -> "WOMAN".equals(r.getRoomGender()))
                .sorted(Comparator.comparing(RoomBusinessDetailVO::getFullPath))
                .collect(Collectors.toList());
        
        List<RoomBusinessDetailVO> maleRooms = roomList.stream()
                .filter(r -> "MAN".equals(r.getRoomGender()))
                .sorted(Comparator.comparing(RoomBusinessDetailVO::getFullPath))
                .collect(Collectors.toList());
        
        List<RoomBusinessDetailVO> noLimitRooms = roomList.stream()
                .filter(r -> "NOLIMIT".equals(r.getRoomGender()) || r.getRoomGender() == null)
                .sorted(Comparator.comparing(RoomBusinessDetailVO::getFullPath))
                .collect(Collectors.toList());
        
        // 合并列表：女 -> 男 -> 不限
        List<RoomBusinessDetailVO> sortedRooms = new ArrayList<>();
        sortedRooms.addAll(femaleRooms);
        sortedRooms.addAll(maleRooms);
        sortedRooms.addAll(noLimitRooms);
        
        // 填充数据
        int rowIndex = 4;
        String lastPath = null;
        String lastTypeName = null;
        
        for (RoomBusinessDetailVO room : sortedRooms) {
            for (RoomBusinessDetailVO.BedDetailVO bed : room.getBeds()) {
                // 如果是新的住房类型，先插入一行显示类型（蓝色背景黑色字体）
                String currentTypeName = StrUtil.blankToDefault(room.getRoomTypeName(), "");
                if (!currentTypeName.equals(lastTypeName) && StrUtil.isNotBlank(currentTypeName)) {
                    Row typeRow = sheet.createRow(rowIndex++);
                    typeRow.setHeightInPoints(24);
                    Cell typeCell = typeRow.createCell(0);
                    typeCell.setCellValue(currentTypeName);
                    typeCell.setCellStyle(typeRowStyle);
                    // 合并6列
                    sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(rowIndex - 1, rowIndex - 1, 0, 5));
                    lastTypeName = currentTypeName;
                }
                
                // 如果是新的楼栋/单元/房间，先插入一行显示全路径（在床位行之前）
                if (!room.getFullPath().equals(lastPath)) {
                    Row pathRow = sheet.createRow(rowIndex++);
                    pathRow.setHeightInPoints(22);
                    CellStyle pathStyle = workbook.createCellStyle();
                    Font pathFont = workbook.createFont();
                    pathFont.setBold(true);
                    pathFont.setFontHeightInPoints((short) 11);
                    pathStyle.setFont(pathFont);
                    pathStyle.setAlignment(HorizontalAlignment.LEFT);
                    pathStyle.setBorderTop(BorderStyle.THIN);
                    pathStyle.setBorderBottom(BorderStyle.THIN);
                    pathStyle.setBorderLeft(BorderStyle.THIN);
                    pathStyle.setBorderRight(BorderStyle.THIN);
                    pathStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(230, 230, 230), null));
                    pathStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                    
                    Cell pathCell = pathRow.createCell(0);
                    pathCell.setCellValue(room.getFullPath());
                    pathCell.setCellStyle(pathStyle);
                    // 合并6列
                    sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(rowIndex - 1, rowIndex - 1, 0, 5));
                    
                    lastPath = room.getFullPath();
                }
                
                // 床位行
                Row row = sheet.createRow(rowIndex++);
                row.setHeightInPoints(20);
                
                // 根据床位状态选择样式
                CellStyle rowStyle = normalStyle;
                boolean hasResident = bed.getResidentName() != null && !bed.getResidentName().equals("-");
                
                // 如果有住宿人员，使用在住样式（黄色背景+红色字体）
                if (hasResident && "OCCUPIED".equals(bed.getStatus())) {
                    rowStyle = occupiedStyle;
                } else if ("DIRTY".equals(bed.getStatus())) {
                    rowStyle = dirtyStyle;
                } else if ("RESERVED".equals(bed.getStatus())) {
                    rowStyle = reservedStyle;
                }
                // VACANT空闲房间使用普通样式，不设置背景色
                
                // 床位行：位置列留空，只显示床号和铺位
                createCell(row, 0, "", rowStyle);
                createCell(row, 1, bed.getBedNo(), rowStyle);
                createCell(row, 2, bed.getPositionName() != null ? bed.getPositionName() : "-", rowStyle);
                createCell(row, 3, bed.getStatusName(), rowStyle);
                createCell(row, 4, bed.getResidentName() != null ? bed.getResidentName() : "-", rowStyle);
                createCell(row, 5, bed.getResidentCategory() != null ? bed.getResidentCategory() : "-", rowStyle);
            }
        }
        
        // 设置列宽
        sheet.setColumnWidth(0, 30 * 256); // 位置
        sheet.setColumnWidth(1, 15 * 256); // 床号
        sheet.setColumnWidth(2, 10 * 256); // 铺位
        sheet.setColumnWidth(3, 12 * 256); // 状态
        sheet.setColumnWidth(4, 15 * 256); // 住宿人员
        sheet.setColumnWidth(5, 12 * 256); // 分类
        
        // 输出Excel
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("法宝寺安单明细表_" + LocalDate.now(), "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        
        workbook.write(response.getOutputStream());
        workbook.close();
    }
    
    /**
     * 创建单元格并设置值和样式
     */
    private void createCell(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    @Override
    public void exportResidents(HttpServletResponse response) throws IOException {
        // 查询所有在住房位（status=OCCUPIED）
        List<BedDO> occupiedBeds = bedMapper.selectList(
            new LambdaQueryWrapper<BedDO>()
                .eq(BedDO::getStatus, "OCCUPIED")
                .isNotNull(BedDO::getCurrentResidentId)
        );
        
        // 获取当前在住人员ID列表
        Set<Long> residentIds = occupiedBeds.stream()
                .map(BedDO::getCurrentResidentId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        
        // 查询这些住户的详细信息
        Map<Long, ResidentDO> residentMap = new HashMap<>();
        if (!residentIds.isEmpty()) {
            List<ResidentDO> residents = residentMapper.selectListByIds(residentIds);
            residentMap = residents.stream().collect(Collectors.toMap(ResidentDO::getId, r -> r, (a, b) -> a));
        }
        
        // 预加载层级信息
        
        // 构造床位-房间-人员的完整信息列表
        List<BedResidentInfo> bedResidentList = new ArrayList<>();
        for (BedDO bed : occupiedBeds) {
            ResidentDO resident = residentMap.get(bed.getCurrentResidentId());
            if (resident == null) {
                continue;
            }
            
            // 构造房间全路径（直接使用数据库中存储的full_path字段）
            String roomFullPath = bed.getFullPath() != null ? bed.getFullPath() : "-";
            
            BedResidentInfo info = new BedResidentInfo();
            info.setResident(resident);
            info.setRoomFullPath(roomFullPath);
            info.setBed(bed);
            bedResidentList.add(info);
        }
        
        // 排序：僧众男->僧众女->居士男->居士女->游客
        bedResidentList.sort((a, b) -> {
            ResidentDO ra = a.getResident();
            ResidentDO rb = b.getResident();
            
            // 1. 按类别排序：僧众(fashi/僧众) > 居士(jushi) > 其他
            int catA = getCategoryOrder(ra.getCategory());
            int catB = getCategoryOrder(rb.getCategory());
            if (catA != catB) return catA - catB;
            
            // 2. 按性别排序：男(MAN) > 女(WOMAN) > 其他
            int genderA = getGenderOrder(ra.getGender());
            int genderB = getGenderOrder(rb.getGender());
            if (genderA != genderB) return genderA - genderB;
            
            // 3. 按姓名排序
            return StrUtil.blankToDefault(ra.getName(), "").compareTo(StrUtil.blankToDefault(rb.getName(), ""));
        });
        
        LocalDate today = LocalDate.now();
        
        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("住宿人员明细表");
        
        // 创建边框样式
        CellStyle borderStyle = workbook.createCellStyle();
        borderStyle.setBorderTop(BorderStyle.THIN);
        borderStyle.setBorderBottom(BorderStyle.THIN);
        borderStyle.setBorderLeft(BorderStyle.THIN);
        borderStyle.setBorderRight(BorderStyle.THIN);
        
        // 表头样式（带边框）
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 14);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setFont(headerFont);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        
        // 统计样式（带边框）
        CellStyle statsStyle = workbook.createCellStyle();
        Font statsFont = workbook.createFont();
        statsFont.setBold(true);
        statsFont.setFontHeightInPoints((short) 11);
        statsStyle.setAlignment(HorizontalAlignment.LEFT);
        statsStyle.setFont(statsFont);
        statsStyle.setBorderTop(BorderStyle.THIN);
        statsStyle.setBorderBottom(BorderStyle.THIN);
        statsStyle.setBorderLeft(BorderStyle.THIN);
        statsStyle.setBorderRight(BorderStyle.THIN);
        
        // 普通样式（带边框）
        CellStyle normalStyle = workbook.createCellStyle();
        normalStyle.setAlignment(HorizontalAlignment.LEFT);
        normalStyle.setBorderTop(BorderStyle.THIN);
        normalStyle.setBorderBottom(BorderStyle.THIN);
        normalStyle.setBorderLeft(BorderStyle.THIN);
        normalStyle.setBorderRight(BorderStyle.THIN);
        
        // 第一行：表头（包含日期）
        Row titleRow = sheet.createRow(0);
        titleRow.setHeightInPoints(30);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("法宝寺住宿人员明细表（" + today + "）");
        titleCell.setCellStyle(headerStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 9)); // 合并到隐藏列
        
        // 第二行：统计信息（包含日期）
        Row statsRow = sheet.createRow(1);
        statsRow.setHeightInPoints(25);
        createCell(statsRow, 0, "统计日期：" + today + "  总人数：" + bedResidentList.size(), statsStyle);
        
        // 第三行：表头（最后3列为隐藏列，用于批量导入）
        Row headerRow = sheet.createRow(2);
        headerRow.setHeightInPoints(25);
        String[] headers = {"姓名", "身份证号", "电话", "性别", "年龄", "籍贯", "住宿房间", "床位ID", "入住开始时间", "入住结束时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // 填充数据
        int rowIndex = 3;
        for (BedResidentInfo info : bedResidentList) {
            ResidentDO resident = info.getResident();
            BedDO bed = info.getBed();
            Row row = sheet.createRow(rowIndex++);
            row.setHeightInPoints(20);
            
            // 姓名
            createCell(row, 0, StrUtil.blankToDefault(resident.getName(), "-"), normalStyle);
            // 身份证号
            createCell(row, 1, StrUtil.blankToDefault(resident.getIdCard(), "-"), normalStyle);
            // 电话
            createCell(row, 2, StrUtil.blankToDefault(resident.getPhone(), "-"), normalStyle);
            // 性别
            String genderName = convertGender(resident.getGender());
            createCell(row, 3, genderName, normalStyle);
            // 年龄
            String ageStr = resident.getAge() != null ? String.valueOf(resident.getAge()) : "-";
            createCell(row, 4, ageStr, normalStyle);
            // 籍贯
            createCell(row, 5, StrUtil.blankToDefault(resident.getNativePlace(), "-"), normalStyle);
            // 住宿房间
            createCell(row, 6, StrUtil.blankToDefault(info.getRoomFullPath(), "-"), normalStyle);
            // 床位ID（隐藏列，用于批量导入）
            createCell(row, 7, bed != null && bed.getId() != null ? String.valueOf(bed.getId()) : "-", normalStyle);
            // 入住开始时间（隐藏列）
            createCell(row, 8, bed != null && bed.getCurrentCheckInTime() != null ? bed.getCurrentCheckInTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "-", normalStyle);
            // 入住结束时间（隐藏列）
            createCell(row, 9, bed != null && bed.getExpectedCheckOutTime() != null ? bed.getExpectedCheckOutTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "-", normalStyle);
        }
        
        // 设置列宽（姓名5汉字约12字符，电话15字符，隐藏列设为0）
        sheet.setColumnWidth(0, 12 * 256); // 姓名（5个汉字）
        sheet.setColumnWidth(1, 22 * 256); // 身份证号
        sheet.setColumnWidth(2, 15 * 256); // 电话
        sheet.setColumnWidth(3, 8 * 256);  // 性别
        sheet.setColumnWidth(4, 8 * 256);  // 年龄
        sheet.setColumnWidth(5, 15 * 256); // 籍贯
        sheet.setColumnWidth(6, 30 * 256); // 住宿房间
        sheet.setColumnWidth(7, 0);        // 床位ID（隐藏）
        sheet.setColumnWidth(8, 0);        // 入住开始时间（隐藏）
        sheet.setColumnWidth(9, 0);        // 入住结束时间（隐藏）
        
        // 输出Excel
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("法宝寺住宿人员明细表_" + today, "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        
        workbook.write(response.getOutputStream());
        workbook.close();
    }
    
    /**
     * 床位-住户信息内部类
     */
    private static class BedResidentInfo {
        private ResidentDO resident;
        private String roomFullPath;
        private BedDO bed;
        
        public ResidentDO getResident() {
            return resident;
        }
        
        public void setResident(ResidentDO resident) {
            this.resident = resident;
        }
        
        public String getRoomFullPath() {
            return roomFullPath;
        }
        
        public void setRoomFullPath(String roomFullPath) {
            this.roomFullPath = roomFullPath;
        }
        
        public BedDO getBed() {
            return bed;
        }
        
        public void setBed(BedDO bed) {
            this.bed = bed;
        }
    }
    
    /**
     * 转换性别枚举为中文
     */
    private String convertGender(String gender) {
        if (gender == null) {
            return "-";
        }
        switch (gender) {
            case "MAN":
                return "男";
            case "WOMAN":
                return "女";
            case "NOLIMIT":
                return "不限";
            default:
                return gender;
        }
    }
    
    /**
     * 获取类别排序顺序：僧众(fashi/僧众)=1 > 居士(jushi)=2 > 其他=3
     */
    private int getCategoryOrder(String category) {
        if (category == null) return 3;
        if ("fashi".equals(category) || "僧众".equals(category)) return 1;
        if ("jushi".equals(category) || "居士".equals(category)) return 2;
        return 3;
    }

    @Override
    public List<ResidentInfoVO> getResidentsByCategory(String categoryType) {
        // 查询所有当前有住户的床位（OCCUPIED 或 RESERVED 状态）
        List<BedDO> occupiedBeds = bedMapper.selectList(new LambdaQueryWrapper<BedDO>()
                .in(BedDO::getStatus, BedStatusEnum.OCCUPIED, BedStatusEnum.RESERVED)
                .isNotNull(BedDO::getCurrentResidentId));

        // 查询所有暂时离寺的占用记录
        List<BedOccupancyDO> temporaryLeaveRecords = bedOccupancyMapper.selectList(
                new LambdaQueryWrapper<BedOccupancyDO>()
                        .eq(BedOccupancyDO::getStatus, 2) // 暂时离寺状态
        );

        if (CollUtil.isEmpty(occupiedBeds) && CollUtil.isEmpty(temporaryLeaveRecords)) {
            return Collections.emptyList();
        }

        // 构建 bedId -> BedDO 的映射
        Map<Long, BedDO> bedMap = new HashMap<>();
        if (!CollUtil.isEmpty(occupiedBeds)) {
            for (BedDO bed : occupiedBeds) {
                bedMap.put(bed.getId(), bed);
            }
        }

        // 构建 residentId -> bedId 的映射（在住人员）
        Map<Long, Long> residentBedMap = new HashMap<>();
        if (!CollUtil.isEmpty(occupiedBeds)) {
            for (BedDO bed : occupiedBeds) {
                if (bed.getCurrentResidentId() != null) {
                    residentBedMap.put(bed.getCurrentResidentId(), bed.getId());
                }
            }
        }

        // 构建暂时离寺的 residentId 集合
        Set<Long> temporaryLeaveResidentIds = new HashSet<>();
        if (!CollUtil.isEmpty(temporaryLeaveRecords)) {
            for (BedOccupancyDO record : temporaryLeaveRecords) {
                if (record.getResidentId() != null) {
                    temporaryLeaveResidentIds.add(record.getResidentId());
                }
            }
        }

        // 收集所有需要查询的 residentId
        Set<Long> allResidentIds = new HashSet<>();
        allResidentIds.addAll(residentBedMap.keySet());
        allResidentIds.addAll(temporaryLeaveResidentIds);

        if (allResidentIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<ResidentDO> residents = residentMapper.selectListByIds(allResidentIds);

        // 查询所有房间信息用于构建路径
        List<RoomDO> allRooms = roomMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, RoomDO> roomMap = allRooms.stream()
                .collect(Collectors.toMap(RoomDO::getId, r -> r));
        List<UnitDO> allUnits = unitMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, UnitDO> unitMap = allUnits.stream()
                .collect(Collectors.toMap(UnitDO::getId, u -> u));
        List<BuildingDO> allBuildings = buildingMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, BuildingDO> buildingMap = allBuildings.stream()
                .collect(Collectors.toMap(BuildingDO::getId, b -> b));

        List<ResidentInfoVO> result = new ArrayList<>();

        for (ResidentDO resident : residents) {
            ResidentInfoVO vo = new ResidentInfoVO();
            vo.setId(resident.getId());
            vo.setName(resident.getName());
            vo.setGender(resident.getGender());
            vo.setGenderName("MAN".equalsIgnoreCase(resident.getGender()) ? "男" : "WOMAN".equalsIgnoreCase(resident.getGender()) ? "女" : "不限");
            vo.setCategory(resident.getCategory());
            vo.setCategoryName(getCategoryDisplayName(resident.getCategory()));
            vo.setPhone(resident.getPhone());

            boolean isMonastic = isMonastic(resident.getCategory());
            boolean isMale = "MAN".equalsIgnoreCase(resident.getGender());
            boolean isFemale = "WOMAN".equalsIgnoreCase(resident.getGender());

            // 根据类别类型过滤
            boolean match = false;
            switch (categoryType) {
                case "MALE_MONK":
                    match = isMonastic && isMale && !temporaryLeaveResidentIds.contains(resident.getId());
                    break;
                case "FEMALE_MONK":
                    match = isMonastic && isFemale && !temporaryLeaveResidentIds.contains(resident.getId());
                    break;
                case "MALE_LAITY":
                    match = !isMonastic && isMale && !temporaryLeaveResidentIds.contains(resident.getId());
                    break;
                case "FEMALE_LAITY":
                    match = !isMonastic && isFemale && !temporaryLeaveResidentIds.contains(resident.getId());
                    break;
                case "TEMPORARY_LEAVE":
                    match = temporaryLeaveResidentIds.contains(resident.getId());
                    break;
            }

            if (!match) {
                continue;
            }

            // 获取房间路径
            if (residentBedMap.containsKey(resident.getId())) {
                Long bedId = residentBedMap.get(resident.getId());
                BedDO bed = bedMap.get(bedId);
                if (bed != null) {
                    vo.setBedNo(bed.getBedNo());
                    vo.setPositionName(getPositionName(bed.getPosition()));
                    // 构建房间路径
                    String roomPath = buildRoomPath(bed, roomMap, unitMap, buildingMap);
                    vo.setRoomPath(roomPath);
                }
            } else if (temporaryLeaveResidentIds.contains(resident.getId())) {
                // 暂时离寺的人员，查找其之前的床位信息
                for (BedOccupancyDO record : temporaryLeaveRecords) {
                    if (record.getResidentId() != null && record.getResidentId().equals(resident.getId())) {
                        BedDO bed = bedMap.get(record.getBedId());
                        if (bed != null) {
                            vo.setBedNo(bed.getBedNo());
                            vo.setPositionName(getPositionName(bed.getPosition()));
                            String roomPath = buildRoomPath(bed, roomMap, unitMap, buildingMap);
                            vo.setRoomPath(roomPath);
                            break;
                        }
                    }
                }
            }

            result.add(vo);
        }

        return result;
    }

    /**
     * 获取类别显示名称
     */
    private String getCategoryDisplayName(String category) {
        if (category == null) return "其他";
        switch (category) {
            case "fashi":
            case "僧众":
                return "僧众";
            case "jushi":
            case "居士":
                return "居士";
            case "yigong":
            case "义工":
                return "义工";
            case "fangke":
            case "访客":
                return "访客";
            default:
                return "其他";
        }
    }

    /**
     * 获取铺位位置名称
     */
    private String getPositionName(String position) {
        if (position == null) return "";
        switch (position) {
            case "LOWER":
                return "下铺";
            case "MIDDLE":
                return "中铺";
            case "UPPER":
                return "上铺";
            default:
                return "";
        }
    }

    /**
     * 构建房间完整路径
     */
    private String buildRoomPath(BedDO bed, Map<Long, RoomDO> roomMap, Map<Long, UnitDO> unitMap, Map<Long, BuildingDO> buildingMap) {
        if (bed.getParentType() == null || bed.getParentId() == null) {
            return "";
        }

        List<String> parts = new ArrayList<>();

        switch (bed.getParentType()) {
            case "BUILDING": {
                BuildingDO bldg1 = buildingMap.get(bed.getParentId());
                if (bldg1 != null) {
                    parts.add(bldg1.getName());
                }
                break;
            }
            case "UNIT": {
                UnitDO unit1 = unitMap.get(bed.getParentId());
                if (unit1 != null) {
                    BuildingDO bldg2 = buildingMap.get(unit1.getBuildingId());
                    if (bldg2 != null) {
                        parts.add(bldg2.getName());
                    }
                    parts.add(unit1.getName());
                }
                break;
            }
            case "ROOM": {
                RoomDO room1 = roomMap.get(bed.getParentId());
                if (room1 != null) {
                    if (room1.getUnitId() != null) {
                        UnitDO unit2 = unitMap.get(room1.getUnitId());
                        if (unit2 != null) {
                            BuildingDO bldg3 = buildingMap.get(unit2.getBuildingId());
                            if (bldg3 != null) {
                                parts.add(bldg3.getName());
                            }
                            parts.add(unit2.getName());
                        }
                    }
                    parts.add(room1.getRoomNo());
                }
                break;
            }
        }

        return String.join("-", parts);
    }

}
