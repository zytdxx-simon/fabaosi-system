package com.qinlan.module.fabaosi.controller.admin.buddhismactivity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

/**
 * 佛事活动保存 Request VO
 *
 * @author fabaosi
 */
@Schema(description = "管理后台 - 佛事活动保存 Request VO")
@Data
public class BuddhismActivitySaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "祈福法会")
    @NotBlank(message = "标题不能为空")
    private String title;

    @Schema(description = "佛事类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "pray")
    @NotBlank(message = "佛事类型不能为空")
    private String buddhismType;

    @Schema(description = "作者", example = "宗敬法师")
    private String author;

    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "开始时间不能为空")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate startTime;

    @Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "结束时间不能为空")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate endTime;

    @Schema(description = "封面图片URL", example = "http://example.com/image.jpg")
    private String coverImage;

    @Schema(description = "图文内容（富文本）")
    private String content;

    @Schema(description = "关联报名表单编号", example = "1")
    private Long registrationFormId;

    @Schema(description = "是否显示财务信息", example = "true")
    private Boolean showFinance;

}
