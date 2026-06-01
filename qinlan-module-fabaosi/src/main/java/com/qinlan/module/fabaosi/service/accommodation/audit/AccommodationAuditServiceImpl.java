package com.qinlan.module.fabaosi.service.accommodation.audit;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.audit.AccommodationAuditPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.audit.AccommodationAuditRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.activity.ActivityDO;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormDO;
import com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionDO;
import com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionValueDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.UnitDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BuildingDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomTypeDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedOccupancyDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.ResidentDO;
import com.qinlan.module.fabaosi.dal.mysql.activity.ActivityMapper;
import com.qinlan.module.fabaosi.dal.mysql.form.FormMapper;
import com.qinlan.module.fabaosi.dal.mysql.formsubmission.FormSubmissionMapper;
import com.qinlan.module.fabaosi.dal.mysql.formsubmission.FormSubmissionValueMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.RoomMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.UnitMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BuildingMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.RoomTypeMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedOccupancyMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.ResidentMapper;
import com.qinlan.module.fabaosi.service.blacklist.BlacklistService;
import com.qinlan.module.fabaosi.service.formsubmission.FormSubmissionService;
import com.qinlan.module.fabaosi.enums.BedParentTypeEnum;
import com.qinlan.module.fabaosi.enums.ResidentStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 住宿审核 Service 实现类
 */
@Slf4j
@Service
@Validated
public class AccommodationAuditServiceImpl implements AccommodationAuditService {

    @Resource
    private FormSubmissionMapper submissionMapper;

    @Resource
    private FormSubmissionValueMapper valueMapper;

    @Resource
    private FormMapper formMapper;

    @Resource
    private ActivityMapper activityMapper;

    @Resource
    private FormSubmissionService submissionService;

    @Resource
    private BlacklistService blacklistService;

    @Resource
    private RoomMapper roomMapper;

    @Resource
    private UnitMapper unitMapper;

    @Resource
    private BuildingMapper buildingMapper;

    @Resource
    private RoomTypeMapper roomTypeMapper;

    @Resource
    private BedMapper bedMapper;

    @Resource
    private BedOccupancyMapper bedOccupancyMapper;

    @Resource
    private ResidentMapper residentMapper;

    @Override
    public PageResult<AccommodationAuditRespVO> getAccommodationAuditPage(AccommodationAuditPageReqVO reqVO) {
        // 查询住宿相关的表单提交
        // 1. bizType = 'accommodation' (新的住宿申请)
        // 2. 或者 bizType = 'activity' 且 formId 对应的是活动的住宿表单（历史数据）
        
        // 先查询所有有住宿表单的活动
        List<ActivityDO> activitiesWithAccommodation = activityMapper.selectList(
                Wrappers.<ActivityDO>lambdaQuery()
                        .isNotNull(ActivityDO::getAccommodationFormId)
                        .ne(ActivityDO::getAccommodationFormId, 0)
        );
        
        // 收集所有住宿表单ID
        Set<Long> accommodationFormIds = activitiesWithAccommodation.stream()
                .map(ActivityDO::getAccommodationFormId)
                .collect(Collectors.toSet());
        
        // 构建查询条件：bizType='accommodation' OR (bizType='activity' AND formId IN 住宿表单IDs)
        LambdaQueryWrapper<FormSubmissionDO> queryWrapper = Wrappers.<FormSubmissionDO>lambdaQuery()
                .and(wrapper -> {
                    wrapper.eq(FormSubmissionDO::getBizType, "accommodation");
                    if (!accommodationFormIds.isEmpty()) {
                        wrapper.or().in(FormSubmissionDO::getFormId, accommodationFormIds);
                    }
                });

        // 按状态筛选
        if (reqVO.getStatus() != null) {
            queryWrapper.eq(FormSubmissionDO::getStatus, reqVO.getStatus());
        }

        // 按活动ID筛选
        if (reqVO.getActivityId() != null) {
            queryWrapper.eq(FormSubmissionDO::getBizId, reqVO.getActivityId());
        }

        // 排序：按提交时间倒序
        queryWrapper.orderByDesc(FormSubmissionDO::getSubmitTime);

        // 分页查询
        PageResult<FormSubmissionDO> pageResult = submissionMapper.selectPage(reqVO, queryWrapper);

        // 转换为RespVO
        List<AccommodationAuditRespVO> respList = pageResult.getList().stream()
                .map(this::convertToRespVO)
                .collect(Collectors.toList());

        return new PageResult<>(respList, pageResult.getTotal());
    }

    @Override
    public List<AccommodationAuditRespVO> getAccommodationAuditList(AccommodationAuditPageReqVO reqVO) {
        // 复用分页查询逻辑，但不分页
        // 先查询所有有住宿表单的活动
        List<ActivityDO> activitiesWithAccommodation = activityMapper.selectList(
                Wrappers.<ActivityDO>lambdaQuery()
                        .isNotNull(ActivityDO::getAccommodationFormId)
                        .ne(ActivityDO::getAccommodationFormId, 0)
        );
        
        // 收集所有住宿表单ID
        Set<Long> accommodationFormIds = activitiesWithAccommodation.stream()
                .map(ActivityDO::getAccommodationFormId)
                .collect(Collectors.toSet());
        
        // 构建查询条件：bizType='accommodation' OR (bizType='activity' AND formId IN 住宿表单IDs)
        LambdaQueryWrapper<FormSubmissionDO> queryWrapper = Wrappers.<FormSubmissionDO>lambdaQuery()
                .and(wrapper -> {
                    wrapper.eq(FormSubmissionDO::getBizType, "accommodation");
                    if (!accommodationFormIds.isEmpty()) {
                        wrapper.or().in(FormSubmissionDO::getFormId, accommodationFormIds);
                    }
                });

        // 按状态筛选
        if (reqVO.getStatus() != null) {
            queryWrapper.eq(FormSubmissionDO::getStatus, reqVO.getStatus());
        }

        // 按活动ID筛选
        if (reqVO.getActivityId() != null) {
            queryWrapper.eq(FormSubmissionDO::getBizId, reqVO.getActivityId());
        }

        // 排序：按提交时间倒序
        queryWrapper.orderByDesc(FormSubmissionDO::getSubmitTime);

        // 查询所有数据（不分页）
        List<FormSubmissionDO> list = submissionMapper.selectList(queryWrapper);

        // 转换为RespVO
        return list.stream()
                .map(this::convertToRespVO)
                .collect(Collectors.toList());
    }

    @Override
    public AccommodationAuditRespVO getAccommodationAuditDetail(Long id) {
        FormSubmissionDO submission = submissionMapper.selectById(id);
        if (submission == null) {
            throw new RuntimeException("住宿申请不存在");
        }
        AccommodationAuditRespVO respVO = convertToRespVO(submission);
        
        // 尝试从住宿人员表中获取房间信息（如果已通过审核并分配了床位）
        if (submission.getStatus() != null && submission.getStatus() == 1) {
            // 已通过审核，查找对应的住宿人员记录
            List<ResidentDO> residents = residentMapper.selectList(
                    Wrappers.<ResidentDO>lambdaQuery()
                            .eq(ResidentDO::getSourceSubmissionId, id)
                            .last("LIMIT 1")
            );
            if (!residents.isEmpty()) {
                ResidentDO resident = residents.get(0);
                respVO.setLiveRoomId(resident.getLiveRoomId());
                respVO.setLiveRoomDesc(resident.getLiveRoomDesc());
                respVO.setLiveBeginDate(resident.getLiveBeginDate() != null ? resident.getLiveBeginDate().toString() : null);
                respVO.setLiveEndDate(resident.getLiveEndDate() != null ? resident.getLiveEndDate().toString() : null);
                respVO.setRemark(resident.getRemark());
            }
        }
        
        return respVO;
    }

    @Override
    public void auditAccommodation(Long id, Integer status, String reason, Boolean addToBlacklist, Long roomId,
                                  LocalDate liveBeginDate, LocalDate liveEndDate) {
        log.info("审核住宿申请: id={}, status={}, roomId={}, liveBeginDate={}, liveEndDate={}", 
                id, status, roomId, liveBeginDate, liveEndDate);

        // 更新状态
        submissionService.updateSubmissionStatus(id, status);

        // 如果通过且分配了床位，创建入住记录
        if (status == 1 && roomId != null) {
            // 1. 查询床位信息
            BedDO bed = bedMapper.selectById(roomId);
            if (bed != null) {
                // 2. 获取住宿申请详情（姓名、手机号）
                AccommodationAuditRespVO detail = getAccommodationAuditDetail(id);
                
                // 3. 计算床位完整路径描述
                String bedFullPath = calculateBedFullPath(bed);
                
                // 4. 如果未传入住时间，默认使用当前日期
                LocalDate actualBeginDate = liveBeginDate != null ? liveBeginDate : LocalDate.now();
                
                // 5. 创建或查找住宿人员（同时写入房间ID、路径描述和入住时间）
                Long residentId = createOrFindResident(detail, roomId, bedFullPath, actualBeginDate, liveEndDate);
                
                // 6. 创建床位占用记录
                createBedOccupancy(roomId, residentId, detail);
                
                // 7. 更新床位状态为已占用
                BedDO updateBed = new BedDO();
                updateBed.setId(roomId);
                updateBed.setStatus("OCCUPIED");
                updateBed.setCurrentResidentId(residentId);
                updateBed.setCurrentCheckInTime(java.time.LocalDateTime.now());
                bedMapper.updateById(updateBed);
                
                log.info("创建入住记录成功: bedId={}, residentId={}, bedPath={}", roomId, residentId, bedFullPath);
            }
        }

        // 如果拒绝且需要加入黑名单
        if (status == 2 && Boolean.TRUE.equals(addToBlacklist)) {
            // 获取住宿申请详情
            AccommodationAuditRespVO detail = getAccommodationAuditDetail(id);

            // 如果姓名或手机号不为空，则加入全局黑名单
            if (detail.getName() != null || detail.getPhone() != null) {
                com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO blacklist =
                        com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO.builder()
                                .name(detail.getName())
                                .phone(detail.getPhone())
                                .reason(reason)
                                .submissionId(id)
                                .activityId(BlacklistService.GLOBAL_BLACKLIST_ACTIVITY_ID)
                                .blacklistType(BlacklistService.BLACKLIST_TYPE_ALL_ACTIVITY)
                                .bizType("accommodation")
                                .build();

                // 添加到黑名单
                blacklistService.batchAddBlacklist(Collections.singletonList(blacklist));
                log.info("住宿申请加入全局住宿黑名单: name={}, phone={}, reason={}",
                        detail.getName(), detail.getPhone(), reason);
            }
        }
    }

    @Override
    public List<AccommodationAuditRespVO.RoomInfoVO> getAvailableRooms(String gender) {
        log.debug("[床位筛选] 申请人性别={}", gender);
        
        // 标准化申请人性别（兼容中文"男"/"女"和英文"MAN"/"WOMAN"）
        String normalizedGender = normalizeGender(gender);
        
        // 直接在SQL层面过滤：空闲床位 + 性别匹配（使用冗余字段gender）
        // 执行的SQL: SELECT * FROM fabaosi_bed 
        //            WHERE status = 'VACANT' 
        //              AND (gender IS NULL OR gender = 'NOLIMIT' OR gender = ?)
        //            ORDER BY sort ASC, id DESC
        log.debug("[床位筛选] 执行SQL: SELECT * FROM fabaosi_bed WHERE status = 'VACANT' AND (gender IS NULL OR gender = 'NOLIMIT' OR gender = '{}')", normalizedGender);
        
        List<BedDO> vacantBeds = bedMapper.selectList(
                Wrappers.<BedDO>lambdaQuery()
                        .eq(BedDO::getStatus, "VACANT")  // 只查询空闲床位
                        .and(wrapper -> wrapper
                                .isNull(BedDO::getGender)  // gender为null（不限）
                                .or().eq(BedDO::getGender, "NOLIMIT")  // 或明确标记为不限
                                .or().eq(BedDO::getGender, normalizedGender)  // 或匹配申请人性别
                        )
        );
        log.debug("[床位筛选] SQL执行完毕，查询到 {} 个匹配床位（已过滤性别）", vacantBeds.size());

        if (vacantBeds.isEmpty()) {
            log.debug("[床位筛选] 没有匹配的空闲床位");
            return Collections.emptyList();
        }

        // 2. 批量查询房间信息（用于路径拼接）
        List<Long> roomIds = vacantBeds.stream()
                .filter(b -> BedParentTypeEnum.isRoom(b.getParentType()))
                .map(BedDO::getRoomId)
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());
        List<RoomDO> rooms = roomIds.isEmpty() ? Collections.emptyList() : roomMapper.selectBatchIds(roomIds);
        Map<Long, RoomDO> roomMap = rooms.stream().collect(Collectors.toMap(RoomDO::getId, r -> r));

        // 3. 批量查询单元信息
        List<Long> unitIds = vacantBeds.stream()
                .filter(b -> BedParentTypeEnum.isUnit(b.getParentType()))
                .map(BedDO::getParentId)
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());
        roomIds.forEach(rid -> {
            RoomDO room = roomMap.get(rid);
            if (room != null && room.getUnitId() != null) {
                unitIds.add(room.getUnitId());
            }
        });
        List<UnitDO> units = unitIds.isEmpty() ? Collections.emptyList() : unitMapper.selectBatchIds(unitIds.stream().distinct().collect(Collectors.toList()));
        Map<Long, UnitDO> unitMap = units.stream().collect(Collectors.toMap(UnitDO::getId, u -> u));

        // 4. 批量查询楼栋信息
        List<Long> buildingIds = vacantBeds.stream()
                .filter(b -> BedParentTypeEnum.isBuilding(b.getParentType()))
                .map(BedDO::getParentId)
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());
        unitIds.forEach(uid -> {
            UnitDO unit = unitMap.get(uid);
            if (unit != null && unit.getBuildingId() != null) {
                buildingIds.add(unit.getBuildingId());
            }
        });
        List<BuildingDO> buildings = buildingIds.isEmpty() ? Collections.emptyList() : buildingMapper.selectBatchIds(buildingIds.stream().distinct().collect(Collectors.toList()));
        Map<Long, BuildingDO> buildingMap = buildings.stream().collect(Collectors.toMap(BuildingDO::getId, b -> b));

        // 5. 批量查询房型信息
        List<Long> roomTypeIds = buildings.stream().map(BuildingDO::getRoomTypeId).filter(id -> id != null).distinct().collect(Collectors.toList());
        List<RoomTypeDO> roomTypes = roomTypeIds.isEmpty() ? Collections.emptyList() : roomTypeMapper.selectBatchIds(roomTypeIds);
        Map<Long, RoomTypeDO> roomTypeMap = roomTypes.stream().collect(Collectors.toMap(RoomTypeDO::getId, rt -> rt));

        // 6. 遍历空闲床位，拼接完整路径（SQL已过滤性别，此处只需拼接显示路径）
        List<AccommodationAuditRespVO.RoomInfoVO> result = new ArrayList<>();
        
        for (BedDO bed : vacantBeds) {
            List<String> pathParts = new ArrayList<>();
            
            // 拼接路径信息（仅用于显示）
            if (BedParentTypeEnum.isRoom(bed.getParentType())) {
                RoomDO room = roomMap.get(bed.getParentId());
                if (room == null) continue;
                
                UnitDO unit = unitMap.get(room.getUnitId());
                BuildingDO building = unit != null ? buildingMap.get(unit.getBuildingId()) : null;
                RoomTypeDO roomType = building != null ? roomTypeMap.get(building.getRoomTypeId()) : null;
                
                if (roomType != null) pathParts.add(roomType.getName());
                if (building != null) pathParts.add(building.getName());
                if (unit != null) pathParts.add(unit.getName());
                pathParts.add(room.getRoomNo());
                
            } else if (BedParentTypeEnum.isUnit(bed.getParentType())) {
                UnitDO unit = unitMap.get(bed.getParentId());
                if (unit == null) continue;
                
                BuildingDO building = buildingMap.get(unit.getBuildingId());
                if (building != null) {
                    RoomTypeDO roomType = roomTypeMap.get(building.getRoomTypeId());
                    if (roomType != null) pathParts.add(roomType.getName());
                    pathParts.add(building.getName());
                }
                pathParts.add(unit.getName());
                
            } else if (BedParentTypeEnum.isBuilding(bed.getParentType())) {
                BuildingDO building = buildingMap.get(bed.getParentId());
                if (building == null) continue;
                RoomTypeDO roomType = roomTypeMap.get(building.getRoomTypeId());
                if (roomType != null) pathParts.add(roomType.getName());
                pathParts.add(building.getName());
            }
            
            // 添加床位号
            pathParts.add(bed.getBedNo());
            
            AccommodationAuditRespVO.RoomInfoVO vo = new AccommodationAuditRespVO.RoomInfoVO();
            vo.setId(bed.getId());
            vo.setRoomNo(bed.getBedNo());
            vo.setGender(bed.getGender() != null ? bed.getGender().toUpperCase() : null);
            vo.setFullPath(String.join("/", pathParts));
            vo.setParentType(bed.getParentType());
            vo.setParentId(bed.getParentId());

            result.add(vo);
        }

        log.debug("[床位筛选] 完成，返回 {} 个匹配床位", result.size());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAuditAccommodation(List<Long> ids, Integer status, String reason, Boolean addToBlacklist) {
        if (ids == null || ids.isEmpty()) {
            throw new RuntimeException("ID列表不能为空");
        }

        log.info("批量审核住宿申请: 数量={}, status={}", ids.size(), status);

        // 批量审核
        int successCount = 0;
        int failCount = 0;
        for (Long id : ids) {
            try {
                auditAccommodation(id, status, reason, addToBlacklist, null, null, null);
                successCount++;
                log.info("批量审核住宿申请成功, ID: {}, 状态: {}", id, status);
            } catch (Exception e) {
                failCount++;
                log.error("批量审核住宿申请失败, ID: {}, 错误: {}", id, e.getMessage());
            }
        }

        log.info("批量审核完成: 总数={}, 成功={}, 失败={}", ids.size(), successCount, failCount);

        if (failCount > 0) {
            throw new RuntimeException("批量审核部分失败，成功" + successCount + "条，失败" + failCount + "条");
        }
    }

    /**
     * 标准化性别值（兼容中文和英文）
     * 男/MAN → MAN, 女/WOMAN → WOMAN, NOLIMIT → NOLIMIT
     */
    private String normalizeGender(String gender) {
        if (gender == null) return null;
        if ("男".equals(gender) || "MAN".equalsIgnoreCase(gender)) return "MAN";
        if ("女".equals(gender) || "WOMAN".equalsIgnoreCase(gender)) return "WOMAN";
        if ("NOLIMIT".equalsIgnoreCase(gender) || "不限".equals(gender)) return "NOLIMIT";
        return gender.toUpperCase();
    }

    /**
     * 转换为RespVO
     */
    private AccommodationAuditRespVO convertToRespVO(FormSubmissionDO submission) {
        AccommodationAuditRespVO respVO = BeanUtils.toBean(submission, AccommodationAuditRespVO.class);

        // 查询字段值
        List<FormSubmissionValueDO> values = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getSubmissionId, submission.getId())
        );

        // 转换为ValueVO
        List<AccommodationAuditRespVO.ValueVO> valueVOs = values.stream()
                .map(value -> {
                    AccommodationAuditRespVO.ValueVO vo = new AccommodationAuditRespVO.ValueVO();
                    vo.setFieldDefId(value.getFieldDefId());
                    vo.setFieldCode(value.getFieldCode());
                    vo.setDataType(value.getDataType());
                    vo.setValueString(value.getValueString());
                    vo.setValueNumber(value.getValueNumber());
                    vo.setValueDate(value.getValueDate());
                    vo.setValueText(value.getValueText());
                    return vo;
                })
                .collect(Collectors.toList());

        respVO.setValues(valueVOs);

        // 构建valueMap
        Map<String, Object> valueMap = new HashMap<>();
        for (FormSubmissionValueDO value : values) {
            valueMap.put(value.getFieldCode(), extractDisplayValue(value));
        }
        respVO.setValueMap(valueMap);

        // 提取姓名和手机号
        log.info("开始提取住宿申请ID={} 的姓名和手机号，共{}个字段", submission.getId(), values.size());
        for (FormSubmissionValueDO value : values) {
            String fieldCode = value.getFieldCode();
            log.info("字段code: [{}], value: [{}]", fieldCode, value.getValueString());
            
            // 匹配姓名字段（zhusuname、name或包含name的字段）
            if (fieldCode != null && (fieldCode.equals("zhusuname") || 
                    fieldCode.toLowerCase().contains("name"))) {
                respVO.setName(value.getValueString());
                log.info("✓ 找到姓名: {}", value.getValueString());
            }
            // 匹配手机号字段（mobile、phone、shouji、手机等）
            else if (fieldCode != null && (fieldCode.equalsIgnoreCase("mobile") ||
                    fieldCode.toLowerCase().contains("phone") || 
                    fieldCode.toLowerCase().contains("shouji") ||
                    fieldCode.contains("手机"))) {
                // 手机号可能存储为STRING或NUMBER类型
                String phoneValue = value.getValueString();
                if (phoneValue == null && value.getValueNumber() != null) {
                    // NUMBER类型转为字符串，去掉小数部分（手机号应该是整数）
                    phoneValue = value.getValueNumber().longValue() + "";
                }
                respVO.setPhone(phoneValue);
                log.info("✓ 找到手机号: {}", phoneValue);
            }
            // 提取性别字段（gender、sex、xingbie、性别等）
            else if (fieldCode != null && (fieldCode.equalsIgnoreCase("gender") ||
                    fieldCode.equalsIgnoreCase("sex") ||
                    fieldCode.toLowerCase().contains("xingbie") ||
                    fieldCode.contains("性别"))) {
                String genderValue = value.getValueString();
                // 转换为枚举值：男→MAN，女→WOMAN
                if ("男".equals(genderValue)) {
                    respVO.setGender("MAN");
                } else if ("女".equals(genderValue)) {
                    respVO.setGender("WOMAN");
                } else if (genderValue != null) {
                    respVO.setGender(genderValue.toUpperCase());
                }
                log.info("✓ 找到性别: {} -> {}", genderValue, respVO.getGender());
            }
            // 提取入住开始时间
            else if (fieldCode != null && fieldCode.equalsIgnoreCase("livebegindate")) {
                respVO.setLiveBeginDate(value.getValueString());
            }
            // 提取入住离开时间
            else if (fieldCode != null && fieldCode.equalsIgnoreCase("ruzhuenddate")) {
                respVO.setLiveEndDate(value.getValueString());
            }
        }
        
        // 如果没有找到姓名或手机号，记录警告
        if (respVO.getName() == null || respVO.getPhone() == null) {
            log.warn("住宿申请ID={} 未能提取姓名或手机号, 当前name={}, phone={}", 
                    submission.getId(), respVO.getName(), respVO.getPhone());
        } else {
            log.info("✓ 成功提取 - 姓名: {}, 手机号: {}", respVO.getName(), respVO.getPhone());
        }

        // 查询表单名称
        if (submission.getFormId() != null) {
            FormDO form = formMapper.selectById(submission.getFormId());
            if (form != null) {
                respVO.setFormName(form.getName());
            }
        }

        // 判断来源类型并查询活动名称
        if (submission.getBizId() != null) {
            ActivityDO activity = activityMapper.selectById(submission.getBizId());
            if (activity != null) {
                respVO.setSourceType("activity_registration");
                respVO.setSourceTypeText("活动报名");
                respVO.setActivityName(activity.getTitle());
            } else {
                respVO.setSourceType("manual");
                respVO.setSourceTypeText("手动申请");
            }
        } else {
            respVO.setSourceType("manual");
            respVO.setSourceTypeText("手动申请");
        }

        // 状态文本
        if (submission.getStatus() != null) {
            switch (submission.getStatus()) {
                case 0:
                    respVO.setStatusText("待审核");
                    break;
                case 1:
                    respVO.setStatusText("已通过");
                    break;
                case 2:
                    respVO.setStatusText("已拒绝");
                    break;
            }
        }

        // 如果状态为已拒绝，从黑名单表中查询拒绝原因
        if (submission.getStatus() != null && submission.getStatus() == 2) {
            List<com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO> blacklists = 
                    blacklistService.getBlacklistBySubmissionId(submission.getId());
            if (blacklists != null && !blacklists.isEmpty()) {
                // 取第一条黑名单记录的原因
                respVO.setRejectReason(blacklists.get(0).getReason());
            }
        }

        return respVO;
    }

    /**
     * 提取显示值
     */
    private Object extractDisplayValue(FormSubmissionValueDO value) {
        if (value == null) {
            return null;
        }

        switch (value.getDataType()) {
            case "STRING":
                return value.getValueString();
            case "NUMBER":
                return value.getValueNumber();
            case "DATE":
                return value.getValueDate();
            case "TEXT":
                return value.getValueText();
            default:
                return value.getValueString();
        }
    }

    /**
     * 计算床位完整路径描述
     */
    private String calculateBedFullPath(BedDO bed) {
        List<String> pathParts = new ArrayList<>();
        
        if (BedParentTypeEnum.isRoom(bed.getParentType())) {
            // 房间层级：房型/楼栋/单元/房间/床位
            RoomDO room = roomMapper.selectById(bed.getParentId());
            if (room != null) {
                UnitDO unit = unitMapper.selectById(room.getUnitId());
                if (unit != null) {
                    BuildingDO building = buildingMapper.selectById(unit.getBuildingId());
                    if (building != null) {
                        RoomTypeDO roomType = roomTypeMapper.selectById(building.getRoomTypeId());
                        if (roomType != null) {
                            pathParts.add(roomType.getName());
                        }
                        pathParts.add(building.getName());
                    }
                    pathParts.add(unit.getName());
                }
                pathParts.add(room.getRoomNo());
            }
        } else if (BedParentTypeEnum.isUnit(bed.getParentType())) {
            // 单元层级
            UnitDO unit = unitMapper.selectById(bed.getParentId());
            if (unit != null) {
                BuildingDO building = buildingMapper.selectById(unit.getBuildingId());
                if (building != null) {
                    RoomTypeDO roomType = roomTypeMapper.selectById(building.getRoomTypeId());
                    if (roomType != null) {
                        pathParts.add(roomType.getName());
                    }
                    pathParts.add(building.getName());
                }
                pathParts.add(unit.getName());
            }
        } else if (BedParentTypeEnum.isBuilding(bed.getParentType())) {
            // 楼栋层级
            BuildingDO building = buildingMapper.selectById(bed.getParentId());
            if (building != null) {
                RoomTypeDO roomType = roomTypeMapper.selectById(building.getRoomTypeId());
                if (roomType != null) {
                    pathParts.add(roomType.getName());
                }
                pathParts.add(building.getName());
            }
        }
        
        // 添加床位号
        pathParts.add(bed.getBedNo());
        
        // 添加铺位位置（如果有上下铺等，不是单一床铺）
        if (bed.getPosition() != null && 
            !com.qinlan.module.fabaosi.enums.BedPositionEnum.DEFAULT.equals(bed.getPosition())) {
            String positionName = com.qinlan.module.fabaosi.enums.BedPositionEnum.getPositionName(bed.getPosition());
            pathParts.add(positionName);
        }
        
        return String.join("/", pathParts);
    }

    /**
     * 创建或查找住宿人员
     */
    private Long createOrFindResident(AccommodationAuditRespVO detail, Long liveRoomId, String liveRoomDesc,
                                     LocalDate liveBeginDate, LocalDate liveEndDate) {
        // 先根据姓名和手机号查找是否已存在
        if (detail.getName() != null && detail.getPhone() != null) {
            List<ResidentDO> existing = residentMapper.selectList(
                    Wrappers.<ResidentDO>lambdaQuery()
                            .eq(ResidentDO::getName, detail.getName())
                            .eq(ResidentDO::getPhone, detail.getPhone())
            );
            if (!existing.isEmpty()) {
                // 如果已存在，更新房间信息和状态
                ResidentDO existingResident = existing.get(0);
                ResidentDO updateResident = new ResidentDO();
                updateResident.setId(existingResident.getId());
                updateResident.setLiveRoomId(liveRoomId);
                updateResident.setLiveRoomDesc(liveRoomDesc);
                updateResident.setStatus(ResidentStatusEnum.CHECKED_IN);
                // 使用审核时传入的时间（优先于表单中的时间）
                if (liveBeginDate != null) {
                    updateResident.setLiveBeginDate(liveBeginDate);
                }
                if (liveEndDate != null) {
                    updateResident.setLiveEndDate(liveEndDate);
                }
                // 如果表单中有更新时间字段，也更新基本信息
                fillResidentFromForm(updateResident, detail);
                residentMapper.updateById(updateResident);
                return existingResident.getId();
            }
        }
        
        // 创建新的住宿人员
        ResidentDO resident = new ResidentDO();
        resident.setName(detail.getName());
        resident.setPhone(detail.getPhone());
        resident.setGender(detail.getGender());
        resident.setSourceType("ACTIVITY");  // ACTIVITY-活动报名
        resident.setSourceSubmissionId(detail.getId());
        resident.setStatus(ResidentStatusEnum.CHECKED_IN);  // 审核通过并分配床位后状态为已入住
        resident.setLiveRoomId(liveRoomId);
        resident.setLiveRoomDesc(liveRoomDesc);
        
        // 使用审核时传入的时间（优先于表单中的时间）
        if (liveBeginDate != null) {
            resident.setLiveBeginDate(liveBeginDate);
        }
        if (liveEndDate != null) {
            resident.setLiveEndDate(liveEndDate);
        }
        
        // 从表单字段中提取并填充其他信息
        fillResidentFromForm(resident, detail);
        
        // 设置登记日期为当前日期（如果未从表单中提取到）
        if (resident.getRegisterDate() == null) {
            resident.setRegisterDate(LocalDate.now());
        }
        
        residentMapper.insert(resident);
        
        return resident.getId();
    }
    
    /**
     * 从表单字段值中提取信息填充到住宿人员档案
     */
    private void fillResidentFromForm(ResidentDO resident, AccommodationAuditRespVO detail) {
        if (detail.getValueMap() == null) {
            return;
        }
        
        Map<String, Object> valueMap = detail.getValueMap();
        
        // 提取身份证号（idcard、id_card、shenfenzheng、身份证等）
        String idCard = extractStringField(valueMap, "idcard", "id_card", "shenfenzheng", "身份证");
        if (idCard != null) {
            resident.setIdCard(idCard);
            // 从身份证号中提取出生日期
            if (resident.getBirthDate() == null && idCard.length() == 18) {
                try {
                    String birthStr = idCard.substring(6, 14); // YYYYMMDD
                    resident.setBirthDate(LocalDate.parse(birthStr, 
                            java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")));
                } catch (Exception e) {
                    log.warn("从身份证号提取出生日期失败: {}", idCard);
                }
            }
        }
        
        // 提取地址（address、dizhi、地址等）
        String address = extractStringField(valueMap, "address", "dizhi", "地址");
        if (address != null) {
            resident.setAddress(address);
        }
        
        // 提取民族（nation、minzu、民族等）
        String nation = extractStringField(valueMap, "nation", "minzu", "民族");
        if (nation != null) {
            resident.setNation(nation);
        }
        
        // 提取出生日期（birthday、birthdate、chushengriqi、出生日期等）
        String birthDateStr = extractStringField(valueMap, "birthday", "birthdate", "chushengriqi", "出生日期");
        if (birthDateStr != null && resident.getBirthDate() == null) {
            try {
                resident.setBirthDate(LocalDate.parse(birthDateStr, 
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            } catch (Exception e) {
                log.warn("解析出生日期失败: {}", birthDateStr);
            }
        }
        
        // 提取身份证有效期限（idcardvalidity、id_card_validity、shenfenzhengyouxiaoqi、身份证有效期限等）
        String idCardValidity = extractStringField(valueMap, "idcardvalidity", "id_card_validity", 
                "shenfenzhengyouxiaoqi", "身份证有效期限");
        if (idCardValidity != null) {
            resident.setIdCardValidity(idCardValidity);
        }
        
        // 提取收缴火种（fireseed、fire_seed、shoujiaohuozhong、收缴火种等）
        String fireSeed = extractStringField(valueMap, "fireseed", "fire_seed", "shoujiaohuozhong", "收缴火种");
        if (fireSeed != null) {
            resident.setFireSeedCollection(fireSeed);
        }
        
        // 提取入住开始时间（如果VO中有）
        if (detail.getLiveBeginDate() != null) {
            try {
                resident.setLiveBeginDate(LocalDate.parse(detail.getLiveBeginDate(),
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            } catch (Exception e) {
                log.warn("解析入住开始时间失败: {}", detail.getLiveBeginDate());
            }
        }
        
        // 提取入住离开时间（如果VO中有）
        if (detail.getLiveEndDate() != null) {
            try {
                resident.setLiveEndDate(LocalDate.parse(detail.getLiveEndDate(),
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            } catch (Exception e) {
                log.warn("解析入住离开时间失败: {}", detail.getLiveEndDate());
            }
        }
    }
    
    /**
     * 从valueMap中提取字符串字段值（支持多个可能的fieldCode）
     */
    private String extractStringField(Map<String, Object> valueMap, String... possibleCodes) {
        for (String code : possibleCodes) {
            // 尝试精确匹配
            Object value = valueMap.get(code);
            if (value != null) {
                return value.toString();
            }
            // 尝试忽略大小写匹配
            for (Map.Entry<String, Object> entry : valueMap.entrySet()) {
                if (entry.getKey().equalsIgnoreCase(code)) {
                    return entry.getValue() != null ? entry.getValue().toString() : null;
                }
            }
        }
        return null;
    }

    /**
     * 创建床位占用记录
     */
    private void createBedOccupancy(Long bedId, Long residentId, AccommodationAuditRespVO detail) {
        BedOccupancyDO occupancy = BedOccupancyDO.builder()
                .bedId(bedId)
                .residentId(residentId)
                .checkInTime(java.time.LocalDateTime.now())
                .status(0)  // 0-在住
                .build();
        bedOccupancyMapper.insert(occupancy);
    }

    @Override
    public List<AccommodationAuditRespVO> getPendingAuditListForCheckIn(String gender) {
        log.info("获取待审核的住宿申请列表: gender={}", gender);

        // 查询所有有住宿表单的活动
        List<ActivityDO> activitiesWithAccommodation = activityMapper.selectList(
                Wrappers.<ActivityDO>lambdaQuery()
                        .isNotNull(ActivityDO::getAccommodationFormId)
                        .ne(ActivityDO::getAccommodationFormId, 0)
        );
        
        // 收集所有住宿表单ID
        Set<Long> accommodationFormIds = activitiesWithAccommodation.stream()
                .map(ActivityDO::getAccommodationFormId)
                .collect(Collectors.toSet());
        
        // 构建查询条件：bizType='accommodation' OR (bizType='activity' AND formId IN 住宿表单IDs)
        LambdaQueryWrapper<FormSubmissionDO> queryWrapper = Wrappers.<FormSubmissionDO>lambdaQuery()
                .and(wrapper -> {
                    wrapper.eq(FormSubmissionDO::getBizType, "accommodation");
                    if (!accommodationFormIds.isEmpty()) {
                        wrapper.or().in(FormSubmissionDO::getFormId, accommodationFormIds);
                    }
                })
                .eq(FormSubmissionDO::getStatus, 0); // 只查询待审核的

        // 排序：按提交时间倒序
        queryWrapper.orderByDesc(FormSubmissionDO::getSubmitTime);

        // 查询所有待审核数据
        List<FormSubmissionDO> list = submissionMapper.selectList(queryWrapper);

        // 转换为RespVO
        List<AccommodationAuditRespVO> respList = list.stream()
                .map(this::convertToRespVO)
                .collect(Collectors.toList());

        // 根据性别过滤
        if (gender != null && !gender.isEmpty()) {
            respList = respList.stream()
                    .filter(vo -> vo.getGender() != null && vo.getGender().equalsIgnoreCase(gender))
                    .collect(Collectors.toList());
        }

        log.info("查询到待审核住宿申请 {} 条，过滤后 {} 条", list.size(), respList.size());
        return respList;
    }

}
