package com.qinlan.module.fabaosi.controller.app.formsubmission.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 移动端 - 报名提交状态 Response VO
 *
 * @author 法宝寺
 */
@Schema(description = "移动端 - 报名提交状态 Response VO")
@Data
public class AppSubmissionStatusRespVO {

    @Schema(description = "是否已提交")
    private Boolean submitted;

    @Schema(description = "提交状态: 0-待审核, 1-已通过, 2-已拒绝, 3-已完成")
    private Integer status;

    @Schema(description = "状态文本: 待审核/已通过/已拒绝/已完成")
    private String statusText;

    @Schema(description = "处理备注（拒绝原因）")
    private String remark;
}
