package com.qinlan.module.fabaosi.service.accommodation.checkin;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin.CheckinOrderLogRespVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin.CheckinOrderPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin.CheckinOrderRespVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin.CheckinOrderSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedOccupancyDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.CheckinOrderDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.CheckinOrderLogDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.ResidentDO;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedOccupancyMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.CheckinOrderLogMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.CheckinOrderMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.ResidentMapper;
import com.qinlan.module.fabaosi.enums.BedPositionEnum;
import com.qinlan.module.fabaosi.enums.BedStatusEnum;
import com.qinlan.module.fabaosi.enums.BedOccupancyStatusEnum;
import com.qinlan.module.fabaosi.enums.CheckinOrderStatusEnum;
import com.qinlan.module.fabaosi.service.accommodation.occupancy.BedOccupancyService;
import com.qinlan.module.fabaosi.service.accommodation.util.BedPathCalculator;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import lombok.extern.slf4j.Slf4j;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 入住订单 Service 实现类
 */
@Service
@Validated
@Slf4j
public class CheckinOrderServiceImpl implements CheckinOrderService {

    @Resource
    private CheckinOrderMapper checkinOrderMapper;

    @Resource
    private CheckinOrderLogMapper checkinOrderLogMapper;

    @Resource
    private BedMapper bedMapper;

    @Resource
    private BedOccupancyMapper bedOccupancyMapper;

    @Resource
    private BedOccupancyService bedOccupancyService;

    @Resource
    private BedPathCalculator bedPathCalculator;

    @Resource
    private ResidentMapper residentMapper;

    // ========== 操作类型常量 ==========
    private static final String OP_CREATE_RESERVATION = "CREATE_RESERVATION";
    private static final String OP_DIRECT_CHECK_IN = "DIRECT_CHECK_IN";
    private static final String OP_CONFIRM_CHECK_IN = "CONFIRM_CHECK_IN";
    private static final String OP_CANCEL = "CANCEL";
    private static final String OP_CHECK_OUT = "CHECK_OUT";
    private static final String OP_MARK_CLEANED = "MARK_CLEANED";
    private static final String OP_EDIT = "EDIT";
    private static final String OP_TEMPORARY_LEAVE = "TEMPORARY_LEAVE";
    private static final String OP_RETURN_FROM_LEAVE = "RETURN_FROM_LEAVE";
    private static final String OP_SWAP_BED = "SWAP_BED";

    /**
     * 获取当前操作人姓名
     */
    private String getOperatorName() {
        try {
            return SecurityFrameworkUtils.getLoginUserNickname();
        } catch (Exception e) {
            return "系统";
        }
    }

    /**
     * 添加操作流水
     */
    private void addLog(Long orderId, String operation, String detail) {
        CheckinOrderLogDO log = CheckinOrderLogDO.builder()
                .orderId(orderId)
                .operation(operation)
                .operatorName(getOperatorName())
                .operateTime(LocalDateTime.now())
                .detail(detail)
                .build();
        checkinOrderLogMapper.insert(log);
    }

    /**
     * 获取操作类型的中文名
     */
    private String getOperationName(String operation) {
        switch (operation) {
            case OP_CREATE_RESERVATION: return "新增预定";
            case OP_DIRECT_CHECK_IN: return "直接入住";
            case OP_CONFIRM_CHECK_IN: return "确认入住";
            case OP_CANCEL: return "退订";
            case OP_CHECK_OUT: return "办理退房";
            case OP_MARK_CLEANED: return "标记已打扫";
            case OP_EDIT: return "编辑";
            case OP_TEMPORARY_LEAVE: return "暂时离寺";
            case OP_RETURN_FROM_LEAVE: return "返回寺庙";
            case OP_SWAP_BED: return "调换床位";
            default: return operation;
        }
    }

    /**
     * 构建床位完整描述（含上下铺）
     */
    private String buildBedDesc(BedDO bed) {
        if (bed == null) return "";
        // 直接使用数据库中存储的full_path字段
        return bed.getFullPath() != null ? bed.getFullPath() : "";
    }

    // ==================== 核心业务方法 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createReservation(CheckinOrderSaveReqVO reqVO) {
        Long residentId = reqVO.getResidentId(); // 优先使用传入的 residentId
        // 如果指定了床位，校验并标记为已预定
        if (reqVO.getBedId() != null) {
            BedDO bed = bedMapper.selectById(reqVO.getBedId());
            if (bed == null) {
                throw exception(BED_NOT_EXISTS);
            }
            if (BedStatusEnum.isDisabled(bed.getStatus())) {
                throw exception(BED_DISABLED);
            }
            // 时间段冲突检测：排除该床位在指定时间段内已有在住/暂时离寺/已预订的记录
            if (reqVO.getCheckInDate() != null && reqVO.getExpectedCheckOutDate() != null) {
                List<BedOccupancyDO> conflicts = bedOccupancyMapper.selectList(
                        new LambdaQueryWrapper<BedOccupancyDO>()
                                .eq(BedOccupancyDO::getBedId, reqVO.getBedId())
                                .in(BedOccupancyDO::getStatus,
                                        BedOccupancyStatusEnum.ACTIVE,
                                        BedOccupancyStatusEnum.TEMPORARY_LEAVE,
                                        BedOccupancyStatusEnum.RESERVED)
                                .apply("check_in_time < {0}", reqVO.getExpectedCheckOutDate())
                                .and(w -> w.isNull(BedOccupancyDO::getCheckOutTime)
                                        .or().apply("check_out_time > {0}", reqVO.getCheckInDate()))
                );
                if (!conflicts.isEmpty()) {
                    throw new IllegalArgumentException("该床位在指定时间段内已有预定或在住记录");
                }
                // 兆底：同时检查 checkin_order 表中的 RESERVED/CHECKED_IN 订单
                List<CheckinOrderDO> orderConflicts = checkinOrderMapper.selectList(
                        new LambdaQueryWrapper<CheckinOrderDO>()
                                .eq(CheckinOrderDO::getBedId, reqVO.getBedId())
                                .in(CheckinOrderDO::getStatus,
                                        CheckinOrderStatusEnum.RESERVED,
                                        CheckinOrderStatusEnum.CHECKED_IN)
                                .apply("check_in_date < {0}", reqVO.getExpectedCheckOutDate())
                                .and(w -> w.isNull(CheckinOrderDO::getExpectedCheckOutDate)
                                        .or().apply("expected_check_out_date > {0}", reqVO.getCheckInDate()))
                );
                if (!orderConflicts.isEmpty()) {
                    throw new IllegalArgumentException("该床位在指定时间段内已有预定或在住记录");
                }
            }
            // 更新床位为已预定
            bedMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<BedDO>()
                    .eq(BedDO::getId, reqVO.getBedId())
                    .set(BedDO::getStatus, BedStatusEnum.RESERVED)
                    .set(BedDO::getExpectedCheckOutTime, reqVO.getExpectedCheckOutDate()));
            // 创建或查找住户记录
            if (residentId == null && StrUtil.isNotBlank(reqVO.getResidentName())) {
                // 查找是否已有同名住户
                List<ResidentDO> existingResidents = residentMapper.selectList(
                        new LambdaQueryWrapper<ResidentDO>()
                                .eq(ResidentDO::getName, reqVO.getResidentName().trim())
                );
                if (!existingResidents.isEmpty()) {
                    residentId = existingResidents.get(0).getId();
                } else {
                    // 创建新住户记录
                    ResidentDO resident = ResidentDO.builder()
                            .name(reqVO.getResidentName().trim())
                            .gender(StrUtil.isNotBlank(reqVO.getGender()) ? reqVO.getGender() : "NOLIMIT")
                            .sourceType("MANUAL")
                            .registerDate(LocalDate.now())
                            .status("APPROVED")
                            .build();
                    residentMapper.insert(resident);
                    residentId = resident.getId();
                }
            }
            
            // 创建床位占用记录（用于后续时间段冲突检测）
            BedOccupancyDO occupancy = BedOccupancyDO.builder()
                    .bedId(reqVO.getBedId())
                    .residentId(residentId)
                    .checkInTime(reqVO.getCheckInDate())
                    .checkOutTime(reqVO.getExpectedCheckOutDate())
                    .status(BedOccupancyStatusEnum.RESERVED)
                    .remark(reqVO.getRemark())
                    .build();
            bedOccupancyMapper.insert(occupancy);
        }

        CheckinOrderDO order = CheckinOrderDO.builder()
                .residentName(reqVO.getResidentName())
                .residentId(residentId)
                .phone(reqVO.getPhone())
                .bedId(reqVO.getBedId())
                .bedDesc(reqVO.getBedDesc() != null ? reqVO.getBedDesc() : 
                        (reqVO.getBedId() != null ? buildBedDesc(bedMapper.selectById(reqVO.getBedId())) : null))
                .checkInDate(reqVO.getCheckInDate())
                .expectedCheckOutDate(reqVO.getExpectedCheckOutDate())
                .occupantCount(reqVO.getOccupantCount() != null ? reqVO.getOccupantCount() : 1)
                .status(CheckinOrderStatusEnum.RESERVED)
                .roomTypeId(reqVO.getRoomTypeId())
                .buildingId(reqVO.getBuildingId())
                .remark(reqVO.getRemark())
                .build();
        checkinOrderMapper.insert(order);
        // 用自增ID回填订单号
        order.setOrderNo(String.valueOf(order.getId()));
        checkinOrderMapper.updateById(order);

        // 记录流水
        addLog(order.getId(), OP_CREATE_RESERVATION, "创建预定订单，状态：已预定");

        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long directCheckIn(CheckinOrderSaveReqVO reqVO) {
        Long residentId = reqVO.getResidentId(); // 优先使用传入的 residentId
        // 如果指定了床位，校验并标记为已入住
        if (reqVO.getBedId() != null) {
            BedDO bed = bedMapper.selectById(reqVO.getBedId());
            if (bed == null) {
                throw exception(BED_NOT_EXISTS);
            }
            if (BedStatusEnum.isDisabled(bed.getStatus())) {
                throw exception(BED_DISABLED);
            }
            if (BedStatusEnum.isOccupied(bed.getStatus())) {
                throw exception(CHECKIN_ORDER_BED_OCCUPIED);
            }
            // 校验床位是否有未过期的预定占用记录（防止直接入住覆盖已有预定，导致订单状态不一致）
            List<BedOccupancyDO> reservedOccupancies = bedOccupancyMapper.selectList(
                    new LambdaQueryWrapper<BedOccupancyDO>()
                            .eq(BedOccupancyDO::getBedId, reqVO.getBedId())
                            .eq(BedOccupancyDO::getStatus, BedOccupancyStatusEnum.RESERVED)
            );
            if (!reservedOccupancies.isEmpty()) {
                throw new IllegalArgumentException("该床位已有预定记录，请先取消预定或对预定执行确认入住操作");
            }
            // 先解析或创建住户记录（必须在更新床位之前，因为需要 residentId）
            if (residentId == null && StrUtil.isNotBlank(reqVO.getResidentName())) {
                // 查找是否已有同名住户
                List<ResidentDO> existingResidents = residentMapper.selectList(
                        new LambdaQueryWrapper<ResidentDO>()
                                .eq(ResidentDO::getName, reqVO.getResidentName().trim())
                );
                if (!existingResidents.isEmpty()) {
                    residentId = existingResidents.get(0).getId();
                } else {
                    // 创建新住户记录
                    ResidentDO resident = ResidentDO.builder()
                            .name(reqVO.getResidentName().trim())
                            .gender(StrUtil.isNotBlank(reqVO.getGender()) ? reqVO.getGender() : "NOLIMIT")
                            .sourceType("MANUAL")
                            .registerDate(LocalDate.now())
                            .status("APPROVED")
                            .build();
                    residentMapper.insert(resident);
                    residentId = resident.getId();
                }
            }
            // 更新床位为已入住（含 currentResidentId，房态管理页面依赖此字段显示住户姓名）
            bedMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<BedDO>()
                    .eq(BedDO::getId, reqVO.getBedId())
                    .set(BedDO::getStatus, BedStatusEnum.OCCUPIED)
                    .set(BedDO::getCurrentResidentId, residentId)
                    .set(BedDO::getCurrentCheckInTime, reqVO.getCheckInDate() != null ? reqVO.getCheckInDate() : LocalDateTime.now())
                    .set(BedDO::getExpectedCheckOutTime, reqVO.getExpectedCheckOutDate()));
            // 创建床位占用记录（用于调换床位等功能）
            BedOccupancyDO occupancy = BedOccupancyDO.builder()
                    .bedId(reqVO.getBedId())
                    .residentId(residentId)
                    .checkInTime(reqVO.getCheckInDate() != null ? reqVO.getCheckInDate() : LocalDateTime.now())
                    .checkOutTime(reqVO.getExpectedCheckOutDate())
                    .status(BedOccupancyStatusEnum.ACTIVE)
                    .remark(reqVO.getRemark())
                    .build();
            bedOccupancyMapper.insert(occupancy);
        }

        LocalDateTime now = LocalDateTime.now();
        CheckinOrderDO order = CheckinOrderDO.builder()
                .residentName(reqVO.getResidentName())
                .residentId(residentId)
                .phone(reqVO.getPhone())
                .bedId(reqVO.getBedId())
                .bedDesc(reqVO.getBedDesc() != null ? reqVO.getBedDesc() :
                        (reqVO.getBedId() != null ? buildBedDesc(bedMapper.selectById(reqVO.getBedId())) : null))
                .checkInDate(reqVO.getCheckInDate() != null ? reqVO.getCheckInDate() : now)
                .expectedCheckOutDate(reqVO.getExpectedCheckOutDate())
                .occupantCount(reqVO.getOccupantCount() != null ? reqVO.getOccupantCount() : 1)
                .status(CheckinOrderStatusEnum.CHECKED_IN)
                .roomTypeId(reqVO.getRoomTypeId())
                .buildingId(reqVO.getBuildingId())
                .remark(reqVO.getRemark())
                .build();
        checkinOrderMapper.insert(order);
        // 用自增ID回填订单号
        order.setOrderNo(String.valueOf(order.getId()));
        checkinOrderMapper.updateById(order);

        addLog(order.getId(), OP_DIRECT_CHECK_IN, "直接入住，状态：已入住");

        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmCheckIn(Long id, CheckinOrderSaveReqVO reqVO) {
        CheckinOrderDO order = checkinOrderMapper.selectById(id);
        if (order == null) {
            throw exception(CHECKIN_ORDER_NOT_EXISTS);
        }
        if (!CheckinOrderStatusEnum.isPending(order.getStatus())) {
            throw exception(CHECKIN_ORDER_STATUS_ERROR);
        }

        LocalDateTime checkInTime = reqVO.getConfirmCheckInTime() != null ? reqVO.getConfirmCheckInTime() : LocalDateTime.now();

        // 更新订单状态
        CheckinOrderDO updateObj = new CheckinOrderDO();
        updateObj.setId(id);
        updateObj.setStatus(CheckinOrderStatusEnum.CHECKED_IN);
        updateObj.setCheckInDate(checkInTime);
        if (reqVO.getExpectedCheckOutDate() != null) {
            updateObj.setExpectedCheckOutDate(reqVO.getExpectedCheckOutDate());
        }
        checkinOrderMapper.updateById(updateObj);

        // 更新床位状态为已入住
        if (order.getBedId() != null) {
            bedMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<BedDO>()
                    .eq(BedDO::getId, order.getBedId())
                    .set(BedDO::getStatus, BedStatusEnum.OCCUPIED)
                    .set(BedDO::getCurrentResidentId, order.getResidentId())
                    .set(BedDO::getCurrentCheckInTime, checkInTime)
                    .set(BedDO::getExpectedCheckOutTime, 
                            reqVO.getExpectedCheckOutDate() != null ? reqVO.getExpectedCheckOutDate() : order.getExpectedCheckOutDate()));
            // 将预定占用记录转为在住，并更新入住时间和离开时间
            LocalDateTime newCheckOutTime = reqVO.getExpectedCheckOutDate() != null ? reqVO.getExpectedCheckOutDate() : order.getExpectedCheckOutDate();
            BedOccupancyDO occupancyUpdate = BedOccupancyDO.builder()
                    .status(BedOccupancyStatusEnum.ACTIVE)
                    .checkInTime(checkInTime)
                    .checkOutTime(newCheckOutTime)
                    .build();
            bedOccupancyMapper.update(occupancyUpdate,
                    new LambdaQueryWrapper<BedOccupancyDO>()
                            .eq(BedOccupancyDO::getBedId, order.getBedId())
                            .eq(BedOccupancyDO::getStatus, BedOccupancyStatusEnum.RESERVED)
            );
        }

        addLog(id, OP_CONFIRM_CHECK_IN, "确认入住，状态：已入住");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long id, String cancelReason) {
        CheckinOrderDO order = checkinOrderMapper.selectById(id);
        if (order == null) {
            throw exception(CHECKIN_ORDER_NOT_EXISTS);
        }
        if (!CheckinOrderStatusEnum.isPending(order.getStatus())) {
            throw exception(CHECKIN_ORDER_STATUS_ERROR);
        }

        // 更新订单状态
        CheckinOrderDO updateObj = new CheckinOrderDO();
        updateObj.setId(id);
        updateObj.setStatus(CheckinOrderStatusEnum.CANCELLED);
        updateObj.setRemark(cancelReason != null ? cancelReason : order.getRemark());
        checkinOrderMapper.updateById(updateObj);

        // 释放床位：恢复为空闲
        if (order.getBedId() != null) {
            bedMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<BedDO>()
                    .eq(BedDO::getId, order.getBedId())
                    .set(BedDO::getStatus, BedStatusEnum.VACANT)
                    .set(BedDO::getExpectedCheckOutTime, null));
            // 删除该预定对应的占用记录
            bedOccupancyMapper.delete(
                    new LambdaQueryWrapper<BedOccupancyDO>()
                            .eq(BedOccupancyDO::getBedId, order.getBedId())
                            .eq(BedOccupancyDO::getCheckInTime, order.getCheckInDate())
                            .eq(BedOccupancyDO::getStatus, BedOccupancyStatusEnum.RESERVED)
            );
        }

        addLog(id, OP_CANCEL, "取消预定，状态：已退订" + (cancelReason != null ? "，原因：" + cancelReason : ""));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkOut(Long id, CheckinOrderSaveReqVO reqVO) {
        CheckinOrderDO order = checkinOrderMapper.selectById(id);
        if (order == null) {
            throw exception(CHECKIN_ORDER_NOT_EXISTS);
        }
        if (!CheckinOrderStatusEnum.isCheckedIn(order.getStatus())) {
            throw exception(CHECKIN_ORDER_STATUS_ERROR);
        }

        LocalDateTime checkOutTime = reqVO.getCheckOutTime() != null ? reqVO.getCheckOutTime() : LocalDateTime.now();

        // 更新订单状态
        CheckinOrderDO updateObj = new CheckinOrderDO();
        updateObj.setId(id);
        updateObj.setStatus(CheckinOrderStatusEnum.CHECKED_OUT);
        updateObj.setActualCheckOutDate(checkOutTime);
        if (reqVO.getRemark() != null) {
            updateObj.setRemark(reqVO.getRemark());
        }
        checkinOrderMapper.updateById(updateObj);

        // 更新床位为待打扫
        if (order.getBedId() != null) {
            bedMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<BedDO>()
                    .eq(BedDO::getId, order.getBedId())
                    .set(BedDO::getStatus, BedStatusEnum.DIRTY)
                    .set(BedDO::getCurrentResidentId, null)
                    .set(BedDO::getCurrentCheckInTime, null)
                    .set(BedDO::getExpectedCheckOutTime, null));
            // 同步更新床位占用记录状态为已退
            bedOccupancyMapper.updateActiveToCheckedOut(order.getBedId(), checkOutTime, "入住管理退房");
        }

        addLog(id, OP_CHECK_OUT, "办理退房，状态：已退房");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markCleaned(Long id) {
        CheckinOrderDO order = checkinOrderMapper.selectById(id);
        if (order == null) {
            throw exception(CHECKIN_ORDER_NOT_EXISTS);
        }
        if (!CheckinOrderStatusEnum.isCheckedOut(order.getStatus())) {
            throw exception(CHECKIN_ORDER_STATUS_ERROR);
        }

        // 仅改变床位状态：DIRTY → VACANT，订单自身状态不变
        if (order.getBedId() != null) {
            BedDO bed = bedMapper.selectById(order.getBedId());
            if (bed != null && BedStatusEnum.isDirty(bed.getStatus())) {
                bedMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<BedDO>()
                        .eq(BedDO::getId, order.getBedId())
                        .set(BedDO::getStatus, BedStatusEnum.VACANT));
            }
        }

        addLog(id, OP_MARK_CLEANED, "标记房间已打扫，床位恢复空闲");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrder(CheckinOrderSaveReqVO reqVO) {
        CheckinOrderDO order = checkinOrderMapper.selectById(reqVO.getId());
        if (order == null) {
            throw exception(CHECKIN_ORDER_NOT_EXISTS);
        }

        CheckinOrderDO updateObj = new CheckinOrderDO();
        updateObj.setId(reqVO.getId());

        String detail = "编辑订单";

        // 根据状态允许修改不同字段
        if (CheckinOrderStatusEnum.isPending(order.getStatus())) {
            // 待入住：可修改预定人、日期、床位
            if (reqVO.getResidentName() != null) updateObj.setResidentName(reqVO.getResidentName());
            if (reqVO.getResidentId() != null) updateObj.setResidentId(reqVO.getResidentId());
            if (reqVO.getPhone() != null) updateObj.setPhone(reqVO.getPhone());
            if (reqVO.getBedId() != null) {
                updateObj.setBedId(reqVO.getBedId());
                if (reqVO.getBedDesc() != null) updateObj.setBedDesc(reqVO.getBedDesc());
            }
            if (reqVO.getCheckInDate() != null) updateObj.setCheckInDate(reqVO.getCheckInDate());
            if (reqVO.getExpectedCheckOutDate() != null) updateObj.setExpectedCheckOutDate(reqVO.getExpectedCheckOutDate());
            // 同步更新占用记录的时间（如有）
            if (order.getBedId() != null && (reqVO.getCheckInDate() != null || reqVO.getExpectedCheckOutDate() != null)) {
                syncOccupancyTime(order.getBedId(), reqVO.getCheckInDate(), reqVO.getExpectedCheckOutDate());
            }
            detail = "编辑预定订单信息";
        } else if (CheckinOrderStatusEnum.isCheckedIn(order.getStatus())) {
            // 已入住：可修改入住人、联系电话、备注、延长退房日期
            if (reqVO.getResidentName() != null) updateObj.setResidentName(reqVO.getResidentName());
            if (reqVO.getResidentId() != null) updateObj.setResidentId(reqVO.getResidentId());
            if (reqVO.getPhone() != null) updateObj.setPhone(reqVO.getPhone());
            if (reqVO.getRemark() != null) updateObj.setRemark(reqVO.getRemark());
            if (reqVO.getExpectedCheckOutDate() != null) {
                updateObj.setExpectedCheckOutDate(reqVO.getExpectedCheckOutDate());
                // 同步更新占用记录的预计离开时间
                syncOccupancyCheckOutTime(order.getBedId(), reqVO.getExpectedCheckOutDate());
            }
            detail = "编辑在住订单信息";
        } else if (CheckinOrderStatusEnum.isCheckedOut(order.getStatus())) {
            // 已退房：仅允许补录备注
            if (reqVO.getRemark() != null) updateObj.setRemark(reqVO.getRemark());
            detail = "补录退房订单备注";
        } else {
            // 已退订/已作废：不允许编辑
            throw exception(CHECKIN_ORDER_STATUS_ERROR);
        }

        checkinOrderMapper.updateById(updateObj);
        addLog(reqVO.getId(), OP_EDIT, detail);
    }

    @Override
    public CheckinOrderRespVO getOrderDetail(Long id) {
        CheckinOrderDO order = checkinOrderMapper.selectById(id);
        if (order == null) {
            throw exception(CHECKIN_ORDER_NOT_EXISTS);
        }
        CheckinOrderRespVO respVO = BeanUtils.toBean(order, CheckinOrderRespVO.class);
        respVO.setStatusName(CheckinOrderStatusEnum.getStatusName(order.getStatus()));
        // 优先使用 resident 表中的电话（以住户档案为准）
        fillResidentPhone(respVO);

        // 查询操作流水
        List<CheckinOrderLogDO> logs = checkinOrderLogMapper.selectListByOrderId(id);
        List<CheckinOrderLogRespVO> logVOs = new ArrayList<>();
        for (CheckinOrderLogDO log : logs) {
            CheckinOrderLogRespVO logVO = BeanUtils.toBean(log, CheckinOrderLogRespVO.class);
            logVO.setOperationName(getOperationName(log.getOperation()));
            logVOs.add(logVO);
        }
        respVO.setLogs(logVOs);

        return respVO;
    }

    @Override
    public PageResult<CheckinOrderRespVO> getOrderPage(CheckinOrderPageReqVO reqVO) {
        PageResult<CheckinOrderDO> pageResult = checkinOrderMapper.selectPage(reqVO);
        List<CheckinOrderRespVO> voList = new ArrayList<>();
        // 批量查询住户档案，以补全联系电话（以 resident.phone 为准）
        Set<Long> residentIds = pageResult.getList().stream()
                .map(CheckinOrderDO::getResidentId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, ResidentDO> residentMap = residentIds.isEmpty()
                ? Collections.emptyMap()
                : residentMapper.selectListByIds(residentIds).stream()
                    .collect(Collectors.toMap(ResidentDO::getId, r -> r, (a, b) -> a));
        for (CheckinOrderDO order : pageResult.getList()) {
            CheckinOrderRespVO vo = BeanUtils.toBean(order, CheckinOrderRespVO.class);
            vo.setStatusName(CheckinOrderStatusEnum.getStatusName(order.getStatus()));
            // 优先使用 resident 表中的电话（以住户档案为准）
            if (order.getResidentId() != null) {
                ResidentDO resident = residentMap.get(order.getResidentId());
                if (resident != null && StrUtil.isNotBlank(resident.getPhone())) {
                    vo.setPhone(resident.getPhone());
                }
            }
            // 填充床位占用状态（用于前端判断暂离）
            if (CheckinOrderStatusEnum.isCheckedIn(order.getStatus()) && order.getBedId() != null) {
                BedOccupancyDO occupancy = findLatestOccupancyByBedId(order.getBedId());
                if (occupancy != null) {
                    vo.setOccupancyStatus(occupancy.getStatus());
                }
            }
            // 填充床位状态（用于前端判断已退房订单是否已打扫）
            if (CheckinOrderStatusEnum.isCheckedOut(order.getStatus()) && order.getBedId() != null) {
                BedDO bed = bedMapper.selectById(order.getBedId());
                if (bed != null) {
                    vo.setBedStatus(bed.getStatus());
                }
            }
            voList.add(vo);
        }
        return new PageResult<>(voList, pageResult.getTotal());
    }

    /**
     * 用 resident 表中的电话覆盖订单的电话（如果存在）
     */
    private void fillResidentPhone(CheckinOrderRespVO vo) {
        if (vo.getResidentId() == null) {
            return;
        }
        ResidentDO resident = residentMapper.selectById(vo.getResidentId());
        if (resident != null && StrUtil.isNotBlank(resident.getPhone())) {
            vo.setPhone(resident.getPhone());
        }
    }

    @Override
    public void exportOrders(CheckinOrderPageReqVO reqVO, HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CheckinOrderDO> list = checkinOrderMapper.selectPage(reqVO).getList();
        List<CheckinOrderRespVO> voList = new ArrayList<>();
        // 批量查询住户档案，以补全联系电话（以 resident.phone 为准）
        Set<Long> residentIds = list.stream()
                .map(CheckinOrderDO::getResidentId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, ResidentDO> residentMap = residentIds.isEmpty()
                ? Collections.emptyMap()
                : residentMapper.selectListByIds(residentIds).stream()
                    .collect(Collectors.toMap(ResidentDO::getId, r -> r, (a, b) -> a));
        for (CheckinOrderDO order : list) {
            CheckinOrderRespVO vo = BeanUtils.toBean(order, CheckinOrderRespVO.class);
            vo.setStatusName(CheckinOrderStatusEnum.getStatusName(order.getStatus()));
            // 优先使用 resident 表中的电话（以住户档案为准）
            if (order.getResidentId() != null) {
                ResidentDO resident = residentMap.get(order.getResidentId());
                if (resident != null && StrUtil.isNotBlank(resident.getPhone())) {
                    vo.setPhone(resident.getPhone());
                }
            }
            voList.add(vo);
        }
        ExcelUtils.write(response, "入住订单.xls", "数据", CheckinOrderRespVO.class, voList);
    }

    // ==================== 暂时离寺 / 调换床位 ====================

    /**
     * 根据订单的 bedId 查找当前在住（status=0）的床位占用记录
     */
    private BedOccupancyDO findActiveOccupancyByBedId(Long bedId) {
        return bedOccupancyMapper.selectOne(
                new LambdaQueryWrapper<BedOccupancyDO>()
                        .eq(BedOccupancyDO::getBedId, bedId)
                        .eq(BedOccupancyDO::getStatus, 0) // 0=在住
                        .orderByDesc(BedOccupancyDO::getCreateTime)
                        .last("LIMIT 1")
        );
    }

    /**
     * 根据订单的 bedId 查找最新的在住或暂离占用记录
     */
    private BedOccupancyDO findLatestOccupancyByBedId(Long bedId) {
        return bedOccupancyMapper.selectOne(
                new LambdaQueryWrapper<BedOccupancyDO>()
                        .eq(BedOccupancyDO::getBedId, bedId)
                        .in(BedOccupancyDO::getStatus, BedOccupancyStatusEnum.ACTIVE, BedOccupancyStatusEnum.TEMPORARY_LEAVE)
                        .orderByDesc(BedOccupancyDO::getCreateTime)
                        .last("LIMIT 1")
        );
    }

    /**
     * 根据订单的 bedId 查找当前在住（status=0）的床位占用记录（用于调换床位）
     */
    private BedOccupancyDO findActiveOccupancyForSwap(Long bedId) {
        return bedOccupancyMapper.selectOne(
                new LambdaQueryWrapper<BedOccupancyDO>()
                        .eq(BedOccupancyDO::getBedId, bedId)
                        .eq(BedOccupancyDO::getStatus, BedOccupancyStatusEnum.ACTIVE)
                        .orderByDesc(BedOccupancyDO::getCreateTime)
                        .last("LIMIT 1")
        );
    }

    /**
     * 同步更新占用记录的入住时间和离开时间
     */
    private void syncOccupancyTime(Long bedId, LocalDateTime checkInDate, LocalDateTime expectedCheckOutDate) {
        BedOccupancyDO occupancy = findLatestOccupancyByBedId(bedId);
        if (occupancy == null) return;
        BedOccupancyDO updateObj = new BedOccupancyDO();
        updateObj.setId(occupancy.getId());
        if (checkInDate != null) updateObj.setCheckInTime(checkInDate);
        if (expectedCheckOutDate != null) updateObj.setCheckOutTime(expectedCheckOutDate);
        bedOccupancyMapper.updateById(updateObj);
    }

    /**
     * 同步更新占用记录的离开时间
     */
    private void syncOccupancyCheckOutTime(Long bedId, LocalDateTime expectedCheckOutDate) {
        BedOccupancyDO occupancy = findLatestOccupancyByBedId(bedId);
        if (occupancy == null) return;
        BedOccupancyDO updateObj = new BedOccupancyDO();
        updateObj.setId(occupancy.getId());
        updateObj.setCheckOutTime(expectedCheckOutDate);
        bedOccupancyMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void temporaryLeave(Long orderId) {
        CheckinOrderDO order = checkinOrderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!CheckinOrderStatusEnum.isCheckedIn(order.getStatus())) {
            throw new IllegalArgumentException("只有在住状态才能标记暂时离寺");
        }
        // 查找关联的床位占用记录
        BedOccupancyDO occupancy = findActiveOccupancyByBedId(order.getBedId());
        if (occupancy == null) {
            throw new IllegalArgumentException("未找到关联的在住床位记录，无法标记暂时离寺");
        }
        // 调用床位占用服务标记暂时离寺
        bedOccupancyService.temporaryLeave(occupancy.getId());
        // 写订单流水
        addLog(orderId, OP_TEMPORARY_LEAVE, "标记暂时离寺");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnFromLeave(Long orderId) {
        CheckinOrderDO order = checkinOrderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!CheckinOrderStatusEnum.isCheckedIn(order.getStatus())) {
            throw new IllegalArgumentException("只有在住状态才能返回寺庙");
        }
        // 查找关联的暂离床位占用记录
        BedOccupancyDO occupancy = findLatestOccupancyByBedId(order.getBedId());
        if (occupancy == null || !BedOccupancyStatusEnum.TEMPORARY_LEAVE.equals(occupancy.getStatus())) {
            throw new IllegalArgumentException("未找到关联的暂离床位记录，无法返回寺庙");
        }
        // 调用床位占用服务恢复在住
        bedOccupancyService.returnFromLeave(occupancy.getId());
        // 写订单流水
        addLog(orderId, OP_RETURN_FROM_LEAVE, "返回寺庙");
    }

    @Override
    public List<Map<String, Object>> getSwapAvailableBeds(Long orderId) {
        CheckinOrderDO order = checkinOrderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!CheckinOrderStatusEnum.isCheckedIn(order.getStatus())) {
            throw new IllegalArgumentException("只有在住状态才能查询可调换床位");
        }
        // 查找关联的在住床位占用记录（调换床位只允许在住状态）
        BedOccupancyDO occupancy = findActiveOccupancyForSwap(order.getBedId());
        if (occupancy == null) {
            return Collections.emptyList();
        }
        return bedOccupancyService.getSwapAvailableBeds(occupancy.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void swapBed(Long orderId, Long targetBedId) {
        CheckinOrderDO order = checkinOrderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!CheckinOrderStatusEnum.isCheckedIn(order.getStatus())) {
            throw new IllegalArgumentException("只有在住状态才能调换床位");
        }
        // 查找关联的在住床位占用记录（调换床位只允许在住状态）
        BedOccupancyDO occupancy = findActiveOccupancyForSwap(order.getBedId());
        if (occupancy == null) {
            throw new IllegalArgumentException("未找到关联的床位占用记录，无法调换床位");
        }
        
        Long originalBedId = order.getBedId();
        
        // 调用床位占用服务执行调换
        bedOccupancyService.swapBed(occupancy.getId(), targetBedId);
        // 同步更新订单的 bedId 和 bedDesc
        BedDO targetBed = bedMapper.selectById(targetBedId);
        if (targetBed != null) {
            order.setBedId(targetBedId);
            order.setBedDesc(buildBedDesc(targetBed));
            checkinOrderMapper.updateById(order);
        }
        
        // 查找并更新被调换人（B）的订单，将其bedId改为原床位
        List<CheckinOrderDO> targetOrders = checkinOrderMapper.selectList(
                new LambdaQueryWrapper<CheckinOrderDO>()
                        .eq(CheckinOrderDO::getBedId, targetBedId)
                        .eq(CheckinOrderDO::getStatus, CheckinOrderStatusEnum.CHECKED_IN)
                        .ne(CheckinOrderDO::getId, orderId)
        );
        if (!targetOrders.isEmpty()) {
            CheckinOrderDO targetOrder = targetOrders.get(0);
            BedDO originalBed = bedMapper.selectById(originalBedId);
            targetOrder.setBedId(originalBedId);
            targetOrder.setBedDesc(originalBed != null ? buildBedDesc(originalBed) : "");
            checkinOrderMapper.updateById(targetOrder);
            addLog(targetOrder.getId(), OP_SWAP_BED, "被调换床位至：" + (originalBed != null ? buildBedDesc(originalBed) : ""));
        }
        
        // 写订单流水
        String newBedDesc = targetBed != null ? buildBedDesc(targetBed) : "";
        addLog(orderId, OP_SWAP_BED, "调换床位至：" + newBedDesc);
    }

    // ========== 批量导入 ==========

    // Excel列索引（零基）
    private static final int COL_NAME = 0;        // 姓名
    private static final int COL_ID_CARD = 1;     // 身份证号
    private static final int COL_PHONE = 2;       // 电话
    private static final int COL_GENDER = 3;      // 性别
    private static final int COL_AGE = 4;         // 年龄
    private static final int COL_NATIVE_PLACE = 5;// 籍贯
    private static final int COL_ROOM = 6;        // 住宿房间
    private static final int COL_BED_ID = 7;      // 床位ID（隐藏列）
    private static final int COL_START_TIME = 8;  // 入住开始时间（隐藏列）
    private static final int COL_END_TIME = 9;    // 入住结束时间（隐藏列）

    @Override
    public String batchImport(MultipartFile file) throws IOException {
        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        log.info("批量导入开始，总行数：{}", sheet.getLastRowNum());

        int total = 0;
        int success = 0;
        int skip = 0;
        StringBuilder errors = new StringBuilder();

        LocalDateTime now = LocalDateTime.now();
        String operator = getOperatorName();

        // 遍历数据行（跳过第0行标题、第1行统计、第2列表头）
        for (int i = 3; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            total++;
            try {
                // --- 读取各列 ---
                String name = getCellString(row, COL_NAME);
                String idCard = getCellString(row, COL_ID_CARD);
                String phone = getCellString(row, COL_PHONE);
                String gender = getCellString(row, COL_GENDER);
                String ageStr = getCellString(row, COL_AGE);
                String nativePlace = getCellString(row, COL_NATIVE_PLACE);
                String bedIdStr = getCellString(row, COL_BED_ID);
                String startTimeStr = getCellString(row, COL_START_TIME);
                String endTimeStr = getCellString(row, COL_END_TIME);

                // 跳过空行（姓名为空）
                if (StrUtil.isBlank(name)) {
                    skip++;
                    continue;
                }

                // 床位ID必须存在
                if (StrUtil.isBlank(bedIdStr)) {
                    errors.append("第").append(i + 1).append("行：缺少床位ID；");
                    continue;
                }
                Long bedId = Long.parseLong(bedIdStr.trim());

                // 查找床位
                BedDO bed = bedMapper.selectById(bedId);
                if (bed == null || Boolean.TRUE.equals(bed.getDeleted())) {
                    errors.append("第").append(i + 1).append("行：床位").append(bedId).append("不存在；");
                    continue;
                }

                // --- 解析日期 ---
                LocalDateTime startDate;
                LocalDateTime endDate;
                try {
                    startDate = parseDateTime(startTimeStr);
                } catch (Exception e) {
                    errors.append("第").append(i + 1).append("行：入住开始时间格式错误；");
                    continue;
                }
                try {
                    endDate = StrUtil.isNotBlank(endTimeStr) ? parseDateTime(endTimeStr) : null;
                } catch (Exception e) {
                    endDate = null;  // 结束时间解析失败则视为空（长期在住）
                }

                // 解析性别（标准化为MAN/WOMAN）
                String normalizedGender = normalizeGender(gender);

                // 解析年龄
                Integer age = null;
                if (StrUtil.isNotBlank(ageStr)) {
                    try { age = Integer.parseInt(ageStr.trim()); } catch (NumberFormatException ignored) {}
                }

                // --- 查找或创建入住人 ---
                ResidentDO resident = findOrCreateResidentByPhoneOrName(phone, name, idCard, normalizedGender, age, nativePlace);

                // --- 检查床位时间冲突，如有冲突则清理旧记录 ---
                if (hasBedConflict(bedId, startDate, endDate, null)) {
                    log.info("批量导入覆盖：床位{}在时间段内已有记录，将清理旧数据", bedId);
                    overwriteBedOccupancy(bedId, startDate, endDate);
                }

                // --- 创建床位占用记录（状态=ACTIVE） ---
                BedOccupancyDO occupancy = new BedOccupancyDO();
                occupancy.setBedId(bedId);
                occupancy.setResidentId(resident.getId());
                occupancy.setCheckInTime(startDate);
                occupancy.setCheckOutTime(endDate);
                occupancy.setStatus(BedOccupancyStatusEnum.ACTIVE);
                occupancy.setRemark("批量导入");
                occupancy.setCreator(operator);
                occupancy.setCreateTime(now);
                bedOccupancyMapper.insert(occupancy);

                // --- 更新床位状态为已占用 ---
                bed.setStatus(BedStatusEnum.OCCUPIED);
                bed.setCurrentResidentId(resident.getId());
                bed.setCurrentCheckInTime(startDate);
                bed.setExpectedCheckOutTime(endDate);
                bedMapper.updateById(bed);

                // --- 创建入住订单（状态=CHECKED_IN） ---
                CheckinOrderDO order = new CheckinOrderDO();
                order.setResidentName(resident.getName());
                order.setResidentId(resident.getId());
                order.setPhone(resident.getPhone());
                order.setBedId(bedId);
                order.setBedDesc(buildBedDesc(bed));
                order.setCheckInDate(startDate);
                order.setExpectedCheckOutDate(endDate);
                order.setStatus(CheckinOrderStatusEnum.CHECKED_IN);
                order.setRemark("批量导入");
                order.setCreator(operator);
                order.setCreateTime(now);
                checkinOrderMapper.insert(order);
                // 用自增ID回填订单号
                order.setOrderNo(String.valueOf(order.getId()));
                checkinOrderMapper.updateById(order);

                // --- 写订单流水 ---
                addLog(order.getId(), OP_DIRECT_CHECK_IN, "批量导入-直接入住，床位：" + buildBedDesc(bed));

                log.info("批量导入成功：姓名={}，床位ID={}，入住时间={}", resident.getName(), bedId, startDate);
                success++;

            } catch (Exception e) {
                log.error("批量导入第{}行失败", i + 1, e);
                errors.append("第").append(i + 1).append("行：").append(e.getMessage()).append("；");
            }
        }

        workbook.close();

        log.info("批量导入完成，总数：{}，成功：{}，跳过：{}，错误：{}", total, success, skip, errors.toString());

        StringBuilder result = new StringBuilder();
        result.append("共识别 ").append(total).append(" 条，成功导入 ").append(success).append(" 条");
        if (skip > 0) result.append("，跳过空行 ").append(skip).append(" 条");
        if (errors.length() > 0) result.append("。失败详情：").append(errors);
        return result.toString();
    }

    /**
     * 获取单元格字符串值
     */
    private String getCellString(Row row, int colIndex) {
        Cell cell = row.getCell(colIndex);
        if (cell == null) return "";
        try {
            return cell.getStringCellValue().trim();
        } catch (Exception e) {
            // 数字类型转字符串
            return String.valueOf((long) cell.getNumericCellValue()).trim();
        }
    }

    /**
     * 解析日期时间，支持多种格式：
     * - yyyy-MM-dd HH:mm:ss（空格分隔）
     * - yyyy-MM-ddTHH:mm:ss（ISO格式，T分隔）
     */
    private LocalDateTime parseDateTime(String dateStr) {
        if (StrUtil.isBlank(dateStr)) return null;
        String s = dateStr.trim();
        // 尝试 ISO 格式（带T）
        try {
            return LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (Exception ignored) {}
        // 尝试 空格分隔格式
        try {
            return LocalDateTime.parse(s, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception ignored) {}
        // 尝试仅日期格式
        try {
            return LocalDate.parse(s, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atStartOfDay();
        } catch (Exception ignored) {}
        throw new IllegalArgumentException("无法解析日期：" + s);
    }

    /**
     * 标准化性别为MAN/WOMAN
     */
    private String normalizeGender(String gender) {
        if (StrUtil.isBlank(gender)) return "";
        String g = gender.trim();
        if (g.contains("男")) return "MAN";
        if (g.contains("女")) return "WOMAN";
        return g.toUpperCase();
    }

    /**
     * 判断Excel单元格值是否有效（非空且非“-”）
     */
    private boolean isValidExcelValue(String value) {
        return StrUtil.isNotBlank(value) && !"-".equals(value.trim());
    }

    /**
     * 根据手机号或姓名查找入住人，不存在则创建
     */
    private ResidentDO findOrCreateResidentByPhoneOrName(String phone, String name, String idCard, String gender, Integer age, String nativePlace) {
        ResidentDO resident = null;
        // 优先按手机号查找
        if (StrUtil.isNotBlank(phone)) {
            List<ResidentDO> list = residentMapper.selectList(
                new LambdaQueryWrapper<ResidentDO>().eq(ResidentDO::getPhone, phone).last("LIMIT 1")
            );
            if (!list.isEmpty()) resident = list.get(0);
        }
        // 次按姓名+身份证查找
        if (resident == null && StrUtil.isNotBlank(idCard)) {
            List<ResidentDO> list = residentMapper.selectList(
                new LambdaQueryWrapper<ResidentDO>()
                    .eq(ResidentDO::getName, name)
                    .eq(ResidentDO::getIdCard, idCard)
                    .last("LIMIT 1")
            );
            if (!list.isEmpty()) resident = list.get(0);
        }
        // 再按姓名查找
        if (resident == null) {
            List<ResidentDO> list = residentMapper.selectList(
                new LambdaQueryWrapper<ResidentDO>().eq(ResidentDO::getName, name).last("LIMIT 1")
            );
            if (!list.isEmpty()) resident = list.get(0);
        }

        // 不存在则创建
        if (resident == null) {
            resident = new ResidentDO();
            resident.setName(name);
            resident.setPhone(phone);
            resident.setIdCard(idCard);
            resident.setGender(gender);
            resident.setAge(age);
            resident.setNativePlace(nativePlace);
            resident.setCreateTime(LocalDateTime.now());
            residentMapper.insert(resident);
        } else {
            // 已存在：用Excel中的有效值更新住户信息（非空且非"-"）
            boolean needUpdate = false;
            if (isValidExcelValue(idCard) && !idCard.equals(resident.getIdCard())) {
                resident.setIdCard(idCard);
                needUpdate = true;
            }
            if (isValidExcelValue(phone) && !phone.equals(resident.getPhone())) {
                resident.setPhone(phone);
                needUpdate = true;
            }
            if (age != null && !age.equals(resident.getAge())) {
                resident.setAge(age);
                needUpdate = true;
            }
            if (isValidExcelValue(nativePlace) && !nativePlace.equals(resident.getNativePlace())) {
                resident.setNativePlace(nativePlace);
                needUpdate = true;
            }
            if (isValidExcelValue(gender) && !gender.equals(resident.getGender())) {
                resident.setGender(gender);
                needUpdate = true;
            }
            if (needUpdate) {
                residentMapper.updateById(resident);
                log.info("批量导入更新住户信息：id={}，name={}", resident.getId(), resident.getName());
            }
        }
        return resident;
    }

    /**
     * 清理床位指定时间段内的冲突占用记录，用于批量导入覆盖
     * 同时作废关联的入住订单
     */
    private void overwriteBedOccupancy(Long bedId, LocalDateTime startDate, LocalDateTime endDate) {
        // 1. 查询冲突的占用记录
        List<BedOccupancyDO> conflictingRecords = bedOccupancyMapper.selectList(
                new LambdaQueryWrapper<BedOccupancyDO>()
                        .eq(BedOccupancyDO::getBedId, bedId)
                        .in(BedOccupancyDO::getStatus,
                            BedOccupancyStatusEnum.ACTIVE,
                            BedOccupancyStatusEnum.RESERVED,
                            BedOccupancyStatusEnum.TEMPORARY_LEAVE)
                        .and(w -> {
                            if (endDate != null) {
                                w.lt(BedOccupancyDO::getCheckInTime, endDate);
                            }
                            w.and(w2 -> w2.isNull(BedOccupancyDO::getCheckOutTime)
                                    .or().gt(BedOccupancyDO::getCheckOutTime, startDate));
                        })
        );

        if (conflictingRecords.isEmpty()) {
            return;
        }

        // 2. 查找并作废关联的入住订单（同一床位、时间段重叠、状态为已入住/已预定）
        List<CheckinOrderDO> relatedOrders = checkinOrderMapper.selectList(
                new LambdaQueryWrapper<CheckinOrderDO>()
                        .eq(CheckinOrderDO::getBedId, bedId)
                        .in(CheckinOrderDO::getStatus,
                            CheckinOrderStatusEnum.CHECKED_IN,
                            CheckinOrderStatusEnum.RESERVED)
                        .and(w -> {
                            if (endDate != null) {
                                w.lt(CheckinOrderDO::getCheckInDate, endDate);
                            }
                            w.and(w2 -> w2.isNull(CheckinOrderDO::getExpectedCheckOutDate)
                                    .or().gt(CheckinOrderDO::getExpectedCheckOutDate, startDate));
                        })
        );
        for (CheckinOrderDO order : relatedOrders) {
            order.setStatus(CheckinOrderStatusEnum.VOIDED);
            order.setRemark("批量导入覆盖作废");
            order.setActualCheckOutDate(LocalDateTime.now());
            checkinOrderMapper.updateById(order);
            // 写操作流水
            addLog(order.getId(), "取消", "批量导入覆盖，旧订单自动作废");
        }

        // 3. 删除冲突的占用记录
        for (BedOccupancyDO record : conflictingRecords) {
            bedOccupancyMapper.deleteById(record.getId());
        }

        log.info("批量导入覆盖完成：床位{}，清理了{}条占用记录", bedId, conflictingRecords.size());
    }

    /**
     * 检查床位指定时间段是否有冲突
     */
    private boolean hasBedConflict(Long bedId, LocalDateTime startDate, LocalDateTime endDate, Long excludeResidentId) {
        LambdaQueryWrapper<BedOccupancyDO> query = new LambdaQueryWrapper<BedOccupancyDO>()
                .eq(BedOccupancyDO::getBedId, bedId)
                .in(BedOccupancyDO::getStatus,
                    BedOccupancyStatusEnum.ACTIVE,
                    BedOccupancyStatusEnum.RESERVED)
                // 时间重叠判断：occ.checkInTime < endDate AND (occ.checkOutTime IS NULL OR occ.checkOutTime > startDate)
                .and(w -> {
                    if (endDate != null) {
                        w.lt(BedOccupancyDO::getCheckInTime, endDate);
                    }
                    w.and(w2 -> w2.isNull(BedOccupancyDO::getCheckOutTime)
                            .or().gt(BedOccupancyDO::getCheckOutTime, startDate));
                });
        if (excludeResidentId != null) {
            query.ne(BedOccupancyDO::getResidentId, excludeResidentId);
        }
        return bedOccupancyMapper.selectCount(query) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCheckedOutOrder(Long orderId) {
        CheckinOrderDO order = checkinOrderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!CheckinOrderStatusEnum.isCheckedOut(order.getStatus())) {
            throw new IllegalArgumentException("只能删除已退房状态的订单");
        }
        // 逻辑删除订单
        checkinOrderMapper.deleteById(orderId);
        // 写操作流水
        addLog(orderId, "DELETE", "删除已退房订单");
        log.info("删除已退房订单: orderId={}, orderNo={}", orderId, order.getOrderNo());
    }

    @Override
    public CheckinOrderDO getActiveReservationByBedId(Long bedId) {
        if (bedId == null) {
            return null;
        }
        List<CheckinOrderDO> orders = checkinOrderMapper.selectList(
                new LambdaQueryWrapper<CheckinOrderDO>()
                        .eq(CheckinOrderDO::getBedId, bedId)
                        .eq(CheckinOrderDO::getStatus, CheckinOrderStatusEnum.RESERVED)
                        .orderByDesc(CheckinOrderDO::getCreateTime)
                        .last("LIMIT 1")
        );
        return orders.isEmpty() ? null : orders.get(0);
    }

    @Override
    public List<CheckinOrderRespVO> getActiveOccupants() {
        List<CheckinOrderDO> orders = checkinOrderMapper.selectActiveOrdersWithBed();
        return orders.stream().map(order -> {
            CheckinOrderRespVO vo = BeanUtils.toBean(order, CheckinOrderRespVO.class);
            vo.setStatusName(CheckinOrderStatusEnum.getStatusName(order.getStatus()));
            return vo;
        }).collect(Collectors.toList());
    }

}
