package com.qinlan.module.fabaosi.dal.dataobject.course;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 课程学习记录 DO
 *
 * @author fabaosi
 */
@TableName("fabaosi_course_study_record")
@KeySequence("fabaosi_course_study_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseStudyRecordDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 学习人ID
     */
    private Long userId;

    /**
     * 学习时间
     */
    private LocalDateTime studyTime;

    /**
     * 学习心得
     */
    private String studyNotes;

    /**
     * 备注
     */
    private String remark;

}
