package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.unit;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 单元分页 Request VO")
@Data
public class UnitPageReqVO extends PageParam {

    @Schema(description = "楼栋ID", example = "1")
    private Long buildingId;

    @Schema(description = "单元名称", example = "西二1")
    private String name;

}
