package com.qinlan.module.fabaosi.controller.app.buddhism.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.qinlan.module.fabaosi.controller.admin.finance.vo.FinanceInfoRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "移动端 - 佛事活动详情 Response VO")
@Data
public class MobileBuddhismActivityDetailRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "佛事类型")
    private String buddhismType;

    @Schema(description = "作者")
    private String author;

    @Schema(description = "开始时间")
    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate startTime;

    @Schema(description = "结束时间")
    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate endTime;

    @Schema(description = "封面图片URL")
    private String coverImage;

    @Schema(description = "图文内容（富文本）")
    private String content;

    @Schema(description = "关联报名表单编号")
    private Long registrationFormId;

    @Schema(description = "是否显示财务信息")
    private Boolean showFinance;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "财务信息")
    private FinanceInfoRespVO financeInfo;

}
