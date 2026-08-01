package com.qinlan.module.fabaosi.controller.admin.materialoutbound.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 物资出库分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MaterialOutboundPageReqVO extends PageParam {

    @Schema(description = "出库类型（1内部领用 2对外销售）", example = "1")
    private Integer outboundType;

    @Schema(description = "物资名称", example = "香烛")
    private String materialName;

    @Schema(description = "领用人/购买人", example = "张三")
    private String receiverName;

}
