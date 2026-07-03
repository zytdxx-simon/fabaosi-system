package com.qinlan.module.fabaosi.controller.admin.eventrecord.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - 大事记录新增/修改 Request VO")
@Data
public class EventRecordSaveReqVO {

    @Schema(description = "记录编号（修改时需要）", example = "1")
    private Long id;

    @Schema(description = "日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-06-25")
    @NotNull(message = "日期不能为空")
    private LocalDate eventDate;

    @Schema(description = "星期", example = "星期四")
    private String weekday;

    @Schema(description = "第几周", example = "26")
    private Integer weekNumber;

    @Schema(description = "事务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "正常学修")
    @NotEmpty(message = "事务类型不能为空")
    private String eventType;

    @Schema(description = "记录内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "15:40全体出坡整理新大殿")
    @NotEmpty(message = "记录内容不能为空")
    private String content;

    @Schema(description = "标签", example = "[\"打扫卫生\", \"整理物品\"]")
    private List<String> tags;

    @Schema(description = "状态", example = "0")
    private Integer status;

    @Schema(description = "备注", example = "备注信息")
    private String remark;

}
