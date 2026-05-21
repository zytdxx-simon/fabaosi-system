package com.qinlan.module.fabaosi.controller.admin.recruitment.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 寺院招聘分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class RecruitmentPageReqVO extends PageParam {

    @Schema(description = "标题", example = "招聘法师")
    private String title;

    @Schema(description = "招聘类型", example = "FULL_TIME")
    private String recruitType;

    @Schema(description = "部门", example = "财务部")
    private String department;

    @Schema(description = "作者", example = "张三")
    private String author;

}
