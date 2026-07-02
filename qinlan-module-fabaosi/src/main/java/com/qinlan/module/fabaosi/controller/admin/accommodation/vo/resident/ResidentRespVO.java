package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 住宿人员 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ResidentRespVO {

    @Schema(description = "编号")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "姓名")
    @ExcelProperty("姓名")
    private String name;

    @Schema(description = "性别：MAN-男 WOMAN-女 NOLIMIT-不限")
    @ExcelProperty("性别")
    private String gender;

    @Schema(description = "年龄")
    @ExcelProperty("年龄")
    private Integer age;

    @Schema(description = "身份证号")
    @ExcelProperty("身份证号")
    private String idCard;

    @Schema(description = "联系电话")
    @ExcelProperty("联系电话")
    private String phone;

    @Schema(description = "分类")
    @ExcelProperty("分类")
    private String category;

    @Schema(description = "来源：MANUAL-手动建档 ACTIVITY-活动报名")
    @ExcelProperty("来源")
    private String sourceType;

    @Schema(description = "来源报名ID")
    private Long sourceSubmissionId;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "登记日期")
    @ExcelProperty("登记日期")
    private LocalDate registerDate;

    @Schema(description = "民族")
    @ExcelProperty("民族")
    private String nation;

    @Schema(description = "籍贯")
    @ExcelProperty("籍贯")
    private String nativePlace;

    @Schema(description = "出生日期")
    @ExcelProperty("出生日期")
    private LocalDate birthDate;

    @Schema(description = "地址")
    @ExcelProperty("地址")
    private String address;

    @Schema(description = "身份证有效期限")
    @ExcelProperty("身份证有效期限")
    private String idCardValidity;

    @Schema(description = "收缴火种：有、无")
    @ExcelProperty("收缴火种")
    private String fireSeedCollection;

    @Schema(description = "入住开始时间")
    @ExcelProperty("入住开始时间")
    private LocalDate liveBeginDate;

    @Schema(description = "入住离开时间")
    @ExcelProperty("入住离开时间")
    private LocalDate liveEndDate;

    @Schema(description = "入住房间ID（床位ID）")
    @ExcelProperty("入住房间ID")
    private Long liveRoomId;

    @Schema(description = "入住房间描述")
    @ExcelProperty("入住房间")
    private String liveRoomDesc;

    @Schema(description = "状态：PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝 CHECKED_IN-已入住 CHECKED_OUT-已离开")
    @ExcelProperty("状态")
    private String status;

    @Schema(description = "当前在住床位ID（无则为 null）")
    private Long currentBedId;

    @Schema(description = "当前在住床位描述")
    private String currentBedDesc;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "移动端注册信息（当来源为活动报名或住宿申请时）")
    private AppUserDetailVO appUserDetail;

    /**
     * 移动端用户详情
     */
    @Data
    public static class AppUserDetailVO {
        @Schema(description = "用户ID")
        private Long id;

        @Schema(description = "姓名")
        private String name;

        @Schema(description = "手机号")
        private String mobile;

        @Schema(description = "昵称")
        private String nickname;

        @Schema(description = "性别")
        private String gender;

        @Schema(description = "出生年月日")
        private String birthday;

        @Schema(description = "文化程度")
        private String education;

        @Schema(description = "地址")
        private String address;

        @Schema(description = "学佛经历")
        private String buddhistExperience;

        @Schema(description = "审核状态")
        private String auditStatus;

        @Schema(description = "用户状态")
        private String status;

        @Schema(description = "注册时间")
        private LocalDateTime createTime;
    }

}
