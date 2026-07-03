package com.qinlan.module.fabaosi.dal.dataobject.eventrecord;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 大事记录 DO
 *
 * @author 法宝寺
 */
@TableName("fabaosi_event_record")
@KeySequence("fabaosi_event_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventRecordDO extends BaseDO {

    /**
     * 记录编号
     */
    @TableId
    private Long id;

    /**
     * 日期
     */
    private LocalDate eventDate;

    /**
     * 星期
     */
    private String weekday;

    /**
     * 第几周
     */
    private Integer weekNumber;

    /**
     * 事务类型
     */
    private String eventType;

    /**
     * 记录内容
     */
    private String content;

    /**
     * 标签（JSON数组）
     */
    private String tags;

    /**
     * 状态（0正常 1停用）
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

}
