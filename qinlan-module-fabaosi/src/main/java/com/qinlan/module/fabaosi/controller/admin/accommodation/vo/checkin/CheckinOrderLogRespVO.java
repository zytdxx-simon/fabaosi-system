package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 入住订单操作流水 Response VO")
@Data
public class CheckinOrderLogRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "操作类型")
    private String operation;

    @Schema(description = "操作类型名称")
    private String operationName;

    @Schema(description = "操作人姓名")
    private String operatorName;

    @Schema(description = "操作时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime operateTime;

    @Schema(description = "操作详情")
    private String detail;

}
