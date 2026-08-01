package com.qinlan.module.fabaosi.dal.dataobject.accommodation;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * 入住订单操作流水 DO
 */
@TableName("fabaosi_checkin_order_log")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckinOrderLogDO extends BaseDO {

    @TableId
    private Long id;
    /** 订单ID */
    private Long orderId;
    /** 操作类型：CREATE_RESERVATION/DIRECT_CHECK_IN/CONFIRM_CHECK_IN/CANCEL/CHECK_OUT/MARK_CLEANED/EDIT */
    private String operation;
    /** 操作人姓名 */
    private String operatorName;
    /** 操作时间 */
    private LocalDateTime operateTime;
    /** 操作详情 */
    private String detail;

}
