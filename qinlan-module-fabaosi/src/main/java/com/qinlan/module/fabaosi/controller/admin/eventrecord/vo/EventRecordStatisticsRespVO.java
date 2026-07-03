package com.qinlan.module.fabaosi.controller.admin.eventrecord.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 大事统计结果 Response VO")
@Data
public class EventRecordStatisticsRespVO {

    @Schema(description = "统计维度名称（事务类型或标签）", example = "正常学修")
    private String name;

    @Schema(description = "数量", example = "10")
    private Long count;

    @Schema(description = "占比（百分比）", example = "33.33")
    private Double percentage;

}
