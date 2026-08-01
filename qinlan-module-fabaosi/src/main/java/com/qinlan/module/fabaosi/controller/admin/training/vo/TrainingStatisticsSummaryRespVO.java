package com.qinlan.module.fabaosi.controller.admin.training.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 学修统计汇总 Response VO")
@Data
public class TrainingStatisticsSummaryRespVO {

    @Schema(description = "总人数", example = "100")
    private Integer totalCount;

    @Schema(description = "完成人数", example = "60")
    private Integer completedCount;

    @Schema(description = "未完成人数", example = "40")
    private Integer uncompletedCount;

    @Schema(description = "完成比例（百分比）", example = "60")
    private Integer completionPercent;

}
