package com.qinlan.module.fabaosi.dal.dataobject.buddhismactivity;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 佛事活动 DO
 *
 * @author fabaosi
 */
@TableName("fabaosi_buddhism_activity")
@KeySequence("fabaosi_buddhism_activity_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BuddhismActivityDO extends BaseDO {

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
     * 佛事类型（pray/deliver/meal/temple/statue/print/release/monk/lamp）
     */
    private String buddhismType;

    /**
     * 作者
     */
    private String author;

    /**
     * 开始时间
     */
    private LocalDate startTime;

    /**
     * 结束时间
     */
    private LocalDate endTime;

    /**
     * 封面图片URL
     */
    private String coverImage;

    /**
     * 图文内容（富文本）
     */
    private String content;

    /**
     * 关联报名表单编号
     */
    private Long registrationFormId;

    /**
     * 是否显示财务信息
     */
    private Boolean showFinance;

}
