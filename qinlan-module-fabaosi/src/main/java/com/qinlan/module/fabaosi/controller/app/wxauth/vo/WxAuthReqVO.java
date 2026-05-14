package com.qinlan.module.fabaosi.controller.app.wxauth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 微信静默授权请求 VO
 *
 * @author 法宝寺
 */
@Schema(description = "移动端 - 微信静默授权请求 VO")
@Data
public class WxAuthReqVO {

    @Schema(description = "微信授权码（snsapi_base 静默授权可空）", example = "011xxx")
    private String code;

    @Schema(description = "授权回调地址", example = "https://xxx.com/callback")
    @NotBlank(message = "回调地址不能为空")
    private String redirectUri;

    @Schema(description = "设备信息", example = "wechat")
    private String device;

}
