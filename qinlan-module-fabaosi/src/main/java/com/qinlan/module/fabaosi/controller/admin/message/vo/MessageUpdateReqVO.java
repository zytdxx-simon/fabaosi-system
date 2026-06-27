package com.qinlan.module.fabaosi.controller.admin.message.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 消息更新 Request VO")
@Data
public class MessageUpdateReqVO {

    @Schema(description = "消息ID", required = true, example = "1")
    @NotNull(message = "消息ID不能为空")
    private Long id;

    @Schema(description = "消息标题", required = true, example = "重要通知")
    @NotBlank(message = "消息标题不能为空")
    private String title;

    @Schema(description = "消息类型", required = true, example = "NOTIFICATION")
    @NotBlank(message = "消息类型不能为空")
    private String messageType;

    @Schema(description = "消息内容", example = "<p>图文内容...</p>")
    @NotBlank(message = "消息内容不能为空")
    private String content;

}
