package com.qinlan.module.fabaosi.controller.admin.formsubmission.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 批量更新报名状态 Request VO")
@Data
public class FormSubmissionBatchUpdateReqVO {

    @Schema(description = "报名ID列表", required = true)
    @NotEmpty(message = "报名ID列表不能为空")
    private List<Long> ids;

    @Schema(description = "状态：1-已通过，2-已拒绝", required = true)
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "拒绝原因（status=2时必填）")
    private String reason;

    @Schema(description = "是否加入黑名单（status=2时有效）")
    private Boolean addToBlacklist;

    @Schema(description = "黑名单类型：this_activity-当前活动黑名单，all_activity-所有活动黑名单（addToBlacklist=true时有效）")
    private String blacklistType;

}
