package com.qinlan.module.fabaosi.controller.app.wxauth;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import java.util.HashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 移动端登录状态检查控制器
 * 
 * 用于前端检查用户是否已登录（通过手机号密码方式或自动Token方式）
 *
 * @author 法宝寺
 */
@Tag(name = "移动端 - 登录状态检查")
@RestController
@RequestMapping("/fabaosi/wx-auth")
@Slf4j
public class WxAuthController {

    @GetMapping("/check-status")
    @PermitAll
    @Operation(summary = "检查登录状态")
    public CommonResult<Map<String, Object>> checkLoginStatus() {
        Map<String, Object> result = new HashMap<>();
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId != null) {
            result.put("isLogin", true);
            result.put("userId", userId);
        } else {
            result.put("isLogin", false);
        }
        return success(result);
    }
}
