package com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Schema(description = "管理后台 - 库房资产分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WarehouseAssetPageReqVO extends PageParam {

    @Schema(description = "所属库房ID", example = "1")
    private Long warehouseId;

    @Schema(description = "资产类别ID", example = "1")
    private Long categoryId;

    @Schema(description = "资产名称", example = "办公桌")
    private String materialName;

    @Schema(description = "使用人", example = "张三")
    private String userName;

    @Schema(description = "购入日期-开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate purchaseDateStart;

    @Schema(description = "购入日期-结束")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate purchaseDateEnd;

}
