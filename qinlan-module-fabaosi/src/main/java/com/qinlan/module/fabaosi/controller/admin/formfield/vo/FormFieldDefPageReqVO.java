package com.qinlan.module.fabaosi.controller.admin.formfield.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 基础字段定义分页 Request VO")
@Data
public class FormFieldDefPageReqVO extends PageParam {

    @Schema(description = "字段编码", example = "name")
    private String fieldCode;

    @Schema(description = "显示名称", example = "姓名")
    private String label;

    @Schema(description = "控件类型", example = "INPUT")
    private String widgetType;

    @Schema(description = "状态：0-启用 1-停用", example = "0")
    private Integer status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
