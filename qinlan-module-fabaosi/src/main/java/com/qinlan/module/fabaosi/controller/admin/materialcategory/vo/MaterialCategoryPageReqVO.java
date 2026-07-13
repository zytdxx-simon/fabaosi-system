package com.qinlan.module.fabaosi.controller.admin.materialcategory.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 物资分类分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MaterialCategoryPageReqVO extends PageParam {

    @Schema(description = "分类名称", example = "办公用品")
    private String name;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
