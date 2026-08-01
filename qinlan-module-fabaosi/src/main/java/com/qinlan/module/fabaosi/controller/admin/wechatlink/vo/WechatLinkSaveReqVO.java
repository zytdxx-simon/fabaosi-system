package com.qinlan.module.fabaosi.controller.admin.wechatlink.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 公众号链接新增/修改 Request VO")
@Data
public class WechatLinkSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "链接名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "活动列表")
    @NotEmpty(message = "链接名称不能为空")
    private String name;

    @Schema(description = "链接URL", requiredMode = Schema.RequiredMode.REQUIRED, example = "/mobile/activity/list")
    @NotEmpty(message = "链接URL不能为空")
    private String url;

    @Schema(description = "链接参数（JSON格式）", example = "{\"key\":\"value\"}")
    private String params;

    @Schema(description = "备注", example = "公众号菜单-活动查看")
    private String remark;

    @Schema(description = "状态：0-启用 1-停用", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

}
