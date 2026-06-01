package com.qinlan.module.fabaosi.controller.admin.appuser.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 管理后台 - 移动端用户 Response VO
 *
 * @author 法宝寺
 */
@Schema(description = "管理后台 - 移动端用户 Response VO")
@Data
public class AppUserRespVO {

    @Schema(description = "用户ID", example = "1")
    private Long id;

    @Schema(description = "姓名", example = "张三")
    private String name;

    @Schema(description = "手机号", example = "13800138000")
    private String mobile;

    @Schema(description = "昵称", example = "法友张三")
    private String nickname;

    @Schema(description = "头像地址")
    private String avatar;

    @Schema(description = "性别：male-男 female-女", example = "male")
    private String gender;

    @Schema(description = "出生年月日", example = "1990-01-01")
    private LocalDate birthday;

    @Schema(description = "文化程度", example = "bachelor")
    private String education;

    @Schema(description = "地址", example = "北京市朝阳区")
    private String address;

    @Schema(description = "学佛经历", example = "学佛5年")
    private String buddhistExperience;

    @Schema(description = "审核状态：PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝", example = "PENDING")
    private String auditStatus;

    @Schema(description = "审核状态文本", example = "待审核")
    private String auditStatusText;

    @Schema(description = "用户状态：0-正常 1-禁用", example = "0")
    private Integer status;

    @Schema(description = "用户状态文本", example = "正常")
    private String statusText;

    @Schema(description = "注册IP", example = "192.168.1.100")
    private String registerIp;

    @Schema(description = "注册来源", example = "mobile")
    private String registerSource;

    @Schema(description = "注册时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime registerTime;

    @Schema(description = "最后登录时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastLoginTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
