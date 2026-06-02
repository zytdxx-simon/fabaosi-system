package com.qinlan.module.fabaosi.controller.admin.recruitment.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 寺院招聘 Response VO")
@Data
public class RecruitmentRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "招聘法师")
    private String title;

    @Schema(description = "作者", example = "张三")
    private String author;

    @Schema(description = "发布时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY, timezone = "GMT+8")
    private LocalDate publishTime;

    @Schema(description = "部门", example = "财务部")
    private String department;

    @Schema(description = "招聘类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "FULL_TIME")
    private String recruitType;

    @Schema(description = "薪资", example = "面议")
    private String salary;

    @Schema(description = "正文内容(富文本)")
    private String content;

    @Schema(description = "关联表单编号", example = "1")
    private Long formId;

    @Schema(description = "关联表单名称", example = "应聘登记表")
    private String formName;

    @Schema(description = "状态", example = "ENABLE")
    private String status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private java.time.LocalDateTime createTime;

}
