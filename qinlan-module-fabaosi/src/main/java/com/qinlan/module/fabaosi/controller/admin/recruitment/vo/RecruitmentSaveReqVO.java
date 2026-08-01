package com.qinlan.module.fabaosi.controller.admin.recruitment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 寺院招聘保存 Request VO")
@Data
public class RecruitmentSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "招聘法师")
    @NotEmpty(message = "标题不能为空")
    private String title;

    @Schema(description = "作者", example = "张三")
    private String author;

    @Schema(description = "发布时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "发布时间不能为空")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate publishTime;

    @Schema(description = "部门", example = "财务部")
    private String department;

    @Schema(description = "招聘类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "FULL_TIME")
    @NotEmpty(message = "招聘类型不能为空")
    private String recruitType;

    @Schema(description = "薪资", example = "面议")
    private String salary;

    @Schema(description = "正文内容(富文本)")
    private String content;

    @Schema(description = "关联表单编号", example = "1")
    private Long formId;

}
