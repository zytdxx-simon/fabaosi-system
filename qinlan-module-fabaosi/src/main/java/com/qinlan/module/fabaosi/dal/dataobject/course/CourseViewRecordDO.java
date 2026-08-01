package com.qinlan.module.fabaosi.dal.dataobject.course;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 课程浏览记录 DO
 *
 * @author fabaosi
 */
@TableName("fabaosi_course_view_record")
@KeySequence("fabaosi_course_view_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseViewRecordDO extends BaseDO {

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
     * 用户ID（未登录为NULL）
     */
    private Long userId;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 用户手机号
     */
    private String userMobile;

    /**
     * IP地址
     */
    private String ipAddress;

    /**
     * 进入时间
     */
    private LocalDateTime enterTime;

    /**
     * 离开时间
     */
    private LocalDateTime leaveTime;

    /**
     * 停留时长（秒）
     */
    private Integer viewSeconds;

}
