package com.qinlan.module.fabaosi.dal.dataobject.message;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 消息-用户关联表 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_message_user")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageUserDO extends BaseDO {

    @TableId
    private Long id;

    /** 消息ID */
    private Long messageId;

    /** 用户ID */
    private Long userId;

    /** 是否已读 */
    private Boolean isRead;

    /** 阅读时间 */
    private LocalDateTime readTime;

}
