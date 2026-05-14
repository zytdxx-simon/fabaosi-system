package com.qinlan.module.fabaosi.controller.app.wxauth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 微信授权响应 VO
 *
 * @author 法宝寺
 */
@Schema(description = "移动端 - 微信授权响应 VO")
@Data
public class WxAuthRespVO {

    @Schema(description = "登录 Token")
    private String token;

    @Schema(description = "刷新 Token")
    private String refreshToken;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "微信 OpenID")
    private String openid;

    @Schema(description = "是否新用户", example = "true")
    private Boolean isNewUser;

    @Schema(description = "是否已登录", example = "true")
    private Boolean isLogin;

    @Schema(description = "授权跳转 URL（用于前端跳转微信授权页）")
    private String authUrl;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "用户头像")
    private String avatar;

}
