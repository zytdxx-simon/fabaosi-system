package com.qinlan.module.fabaosi.dal.dataobject.course;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 课程标签 DO
 *
 * @author fabaosi
 */
@TableName("fabaosi_course_tag")
@KeySequence("fabaosi_course_tag_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseTagDO extends BaseDO {

    /**
     * 标签ID
     */
    @TableId
    private Long id;

    /**
     * 所属学修班ID
     */
    private Long trainingId;

    /**
     * 标签名称
     */
    private String name;

    /**
     * 排序
     */
    private Integer sort;

}
