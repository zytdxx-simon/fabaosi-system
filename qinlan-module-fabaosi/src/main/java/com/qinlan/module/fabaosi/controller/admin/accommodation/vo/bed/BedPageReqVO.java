package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.bed;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 床位分页 Request VO")
@Data
public class BedPageReqVO extends PageParam {

    @Schema(description = "房间ID", example = "1")
    private Long roomId;

    @Schema(description = "床号", example = "1号床")
    private String bedNo;

    @Schema(description = "状态：0-空闲 1-占用 2-停用", example = "0")
    private Integer status;

    @Schema(description = "当前住户ID")
    private Long currentResidentId;

}
