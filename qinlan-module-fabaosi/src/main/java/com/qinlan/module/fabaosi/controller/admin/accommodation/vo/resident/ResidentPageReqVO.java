package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 住宿人员分页 Request VO")
@Data
public class ResidentPageReqVO extends PageParam {

    @Schema(description = "姓名", example = "张三")
    private String name;

    @Schema(description = "性别：MAN-男 WOMAN-女 NOLIMIT-不限")
    private String gender;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "来源：MANUAL-手动建档 ACTIVITY-活动报名")
    private String sourceType;

    @Schema(description = "状态：PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝 CHECKED_IN-已入住 CHECKED_OUT-已离开")
    private String status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
