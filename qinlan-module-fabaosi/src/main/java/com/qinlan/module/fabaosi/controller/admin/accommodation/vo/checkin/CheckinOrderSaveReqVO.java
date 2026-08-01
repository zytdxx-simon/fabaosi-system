package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.qinlan.module.fabaosi.framework.jackson.FlexibleLocalDateTimeDeserializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 入住订单创建/编辑 Request VO")
@Data
public class CheckinOrderSaveReqVO {

    @Schema(description = "编号（编辑时必填）")
    private Long id;

    @Schema(description = "入住人姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "入住人姓名不能为空")
    private String residentName;

    @Schema(description = "住宿人员 ID（直接入住时传入）")
    private Long residentId;

    @Schema(description = "性别：MAN-男 WOMAN-女 NOLIMIT-不限")
    private String gender;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "床位ID")
    private Long bedId;

    @Schema(description = "床位全路径描述")
    private String bedDesc;

    @Schema(description = "入住日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
    private LocalDateTime checkInDate;

    @Schema(description = "预计退房日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
    private LocalDateTime expectedCheckOutDate;

    @Schema(description = "入住人数")
    private Integer occupantCount;

    @Schema(description = "住房类型ID")
    private Long roomTypeId;

    @Schema(description = "楼栋ID")
    private Long buildingId;

    @Schema(description = "备注")
    private String remark;

    // ========== 以下为操作专用字段 ==========

    @Schema(description = "确认入住时间（确认入住时使用）")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
    private LocalDateTime confirmCheckInTime;

    @Schema(description = "退房时间（退房时使用）")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
    private LocalDateTime checkOutTime;

    @Schema(description = "取消原因（退订时使用）")
    private String cancelReason;

}
