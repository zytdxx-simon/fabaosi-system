package com.qinlan.module.fabaosi.service.message;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.message.vo.MessageCreateReqVO;
import com.qinlan.module.fabaosi.controller.admin.message.vo.MessagePageReqVO;
import com.qinlan.module.fabaosi.controller.admin.message.vo.MessageRespVO;
import com.qinlan.module.fabaosi.controller.admin.message.vo.MessageUpdateReqVO;
import com.qinlan.module.fabaosi.controller.app.message.vo.AppMessageDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.message.vo.AppMessageRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.activity.ActivityDO;
import com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.ResidentDO;
import com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionDO;
import com.qinlan.module.fabaosi.dal.dataobject.message.MessageDO;
import com.qinlan.module.fabaosi.dal.dataobject.message.MessageUserDO;
import com.qinlan.module.fabaosi.dal.mysql.activity.ActivityMapper;
import com.qinlan.module.fabaosi.dal.mysql.appuser.AppUserMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.ResidentMapper;
import com.qinlan.module.fabaosi.dal.mysql.formsubmission.FormSubmissionMapper;
import com.qinlan.module.fabaosi.dal.mysql.message.MessageMapper;
import com.qinlan.module.fabaosi.dal.mysql.message.MessageUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 消息 Service 实现
 *
 * @author 法宝寺
 */
@Service
@Slf4j
public class MessageServiceImpl implements MessageService {

    @Resource
    private MessageMapper messageMapper;

    @Resource
    private MessageUserMapper messageUserMapper;

    @Resource
    private AppUserMapper appUserMapper;

    @Resource
    private ActivityMapper activityMapper;

    @Resource
    private FormSubmissionMapper formSubmissionMapper;

    @Resource
    private ResidentMapper residentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createMessage(MessageCreateReqVO reqVO) {
        // 1. 收集接收用户ID列表
        List<Long> recipientUserIds = collectRecipientUserIds(reqVO);
        if (CollUtil.isEmpty(recipientUserIds)) {
            throw exception(MESSAGE_USERS_REQUIRED);
        }

        // 2. 获取活动名称（如果是活动消息）
        String activityTitle = null;
        if ("ACTIVITY".equals(reqVO.getSendTarget()) && reqVO.getActivityId() != null) {
            ActivityDO activity = activityMapper.selectById(reqVO.getActivityId());
            if (activity != null) {
                activityTitle = activity.getTitle();
            }
        }

        // 3. 保存消息主记录
        MessageDO message = MessageDO.builder()
                .title(reqVO.getTitle())
                .messageType(reqVO.getMessageType())
                .content(reqVO.getContent())
                .sendTarget(reqVO.getSendTarget())
                .activityId(reqVO.getActivityId())
                .activityTitle(activityTitle)
                .recipientCount(recipientUserIds.size())
                .build();
        messageMapper.insert(message);

        // 4. 批量创建消息-用户关联记录
        List<MessageUserDO> messageUsers = new ArrayList<>();
        for (Long userId : recipientUserIds) {
            messageUsers.add(MessageUserDO.builder()
                    .messageId(message.getId())
                    .userId(userId)
                    .isRead(false)
                    .build());
        }
        // 分批插入，每批500条
        int batchSize = 500;
        for (int i = 0; i < messageUsers.size(); i += batchSize) {
            int end = Math.min(i + batchSize, messageUsers.size());
            List<MessageUserDO> batch = messageUsers.subList(i, end);
            batch.forEach(messageUserMapper::insert);
        }

        log.info("消息发送成功, messageId={}, recipientCount={}", message.getId(), recipientUserIds.size());
    }

    /**
     * 收集接收用户ID列表
     */
    private List<Long> collectRecipientUserIds(MessageCreateReqVO reqVO) {
        switch (reqVO.getSendTarget()) {
            case "ALL":
                // 全部注册用户
                return collectAllUserIds();
            case "ACTIVITY":
                // 活动报名人员 - 现在也使用selectedUserIds,前端会默认全选活动报名人员
                if (CollUtil.isEmpty(reqVO.getSelectedUserIds())) {
                    throw exception(MESSAGE_USERS_REQUIRED);
                }
                return reqVO.getSelectedUserIds();
            case "RESIDENT":
                // 住宿人员 - selectedUserIds存储的是resident ID，需要转换为app_user ID
                if (CollUtil.isEmpty(reqVO.getSelectedUserIds())) {
                    throw exception(MESSAGE_USERS_REQUIRED);
                }
                return convertResidentIdsToAppUserIds(reqVO.getSelectedUserIds());
            case "SELECTED":
                // 指定用户
                if (CollUtil.isEmpty(reqVO.getSelectedUserIds())) {
                    throw exception(MESSAGE_USERS_REQUIRED);
                }
                return reqVO.getSelectedUserIds();
            default:
                throw new IllegalArgumentException("未知的发送目标类型: " + reqVO.getSendTarget());
        }
    }

    /**
     * 收集所有注册用户ID
     */
    private List<Long> collectAllUserIds() {
        List<AppUserDO> allUsers = appUserMapper.selectList();
        log.info("[消息] 查询到全部注册用户数: {}", allUsers.size());
        List<Long> userIds = allUsers.stream()
                .map(AppUserDO::getId)
                .collect(Collectors.toList());
        log.info("[消息] 收集到的用户ID列表: {}", userIds);
        return userIds;
    }

    /**
     * 收集活动报名人员ID
     */
    private List<Long> collectActivityUserIds(Long activityId) {
        // 查询该活动的所有报名记录
        List<FormSubmissionDO> submissions = formSubmissionMapper.selectList(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<FormSubmissionDO>lambdaQuery()
                        .eq(FormSubmissionDO::getBizType, "activity")
                        .eq(FormSubmissionDO::getBizId, activityId)
        );

        if (CollUtil.isEmpty(submissions)) {
            return Collections.emptyList();
        }

        // 收集submitterUserId（不为空的）
        Set<Long> userIds = submissions.stream()
                .map(FormSubmissionDO::getSubmitterUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        return new ArrayList<>(userIds);
    }

    /**
     * 将住宿人员ID（resident ID）转换为app_user ID
     * 通过手机号匹配：resident.phone -> app_user.mobile
     */
    private List<Long> convertResidentIdsToAppUserIds(List<Long> residentIds) {
        if (CollUtil.isEmpty(residentIds)) {
            return Collections.emptyList();
        }
        
        // 1. 查询住宿人员记录
        List<ResidentDO> residents = residentMapper.selectBatchIds(residentIds);
        if (CollUtil.isEmpty(residents)) {
            return Collections.emptyList();
        }
        
        // 2. 收集所有手机号
        List<String> phones = residents.stream()
                .map(ResidentDO::getPhone)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        
        if (CollUtil.isEmpty(phones)) {
            log.warn("[消息] 住宿人员均无手机号，无法转换为app_user");
            return Collections.emptyList();
        }
        
        // 3. 根据手机号查询对应的app_user
        List<AppUserDO> appUsers = appUserMapper.selectList(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<AppUserDO>lambdaQuery()
                        .in(AppUserDO::getMobile, phones)
        );
        
        List<Long> appUserIds = appUsers.stream()
                .map(AppUserDO::getId)
                .collect(Collectors.toList());
        
        log.info("[消息] 住宿人员转app_user: residentIds={}, phones={}, appUserIds={}", 
                residentIds.size(), phones.size(), appUserIds.size());
        
        return appUserIds;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMessage(MessageUpdateReqVO reqVO) {
        MessageDO message = messageMapper.selectById(reqVO.getId());
        if (message == null) {
            throw exception(MESSAGE_NOT_EXISTS);
        }

        message.setTitle(reqVO.getTitle());
        message.setMessageType(reqVO.getMessageType());
        message.setContent(reqVO.getContent());
        messageMapper.updateById(message);

        log.info("消息更新成功, messageId={}", message.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMessage(Long id) {
        MessageDO message = messageMapper.selectById(id);
        if (message == null) {
            throw exception(MESSAGE_NOT_EXISTS);
        }

        // 删除关联记录
        messageUserMapper.deleteByMessageId(id);
        // 删除主记录
        messageMapper.deleteById(id);

        log.info("消息删除成功, messageId={}", id);
    }

    @Override
    public MessageRespVO getMessage(Long id) {
        MessageDO message = messageMapper.selectById(id);
        if (message == null) {
            throw exception(MESSAGE_NOT_EXISTS);
        }
        return toRespVO(message);
    }

    @Override
    public PageResult<MessageRespVO> getMessagePage(MessagePageReqVO reqVO) {
        PageResult<MessageDO> pageResult = messageMapper.selectPage(reqVO);
        List<MessageRespVO> voList = pageResult.getList().stream()
                .map(this::toRespVO)
                .collect(Collectors.toList());
        return new PageResult<>(voList, pageResult.getTotal());
    }

    /**
     * DO -> RespVO 转换
     */
    private MessageRespVO toRespVO(MessageDO message) {
        MessageRespVO vo = new MessageRespVO();
        vo.setId(message.getId());
        vo.setTitle(message.getTitle());
        vo.setMessageType(message.getMessageType());
        vo.setContent(message.getContent());
        vo.setSendTarget(message.getSendTarget());
        vo.setActivityId(message.getActivityId());
        vo.setActivityTitle(message.getActivityTitle());
        vo.setRecipientCount(message.getRecipientCount());
        vo.setCreateTime(message.getCreateTime());

        // 生成接收人描述
        vo.setRecipientDesc(buildRecipientDesc(message));

        return vo;
    }

    /**
     * 构建接收人描述
     */
    private String buildRecipientDesc(MessageDO message) {
        switch (message.getSendTarget()) {
            case "ALL":
                return "全部人员";
            case "ACTIVITY":
                String actTitle = StrUtil.isNotBlank(message.getActivityTitle()) 
                        ? message.getActivityTitle() : "活动#" + message.getActivityId();
                return actTitle + "人员";
            case "SELECTED":
                // 获取关联用户
                List<MessageUserDO> messageUsers = messageUserMapper.selectByMessageId(message.getId());
                if (CollUtil.isEmpty(messageUsers)) {
                    return "指定用户";
                }
                List<Long> userIds = messageUsers.stream()
                        .map(MessageUserDO::getUserId)
                        .collect(Collectors.toList());
                List<AppUserDO> users = appUserMapper.selectBatchIds(userIds);
                List<String> names = users.stream()
                        .map(u -> StrUtil.isNotBlank(u.getName()) ? u.getName() : "用户#" + u.getId())
                        .collect(Collectors.toList());
                
                // 拼接名称，超过10个字符截断
                String joined = String.join("，", names);
                if (joined.length() > 10) {
                    joined = joined.substring(0, 10) + "...";
                }
                return joined;
            default:
                return "未知";
        }
    }

    // ========== 移动端接口 ==========

    @Override
    public Long getUnreadCount(Long userId) {
        log.info("[消息] 查询用户未读消息数, userId: {}", userId);
        Long count = messageUserMapper.selectUnreadCount(userId);
        log.info("[消息] 用户未读消息数: {}", count);
        return count;
    }

    @Override
    public Long getTotalCount(Long userId) {
        log.info("[消息] 查询用户总消息数, userId: {}", userId);
        Long count = messageUserMapper.selectTotalCount(userId);
        log.info("[消息] 用户总消息数: {}", count);
        return count;
    }

    @Override
    public List<AppMessageRespVO> getMyMessages(Long userId, Integer pageNo, Integer pageSize) {
        log.info("[消息] 查询用户消息列表, userId: {}, pageNo: {}, pageSize: {}", userId, pageNo, pageSize);
        List<MessageUserDO> messageUsers = messageUserMapper.selectPageByUserId(userId, pageNo, pageSize);
        log.info("[消息] 查询到消息关联记录数: {}", messageUsers.size());
        if (CollUtil.isEmpty(messageUsers)) {
            return Collections.emptyList();
        }

        // 批量查询消息
        List<Long> messageIds = messageUsers.stream()
                .map(MessageUserDO::getMessageId)
                .collect(Collectors.toList());
        List<MessageDO> messages = messageMapper.selectBatchIds(messageIds);
        Map<Long, MessageDO> messageMap = messages.stream()
                .collect(Collectors.toMap(MessageDO::getId, m -> m, (a, b) -> a));

        // 批量收集创建者ID
        Set<String> creatorIds = messages.stream()
                .map(MessageDO::getCreator)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());

        // 批量查询创建者信息
        Map<String, String> creatorNameMap = new HashMap<>();
        if (CollUtil.isNotEmpty(creatorIds)) {
            List<Long> creatorIdList = creatorIds.stream()
                    .map(Long::valueOf)
                    .collect(Collectors.toList());
            List<AppUserDO> creators = appUserMapper.selectBatchIds(creatorIdList);
            creatorNameMap = creators.stream()
                    .collect(Collectors.toMap(
                            u -> String.valueOf(u.getId()),
                            u -> StrUtil.isNotBlank(u.getName()) ? u.getName() : "用户#" + u.getId(),
                            (a, b) -> a
                    ));
        }

        final Map<String, String> finalCreatorNameMap = creatorNameMap;

        // 组装VO
        List<AppMessageRespVO> result = new ArrayList<>();
        for (MessageUserDO mu : messageUsers) {
            MessageDO msg = messageMap.get(mu.getMessageId());
            if (msg == null) continue;

            AppMessageRespVO vo = new AppMessageRespVO();
            vo.setId(mu.getId());
            vo.setMessageId(msg.getId());
            vo.setTitle(msg.getTitle());
            vo.setMessageType(msg.getMessageType());
            vo.setIsRead(mu.getIsRead());
            vo.setCreateTime(msg.getCreateTime());
            vo.setSenderNickname(finalCreatorNameMap.getOrDefault(msg.getCreator(), "系统"));
            result.add(vo);
        }
        log.info("[消息] 返回消息列表大小: {}", result.size());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppMessageDetailRespVO getMyMessageDetail(Long messageUserId, Long userId) {
        MessageUserDO messageUser = messageUserMapper.selectById(messageUserId);
        if (messageUser == null || !messageUser.getUserId().equals(userId)) {
            return null;
        }

        MessageDO message = messageMapper.selectById(messageUser.getMessageId());
        if (message == null) {
            return null;
        }

        // 标记为已读
        if (!Boolean.TRUE.equals(messageUser.getIsRead())) {
            messageUser.setIsRead(true);
            messageUser.setReadTime(LocalDateTime.now());
            messageUserMapper.updateById(messageUser);
        }

        // 查询发布人信息
        String senderNickname = "系统";
        if (StrUtil.isNotBlank(message.getCreator())) {
            try {
                AppUserDO creator = appUserMapper.selectById(Long.valueOf(message.getCreator()));
                if (creator != null) {
                    senderNickname = StrUtil.isNotBlank(creator.getName()) ? creator.getName() : "用户#" + creator.getId();
                }
            } catch (NumberFormatException e) {
                log.warn("[消息] 创建者ID格式错误: {}", message.getCreator());
            }
        }

        AppMessageDetailRespVO vo = new AppMessageDetailRespVO();
        vo.setId(messageUser.getId());
        vo.setMessageId(message.getId());
        vo.setTitle(message.getTitle());
        vo.setMessageType(message.getMessageType());
        vo.setContent(message.getContent());
        vo.setIsRead(messageUser.getIsRead());
        vo.setCreateTime(message.getCreateTime());
        vo.setReadTime(messageUser.getReadTime());
        vo.setSenderNickname(senderNickname);
        return vo;
    }

}
