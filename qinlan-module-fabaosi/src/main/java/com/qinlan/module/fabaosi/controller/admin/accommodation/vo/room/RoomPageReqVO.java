package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.room;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 房间分页 Request VO")
@Data
public class RoomPageReqVO extends PageParam {

    @Schema(description = "单元ID", example = "1")
    private Long unitId;

    @Schema(description = "房号", example = "101")
    private String roomNo;

}
