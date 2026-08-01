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

    @Schema(description = "住宿人员姓名（模糊搜索）")
    private String residentName;

    @Schema(description = "床位描述关键字（模糊搜索全路径）")
    private String bedDescKeyword;

    @Schema(description = "性别：MAN-男 WOMAN-女")
    private String gender;

    @Schema(description = "来源类型：MANUAL-直接登记 ACTIVITY-活动报名 ACCOMMODATION-住宿申请")
    private String sourceType;

    @Schema(description = "类别（数据字典：fabaosi_resident_category）")
    private String category;

    @Schema(description = "状态：0-在住 1-已退")
    private Integer status;

    @Schema(description = "入住时间区间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] checkInTime;

    @Schema(description = "退房时间区间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] checkOutTime;

}
