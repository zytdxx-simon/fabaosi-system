package com.qinlan.module.fabaosi.controller.app.user;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserLoginReqVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserLoginRespVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserRegisterReqVO;
import com.qinlan.module.fabaosi.service.appuser.AppUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import javax.validation.Valid;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 移动端用户 Controller
 * 提供手机号+密码登录和注册功能
 *
 * @author 法宝寺
 */
@Tag(name = "移动端 - 用户登录/注册")
@RestController
@RequestMapping("/fabaosi/app-user")
@Validated
@Slf4j
public class MobileAppUserController {

    @Resource
    private AppUserService appUserService;

    @PostMapping("/login")
    @PermitAll
    @Operation(summary = "手机号密码登录")
    public CommonResult<AppUserLoginRespVO> login(@Valid @RequestBody AppUserLoginReqVO reqVO) {
        return success(appUserService.login(reqVO));
    }

    @PostMapping("/register")
    @PermitAll
    @Operation(summary = "用户注册")
    public CommonResult<AppUserLoginRespVO> register(@Valid @RequestBody AppUserRegisterReqVO reqVO) {
        return success(appUserService.register(reqVO));
    }

    @PostMapping("/logout")
    @PermitAll
    @Operation(summary = "退出登录")
    public CommonResult<Boolean> logout() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId != null) {
            appUserService.logout(userId);
        }
        return success(true);
    }
}
