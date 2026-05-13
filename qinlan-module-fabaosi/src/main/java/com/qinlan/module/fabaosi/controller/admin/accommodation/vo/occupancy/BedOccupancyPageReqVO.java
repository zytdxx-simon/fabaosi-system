package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 占用记录分页 Request VO")
@Data
public class BedOccupancyPageReqVO extends PageParam {

    @Schema(description = "床位ID")
    private Long bedId;

    @Schema(description = "住宿人员ID")
    private Long residentId;

    @Schema(description = "状态：0-在住 1-已退")
    private Integer status;

    @Schema(description = "入住时间区间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] checkInTime;

}
