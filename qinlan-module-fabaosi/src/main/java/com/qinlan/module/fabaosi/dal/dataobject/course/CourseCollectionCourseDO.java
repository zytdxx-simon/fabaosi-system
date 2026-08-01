package com.qinlan.module.fabaosi.dal.dataobject.course;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 课程合集-课程关联 DO
 *
 * @author fabaosi
 */
@TableName("fabaosi_course_collection_course")
@KeySequence("fabaosi_course_collection_course_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseCollectionCourseDO extends BaseDO {

    /**
     * 关联ID
     */
    @TableId
    private Long id;

    /**
     * 合集ID
     */
    private Long collectionId;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 排序（数字越小越靠前）
     */
    private Integer sortOrder;

}
