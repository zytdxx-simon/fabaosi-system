package com.qinlan.module.fabaosi.controller.admin.training.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 学修课程分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class TrainingPageReqVO extends PageParam {

    @Schema(description = "标题", example = "净缘学修班")
    private String title;

    @Schema(description = "级别", example = "入门级")
    private String level;

    @Schema(description = "状态", example = "ENABLE")
    private String status;

    @Schema(description = "是否开放报名", example = "OPEN")
    private String openRegistration;

}
