package com.qinlan.module.fabaosi.controller.admin.appuser.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理后台 - 用户审核 Request VO
 *
 * @author 法宝寺
 */
@Schema(description = "管理后台 - 用户审核 Request VO")
@Data
public class AppUserAuditReqVO {

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Schema(description = "审核状态：APPROVED-已通过 REJECTED-已拒绝", requiredMode = Schema.RequiredMode.REQUIRED, example = "APPROVED")
    @NotNull(message = "审核状态不能为空")
    private String auditStatus;

    @Schema(description = "审核备注", example = "用户信息核实通过")
    private String auditRemark;
}
