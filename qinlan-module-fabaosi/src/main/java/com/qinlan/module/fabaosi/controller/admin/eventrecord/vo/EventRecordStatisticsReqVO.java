package com.qinlan.module.fabaosi.controller.admin.eventrecord.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 大事统计查询 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class EventRecordStatisticsReqVO extends PageParam {

    @Schema(description = "开始日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate startDate;

    @Schema(description = "结束日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate endDate;

    @Schema(description = "事务类型", example = "正常学修")
    private String eventType;

    @Schema(description = "标签", example = "打扫卫生")
    private String tag;

    @Schema(description = "统计维度（event_type: 按事务类型统计, tag: 按标签统计）", requiredMode = Schema.RequiredMode.REQUIRED, example = "event_type")
    private String dimension;

}
