package com.qinlan.module.fabaosi.controller.app.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Size;
import java.time.LocalDate;

/**
 * 更新用户信息请求 VO
 *
 * @author 法宝寺
 */
@Schema(description = "移动端 - 更新用户信息 Request VO")
@Data
public class AppUserUpdateReqVO {

    @Schema(description = "用户ID", required = true)
    private Long userId;

    @Schema(description = "真实姓名", example = "张三")
    @Size(max = 50, message = "姓名长度不能超过50个字符")
    private String name;

    @Schema(description = "法名/昵称", example = "净心")
    @Size(max = 50, message = "法名长度不能超过50个字符")
    private String nickname;

    @Schema(description = "头像地址", example = "https://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "生日", example = "1990-01-01")
    private LocalDate birthday;

    @Schema(description = "性别：male-男 female-女", example = "male")
    private String gender;

    @Schema(description = "文化程度（字典：fabaosi_education）", example = "bachelor")
    private String education;

    @Schema(description = "地址", example = "北京市朝阳区XX路XX号")
    @Size(max = 200, message = "地址长度不能超过200个字符")
    private String address;

    @Schema(description = "学佛经历", example = "学佛5年")
    @Size(max = 500, message = "学佛经历长度不能超过500个字符")
    private String buddhistExperience;
}
