package com.qinlan.module.fabaosi.controller.admin.appuser.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理后台 - 移动端用户分页查询 Request VO
 *
 * @author 法宝寺
 */
@Schema(description = "管理后台 - 移动端用户分页查询 Request VO")
@Data
public class AppUserPageReqVO extends PageParam {

    @Schema(description = "姓名", example = "张三")
    private String name;

    @Schema(description = "手机号", example = "13800138000")
    private String mobile;

    @Schema(description = "审核状态：PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝", example = "PENDING")
    private String auditStatus;

    @Schema(description = "用户状态：0-正常 1-禁用", example = "0")
    private Integer status;

    @Schema(description = "注册时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] registerTime;
}
