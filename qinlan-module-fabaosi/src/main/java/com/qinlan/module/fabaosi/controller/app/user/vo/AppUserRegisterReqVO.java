package com.qinlan.module.fabaosi.controller.app.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDate;

/**
 * 移动端用户注册请求 VO
 *
 * @author 法宝寺
 */
@Schema(description = "移动端用户 - 注册 Request VO")
@Data
public class AppUserRegisterReqVO {

    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotBlank(message = "姓名不能为空")
    private String name;

    @Schema(description = "手机号", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
    @NotBlank(message = "手机号不能为空")
    private String mobile;

    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED, example = "123456")
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, message = "密码至少6位")
    private String password;

    @Schema(description = "生日", example = "1990-01-01")
    private LocalDate birthday;

    @Schema(description = "性别：male-男 female-女", example = "male")
    private String gender;

    @Schema(description = "文化程度（字典：fabaosi_education）", example = "bachelor")
    private String education;

    @Schema(description = "籍贯", example = "福建泉州")
    private String nativePlace;

    @Schema(description = "地址", example = "北京市朝阳区XX路XX号")
    private String address;

    @Schema(description = "学佛经历", example = "归依弟子，修学净土法门5年")
    private String buddhistExperience;

    @Schema(description = "分类（字典：fabaosi_resident_category）", example = "jushi")
    private String category;
}
