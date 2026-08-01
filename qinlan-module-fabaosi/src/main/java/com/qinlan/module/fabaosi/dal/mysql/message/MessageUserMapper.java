package com.qinlan.module.fabaosi.dal.mysql.message;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.message.MessageUserDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 消息-用户关联 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface MessageUserMapper extends BaseMapperX<MessageUserDO> {

    /**
     * 根据消息ID查询关联记录
     */
    default List<MessageUserDO> selectByMessageId(Long messageId) {
        return selectList(new LambdaQueryWrapperX<MessageUserDO>()
                .eq(MessageUserDO::getMessageId, messageId));
    }

    /**
     * 查询用户未读消息数量
     */
    default Long selectUnreadCount(Long userId) {
        return selectCount(new LambdaQueryWrapperX<MessageUserDO>()
                .eq(MessageUserDO::getUserId, userId)
                .eq(MessageUserDO::getIsRead, false));
    }

    /**
     * 查询用户总消息数量
     */
    default Long selectTotalCount(Long userId) {
        return selectCount(new LambdaQueryWrapperX<MessageUserDO>()
                .eq(MessageUserDO::getUserId, userId));
    }

    /**
     * 查询用户的消息列表（分页）
     */
    default List<MessageUserDO> selectPageByUserId(Long userId, Integer pageNo, Integer pageSize) {
        int offset = (pageNo - 1) * pageSize;
        return selectList(new LambdaQueryWrapperX<MessageUserDO>()
                .eq(MessageUserDO::getUserId, userId)
                .orderByDesc(MessageUserDO::getId)
                .last("LIMIT " + offset + "," + pageSize));
    }

    /**
     * 根据消息ID和用户ID查询
     */
    default MessageUserDO selectByMessageIdAndUserId(Long messageId, Long userId) {
        return selectOne(new LambdaQueryWrapperX<MessageUserDO>()
                .eq(MessageUserDO::getMessageId, messageId)
                .eq(MessageUserDO::getUserId, userId));
    }

    /**
     * 批量删除关联记录（按消息ID）
     */
    default int deleteByMessageId(Long messageId) {
        return delete(new LambdaQueryWrapperX<MessageUserDO>()
                .eq(MessageUserDO::getMessageId, messageId));
    }

}
