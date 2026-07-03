package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.time.LocalDate;

@Schema(description = "管理后台 - 住宿人员新增/修改 Request VO")
@Data
public class ResidentSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "姓名不能为空")
    private String name;

    @Schema(description = "性别：MAN-男 WOMAN-女 NOLIMIT-不限")
    private String gender;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "来源：MANUAL-手动建档 ACTIVITY-活动报名", example = "MANUAL")
    private String sourceType;

    @Schema(description = "来源报名ID")
    private Long sourceSubmissionId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "登记日期")
    private LocalDate registerDate;

    @Schema(description = "民族")
    private String nation;

    @Schema(description = "籍贯")
    private String nativePlace;

    @Schema(description = "出生日期")
    private LocalDate birthDate;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "身份证有效期限")
    private String idCardValidity;

    @Schema(description = "收缴火种：有、无")
    private String fireSeedCollection;

    @Schema(description = "入住开始时间")
    private LocalDate liveBeginDate;

    @Schema(description = "入住离开时间")
    private LocalDate liveEndDate;

    @Schema(description = "入住房间ID（床位ID）")
    private Long liveRoomId;

    @Schema(description = "入住房间描述")
    private String liveRoomDesc;

    @Schema(description = "状态：PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝 CHECKED_IN-已入住 CHECKED_OUT-已离开")
    private String status;

}
