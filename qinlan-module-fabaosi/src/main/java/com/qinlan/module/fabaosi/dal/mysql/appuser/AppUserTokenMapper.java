package com.qinlan.module.fabaosi.dal.mysql.appuser;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserTokenDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 移动端用户Token Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface AppUserTokenMapper extends BaseMapperX<AppUserTokenDO> {

    /**
     * 根据Token查询
     */
    default AppUserTokenDO selectByToken(String token) {
        return selectOne(new LambdaQueryWrapperX<AppUserTokenDO>()
                .eq(AppUserTokenDO::getToken, token));
    }

    /**
     * 删除用户所有Token（退出登录）
     */
    default void deleteByUserId(Long userId) {
        delete(new LambdaQueryWrapperX<AppUserTokenDO>()
                .eq(AppUserTokenDO::getUserId, userId));
    }
}
