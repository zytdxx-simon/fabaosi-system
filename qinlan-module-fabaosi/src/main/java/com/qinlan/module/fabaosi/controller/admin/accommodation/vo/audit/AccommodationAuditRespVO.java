package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.audit;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 住宿审核 Response VO")
@Data
@ExcelIgnoreUnannotated
public class AccommodationAuditRespVO {

    @Schema(description = "编号（表单提交ID）")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "姓名（从字段值中提取）")
    @ExcelProperty("姓名")
    private String name;

    @Schema(description = "手机号（从字段值中提取）")
    @ExcelProperty("手机号")
    private String phone;

    @Schema(description = "性别（从字段值中提取）：MAN-男 WOMAN-女")
    @ExcelProperty("性别")
    private String gender;

    @Schema(description = "入驻开始时间")
    @ExcelProperty("入驻开始时间")
    private String liveBeginDate;

    @Schema(description = "入驻离开时间")
    @ExcelProperty("入驻离开时间")
    private String liveEndDate;

    @Schema(description = "来源类型文本")
    @ExcelProperty("来源")
    private String sourceTypeText;

    @Schema(description = "活动名称")
    @ExcelProperty("关联活动")
    private String activityName;

    @Schema(description = "提交时间")
    @ExcelProperty("提交时间")
    private LocalDateTime submitTime;

    @Schema(description = "状态文本")
    @ExcelProperty("状态")
    private String statusText;

    @Schema(description = "拒绝原因")
    @ExcelProperty("拒绝原因")
    private String rejectReason;

    @Schema(description = "表单名称")
    private String formName;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务编号（活动ID）")
    private Long bizId;

    @Schema(description = "来源类型：activity_registration-活动报名，manual-手动申请")
    private String sourceType;

    @Schema(description = "提交人编号")
    private Long submitterUserId;

    @Schema(description = "状态：0-待审核，1-已通过，2-已拒绝")
    private Integer status;

    @Schema(description = "字段值列表")
    private List<ValueVO> values;

    @Schema(description = "字段编码 -> 字段值（前端表格便于直接读取）")
    private Map<String, Object> valueMap;

    @Schema(description = "操作人")
    private String creator;

    @Schema(description = "操作人姓名")
    private String creatorName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "入驻房间ID（床位ID）")
    private Long liveRoomId;

    @Schema(description = "入驻房间完整路径")
    private String liveRoomDesc;

    @Schema(description = "备注")
    private String remark;

    @Data
    public static class ValueVO {
        private Long fieldDefId;
        private String fieldCode;
        private String dataType;
        private String valueString;
        private java.math.BigDecimal valueNumber;
        private LocalDateTime valueDate;
        private String valueText;
    }

    @Data
    public static class RoomInfoVO {
        @Schema(description = "床位ID")
        private Long id;
        
        @Schema(description = "房间ID")
        private Long roomId;
        
        @Schema(description = "挂载层级：BUILDING-楼栋 UNIT-单元 ROOM-房间")
        private String parentType;
        
        @Schema(description = "挂载节点ID")
        private Long parentId;
        
        @Schema(description = "床位号")
        private String roomNo;
        
        @Schema(description = "性别限制")
        private String gender;
        
        @Schema(description = "床位完整路径")
        private String fullPath;
    }

}
