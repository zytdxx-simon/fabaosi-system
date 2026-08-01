package com.qinlan.module.fabaosi.controller.admin.blacklist.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 黑名单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class BlacklistPageReqVO extends PageParam {

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "活动ID")
    private String activityId;

    @Schema(description = "黑名单类型：this_activity-当前活动黑名单，all_activity-所有活动黑名单，this_accommodation-当前住宿黑名单，all_accommodation-所有住宿黑名单")
    private String blacklistType;

    @Schema(description = "业务类型：activity-活动，accommodation-住宿")
    private String bizType;

}
