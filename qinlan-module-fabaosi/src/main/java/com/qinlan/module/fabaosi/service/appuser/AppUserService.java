package com.qinlan.module.fabaosi.service.appuser;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.appuser.vo.*;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserLoginReqVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserLoginRespVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserRegisterReqVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserUpdateReqVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserUpdatePasswordReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO;

import java.util.List;

/**
 * 移动端用户服务接口
 *
 * @author 法宝寺
 */
public interface AppUserService {

    /**
     * 手机号密码登录
     */
    AppUserLoginRespVO login(AppUserLoginReqVO reqVO);

    /**
     * 用户注册
     */
    AppUserLoginRespVO register(AppUserRegisterReqVO reqVO);

    /**
     * 校验Token，返回用户信息
     */
    AppUserDO validateToken(String token);

    /**
     * Token续期（每次访问自动调用，延长30天）
     */
    void renewToken(String token);

    /**
     * 退出登录
     */
    void logout(Long userId);

    /**
     * 根据用户ID查询用户信息
     */
    AppUserDO getUserById(Long userId);

    /**
     * 根据手机号查询用户信息
     */
    AppUserDO getUserByMobile(String mobile);

    /**
     * 更新用户信息
     */
    void updateUser(AppUserUpdateReqVO reqVO);

    /**
     * 分页查询用户列表（管理后台）
     */
    PageResult<AppUserRespVO> getUserPage(AppUserPageReqVO reqVO);

    /**
     * 审核用户
     */
    void auditUser(AppUserAuditReqVO reqVO);

    /**
     * 禁用用户
     */
    void disableUser(Long userId);

    /**
     * 恢复用户
     */
    void enableUser(Long userId);

    /**
     * 重置用户密码（管理员操作）
     */
    void resetPassword(AppUserResetPasswordReqVO reqVO);

    /**
     * 用户自行修改密码
     */
    void updatePassword(Long userId, AppUserUpdatePasswordReqVO reqVO);

    /**
     * 导出用户列表
     */
    List<AppUserRespVO> exportUsers(AppUserPageReqVO reqVO);
}
