package com.qinlan.module.fabaosi.controller.app.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 移动端用户登录响应 VO
 *
 * @author 法宝寺
 */
@Schema(description = "移动端用户 - 登录/注册 Response VO")
@Data
@Builder
public class AppUserLoginRespVO {

    @Schema(description = "登录Token", requiredMode = Schema.RequiredMode.REQUIRED)
    private String token;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long userId;

    @Schema(description = "姓名", example = "张三")
    private String name;

    @Schema(description = "手机号", example = "13800138000")
    private String mobile;

    @Schema(description = "昵称", example = "法友张三")
    private String nickname;

    @Schema(description = "性别：male-男 female-女", example = "male")
    private String gender;

    @Schema(description = "出生年月日", example = "1990-01-01")
    private String birthday;

    @Schema(description = "文化程度（字典：fabaosi_education）", example = "bachelor")
    private String education;

    @Schema(description = "地址", example = "北京市朝阳区XX路XX号")
    private String address;

    @Schema(description = "学佛经历", example = "归依弟子，修学净土法门5年")
    private String buddhistExperience;

    @Schema(description = "Token过期时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime expiresTime;
}
