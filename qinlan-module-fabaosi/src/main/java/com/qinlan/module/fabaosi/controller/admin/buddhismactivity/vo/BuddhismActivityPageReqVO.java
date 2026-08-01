package com.qinlan.module.fabaosi.controller.admin.buddhismactivity.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

/**
 * 佛事活动分页 Request VO
 *
 * @author fabaosi
 */
@Schema(description = "管理后台 - 佛事活动分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class BuddhismActivityPageReqVO extends PageParam {

    @Schema(description = "标题", example = "祈福法会")
    private String title;

    @Schema(description = "佛事类型", example = "pray")
    private String buddhismType;

    @Schema(description = "作者", example = "宗敬法师")
    private String author;

    @Schema(description = "开始时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate[] startTime;

    @Schema(description = "结束时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate[] endTime;

}
