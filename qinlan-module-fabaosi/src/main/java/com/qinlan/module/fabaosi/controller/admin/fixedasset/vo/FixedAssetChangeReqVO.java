package com.qinlan.module.fabaosi.controller.admin.fixedasset.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 固定资产变更 Request VO")
@Data
public class FixedAssetChangeReqVO {

    @Schema(description = "资产编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "资产编号不能为空")
    private Long id;

    @Schema(description = "变更类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "INBOUND")
    @NotNull(message = "变更类型不能为空")
    private String changeType;

    @Schema(description = "资产编号编码", example = "ZC001")
    private String assetCode;

    @Schema(description = "资产名称", example = "办公桌")
    private String assetName;

    @Schema(description = "规格/型号", example = "1.4m*0.7m")
    private String specification;

    @Schema(description = "变更后库存", example = "10")
    private Integer quantity;

    @Schema(description = "使用/保管地点", example = "一楼会议室")
    private String location;

    @Schema(description = "使用人/保管人", example = "张三")
    private String userName;

    @Schema(description = "监管人", example = "李四")
    private String supervisor;

    @Schema(description = "备注", example = "变更原因说明")
    private String remark;

    @Schema(description = "资产分类ID", example = "1")
    private Long categoryId;

}
