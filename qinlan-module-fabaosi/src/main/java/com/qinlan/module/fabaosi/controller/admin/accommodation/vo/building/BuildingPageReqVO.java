package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.building;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 楼栋分页 Request VO")
@Data
public class BuildingPageReqVO extends PageParam {

    @Schema(description = "住房类型ID", example = "1")
    private Long roomTypeId;

    @Schema(description = "楼栋名称", example = "女众居士楼一楼")
    private String name;

}
