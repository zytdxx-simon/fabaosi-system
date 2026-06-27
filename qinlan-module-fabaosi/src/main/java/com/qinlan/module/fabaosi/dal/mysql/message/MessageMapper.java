package com.qinlan.module.fabaosi.dal.mysql.message;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.message.vo.MessagePageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.message.MessageDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 消息 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface MessageMapper extends BaseMapperX<MessageDO> {

    /**
     * 分页查询消息列表
     */
    default PageResult<MessageDO> selectPage(MessagePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MessageDO>()
                .likeIfPresent(MessageDO::getTitle, reqVO.getTitle())
                .eqIfPresent(MessageDO::getMessageType, reqVO.getMessageType())
                .eqIfPresent(MessageDO::getSendTarget, reqVO.getSendTarget())
                .betweenIfPresent(MessageDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(MessageDO::getId));
    }

}
