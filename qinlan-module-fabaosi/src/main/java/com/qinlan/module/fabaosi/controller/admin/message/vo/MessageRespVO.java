package com.qinlan.module.fabaosi.controller.admin.message.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 消息 Response VO")
@Data
public class MessageRespVO {

    @Schema(description = "消息ID", example = "1")
    private Long id;

    @Schema(description = "消息标题", example = "重要通知")
    private String title;

    @Schema(description = "消息类型", example = "NOTIFICATION")
    private String messageType;

    @Schema(description = "消息内容", example = "<p>内容...</p>")
    private String content;

    @Schema(description = "发送目标", example = "ALL")
    private String sendTarget;

    @Schema(description = "关联活动ID")
    private Long activityId;

    @Schema(description = "关联活动名称")
    private String activityTitle;

    @Schema(description = "接收人数", example = "100")
    private Integer recipientCount;

    @Schema(description = "接收人描述", example = "全部人员")
    private String recipientDesc;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
