package com.qinlan.module.fabaosi.dal.mysql.wechatlink;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.wechatlink.vo.WechatLinkPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.wechatlink.WechatLinkDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 公众号链接 Mapper
 *
 * @author 法报寺
 */
@Mapper
public interface WechatLinkMapper extends BaseMapperX<WechatLinkDO> {

    default PageResult<WechatLinkDO> selectPage(WechatLinkPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WechatLinkDO>()
                .likeIfPresent(WechatLinkDO::getName, reqVO.getName())
                .likeIfPresent(WechatLinkDO::getUrl, reqVO.getUrl())
                .eqIfPresent(WechatLinkDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(WechatLinkDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(WechatLinkDO::getId));
    }

}
