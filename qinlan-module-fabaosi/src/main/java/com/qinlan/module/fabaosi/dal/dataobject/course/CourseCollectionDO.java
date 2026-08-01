package com.qinlan.module.fabaosi.dal.dataobject.course;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 课程合集 DO
 *
 * @author fabaosi
 */
@TableName("fabaosi_course_collection")
@KeySequence("fabaosi_course_collection_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseCollectionDO extends BaseDO {

    /**
     * 合集ID
     */
    @TableId
    private Long id;

    /**
     * 合集名称
     */
    private String name;

    /**
     * 封面图片URL
     */
    private String coverImage;

    /**
     * 介绍
     */
    private String description;

    /**
     * 所属学修班ID
     */
    private Long trainingId;

    /**
     * 课程标签ID
     */
    private Long courseTagId;

}
