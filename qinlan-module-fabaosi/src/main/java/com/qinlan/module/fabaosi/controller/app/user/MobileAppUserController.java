package com.qinlan.module.fabaosi.controller.app.user;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserLoginReqVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserLoginRespVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserProfileRespVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserRegisterReqVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserUpdateReqVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserUpdatePasswordReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.ResidentDO;
import com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedOccupancyMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.ResidentMapper;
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
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.APP_USER_TOKEN_INVALID;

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

    @Resource
    private ResidentMapper residentMapper;

    @Resource
    private BedOccupancyMapper bedOccupancyMapper;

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

    @GetMapping("/profile")
    @Operation(summary = "获取当前用户信息（需登录）")
    public CommonResult<AppUserProfileRespVO> profile() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(APP_USER_TOKEN_INVALID);
        }
        AppUserDO user = appUserService.getUserById(userId);
        if (user == null) {
            throw exception(APP_USER_TOKEN_INVALID);
        }
        AppUserProfileRespVO respVO = new AppUserProfileRespVO();
        respVO.setUserId(user.getId());
        respVO.setName(user.getName());
        // 手机号脱敏显示
        String mobile = user.getMobile();
        if (mobile != null && mobile.length() >= 11) {
            respVO.setMobile(mobile.substring(0, 3) + "****" + mobile.substring(7));
        } else {
            respVO.setMobile(mobile);
        }
        respVO.setNickname(user.getNickname());
        respVO.setGender(user.getGender());
        respVO.setBirthday(user.getBirthday());
        respVO.setEducation(user.getEducation());
        respVO.setAddress(user.getAddress());
        respVO.setBuddhistExperience(user.getBuddhistExperience());
        respVO.setAvatar(user.getAvatar());
        return success(respVO);
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户信息（需登录）")
    public CommonResult<Boolean> updateUser(@Valid @RequestBody AppUserUpdateReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(APP_USER_TOKEN_INVALID);
        }
        // 设置用户ID
        reqVO.setUserId(userId);
        appUserService.updateUser(reqVO);
        return success(true);
    }

    @PutMapping("/update-password")
    @Operation(summary = "修改密码（需登录）")
    public CommonResult<Boolean> updatePassword(@Valid @RequestBody AppUserUpdatePasswordReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw exception(APP_USER_TOKEN_INVALID);
        }
        appUserService.updatePassword(userId, reqVO);
        return success(true);
    }

    @GetMapping("/check-active-resident")
    @Operation(summary = "检查当前用户是否为在住人员")
    @TenantIgnore
    public CommonResult<Boolean> checkActiveResident() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return success(false);
        }
        // 获取当前用户信息
        AppUserDO user = appUserService.getUserById(userId);
        if (user == null || user.getMobile() == null) {
            return success(false);
        }
        // 根据手机号查找住宿人员记录（忽略租户过滤，因为app_user和resident可能属于不同租户）
        String mobile = user.getMobile();
        ResidentDO resident = residentMapper.selectOne(
                new LambdaQueryWrapper<ResidentDO>()
                        .eq(ResidentDO::getPhone, mobile)
                        .last("LIMIT 1"));
        if (resident == null) {
            return success(false);
        }
        // 检查是否有在住的床位占用记录（status=0表示在住）
        Long activeCount = bedOccupancyMapper.selectActiveCountByResidentId(resident.getId());
        return success(activeCount != null && activeCount > 0);
    }
}
