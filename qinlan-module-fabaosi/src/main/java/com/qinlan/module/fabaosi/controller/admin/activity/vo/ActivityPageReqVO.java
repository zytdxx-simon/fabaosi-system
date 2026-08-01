package com.qinlan.module.fabaosi.controller.admin.activity.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 活动分页 Request VO")
@Data
public class ActivityPageReqVO extends PageParam {

    @Schema(description = "标题", example = "禅修")
    private String title;

    @Schema(description = "允许住宿", example = "true")
    private Boolean needAccommodation;

    @Schema(description = "关联报名表单编号", example = "2048")
    private Long registrationFormId;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "活动类型", example = "法会")
    private String activityType;

}
