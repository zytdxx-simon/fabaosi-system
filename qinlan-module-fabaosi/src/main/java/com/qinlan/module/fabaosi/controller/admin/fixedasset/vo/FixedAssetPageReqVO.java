package com.qinlan.module.fabaosi.controller.admin.fixedasset.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 固定资产分页 Request VO")
@Data
public class FixedAssetPageReqVO extends PageParam {

    @Schema(description = "所属部门ID", example = "1")
    private Long deptId;

    @Schema(description = "资产名称", example = "办公桌")
    private String assetName;

    @Schema(description = "规格/型号", example = "1.4m")
    private String specification;

    @Schema(description = "使用/保管地点", example = "一楼会议室")
    private String location;

    @Schema(description = "使用/保管地点ID", example = "1")
    private Long locationId;

    @Schema(description = "使用人/保管人", example = "张三")
    private String userName;

    @Schema(description = "监管人", example = "李四")
    private String supervisor;

    @Schema(description = "资产分类ID", example = "1")
    private Long categoryId;

}
