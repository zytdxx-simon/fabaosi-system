package com.qinlan.module.fabaosi.controller.admin.volunteer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 志工招募保存 Request VO")
@Data
public class VolunteerRecruitSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "招募志工")
    @NotEmpty(message = "标题不能为空")
    private String title;

    @Schema(description = "作者", example = "张三")
    private String author;

    @Schema(description = "发布时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "发布时间不能为空")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate publishTime;

    @Schema(description = "部门", example = "客堂")
    private String department;

    @Schema(description = "正文内容(富文本)")
    private String content;

    @Schema(description = "关联表单编号", example = "1")
    private Long formId;

    @Schema(description = "招募类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "RECEPTION")
    @NotEmpty(message = "招募类型不能为空")
    private String volunteerType;

}
