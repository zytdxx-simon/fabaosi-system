package com.qinlan.module.fabaosi.controller.admin.volunteer.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 志工招募 Response VO")
@Data
public class VolunteerRecruitRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "招募志工")
    private String title;

    @Schema(description = "作者", example = "张三")
    private String author;

    @Schema(description = "发布时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY, timezone = "GMT+8")
    private LocalDate publishTime;

    @Schema(description = "部门", example = "客堂")
    private String department;

    @Schema(description = "正文内容(富文本)")
    private String content;

    @Schema(description = "关联表单编号", example = "1")
    private Long formId;

    @Schema(description = "关联表单名称", example = "志工报名表")
    private String formName;

    @Schema(description = "招募类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "RECEPTION")
    private String volunteerType;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
