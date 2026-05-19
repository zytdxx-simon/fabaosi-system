package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.audit;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 住宿审核 Request VO")
@Data
public class AccommodationAuditReqVO {

    @Schema(description = "住宿申请ID", required = true)
    @NotNull(message = "住宿申请ID不能为空")
    private Long id;

    @Schema(description = "状态：1-已通过，2-已拒绝", required = true)
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "拒绝原因（status=2时必填）")
    private String reason;

    @Schema(description = "是否加入黑名单（status=2时有效）")
    private Boolean addToBlacklist;

    @Schema(description = "分配的房间ID（status=1时可选）")
    private Long roomId;

    @Schema(description = "入驻开始时间（status=1时可选）")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate liveBeginDate;

    @Schema(description = "预计离开时间（status=1时可选）")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate liveEndDate;

}
