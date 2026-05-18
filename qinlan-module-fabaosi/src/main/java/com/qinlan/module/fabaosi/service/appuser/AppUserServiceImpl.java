package com.qinlan.module.fabaosi.service.appuser;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.IdUtil;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserLoginReqVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserLoginRespVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserRegisterReqVO;
import com.qinlan.module.fabaosi.controller.app.user.vo.AppUserUpdateReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO;
import com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserTokenDO;
import com.qinlan.module.fabaosi.dal.mysql.appuser.AppUserMapper;
import com.qinlan.module.fabaosi.dal.mysql.appuser.AppUserTokenMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.APP_USER_DISABLED;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.APP_USER_MOBILE_EXISTS;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.APP_USER_NOT_FOUND;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.APP_USER_PASSWORD_ERROR;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;

/**
 * 移动端用户服务实现
 *
 * @author 法宝寺
 */
@Service
@Slf4j
public class AppUserServiceImpl implements AppUserService {

    /** Token有效期：30天 */
    private static final int TOKEN_EXPIRE_DAYS = 30;

    @Resource
    private AppUserMapper appUserMapper;

    @Resource
    private AppUserTokenMapper appUserTokenMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public AppUserLoginRespVO login(AppUserLoginReqVO reqVO) {
        // 1. 根据手机号查询用户
        AppUserDO user = appUserMapper.selectByMobile(reqVO.getMobile());
        if (user == null) {
            throw exception(APP_USER_NOT_FOUND);
        }

        // 2. 检查用户状态
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw exception(APP_USER_DISABLED);
        }

        // 3. 校验密码
        if (!passwordEncoder.matches(reqVO.getPassword(), user.getPassword())) {
            throw exception(APP_USER_PASSWORD_ERROR);
        }

        // 4. 更新最后登录时间
        AppUserDO updateDO = AppUserDO.builder()
                .id(user.getId())
                .lastLoginTime(LocalDateTime.now())
                .build();
        appUserMapper.updateById(updateDO);

        // 5. 生成Token
        return generateToken(user);
    }

    @Override
    public AppUserLoginRespVO register(AppUserRegisterReqVO reqVO) {
        // 1. 检查手机号是否已注册
        AppUserDO existUser = appUserMapper.selectByMobile(reqVO.getMobile());
        if (existUser != null) {
            throw exception(APP_USER_MOBILE_EXISTS);
        }

        // 2. 创建用户
        AppUserDO user = AppUserDO.builder()
                .name(reqVO.getName())
                .mobile(reqVO.getMobile())
                .password(passwordEncoder.encode(reqVO.getPassword()))
                .birthday(reqVO.getBirthday())
                .gender(reqVO.getGender())
                .buddhistExperience(reqVO.getBuddhistExperience())
                .status(0) // 正常
                .registerSource("mobile")
                .registerTime(LocalDateTime.now())
                .lastLoginTime(LocalDateTime.now())
                .build();
        appUserMapper.insert(user);

        log.info("[AppUser] 新用户注册, id={}, mobile={}, name={}", user.getId(), user.getMobile(), user.getName());

        // 3. 生成Token
        return generateToken(user);
    }

    @Override
    public AppUserDO validateToken(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }

        // 1. 查询Token记录
        AppUserTokenDO tokenDO = appUserTokenMapper.selectByToken(token);
        if (tokenDO == null) {
            return null;
        }

        // 2. 检查是否过期
        if (tokenDO.getExpiresTime().isBefore(LocalDateTime.now())) {
            return null;
        }

        // 3. 查询用户
        AppUserDO user = appUserMapper.selectById(tokenDO.getUserId());
        if (user == null || (user.getStatus() != null && user.getStatus() == 1)) {
            return null;
        }

        return user;
    }

    @Override
    public void renewToken(String token) {
        if (token == null || token.isEmpty()) {
            return;
        }

        AppUserTokenDO tokenDO = appUserTokenMapper.selectByToken(token);
        if (tokenDO == null) {
            return;
        }

        // 延长过期时间为当前时间 + 30天
        AppUserTokenDO updateDO = AppUserTokenDO.builder()
                .id(tokenDO.getId())
                .expiresTime(LocalDateTime.now().plusDays(TOKEN_EXPIRE_DAYS))
                .build();
        appUserTokenMapper.updateById(updateDO);
    }

    @Override
    public void logout(Long userId) {
        if (userId == null) {
            return;
        }
        // 删除该用户所有Token
        appUserTokenMapper.deleteByUserId(userId);
        log.info("[AppUser] 用户退出登录, userId={}", userId);
    }

    @Override
    public AppUserDO getUserById(Long userId) {
        return appUserMapper.selectById(userId);
    }

    @Override
    public void updateUser(AppUserUpdateReqVO reqVO) {
        // 1. 查询用户是否存在
        AppUserDO user = appUserMapper.selectById(reqVO.getUserId());
        if (user == null) {
            throw exception(APP_USER_NOT_FOUND);
        }

        // 2. 更新用户信息
        AppUserDO updateDO = AppUserDO.builder()
                .id(reqVO.getUserId())
                .name(reqVO.getName())
                .nickname(reqVO.getNickname())
                .avatar(reqVO.getAvatar())
                .birthday(reqVO.getBirthday())
                .gender(reqVO.getGender())
                .buddhistExperience(reqVO.getBuddhistExperience())
                .build();
        appUserMapper.updateById(updateDO);

        log.info("[AppUser] 更新用户信息, userId={}", reqVO.getUserId());
    }

    /**
     * 生成Token并返回登录信息
     */
    private AppUserLoginRespVO generateToken(AppUserDO user) {
        // 1. 删除旧Token（一个用户只能有一个有效Token）
        appUserTokenMapper.deleteByUserId(user.getId());

        // 2. 生成新Token
        String token = IdUtil.fastSimpleUUID();
        LocalDateTime expiresTime = LocalDateTime.now().plusDays(TOKEN_EXPIRE_DAYS);

        AppUserTokenDO tokenDO = AppUserTokenDO.builder()
                .userId(user.getId())
                .token(token)
                .expiresTime(expiresTime)
                .createTime(LocalDateTime.now())
                .build();
        appUserTokenMapper.insert(tokenDO);

        log.info("[AppUser] 生成Token, userId={}, token={}, expiresTime={}", user.getId(), token, expiresTime);

        // 3. 返回登录信息
        return AppUserLoginRespVO.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .mobile(user.getMobile())
                .nickname(user.getNickname())
                .expiresTime(expiresTime)
                .build();
    }
}
