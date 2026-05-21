package com.qinlan.module.fabaosi.controller.admin.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 财务信息新增/修改 Request VO")
@Data
public class FinanceInfoSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "财务联系人", example = "客堂")
    private String contactName;

    @Schema(description = "财务联系人微信二维码")
    private String contactWechatQr;

    @Schema(description = "联系电话", example = "13800000000")
    private String contactPhone;

    @Schema(description = "户名", example = "法宝寺")
    private String accountName;

    @Schema(description = "卡号", example = "6222000000000000000")
    private String bankCardNo;

    @Schema(description = "开户行", example = "中国工商银行某某支行")
    private String bankName;

    @Schema(description = "账号", example = "1234567890")
    private String bankAccountNo;

    @Schema(description = "对公收款码")
    private String corporateQr;

    @Schema(description = "状态：0-启用 1-停用", example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

}
