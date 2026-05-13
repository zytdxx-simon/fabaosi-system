package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roomtype;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 住房类型分页 Request VO")
@Data
public class RoomTypePageReqVO extends PageParam {

    @Schema(description = "住房类型名称", example = "女众居士寮房")
    private String name;

    @Schema(description = "性别限制：0-男 1-女 2-不限", example = "1")
    private Integer gender;

}
