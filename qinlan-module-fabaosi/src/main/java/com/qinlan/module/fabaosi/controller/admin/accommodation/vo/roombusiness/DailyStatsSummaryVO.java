package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roombusiness;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 每日统计汇总 VO
 */
@Schema(description = "管理后台 - 每日房间统计汇总 VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyStatsSummaryVO {

    @Schema(description = "统计日期")
    private LocalDate date;

    @Schema(description = "总房间数")
    private Integer totalRooms;

    @Schema(description = "在住房间数")
    private Integer occupiedRooms;

    @Schema(description = "脏房数")
    private Integer dirtyRooms;

    @Schema(description = "空房数")
    private Integer vacantRooms;

    @Schema(description = "已预定房数")
    private Integer reservedRooms;

    @Schema(description = "总人数")
    private Integer totalPeople;

    @Schema(description = "出家师父男众")
    private Integer maleMonkCount;

    @Schema(description = "出家师父女众")
    private Integer femaleMonkCount;

    @Schema(description = "在家男众")
    private Integer maleLaityCount;

    @Schema(description = "在家女众")
    private Integer femaleLaityCount;

}
