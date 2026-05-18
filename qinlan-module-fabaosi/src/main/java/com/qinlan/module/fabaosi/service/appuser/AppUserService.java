package com.qinlan.module.fabaosi.service.appuser;

import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserLoginReqVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserLoginRespVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserRegisterReqVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserUpdateReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO;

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
     * 更新用户信息
     */
    void updateUser(AppUserUpdateReqVO reqVO);
}
