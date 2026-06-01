package com.qinlan.module.fabaosi.dal.dataobject.blacklist;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 黑名单 DO.
 */
@TableName("fabaosi_blacklist")
@KeySequence("fabaosi_blacklist_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlacklistDO extends BaseDO {

    @TableId
    private Long id;

    /** 姓名 */
    private String name;

    /** 手机号 */
    private String phone;

    /** 拒绝原因 */
    private String reason;

    /** 关联的报名ID */
    private Long submissionId;

    /** 关联的活动ID（"ALL"表示全局黑名单，所有活动都拒绝） */
    private String activityId;

    /** 黑名单类型：this_activity-当前活动黑名单，all_activity-所有活动黑名单，this_accommodation-当前住宿黑名单，all_accommodation-所有住宿黑名单 */
    private String blacklistType;

    /** 业务类型：activity-活动，accommodation-住宿 */
    private String bizType;

}
