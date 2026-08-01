package com.qinlan.module.fabaosi.dal.dataobject.message;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 消息主表 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_message")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDO extends BaseDO {

    @TableId
    private Long id;

    /** 消息标题 */
    private String title;

    /** 消息类型：ANNOUNCEMENT-公告, NOTIFICATION-通知 */
    private String messageType;

    /** 消息内容（图文内容） */
    private String content;

    /** 发送目标：ALL-全部, ACTIVITY-活动人员, SELECTED-指定用户 */
    private String sendTarget;

    /** 关联活动ID */
    private Long activityId;

    /** 关联活动名称（冗余） */
    private String activityTitle;

    /** 接收人数 */
    private Integer recipientCount;

}
