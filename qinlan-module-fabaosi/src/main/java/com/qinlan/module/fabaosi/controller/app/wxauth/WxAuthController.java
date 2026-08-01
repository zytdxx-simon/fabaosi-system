package com.qinlan.module.fabaosi.controller.app.wxauth;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.LoginUser;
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
 * 当localStorage被微信清除时，前端通过此接口获取Token重建localStorage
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
            // 返回当前请求中携带的Token（Filter已从Cookie/Header中提取并存入LoginUser.info）
            // 前端用此Token重建localStorage，避免Cookie token与localStorage token不一致
            LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
            if (loginUser != null && loginUser.getInfo() != null) {
                result.put("token", loginUser.getInfo().get("token"));
                result.put("name", loginUser.getInfo().get("name"));
                result.put("mobile", loginUser.getInfo().get("mobile"));
            }
            log.info("[WxAuth] check-status: 已登录, userId={}", userId);
        } else {
            result.put("isLogin", false);
            log.info("[WxAuth] check-status: 未登录");
        }
        return success(result);
    }
}
