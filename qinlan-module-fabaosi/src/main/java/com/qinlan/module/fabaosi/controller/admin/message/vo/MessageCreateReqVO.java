package com.qinlan.module.fabaosi.controller.admin.message.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 消息创建 Request VO")
@Data
public class MessageCreateReqVO {

    @Schema(description = "消息标题", required = true, example = "重要通知")
    @NotBlank(message = "消息标题不能为空")
    private String title;

    @Schema(description = "消息类型", required = true, example = "NOTIFICATION")
    @NotBlank(message = "消息类型不能为空")
    private String messageType;

    @Schema(description = "消息内容", example = "<p>图文内容...</p>")
    @NotBlank(message = "消息内容不能为空")
    private String content;

    @Schema(description = "发送目标：ALL-全部, ACTIVITY-活动人员, RESIDENT-住宿人员, SELECTED-指定用户", required = true, example = "ALL")
    @NotBlank(message = "发送目标不能为空")
    private String sendTarget;

    @Schema(description = "关联活动ID（sendTarget=ACTIVITY时必填）", example = "1")
    private Long activityId;

    @Schema(description = "指定用户ID列表（sendTarget=SELECTED时必填）", example = "[1,2,3]")
    private List<Long> selectedUserIds;

}
