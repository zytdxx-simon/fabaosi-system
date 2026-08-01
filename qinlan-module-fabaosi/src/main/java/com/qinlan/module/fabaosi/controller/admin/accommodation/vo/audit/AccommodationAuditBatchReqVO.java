package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.audit;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 住宿审核批量请求 Request VO")
@Data
public class AccommodationAuditBatchReqVO {

    @Schema(description = "住宿申请ID列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "ID列表不能为空")
    private List<Long> ids;

    @Schema(description = "审核状态：1-通过，2-拒绝", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "审核状态不能为空")
    private Integer status;

    @Schema(description = "拒绝原因")
    private String reason;

    @Schema(description = "是否加入黑名单")
    private Boolean addToBlacklist;

}
