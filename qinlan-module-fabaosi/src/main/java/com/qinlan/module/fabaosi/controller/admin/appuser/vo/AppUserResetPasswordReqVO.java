package com.qinlan.module.fabaosi.controller.admin.appuser.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 管理后台 - 重置用户密码 Request VO
 *
 * @author 法宝寺
 */
@Schema(description = "管理后台 - 重置用户密码 Request VO")
@Data
public class AppUserResetPasswordReqVO {

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Schema(description = "新密码", requiredMode = Schema.RequiredMode.REQUIRED, example = "123456")
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, message = "密码至少6位")
    private String newPassword;
}
