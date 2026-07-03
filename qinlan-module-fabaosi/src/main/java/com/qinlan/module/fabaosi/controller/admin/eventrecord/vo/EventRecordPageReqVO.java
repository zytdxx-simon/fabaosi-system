package com.qinlan.module.fabaosi.controller.admin.eventrecord.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 大事记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class EventRecordPageReqVO extends PageParam {

    @Schema(description = "日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate eventDate;

    @Schema(description = "事务类型", example = "正常学修")
    private String eventType;

    @Schema(description = "记录内容", example = "出坡")
    private String content;

    @Schema(description = "标签", example = "打扫卫生")
    private String tag;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
