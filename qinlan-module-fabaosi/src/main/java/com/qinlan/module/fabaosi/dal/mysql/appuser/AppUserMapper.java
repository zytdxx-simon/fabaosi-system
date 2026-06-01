package com.qinlan.module.fabaosi.dal.mysql.appuser;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.appuser.vo.AppUserPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 移动端用户 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface AppUserMapper extends BaseMapperX<AppUserDO> {

    /**
     * 根据手机号查询用户
     */
    default AppUserDO selectByMobile(String mobile) {
        return selectOne(new LambdaQueryWrapperX<AppUserDO>()
                .eq(AppUserDO::getMobile, mobile));
    }

    /**
     * 分页查询用户列表
     */
    default PageResult<AppUserDO> selectPage(AppUserPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AppUserDO>()
                .likeIfPresent(AppUserDO::getName, reqVO.getName())
                .eqIfPresent(AppUserDO::getMobile, reqVO.getMobile())
                .eqIfPresent(AppUserDO::getAuditStatus, reqVO.getAuditStatus())
                .eqIfPresent(AppUserDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(AppUserDO::getRegisterTime, reqVO.getRegisterTime())
                .orderByDesc(AppUserDO::getRegisterTime));
    }
}
