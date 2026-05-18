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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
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
        return convertToRespVO(submission);
    }

    @Override
    public void auditAccommodation(Long id, Integer status, String reason, Boolean addToBlacklist, Long roomId) {
        log.info("审核住宿申请: id={}, status={}, roomId={}", id, status, roomId);

        // 更新状态
        submissionService.updateSubmissionStatus(id, status);

        // 如果通过且分配了床位，创建入住记录
        if (status == 1 && roomId != null) {
            // 1. 查询床位信息
            BedDO bed = bedMapper.selectById(roomId);
            if (bed != null) {
                // 2. 获取住宿申请详情（姓名、手机号）
                AccommodationAuditRespVO detail = getAccommodationAuditDetail(id);
                
                // 3. 创建或查找住宿人员
                Long residentId = createOrFindResident(detail);
                
                // 4. 创建床位占用记录
                createBedOccupancy(roomId, residentId, detail);
                
                // 5. 更新床位状态为已占用
                BedDO updateBed = new BedDO();
                updateBed.setId(roomId);
                updateBed.setStatus("OCCUPIED");
                updateBed.setCurrentResidentId(residentId);
                updateBed.setCurrentCheckInTime(java.time.LocalDateTime.now());
                bedMapper.updateById(updateBed);
                
                log.info("创建入住记录成功: bedId={}, residentId={}", roomId, residentId);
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
                                .build();

                // 添加到黑名单
                blacklistService.batchAddBlacklist(Collections.singletonList(blacklist));
                log.info("住宿申请加入全局黑名单: name={}, phone={}, reason={}",
                        detail.getName(), detail.getPhone(), reason);
            }
        }
    }

    @Override
    public List<AccommodationAuditRespVO.RoomInfoVO> getAvailableRooms(String gender) {
        log.info("获取空闲床位列表: gender={}", gender);

        // 1. 查询所有空闲床位
        List<BedDO> vacantBeds = bedMapper.selectList(
                Wrappers.<BedDO>lambdaQuery()
                        .eq(BedDO::getStatus, "VACANT")  // 只查询空闲床位
        );

        if (vacantBeds.isEmpty()) {
            log.info("没有空闲床位");
            return Collections.emptyList();
        }

        // 2. 批量查询房间信息
        List<Long> roomIds = vacantBeds.stream().map(BedDO::getRoomId).distinct().collect(Collectors.toList());
        List<RoomDO> rooms = roomMapper.selectBatchIds(roomIds);
        Map<Long, RoomDO> roomMap = rooms.stream().collect(Collectors.toMap(RoomDO::getId, r -> r));

        // 3. 批量查询单元信息
        List<Long> unitIds = rooms.stream().map(RoomDO::getUnitId).distinct().collect(Collectors.toList());
        List<UnitDO> units = unitIds.isEmpty() ? Collections.emptyList() : unitMapper.selectBatchIds(unitIds);
        Map<Long, UnitDO> unitMap = units.stream().collect(Collectors.toMap(UnitDO::getId, u -> u));

        // 4. 批量查询楼栋信息
        List<Long> buildingIds = units.stream().map(UnitDO::getBuildingId).distinct().collect(Collectors.toList());
        List<BuildingDO> buildings = buildingIds.isEmpty() ? Collections.emptyList() : buildingMapper.selectBatchIds(buildingIds);
        Map<Long, BuildingDO> buildingMap = buildings.stream().collect(Collectors.toMap(BuildingDO::getId, b -> b));

        // 5. 批量查询房型信息
        List<Long> roomTypeIds = buildings.stream().map(BuildingDO::getRoomTypeId).distinct().collect(Collectors.toList());
        List<RoomTypeDO> roomTypes = roomTypeIds.isEmpty() ? Collections.emptyList() : roomTypeMapper.selectBatchIds(roomTypeIds);
        Map<Long, RoomTypeDO> roomTypeMap = roomTypes.stream().collect(Collectors.toMap(RoomTypeDO::getId, rt -> rt));

        // 6. 遍历空闲床位，拼接完整路径并过滤性别
        List<AccommodationAuditRespVO.RoomInfoVO> result = new ArrayList<>();
        for (BedDO bed : vacantBeds) {
            RoomDO room = roomMap.get(bed.getRoomId());
            if (room == null) continue;

            // 性别过滤：如果房间指定了性别限制，必须匹配（忽略大小写）
            String roomGender = room.getGender();
            if (roomGender != null && !"NOLIMIT".equalsIgnoreCase(roomGender) && !roomGender.equalsIgnoreCase(gender)) {
                continue; // 性别不匹配，跳过
            }

            // 向上查找上级信息
            UnitDO unit = unitMap.get(room.getUnitId());
            BuildingDO building = unit != null ? buildingMap.get(unit.getBuildingId()) : null;
            RoomTypeDO roomType = building != null ? roomTypeMap.get(building.getRoomTypeId()) : null;

            // 拼接完整路径：房型/楼栋/单元/房间/床位
            List<String> pathParts = new ArrayList<>();
            if (roomType != null) pathParts.add(roomType.getName());
            if (building != null) pathParts.add(building.getName());
            if (unit != null) pathParts.add(unit.getName());
            pathParts.add(room.getRoomNo());
            pathParts.add(bed.getBedNo());

            AccommodationAuditRespVO.RoomInfoVO vo = new AccommodationAuditRespVO.RoomInfoVO();
            vo.setId(bed.getId());  // 返回床位ID而非房间ID
            vo.setRoomNo(bed.getBedNo());
            vo.setGender(room.getGender() != null ? room.getGender().toUpperCase() : null);
            vo.setFullPath(String.join("/", pathParts));
            vo.setRoomId(room.getId());  // 附加房间ID

            result.add(vo);
        }

        log.info("找到 {} 个空闲床位", result.size());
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
                auditAccommodation(id, status, reason, addToBlacklist, null);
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
            // 提取入驻开始时间
            else if (fieldCode != null && fieldCode.equalsIgnoreCase("livebegindate")) {
                respVO.setLiveBeginDate(value.getValueString());
            }
            // 提取入驻离开时间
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
     * 创建或查找住宿人员
     */
    private Long createOrFindResident(AccommodationAuditRespVO detail) {
        // 先根据姓名和手机号查找是否已存在
        if (detail.getName() != null && detail.getPhone() != null) {
            List<ResidentDO> existing = residentMapper.selectList(
                    Wrappers.<ResidentDO>lambdaQuery()
                            .eq(ResidentDO::getName, detail.getName())
                            .eq(ResidentDO::getPhone, detail.getPhone())
            );
            if (!existing.isEmpty()) {
                return existing.get(0).getId();
            }
        }
        
        // 创建新的住宿人员
        ResidentDO resident = ResidentDO.builder()
                .name(detail.getName())
                .phone(detail.getPhone())
                .gender("MAN".equalsIgnoreCase(detail.getGender()) ? 0 : ("WOMAN".equalsIgnoreCase(detail.getGender()) ? 1 : null))
                .sourceType(1)  // 1-活动报名
                .sourceSubmissionId(detail.getId())
                .build();
        residentMapper.insert(resident);
        
        return resident.getId();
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

}
