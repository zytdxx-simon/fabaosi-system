package com.qinlan.module.fabaosi.controller.admin.volunteer.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 志工招募分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class VolunteerRecruitPageReqVO extends PageParam {

    @Schema(description = "标题", example = "招募志工")
    private String title;

    @Schema(description = "招募类型", example = "RECEPTION")
    private String volunteerType;

    @Schema(description = "部门", example = "客堂")
    private String department;

    @Schema(description = "作者", example = "张三")
    private String author;

}
