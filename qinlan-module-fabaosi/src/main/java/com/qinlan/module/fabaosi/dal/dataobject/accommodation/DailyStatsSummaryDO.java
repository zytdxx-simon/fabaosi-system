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

import java.time.LocalDate;

/**
 * 每日统计汇总 DO
 */
@TableName("fabaosi_daily_stats_summary")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyStatsSummaryDO extends BaseDO {

    @TableId
    private Long id;

    /** 统计日期 */
    private LocalDate statsDate;

    /** 总房间数 */
    private Integer totalRooms;

    /** 在住房间数 */
    private Integer occupiedRooms;

    /** 待打扫房间数 */
    private Integer dirtyRooms;

    /** 空房数 */
    private Integer vacantRooms;

    /** 已预定房数 */
    private Integer reservedRooms;

    /** 总床位数 */
    private Integer totalBeds;

    /** 在住房床位数 */
    private Integer occupiedBeds;

    /** 待打扫床位数 */
    private Integer dirtyBeds;

    /** 空闲床位数 */
    private Integer vacantBeds;

    /** 已预定床位数 */
    private Integer reservedBeds;

    /** 总人数 */
    private Integer totalPeople;

    /** 出家师父男众 */
    private Integer maleMonkCount;

    /** 出家师父女众 */
    private Integer femaleMonkCount;

    /** 在家男众 */
    private Integer maleLaityCount;

    /** 在家女众 */
    private Integer femaleLaityCount;

    /** 暂时离寺人数 */
    private Integer temporaryLeaveCount;

}
