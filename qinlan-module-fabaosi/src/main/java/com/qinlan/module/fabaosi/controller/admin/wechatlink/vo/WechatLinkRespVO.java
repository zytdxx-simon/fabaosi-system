package com.qinlan.module.fabaosi.controller.admin.wechatlink.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 公众号链接 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WechatLinkRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "链接名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "活动列表")
    @ExcelProperty("链接名称")
    private String name;

    @Schema(description = "链接URL", requiredMode = Schema.RequiredMode.REQUIRED, example = "/mobile/activity/list")
    @ExcelProperty("链接URL")
    private String url;

    @Schema(description = "链接参数（JSON格式）", example = "{\"key\":\"value\"}")
    @ExcelProperty("链接参数")
    private String params;

    @Schema(description = "备注", example = "公众号菜单-活动查看")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "状态：0-启用 1-停用", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
