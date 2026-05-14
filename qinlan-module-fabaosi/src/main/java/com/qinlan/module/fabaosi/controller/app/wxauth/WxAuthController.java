package com.qinlan.module.fabaosi.controller.app.wxauth;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import com.qinlan.module.fabaosi.controller.app.wxauth.vo.WxAuthReqVO;
import com.qinlan.module.fabaosi.controller.app.wxauth.vo.WxAuthRespVO;
import com.qinlan.module.fabaosi.service.wxauth.WxAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 移动端微信授权控制器
 * 
 * 功能：
 * 1. 静默授权获取 OpenID
 * 2. 自动注册/绑定用户
 * 3. 下发登录 Token
 * 
 * 注意：所有接口都标记为 @PermitAll，因为授权本身就是处理未登录用户
 *
 * @author 法宝寺
 */
@Tag(name = "移动端 - 微信授权")
@RestController
@RequestMapping("/fabaosi/wx-auth")
@Validated
@Slf4j
public class WxAuthController {

    @Resource
    private WxAuthService wxAuthService;

    @PostMapping("/silent-login")
    @PermitAll
    @Operation(summary = "微信静默授权登录")
    public CommonResult<WxAuthRespVO> silentLogin(@Validated @RequestBody WxAuthReqVO reqVO) {
        return success(wxAuthService.silentLogin(reqVO));
    }

    @GetMapping("/check-status")
    @PermitAll
    @Operation(summary = "检查登录状态")
    public CommonResult<WxAuthRespVO> checkLoginStatus() {
        return success(wxAuthService.checkLoginStatus());
    }

    @GetMapping("/mp-auth-url")
    @PermitAll
    @Operation(summary = "获取微信公众号授权 URL")
    public CommonResult<String> getMpAuthUrl(@RequestParam("redirectUri") String redirectUri) {
        return success(wxAuthService.getMpAuthUrl(redirectUri));
    }

}
