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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 入住订单 Service 实现类
 */
@Service
@Validated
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
        String fullPath = bedPathCalculator.calculateFullPath(bed);
        String position = bed.getPosition();
        if (position != null && !BedPositionEnum.DEFAULT.equals(position)) {
            fullPath = fullPath + "(" + BedPositionEnum.getPositionName(position) + ")";
        }
        return fullPath;
    }

    // ==================== 核心业务方法 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createReservation(CheckinOrderSaveReqVO reqVO) {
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
                // 兜底：同时检查 checkin_order 表中的 PENDING/CHECKED_IN 订单
                List<CheckinOrderDO> orderConflicts = checkinOrderMapper.selectList(
                        new LambdaQueryWrapper<CheckinOrderDO>()
                                .eq(CheckinOrderDO::getBedId, reqVO.getBedId())
                                .in(CheckinOrderDO::getStatus,
                                        CheckinOrderStatusEnum.PENDING,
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
            Long residentId = reqVO.getResidentId(); // 优先使用传入的 residentId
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
                .phone(reqVO.getPhone())
                .bedId(reqVO.getBedId())
                .bedDesc(reqVO.getBedDesc() != null ? reqVO.getBedDesc() : 
                        (reqVO.getBedId() != null ? buildBedDesc(bedMapper.selectById(reqVO.getBedId())) : null))
                .checkInDate(reqVO.getCheckInDate())
                .expectedCheckOutDate(reqVO.getExpectedCheckOutDate())
                .occupantCount(reqVO.getOccupantCount() != null ? reqVO.getOccupantCount() : 1)
                .status(CheckinOrderStatusEnum.PENDING)
                .roomTypeId(reqVO.getRoomTypeId())
                .buildingId(reqVO.getBuildingId())
                .remark(reqVO.getRemark())
                .build();
        checkinOrderMapper.insert(order);
        // 用自增ID回填订单号
        order.setOrderNo(String.valueOf(order.getId()));
        checkinOrderMapper.updateById(order);

        // 记录流水
        addLog(order.getId(), OP_CREATE_RESERVATION, "创建预定订单，状态：待入住");

        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long directCheckIn(CheckinOrderSaveReqVO reqVO) {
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
            // 更新床位为已入住
            bedMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<BedDO>()
                    .eq(BedDO::getId, reqVO.getBedId())
                    .set(BedDO::getStatus, BedStatusEnum.OCCUPIED)
                    .set(BedDO::getCurrentCheckInTime, reqVO.getCheckInDate() != null ? reqVO.getCheckInDate() : LocalDateTime.now())
                    .set(BedDO::getExpectedCheckOutTime, reqVO.getExpectedCheckOutDate()));
            // 创建或查找住户记录
            Long residentId = reqVO.getResidentId(); // 优先使用传入的 residentId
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
            // 已入住：可修改联系电话、备注、延长退房日期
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
        for (CheckinOrderDO order : pageResult.getList()) {
            CheckinOrderRespVO vo = BeanUtils.toBean(order, CheckinOrderRespVO.class);
            vo.setStatusName(CheckinOrderStatusEnum.getStatusName(order.getStatus()));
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

    @Override
    public void exportOrders(CheckinOrderPageReqVO reqVO, HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CheckinOrderDO> list = checkinOrderMapper.selectPage(reqVO).getList();
        List<CheckinOrderRespVO> voList = new ArrayList<>();
        for (CheckinOrderDO order : list) {
            CheckinOrderRespVO vo = BeanUtils.toBean(order, CheckinOrderRespVO.class);
            vo.setStatusName(CheckinOrderStatusEnum.getStatusName(order.getStatus()));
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
        // 查找关联的床位占用记录（包括暂离状态）
        BedOccupancyDO occupancy = findLatestOccupancyByBedId(order.getBedId());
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
        // 查找关联的床位占用记录（包括暂离状态）
        BedOccupancyDO occupancy = findLatestOccupancyByBedId(order.getBedId());
        if (occupancy == null) {
            throw new IllegalArgumentException("未找到关联的床位占用记录，无法调换床位");
        }
        // 调用床位占用服务执行调换
        bedOccupancyService.swapBed(occupancy.getId(), targetBedId);
        // 同步更新订单的 bedId 和 bedDesc
        BedDO targetBed = bedMapper.selectById(targetBedId);
        if (targetBed != null) {
            order.setBedId(targetBedId);
            order.setBedDesc(buildBedDesc(targetBed));
            checkinOrderMapper.updateById(order);
        }
        // 写订单流水
        String newBedDesc = targetBed != null ? buildBedDesc(targetBed) : "";
        addLog(orderId, OP_SWAP_BED, "调换床位至：" + newBedDesc);
    }

}
