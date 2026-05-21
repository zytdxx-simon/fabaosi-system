package com.qinlan.module.fabaosi.controller.admin.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 财务信息 Response VO")
@Data
public class FinanceInfoRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "财务联系人")
    private String contactName;

    @Schema(description = "财务联系人微信二维码")
    private String contactWechatQr;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "户名")
    private String accountName;

    @Schema(description = "卡号")
    private String bankCardNo;

    @Schema(description = "开户行")
    private String bankName;

    @Schema(description = "账号")
    private String bankAccountNo;

    @Schema(description = "对公收款码")
    private String corporateQr;

    @Schema(description = "状态：0-启用 1-停用")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
