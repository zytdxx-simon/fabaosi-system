package com.qinlan.module.fabaosi.service.message;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.message.vo.MessageCreateReqVO;
import com.qinlan.module.fabaosi.controller.admin.message.vo.MessagePageReqVO;
import com.qinlan.module.fabaosi.controller.admin.message.vo.MessageRespVO;
import com.qinlan.module.fabaosi.controller.admin.message.vo.MessageUpdateReqVO;
import com.qinlan.module.fabaosi.controller.app.message.vo.AppMessageDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.message.vo.AppMessageRespVO;

import java.util.List;

/**
 * 消息 Service 接口
 *
 * @author 法宝寺
 */
public interface MessageService {

    /**
     * 创建并发送消息
     */
    void createMessage(MessageCreateReqVO reqVO);

    /**
     * 更新消息
     */
    void updateMessage(MessageUpdateReqVO reqVO);

    /**
     * 删除消息
     */
    void deleteMessage(Long id);

    /**
     * 获取消息详情
     */
    MessageRespVO getMessage(Long id);

    /**
     * 分页查询消息列表
     */
    PageResult<MessageRespVO> getMessagePage(MessagePageReqVO reqVO);

    // ========== 移动端接口 ==========

    /**
     * 获取用户未读消息数量
     */
    Long getUnreadCount(Long userId);

    /**
     * 获取用户总消息数量
     */
    Long getTotalCount(Long userId);

    /**
     * 获取用户消息列表
     */
    List<AppMessageRespVO> getMyMessages(Long userId, Integer pageNo, Integer pageSize);

    /**
     * 获取消息详情（标记已读）
     */
    AppMessageDetailRespVO getMyMessageDetail(Long messageUserId, Long userId);

}
