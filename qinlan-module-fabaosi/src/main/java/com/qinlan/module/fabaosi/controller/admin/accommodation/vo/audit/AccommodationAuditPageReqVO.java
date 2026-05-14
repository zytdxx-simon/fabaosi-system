package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.audit;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 住宿审核分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AccommodationAuditPageReqVO extends PageParam {

    @Schema(description = "姓名（搜索）")
    private String name;

    @Schema(description = "手机号（搜索）")
    private String phone;

    @Schema(description = "来源类型：activity_registration-活动报名，manual-手动申请")
    private String sourceType;

    @Schema(description = "活动ID")
    private Long activityId;

    @Schema(description = "状态：0-待审核，1-已通过，2-已拒绝")
    private Integer status;

}
