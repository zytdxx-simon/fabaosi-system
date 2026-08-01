package com.qinlan.module.fabaosi.dal.dataobject.accommodation;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;

/**
 * 房间每日快照 DO
 */
@TableName("fabaosi_room_daily_snapshot")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomDailySnapshotDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 快照日期 */
    private LocalDate snapshotDate;

    /** 房间ID */
    private Long roomId;

    /** 房间状态：OCCUPIED/DIRTY/VACANT/RESERVED */
    private String roomStatus;

    /** 总床位数 */
    private Integer totalBeds;

    /** 在住床位数 */
    private Integer occupiedBeds;

    /** 脏床位数 */
    private Integer dirtyBeds;

    /** 空闲床位数 */
    private Integer vacantBeds;

    /** 已预定床位数 */
    private Integer reservedBeds;

    /** 房间内总人数 */
    private Integer residentCount;

}
