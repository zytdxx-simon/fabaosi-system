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
 * 入住订单 DO
 */
@TableName("fabaosi_checkin_order")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckinOrderDO extends BaseDO {

    @TableId
    private Long id;
    /** 订单号 */
    private String orderNo;
    /** 入住人姓名 */
    private String residentName;
    /** 住户ID（关联fabaosi_resident表） */
    private Long residentId;
    /** 联系电话 */
    private String phone;
    /** 床位ID */
    private Long bedId;
    /** 床位全路径描述（楼栋/单元/房号/床号/铺位） */
    private String bedDesc;
    /** 入住日期 */
    private LocalDateTime checkInDate;
    /** 预计退房日期 */
    private LocalDateTime expectedCheckOutDate;
    /** 实际退房日期 */
    private LocalDateTime actualCheckOutDate;
    /** 入住人数 */
    private Integer occupantCount;
    /** 订单状态：PENDING/CHECKED_IN/CHECKED_OUT/CANCELLED/VOIDED */
    private String status;
    /** 住房类型ID（冗余） */
    private Long roomTypeId;
    /** 楼栋ID（冗余） */
    private Long buildingId;
    /** 备注 */
    private String remark;

}
