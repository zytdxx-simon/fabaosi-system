package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 入住订单分页 Request VO")
@Data
public class CheckinOrderPageReqVO extends PageParam {

    @Schema(description = "订单状态：PENDING/CHECKED_IN/CHECKED_OUT/CANCELLED/VOIDED")
    private String status;

    @Schema(description = "入住人姓名（模糊搜索）")
    private String residentName;

    @Schema(description = "床位描述关键字（模糊搜索全路径）")
    private String bedDescKeyword;

    @Schema(description = "楼栋ID")
    private Long buildingId;

    @Schema(description = "住房类型ID")
    private Long roomTypeId;

    @Schema(description = "入住日期区间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] checkInDate;

    @Schema(description = "创建日期区间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
