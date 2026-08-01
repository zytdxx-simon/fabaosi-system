package com.qinlan.module.fabaosi.dal.dataobject.training;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 学修课程 DO
 *
 * @author fabaosi
 */
@TableName("fabaosi_training")
@KeySequence("fabaosi_training_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainingDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 副标题/介绍语
     */
    private String subtitle;

    /**
     * 详细介绍/内容
     */
    private String description;

    /**
     * 学修时长（如3个月）
     */
    private String duration;

    /**
     * 学修周期/时间（如每周日 9:00-11:30）
     */
    private String schedule;

    /**
     * 人数限制
     */
    private Integer maxParticipants;

    /**
     * 当前报名人数
     */
    private Integer currentParticipants;

    /**
     * 级别（如入门级、进阶级）
     */
    private String level;

    /**
     * 主题色（green/yellow/blue/pink）
     */
    private String theme;

    /**
     * 排序号（越小越靠前）
     */
    private Integer sort;

    /**
     * 关联报名表单ID
     */
    private Long formId;

    /**
     * 状态（ENABLE-启用 / DISABLE-停用）
     */
    private String status;

    /**
     * 是否开放报名（OPEN-开放 / CLOSED-关闭）
     */
    private String openRegistration;

}
