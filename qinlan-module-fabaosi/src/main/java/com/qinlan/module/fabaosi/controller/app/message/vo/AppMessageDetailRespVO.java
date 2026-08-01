package com.qinlan.module.fabaosi.controller.app.message.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "移动端 - 消息详情 Response VO")
@Data
public class AppMessageDetailRespVO {

    @Schema(description = "消息关联ID", example = "1")
    private Long id;

    @Schema(description = "消息ID", example = "1")
    private Long messageId;

    @Schema(description = "消息标题", example = "重要通知")
    private String title;

    @Schema(description = "消息类型", example = "NOTIFICATION")
    private String messageType;

    @Schema(description = "消息内容", example = "<p>图文内容...</p>")
    private String content;

    @Schema(description = "是否已读", example = "false")
    private Boolean isRead;

    @Schema(description = "发送时间")
    private LocalDateTime createTime;

    @Schema(description = "阅读时间")
    private LocalDateTime readTime;

    @Schema(description = "发布人", example = "管理员")
    private String senderNickname;

}
