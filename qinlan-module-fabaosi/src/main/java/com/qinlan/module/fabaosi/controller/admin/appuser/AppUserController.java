package com.qinlan.module.fabaosi.controller.admin.appuser;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.appuser.vo.*;
import com.qinlan.module.fabaosi.service.appuser.AppUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.excel.core.util.ExcelUtils.write;

/**
 * 管理后台 - 移动端用户审核
 *
 * @author 法宝寺
 */
@Tag(name = "管理后台 - 移动端用户审核")
@RestController
@RequestMapping("/fabaosi/app-user")
@Validated
@Slf4j
public class AppUserController {

    @Resource
    private AppUserService appUserService;

    @GetMapping("/page")
    @Operation(summary = "获得用户分页列表")
    @PreAuthorize("@ss.hasPermission('fabaosi:app-user:query')")
    public CommonResult<PageResult<AppUserRespVO>> getUserPage(@Valid AppUserPageReqVO reqVO) {
        return success(appUserService.getUserPage(reqVO));
    }

    @PutMapping("/audit")
    @Operation(summary = "审核用户")
    @PreAuthorize("@ss.hasPermission('fabaosi:app-user:audit')")
    public CommonResult<Boolean> auditUser(@Valid @RequestBody AppUserAuditReqVO reqVO) {
        appUserService.auditUser(reqVO);
        return success(true);
    }

    @PutMapping("/disable")
    @Operation(summary = "禁用用户")
    @PreAuthorize("@ss.hasPermission('fabaosi:app-user:update')")
    public CommonResult<Boolean> disableUser(@RequestParam("userId") Long userId) {
        appUserService.disableUser(userId);
        return success(true);
    }

    @PutMapping("/enable")
    @Operation(summary = "恢复用户")
    @PreAuthorize("@ss.hasPermission('fabaosi:app-user:update')")
    public CommonResult<Boolean> enableUser(@RequestParam("userId") Long userId) {
        appUserService.enableUser(userId);
        return success(true);
    }

    @PutMapping("/reset-password")
    @Operation(summary = "重置用户密码")
    @PreAuthorize("@ss.hasPermission('fabaosi:app-user:update')")
    public CommonResult<Boolean> resetPassword(@Valid @RequestBody AppUserResetPasswordReqVO reqVO) {
        appUserService.resetPassword(reqVO);
        return success(true);
    }

    @GetMapping("/export")
    @Operation(summary = "导出用户列表")
    @PreAuthorize("@ss.hasPermission('fabaosi:app-user:export')")
    public void exportUsers(@Valid AppUserPageReqVO reqVO, HttpServletResponse response) throws IOException {
        List<AppUserRespVO> list = appUserService.exportUsers(reqVO);
        write(response, "用户列表.xls", "用户列表", AppUserRespVO.class, list);
    }
}
