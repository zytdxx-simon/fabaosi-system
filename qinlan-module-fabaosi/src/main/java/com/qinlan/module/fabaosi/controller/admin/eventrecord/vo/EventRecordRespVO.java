package com.qinlan.module.fabaosi.controller.admin.eventrecord.vo;

import cn.idev.excel.annotation.ExcelIgnore;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import cn.iocoder.yudao.framework.excel.core.convert.JsonConvert;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.converter.DateStringConverter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 大事记录 Response VO")
@Data
public class EventRecordRespVO {

    @ExcelIgnore
    @Schema(description = "记录编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @ExcelProperty(value = "日期", converter = DateStringConverter.class)
    @Schema(description = "日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-06-25")
    private String eventDate;

    @ExcelProperty("星期")
    @Schema(description = "星期", example = "星期四")
    private String weekday;

    @ExcelProperty("第几周")
    @Schema(description = "第几周", example = "26")
    private String weekNumber;

    @ExcelProperty("事务类型")
    @Schema(description = "事务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "正常学修")
    private String eventType;

    @ExcelProperty("记录内容")
    @Schema(description = "记录内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "15:40全体出坡整理新大殿")
    private String content;

    @ExcelProperty(value = "标签", converter = JsonConvert.class)
    @Schema(description = "标签", example = "[\"打扫卫生\", \"整理物品\"]")
    private List<String> tags;

    @ExcelProperty("备注")
    @Schema(description = "备注", example = "备注信息")
    private String remark;

    @ExcelIgnore
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
