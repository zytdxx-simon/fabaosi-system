package com.qinlan.module.fabaosi.controller.admin.blacklist.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Schema(description = "管理后台 - 黑名单创建 Request VO")
@Data
public class BlacklistCreateReqVO {

    @Schema(description = "姓名", required = true)
    @NotBlank(message = "姓名不能为空")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "拒绝原因")
    private String reason;

    @Schema(description = "关联的活动ID（ALL表示全局黑名单）", required = true)
    @NotBlank(message = "活动ID不能为空")
    private String activityId;

    @Schema(description = "黑名单类型：this_activity-当前活动黑名单，all_activity-所有活动黑名单", required = true)
    @NotBlank(message = "黑名单类型不能为空")
    private String blacklistType;

}
