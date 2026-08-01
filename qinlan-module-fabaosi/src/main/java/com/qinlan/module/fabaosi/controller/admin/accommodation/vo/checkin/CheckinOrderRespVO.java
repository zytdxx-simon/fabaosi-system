package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 入住订单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CheckinOrderRespVO {

    @Schema(description = "编号")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "订单号")
    @ExcelProperty("订单号")
    private String orderNo;

    @Schema(description = "入住人姓名")
    @ExcelProperty("入住人姓名")
    private String residentName;

    @Schema(description = "住户ID（关联fabaosi_resident表）")
    private Long residentId;

    @Schema(description = "联系电话")
    @ExcelProperty("联系电话")
    private String phone;

    @Schema(description = "床位ID")
    private Long bedId;

    @Schema(description = "床位全路径描述")
    @ExcelProperty("房间")
    private String bedDesc;

    @Schema(description = "入住日期")
    @ExcelProperty("入住日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime checkInDate;

    @Schema(description = "预计退房日期")
    @ExcelProperty("预计退房日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expectedCheckOutDate;

    @Schema(description = "实际退房日期")
    @ExcelProperty("实际退房日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualCheckOutDate;

    @Schema(description = "入住人数")
    @ExcelProperty("入住人数")
    private Integer occupantCount;

    @Schema(description = "订单状态")
    @ExcelProperty("订单状态")
    private String status;

    @Schema(description = "订单状态名称")
    @ExcelProperty("订单状态名称")
    private String statusName;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "住房类型ID")
    private Long roomTypeId;

    @Schema(description = "楼栋ID")
    private Long buildingId;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "床位占用状态（0=在住, 2=暂离）")
    private Integer occupancyStatus;

    @Schema(description = "床位状态（VACANT/DIRTY/OCCUPIED等）")
    private String bedStatus;

    @Schema(description = "操作流水列表（仅查看详情时返回）")
    private List<CheckinOrderLogRespVO> logs;

}
