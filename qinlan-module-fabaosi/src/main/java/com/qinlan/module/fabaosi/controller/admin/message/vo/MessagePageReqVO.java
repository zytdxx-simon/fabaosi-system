package com.qinlan.module.fabaosi.controller.admin.message.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 消息分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MessagePageReqVO extends PageParam {

    @Schema(description = "消息标题", example = "通知")
    private String title;

    @Schema(description = "消息类型", example = "NOTIFICATION")
    private String messageType;

    @Schema(description = "发送目标", example = "ALL")
    private String sendTarget;

    @Schema(description = "创建时间")
    private LocalDateTime[] createTime;

}
