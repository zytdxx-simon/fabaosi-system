package com.qinlan.module.fabaosi.controller.admin.blacklist.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 黑名单 Response VO")
@Data
public class BlacklistRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "拒绝原因")
    private String reason;

    @Schema(description = "关联的报名ID")
    private Long submissionId;

    @Schema(description = "关联的活动ID（ALL表示全局黑名单）")
    private String activityId;

    @Schema(description = "活动名称")
    private String activityName;

    @Schema(description = "黑名单类型：this_activity-当前活动黑名单，all_activity-所有活动黑名单，this_accommodation-当前住宿黑名单，all_accommodation-所有住宿黑名单")
    private String blacklistType;

    @Schema(description = "黑名单类型文本")
    private String blacklistTypeText;

    @Schema(description = "业务类型：activity-活动，accommodation-住宿")
    private String bizType;

    @Schema(description = "来源类型文本")
    private String sourceTypeText;

    @Schema(description = "操作人")
    private String creator;

    @Schema(description = "操作人姓名")
    private String creatorName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
