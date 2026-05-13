package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Schema(description = "管理后台 - 住宿人员新增/修改 Request VO")
@Data
public class ResidentSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "姓名不能为空")
    private String name;

    @Schema(description = "性别：0-男 1-女")
    private Integer gender;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "来源：0-手动 1-报名", example = "0")
    private Integer sourceType;

    @Schema(description = "来源报名ID")
    private Long sourceSubmissionId;

    @Schema(description = "备注")
    private String remark;

}
