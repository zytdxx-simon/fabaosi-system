package com.qinlan.module.fabaosi.controller.app.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 移动端用户信息 Response VO
 *
 * @author 法宝寺
 */
@Schema(description = "移动端用户 - 个人信息 Response VO")
@Data
public class AppUserProfileRespVO {

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "姓名", example = "张三")
    private String name;

    @Schema(description = "手机号", example = "138****8888")
    private String mobile;

    @Schema(description = "昵称", example = "法友张三")
    private String nickname;

    @Schema(description = "性别：male-男 female-女", example = "male")
    private String gender;

    @Schema(description = "生日", example = "1990-01-01")
    private LocalDate birthday;

    @Schema(description = "文化程度（字典：fabaosi_education）", example = "bachelor")
    private String education;

    @Schema(description = "地址", example = "北京市朝阳区XX路XX号")
    private String address;

    @Schema(description = "学佛经历", example = "归依弟子，修学净土法门5年")
    private String buddhistExperience;

    @Schema(description = "头像地址")
    private String avatar;
}
