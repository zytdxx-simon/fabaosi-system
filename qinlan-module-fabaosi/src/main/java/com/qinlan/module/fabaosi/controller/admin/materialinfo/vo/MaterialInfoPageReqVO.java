package com.qinlan.module.fabaosi.controller.admin.materialinfo.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 物资信息分页查询 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MaterialInfoPageReqVO extends PageParam {

    @Schema(description = "物资编码", example = "WL001")
    private String materialCode;

    @Schema(description = "物资名称", example = "大米")
    private String materialName;

    @Schema(description = "所属分类ID", example = "1")
    private Long categoryId;

}
